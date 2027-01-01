package com.example.nutridial.domain.repository

import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ProductLookup
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    suspend fun findByBarcode(barcode: String): ProductLookup
}

interface ScanHistoryRepository {
    /** Newest first. */
    val history: Flow<List<ScanHistory>>
    suspend fun save(scan: ScanHistory)
}

interface ActivityRepository {
    /** Newest first. */
    val records: Flow<List<ActivityRecord>>
    suspend fun save(record: ActivityRecord)
}

interface ProfileRepository {
    val profile: Flow<UserProfile>
    suspend fun save(profile: UserProfile)
}
