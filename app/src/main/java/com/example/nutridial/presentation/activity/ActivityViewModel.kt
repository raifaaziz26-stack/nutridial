package com.example.nutridial.presentation.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.repository.ActivityPlanRepository
import com.example.nutridial.domain.repository.ActivityRepository
import com.example.nutridial.domain.repository.ProfileRepository
import com.example.nutridial.domain.usecase.ActivityRecommendation
import com.example.nutridial.domain.usecase.ActivitySummary
import com.example.nutridial.domain.usecase.CountPlanRecords
import com.example.nutridial.domain.usecase.PlanWithCount
import com.example.nutridial.domain.usecase.RecommendActivities
import com.example.nutridial.domain.usecase.SummarizeActivity
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.common.appContainer
import com.example.nutridial.presentation.common.stateIn
import com.example.nutridial.presentation.common.toUiState
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class ActivityHistory(val records: List<ActivityRecord>, val summary: ActivitySummary)

/** [time] is null when the reminder is off. */
data class ReminderState(val time: LocalTime?)

class ActivityViewModel(
    private val activityRepository: ActivityRepository,
    private val planRepository: ActivityPlanRepository,
    private val profileRepository: ProfileRepository,
    today: () -> LocalDate = LocalDate::now
) : ViewModel() {
    private val summarizeActivity = SummarizeActivity(today)
    private val countPlanRecords = CountPlanRecords(today)
    private val recommendActivities = RecommendActivities(today)

    val plans: StateFlow<UiState<List<PlanWithCount>>> =
        combine(planRepository.plans, activityRepository.records) { plans, records ->
            countPlanRecords(plans, records).toUiState()
        }.stateIn(this)

    val recommendation: StateFlow<UiState<ActivityRecommendation>> = profileRepository.profile
        .map { UiState.Success(recommendActivities(it)) }
        .stateIn(this)

    val history: StateFlow<UiState<ActivityHistory>> = activityRepository.records
        .map { records ->
            if (records.isEmpty()) {
                UiState.Empty
            } else {
                UiState.Success(ActivityHistory(records, summarizeActivity(records)))
            }
        }
        .stateIn(this)

    val reminder: StateFlow<UiState<ReminderState>> = profileRepository.profile
        .map { UiState.Success(ReminderState(it.reminderTime)) }
        .stateIn(this)

    fun deleteActivity(id: String) {
        viewModelScope.launch { activityRepository.delete(id) }
    }

    fun deletePlan(id: String) {
        viewModelScope.launch { planRepository.delete(id) }
    }

    /** Null turns the reminder off. */
    fun setReminder(time: LocalTime?) {
        viewModelScope.launch {
            profileRepository.save(profileRepository.profile.first().copy(reminderTime = time))
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ActivityViewModel(
                    appContainer.activityRepository,
                    appContainer.activityPlanRepository,
                    appContainer.profileRepository
                )
            }
        }
    }
}
