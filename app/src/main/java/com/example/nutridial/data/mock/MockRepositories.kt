package com.example.nutridial.data.mock

import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class MockScanHistoryRepository : ScanHistoryRepository {
    override val history: Flow<List<ScanHistory>> = flowOf(MockData.scans)
}

class MockActivityRepository : ActivityRepository {
    override val records: Flow<List<ActivityRecord>> = flowOf(MockData.activities)
}

/** Keeps the profile in memory only; it is lost when the app process ends. */
class InMemoryProfileRepository : ProfileRepository {
    override val profile = MutableStateFlow(UserProfile())

    override suspend fun save(profile: UserProfile) {
        this.profile.value = profile
    }
}
