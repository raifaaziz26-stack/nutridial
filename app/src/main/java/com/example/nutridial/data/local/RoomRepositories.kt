package com.example.nutridial.data.local

import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomScanHistoryRepository(private val dao: ScanDao) : ScanHistoryRepository {
    override val history: Flow<List<ScanHistory>> =
        dao.observeAll().map { scans -> scans.map { it.toDomain() } }

    override suspend fun save(scan: ScanHistory) =
        dao.insert(scan.toEntity()) { scanId -> scan.analyses.map { it.toEntity(scanId) } }
}

class RoomActivityRepository(private val dao: ActivityDao) : ActivityRepository {
    override val records: Flow<List<ActivityRecord>> =
        dao.observeAll().map { activities -> activities.map { it.toDomain() } }

    override suspend fun save(record: ActivityRecord) = dao.insert(record.toEntity())
}

class RoomProfileRepository(private val dao: ProfileDao) : ProfileRepository {
    override val profile: Flow<UserProfile> =
        dao.observe().map { it?.toDomain() ?: UserProfile() }

    override suspend fun save(profile: UserProfile) =
        dao.replace(ProfileEntity(name = profile.name), profile.limits.map { it.toEntity() })
}
