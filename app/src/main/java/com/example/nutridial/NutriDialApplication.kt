    package com.example.nutridial

import android.app.Application
import android.content.Context
import com.example.nutridial.data.local.NutriDialDatabase
import com.example.nutridial.data.local.RoomActivityRepository
import com.example.nutridial.data.local.RoomProfileRepository
import com.example.nutridial.data.local.RoomScanHistoryRepository
import com.example.nutridial.data.remote.OpenFoodFactsApi
import com.example.nutridial.data.remote.OpenFoodFactsRepository
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ProductRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Manual dependency injection: the one place that picks repository implementations. */
class AppContainer(context: Context) {
    private val database = NutriDialDatabase.open(context)

    val productRepository: ProductRepository by lazy {
        OpenFoodFactsRepository(
            OpenFoodFactsApi.create(OpenFoodFactsApi.BASE_URL.toHttpUrl(), USER_AGENT)
        )
    }
    val scanHistoryRepository: ScanHistoryRepository =
        RoomScanHistoryRepository(database.scanDao())
    val activityRepository: ActivityRepository = RoomActivityRepository(database.activityDao())
    val profileRepository: ProfileRepository = RoomProfileRepository(database.profileDao())

    private companion object {
        /** Open Food Facts asks every app to identify itself and give a contact. */
        const val USER_AGENT = "NutriDial/${BuildConfig.VERSION_NAME} " +
            "(https://github.com/raifaaziz26-stack/nutridial)"
    }
}

class NutriDialApplication : Application() {
    val container by lazy { AppContainer(this) }
}
