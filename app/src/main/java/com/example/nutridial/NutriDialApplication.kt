package com.example.nutridial

import android.app.Application
import com.example.nutridial.data.mock.InMemoryProfileRepository
import com.example.nutridial.data.mock.MockActivityRepository
import com.example.nutridial.data.mock.MockScanHistoryRepository
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository

/** Manual dependency injection: the one place that picks repository implementations. */
class AppContainer {
    val scanHistoryRepository: ScanHistoryRepository = MockScanHistoryRepository()
    val activityRepository: ActivityRepository = MockActivityRepository()
    val profileRepository: ProfileRepository = InMemoryProfileRepository()
}

class NutriDialApplication : Application() {
    val container = AppContainer()
}
