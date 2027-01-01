    package com.example.nutridial

import android.app.Application
import android.content.Context
import com.example.nutridial.data.local.NutriDialDatabase
import com.example.nutridial.data.local.RoomAccountRepository
import com.example.nutridial.data.local.RoomActivityPlanRepository
import com.example.nutridial.data.local.RoomActivityRepository
import com.example.nutridial.data.local.RoomProfileRepository
import com.example.nutridial.data.local.RoomScanHistoryRepository
import com.example.nutridial.data.reminder.ReminderScheduler
import com.example.nutridial.data.remote.OpenFoodFactsApi
import com.example.nutridial.data.remote.OpenFoodFactsRepository
import com.example.nutridial.domain.repository.AccountRepository
import com.example.nutridial.domain.repository.ActivityPlanRepository
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProductRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Manual dependency injection: the one place that picks repository implementations. */
class AppContainer(context: Context) {
    private val database = NutriDialDatabase.open(context)

    val accountRepository: AccountRepository = RoomAccountRepository(database.accountDao())
    private val accountId = accountRepository.current.map { it?.id }.distinctUntilChanged()

    val productRepository: ProductRepository by lazy {
        OpenFoodFactsRepository(
            OpenFoodFactsApi.create(OpenFoodFactsApi.BASE_URL.toHttpUrl(), USER_AGENT)
        )
    }
    val scanHistoryRepository: ScanHistoryRepository =
        RoomScanHistoryRepository(database.scanDao(), accountId)
    val activityRepository: ActivityRepository =
        RoomActivityRepository(database.activityDao(), accountId)
    val activityPlanRepository: ActivityPlanRepository =
        RoomActivityPlanRepository(database.activityPlanDao(), accountId)
    val profileRepository: ProfileRepository =
        RoomProfileRepository(database.profileDao(), accountId)

    private companion object {
        /** Open Food Facts asks every app to identify itself and give a contact. */
        const val USER_AGENT = "NutriDial/${BuildConfig.VERSION_NAME} " +
            "(https://github.com/raifaaziz26-stack/nutridial)"
    }
}

class NutriDialApplication : Application() {
    val container by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        // Signing out or switching accounts changes the profile, and with it the reminder.
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            ReminderScheduler(this@NutriDialApplication).follow(
                container.profileRepository.profile
                    .map { it.reminderTime }
                    // The screens report a database that cannot be read; this must not crash the app.
                    .catch { }
            )
        }
    }
}
