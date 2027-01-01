package com.example.nutridial.domain.repository

import com.example.nutridial.domain.model.Account
import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    /** The signed-in account, which stays signed in until [signOut]; null when there is none. */
    val current: Flow<Account?>

    /** Creates the account and signs it in. Returns false when the username is taken. */
    suspend fun register(name: String, username: String, password: String): Boolean

    suspend fun signIn(username: String, password: String): Boolean
    suspend fun finishSetup()
    suspend fun signOut()
}

interface ProductRepository {
    suspend fun findByBarcode(barcode: String): ProductLookup
}

interface ScanHistoryRepository {
    /** Newest first. */
    val history: Flow<List<ScanHistory>>
    suspend fun save(scan: ScanHistory)
    suspend fun delete(id: String)
}

interface ActivityRepository {
    /** Newest first. */
    val records: Flow<List<ActivityRecord>>
    suspend fun save(record: ActivityRecord)
    suspend fun delete(id: String)
}

interface ActivityPlanRepository {
    /** Oldest first. */
    val plans: Flow<List<ActivityPlan>>
    suspend fun save(plan: ActivityPlan)
    suspend fun delete(id: String)
}

interface ProfileRepository {
    val profile: Flow<UserProfile>
    suspend fun save(profile: UserProfile)
}
