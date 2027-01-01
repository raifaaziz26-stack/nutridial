package com.example.nutridial.domain.repository

import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ScanHistoryRepository {
    /** Newest first. */
    val history: Flow<List<ScanHistory>>
}

interface ActivityRepository {
    /** Newest first. */
    val records: Flow<List<ActivityRecord>>
}

interface ProfileRepository {
    val profile: Flow<UserProfile>
    suspend fun save(profile: UserProfile)
}
