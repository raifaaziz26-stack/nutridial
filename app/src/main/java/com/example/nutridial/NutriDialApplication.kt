    package com.example.nutridial

import android.app.Application
import com.example.nutridial.data.mock.InMemoryProfileRepository
import com.example.nutridial.data.mock.MockActivityRepository
import com.example.nutridial.data.mock.MockScanHistoryRepository
import com.example.nutridial.data.remote.OpenFoodFactsApi
import com.example.nutridial.data.remote.OpenFoodFactsRepository
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ProductRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Manual dependency injection: the one place that picks repository implementations. */
class AppContainer {
    val productRepository: ProductRepository by lazy {
        OpenFoodFactsRepository(
            OpenFoodFactsApi.create(OpenFoodFactsApi.BASE_URL.toHttpUrl(), USER_AGENT)
        )
    }
    val scanHistoryRepository: ScanHistoryRepository = MockScanHistoryRepository()
    val activityRepository: ActivityRepository = MockActivityRepository()
    val profileRepository: ProfileRepository = InMemoryProfileRepository()

    private companion object {
        /** Open Food Facts asks every app to identify itself and give a contact. */
        const val USER_AGENT = "NutriDial/${BuildConfig.VERSION_NAME} " +
            "(https://github.com/raifaaziz26-stack/nutridial)"
    }
}

class NutriDialApplication : Application() {
    val container = AppContainer()
}
