package com.example.nutridial.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import com.example.nutridial.domain.model.Account
import com.example.nutridial.domain.repository.AccountRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Version 1 had no accounts. Its records got account id 1 in the migration, which is the id the
 * first registered account receives, so that account takes them over.
 */
@Entity(tableName = "accounts", indices = [Index("username", unique = true)])
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    @Embedded(prefix = "password_") val password: PasswordHash,
    val hasFinishedSetup: Boolean = false,
    /** True for the one account that is signed in. */
    val isActive: Boolean = false
)

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE username = :username")
    suspend fun find(username: String): AccountEntity?

    /** Returns -1 when the username is taken. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(account: AccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfile(profile: ProfileEntity)

    @Query("UPDATE profile SET name = :name WHERE id = :accountId")
    suspend fun setName(accountId: Long, name: String)

    /** Pass null to sign everyone out. */
    @Query("UPDATE accounts SET isActive = (id = IFNULL(:accountId, -1))")
    suspend fun setActive(accountId: Long?)

    @Query("UPDATE accounts SET hasFinishedSetup = 1 WHERE isActive = 1")
    suspend fun finishSetup()

    @Transaction
    suspend fun register(account: AccountEntity, name: String): Boolean {
        val id = insert(account)
        if (id == -1L) return false
        insertProfile(ProfileEntity(id = id, name = name))
        setName(id, name)
        setActive(id)
        return true
    }
}

class RoomAccountRepository(
    private val dao: AccountDao,
    private val hasher: PasswordHasher = PasswordHasher()
) : AccountRepository {
    override val current: Flow<Account?> = dao.observeActive()
        .map { it?.let { Account(it.id, it.username, it.hasFinishedSetup) } }
        .distinctUntilChanged()

    override suspend fun register(name: String, username: String, password: String): Boolean {
        if (dao.find(username) != null) return false
        val hash = withContext(Dispatchers.Default) { hasher.hash(password) }
        return dao.register(AccountEntity(username = username, password = hash), name)
    }

    override suspend fun signIn(username: String, password: String): Boolean {
        val account = dao.find(username) ?: return false
        val matches = withContext(Dispatchers.Default) { hasher.matches(password, account.password) }
        if (matches) dao.setActive(account.id)
        return matches
    }

    override suspend fun finishSetup() = dao.finishSetup()

    override suspend fun signOut() = dao.setActive(null)
}
