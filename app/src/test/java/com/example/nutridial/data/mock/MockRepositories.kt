package com.example.nutridial.data.mock

import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.model.ScanHistory
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.repository.ActivityPlanRepository
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow

class MockScanHistoryRepository(scans: List<ScanHistory> = MockData.scans) : ScanHistoryRepository {
    override val history = MutableStateFlow(scans)

    override suspend fun save(scan: ScanHistory) {
        history.value = listOf(scan) + history.value
    }

    override suspend fun delete(id: String) {
        history.value = history.value.filter { it.id != id }
    }
}

class MockActivityRepository(
    activities: List<ActivityRecord> = MockData.activities
) : ActivityRepository {
    override val records = MutableStateFlow(activities)

    override suspend fun save(record: ActivityRecord) {
        records.value = listOf(record) + records.value
    }

    override suspend fun delete(id: String) {
        records.value = records.value.filter { it.id != id }
    }
}

class InMemoryProfileRepository : ProfileRepository {
    override val profile = MutableStateFlow(UserProfile())

    override suspend fun save(profile: UserProfile) {
        this.profile.value = profile
    }
}

class InMemoryActivityPlanRepository(
    initial: List<ActivityPlan> = emptyList()
) : ActivityPlanRepository {
    override val plans = MutableStateFlow(initial)

    override suspend fun save(plan: ActivityPlan) {
        plans.value = plans.value + plan
    }

    override suspend fun delete(id: String) {
        plans.value = plans.value.filter { it.id != id }
    }
}
