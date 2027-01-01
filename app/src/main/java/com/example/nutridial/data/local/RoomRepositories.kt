package com.example.nutridial.data.local

import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ActivityPlanRepository
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// Every repository here only reads and writes records of the signed-in account.

class RoomScanHistoryRepository(
    private val dao: ScanDao,
    private val accountId: Flow<Long?>
) : ScanHistoryRepository {
    override val history: Flow<List<ScanHistory>> =
        accountId.queryOr(emptyList()) { id ->
            dao.observeAll(id).map { scans -> scans.map { it.toDomain() } }
        }

    override suspend fun save(scan: ScanHistory) =
        dao.insert(scan.toEntity(accountId.signedIn())) { scanId ->
            scan.analyses.map { it.toEntity(scanId) }
        }

    override suspend fun delete(id: String) = dao.delete(id.toLong(), accountId.signedIn())
}

class RoomActivityRepository(
    private val dao: ActivityDao,
    private val accountId: Flow<Long?>
) : ActivityRepository {
    override val records: Flow<List<ActivityRecord>> =
        accountId.queryOr(emptyList()) { id ->
            dao.observeAll(id).map { activities -> activities.map { it.toDomain() } }
        }

    override suspend fun save(record: ActivityRecord) =
        dao.insert(record.toEntity(accountId.signedIn()))

    override suspend fun delete(id: String) = dao.delete(id.toLong(), accountId.signedIn())
}

class RoomActivityPlanRepository(
    private val dao: ActivityPlanDao,
    private val accountId: Flow<Long?>
) : ActivityPlanRepository {
    override val plans: Flow<List<ActivityPlan>> =
        accountId.queryOr(emptyList()) { id ->
            dao.observeAll(id).map { plans -> plans.map { it.toDomain() } }
        }

    override suspend fun save(plan: ActivityPlan) =
        dao.insert(plan.toEntity(accountId.signedIn()))

    override suspend fun delete(id: String) = dao.delete(id.toLong(), accountId.signedIn())
}

class RoomProfileRepository(
    private val dao: ProfileDao,
    private val accountId: Flow<Long?>
) : ProfileRepository {
    override val profile: Flow<UserProfile> =
        accountId.queryOr(UserProfile()) { id ->
            dao.observe(id).map { it?.toDomain() ?: UserProfile() }
        }

    override suspend fun save(profile: UserProfile) {
        val id = accountId.signedIn()
        dao.replace(profile.toEntity(id), profile.limits.map { it.toEntity(id) })
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun <T> Flow<Long?>.queryOr(signedOutValue: T, query: (Long) -> Flow<T>): Flow<T> =
    flatMapLatest { id -> if (id == null) flowOf(signedOutValue) else query(id) }

private suspend fun Flow<Long?>.signedIn(): Long = checkNotNull(first()) { "No account is signed in" }
