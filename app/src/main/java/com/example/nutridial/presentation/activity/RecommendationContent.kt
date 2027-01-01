package com.example.nutridial.presentation.activity

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.nutridial.R
import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.usecase.ActivityRecommendation
import com.example.nutridial.domain.usecase.RequiredData
import com.example.nutridial.domain.usecase.SuggestedActivity
import com.example.nutridial.presentation.common.AppCard
import com.example.nutridial.presentation.common.Notice

private val RequiredData.labelRes: Int
    get() = when (this) {
        RequiredData.BIRTH_DATE -> R.string.required_birth_date
        RequiredData.KIDNEY_STAGE -> R.string.required_kidney_stage
        RequiredData.DIALYSIS -> R.string.required_dialysis
        RequiredData.ACTIVITY_LEVEL -> R.string.required_activity_level
        RequiredData.ACTIVITY_RESTRICTION -> R.string.required_activity_restriction
        RequiredData.NUTRITION_LIMITS -> R.string.required_limits
    }

private val SuggestedActivity.nameRes: Int
    get() = when (this) {
        SuggestedActivity.STRETCHING -> R.string.suggested_stretching
        SuggestedActivity.STRENGTHENING -> R.string.suggested_strengthening
        SuggestedActivity.WALKING -> R.string.suggested_walking
        SuggestedActivity.CYCLING -> R.string.suggested_cycling
        SuggestedActivity.BALANCE -> R.string.suggested_balance
    }

private val SuggestedActivity.reasonRes: Int
    get() = when (this) {
        SuggestedActivity.STRETCHING -> R.string.suggested_stretching_reason
        SuggestedActivity.STRENGTHENING -> R.string.suggested_strengthening_reason
        SuggestedActivity.WALKING, SuggestedActivity.CYCLING ->
            R.string.suggested_endurance_reason
        SuggestedActivity.BALANCE -> R.string.suggested_balance_reason
    }

private val ActivityLevel.adviceRes: Int
    get() = when (this) {
        ActivityLevel.RARELY -> R.string.advice_rarely
        ActivityLevel.SOMETIMES -> R.string.advice_sometimes
        ActivityLevel.REGULARLY -> R.string.advice_regularly
    }

@Composable
fun RecommendationContent(
    recommendation: ActivityRecommendation,
    onRecordClick: (String) -> Unit,
    onOpenProfileClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        when (recommendation) {
            is ActivityRecommendation.MissingData -> MissingDataCard(
                recommendation.data, onOpenProfileClick
            )
            ActivityRecommendation.FollowDoctorOnly ->
                Notice(R.string.recommendation_restricted)
            ActivityRecommendation.NotForChildren ->
                Notice(R.string.recommendation_children)
            is ActivityRecommendation.Suggestion -> Suggestion(recommendation, onRecordClick)
        }
        TextCard(R.string.stop_title, R.string.stop_signs)
    }
}

@Composable
private fun MissingDataCard(data: Set<RequiredData>, onOpenProfileClick: () -> Unit) {
    AppCard {
        Text(
            stringResource(R.string.recommendation_missing),
            style = MaterialTheme.typography.bodyLarge
        )
        data.forEach {
            Text("• ${stringResource(it.labelRes)}", style = MaterialTheme.typography.bodyLarge)
        }
        Button(onOpenProfileClick, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.recommendation_open_profile))
        }
    }
}

@Composable
private fun Suggestion(
    suggestion: ActivityRecommendation.Suggestion,
    onRecordClick: (String) -> Unit
) {
    Notice(R.string.recommendation_notice)
    AppCard {
        Text(
            stringResource(suggestion.level.adviceRes),
            style = MaterialTheme.typography.bodyLarge
        )
        suggestion.activities.forEach { activity ->
            val name = stringResource(activity.nameRes)
            Column(Modifier.fillMaxWidth()) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(activity.reasonRes),
                    style = MaterialTheme.typography.bodyMedium
                )
                CardButton(
                    R.string.record,
                    stringResource(R.string.record_activity, name),
                    Modifier.align(Alignment.End)
                ) { onRecordClick(name) }
            }
        }
    }
    if (suggestion.isOnDialysis) TextCard(R.string.dialysis_title, R.string.dialysis_timing)
    if (suggestion.isOlderAdult) TextCard(R.string.fall_title, R.string.fall_advice)
    Text(
        stringResource(R.string.recommendation_basis),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun TextCard(@StringRes titleRes: Int, @StringRes textRes: Int) {
    AppCard {
        Text(stringResource(titleRes), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(textRes), style = MaterialTheme.typography.bodyLarge)
    }
}
