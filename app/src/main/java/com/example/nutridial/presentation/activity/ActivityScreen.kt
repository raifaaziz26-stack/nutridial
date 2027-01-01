package com.example.nutridial.presentation.activity

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutridial.R
import com.example.nutridial.domain.model.ActivityPlan
import com.example.nutridial.domain.model.ActivityRecord
import com.example.nutridial.domain.usecase.ActivityRecommendation
import com.example.nutridial.domain.usecase.PlanWithCount
import com.example.nutridial.presentation.common.ActivityCard
import com.example.nutridial.presentation.common.AppCard
import com.example.nutridial.presentation.common.ConfirmDialog
import com.example.nutridial.presentation.common.Disclaimer
import com.example.nutridial.presentation.common.HeroButton
import com.example.nutridial.presentation.common.HeroHeader
import com.example.nutridial.presentation.common.LabeledText
import com.example.nutridial.presentation.common.SectionTitle
import com.example.nutridial.presentation.common.StateContent
import com.example.nutridial.presentation.common.UiState
import com.example.nutridial.presentation.common.WeeklyActivityCard

@Composable
fun ActivityScreen(
    onAddActivityClick: () -> Unit,
    onAddPlanClick: () -> Unit,
    /** Receives the activity type and, when a plan has one, the duration in minutes. */
    onRecordClick: (String, Int?) -> Unit,
    onOpenProfileClick: () -> Unit,
    viewModel: ActivityViewModel = viewModel(factory = ActivityViewModel.Factory)
) {
    val plans by viewModel.plans.collectAsStateWithLifecycle()
    val recommendation by viewModel.recommendation.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val reminder by viewModel.reminder.collectAsStateWithLifecycle()
    var planToDelete by remember { mutableStateOf<ActivityPlan?>(null) }
    var activityToDelete by remember { mutableStateOf<ActivityRecord?>(null) }

    planToDelete?.let { plan ->
        DeleteDialog(
            title = stringResource(R.string.plan_delete, plan.activityType),
            onConfirm = { viewModel.deletePlan(plan.id) },
            onClose = { planToDelete = null }
        )
    }
    activityToDelete?.let { record ->
        DeleteDialog(
            title = stringResource(R.string.activity_delete, record.activityType),
            onConfirm = { viewModel.deleteActivity(record.id) },
            onClose = { activityToDelete = null }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroHeader(stringResource(R.string.nav_activity)) {
                Text(
                    stringResource(R.string.activity_intro),
                    style = MaterialTheme.typography.bodyLarge
                )
                HeroButton(R.drawable.ic_activity, R.string.activity_add, onAddActivityClick)
            }
        }

        // A doctor's advice always comes before the app's general advice.
        val planItems = (plans as? UiState.Success)?.data.orEmpty()
        if (planItems.isNotEmpty()) {
            paddedItem { SectionTitle(R.string.plan_section) }
            items(planItems, key = { "plan-${it.plan.id}" }) { item ->
                PlanCard(
                    item,
                    onRecordClick = {
                        onRecordClick(item.plan.activityType, item.plan.durationMinutes)
                    },
                    onDeleteClick = { planToDelete = item.plan }
                )
            }
            paddedItem { AddPlanButton(onAddPlanClick) }
        }

        paddedItem { SectionTitle(R.string.recommendation_section) }
        paddedItem {
            StateContent(recommendation, R.string.error_loading) {
                RecommendationContent(
                    it,
                    onRecordClick = { type -> onRecordClick(type, null) },
                    onOpenProfileClick = onOpenProfileClick
                )
            }
        }
        if (planItems.isEmpty()) paddedItem { AddPlanButton(onAddPlanClick) }

        paddedItem { SectionTitle(R.string.activity_records_section) }
        val records = (history as? UiState.Success)?.data
        if (records == null) {
            paddedItem { StateContent(history, R.string.history_activities_empty) {} }
        } else {
            paddedItem {
                val isSuggested = (recommendation as? UiState.Success)?.data is
                    ActivityRecommendation.Suggestion
                WeeklyActivityCard(
                    records.summary,
                    note = if (isSuggested) stringResource(R.string.recommendation_weekly) else null
                )
            }
            items(records.records, key = { "activity-${it.id}" }) { record ->
                ActivityCard(
                    record,
                    Modifier.padding(horizontal = 16.dp),
                    onDeleteClick = { activityToDelete = record }
                )
            }
        }

        paddedItem { SectionTitle(R.string.reminder_title) }
        paddedItem {
            StateContent(reminder, R.string.error_loading) {
                ReminderCard(it.time, onTimeChange = viewModel::setReminder)
            }
        }
        paddedItem { Disclaimer() }
    }
}

/** Only the header uses the full width. */
private fun LazyListScope.paddedItem(content: @Composable () -> Unit) = item {
    Box(Modifier.padding(horizontal = 16.dp)) { content() }
}

@Composable
private fun DeleteDialog(title: String, onConfirm: () -> Unit, onClose: () -> Unit) {
    ConfirmDialog(
        title = title,
        message = stringResource(R.string.delete_warning),
        confirmLabel = stringResource(R.string.delete),
        onConfirm = {
            onConfirm()
            onClose()
        },
        onDismiss = onClose
    )
}

@Composable
private fun AddPlanButton(onClick: () -> Unit) {
    OutlinedButton(onClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
        Text(stringResource(R.string.plan_add))
    }
}

@Composable
private fun PlanCard(item: PlanWithCount, onRecordClick: () -> Unit, onDeleteClick: () -> Unit) {
    val plan = item.plan
    val missing = stringResource(R.string.plan_not_filled)
    AppCard(Modifier.padding(horizontal = 16.dp)) {
        Text(plan.activityType, style = MaterialTheme.typography.titleMedium)
        LabeledText(
            R.string.plan_duration,
            plan.durationMinutes?.let { stringResource(R.string.plan_minutes, it) } ?: missing
        )
        LabeledText(
            R.string.plan_times,
            plan.timesPerWeek?.let { stringResource(R.string.plan_times_value, it) } ?: missing
        )
        LabeledText(R.string.plan_notes, plan.notes ?: missing)
        Text(
            if (item.recordsInLastSevenDays == 0) {
                stringResource(R.string.plan_no_records)
            } else {
                stringResource(R.string.plan_records, item.recordsInLastSevenDays)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(Modifier.align(Alignment.End)) {
            CardButton(
                R.string.delete, stringResource(R.string.plan_delete, plan.activityType),
                onClick = onDeleteClick
            )
            CardButton(
                R.string.record, stringResource(R.string.record_activity, plan.activityType),
                onClick = onRecordClick
            )
        }
    }
}

/** [description] tells screen reader users which of the activities the button belongs to. */
@Composable
internal fun CardButton(
    @StringRes labelRes: Int,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = description }
    ) {
        Text(stringResource(labelRes))
    }
}
