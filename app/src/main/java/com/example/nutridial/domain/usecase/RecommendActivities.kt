package com.example.nutridial.domain.usecase

import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.UserProfile
import java.time.LocalDate
import java.time.Period

enum class RequiredData {
    BIRTH_DATE, KIDNEY_STAGE, DIALYSIS, ACTIVITY_LEVEL, ACTIVITY_RESTRICTION, NUTRITION_LIMITS
}

enum class SuggestedActivity { STRETCHING, STRENGTHENING, WALKING, CYCLING, BALANCE }

sealed interface ActivityRecommendation {
    data class MissingData(val data: Set<RequiredData>) : ActivityRecommendation

    /** A doctor restricted activity, so only the doctor's own advice applies. */
    data object FollowDoctorOnly : ActivityRecommendation

    /** The sources used here are about adults. */
    data object NotForChildren : ActivityRecommendation

    data class Suggestion(
        val level: ActivityLevel,
        val activities: List<SuggestedActivity>,
        val isOnDialysis: Boolean,
        val isOlderAdult: Boolean
    ) : ActivityRecommendation
}

/**
 * Picks general advice from published guidance. A doctor has not reviewed these rules, and the app
 * says so wherever it shows the result.
 *
 * - National Kidney Foundation, "Staying Fit With Kidney Disease" (2022): the activities, starting
 *   with stretching and strengthening when less fit, and timing around dialysis.
 * - KDIGO 2024 CKD guideline, 3.2.2: moderate intensity, and advice for people at risk of falls.
 * - WHO 2020 physical activity guideline: balance training from the age of 65.
 *
 * The kidney stage and the nutrition limits must be filled in (owner decision), but they do not
 * change the result: none of these sources links them to the type or amount of activity.
 */
class RecommendActivities(private val today: () -> LocalDate = LocalDate::now) {
    operator fun invoke(profile: UserProfile): ActivityRecommendation {
        if (profile.hasActivityRestriction == true) return ActivityRecommendation.FollowDoctorOnly
        val age = profile.birthDate?.let { Period.between(it, today()).years }
        if (age != null && age < ADULT_AGE) return ActivityRecommendation.NotForChildren

        val level = profile.activityLevel
        val isOnDialysis = profile.isOnDialysis
        val missing = missingData(profile)
        if (missing.isNotEmpty() || age == null || level == null || isOnDialysis == null) {
            return ActivityRecommendation.MissingData(missing)
        }

        val isOlderAdult = age >= OLDER_ADULT_AGE
        return ActivityRecommendation.Suggestion(
            level = level,
            activities = when (level) {
                ActivityLevel.RARELY -> listOf(
                    SuggestedActivity.STRETCHING,
                    SuggestedActivity.STRENGTHENING,
                    SuggestedActivity.WALKING
                )
                ActivityLevel.SOMETIMES -> listOf(
                    SuggestedActivity.STRETCHING,
                    SuggestedActivity.STRENGTHENING,
                    SuggestedActivity.WALKING,
                    SuggestedActivity.CYCLING
                )
                ActivityLevel.REGULARLY -> listOf(
                    SuggestedActivity.WALKING,
                    SuggestedActivity.CYCLING,
                    SuggestedActivity.STRENGTHENING
                )
            } + if (isOlderAdult) listOf(SuggestedActivity.BALANCE) else emptyList(),
            isOnDialysis = isOnDialysis,
            isOlderAdult = isOlderAdult
        )
    }

    private fun missingData(profile: UserProfile) = buildSet {
        if (profile.birthDate == null) add(RequiredData.BIRTH_DATE)
        if (profile.kidneyStage == null) add(RequiredData.KIDNEY_STAGE)
        if (profile.isOnDialysis == null) add(RequiredData.DIALYSIS)
        if (profile.activityLevel == null) add(RequiredData.ACTIVITY_LEVEL)
        if (profile.hasActivityRestriction == null) add(RequiredData.ACTIVITY_RESTRICTION)
        if (!profile.limits.map { it.type }.containsAll(NutrientType.entries)) {
            add(RequiredData.NUTRITION_LIMITS)
        }
    }

    private companion object {
        const val ADULT_AGE = 18
        const val OLDER_ADULT_AGE = 65
    }
}
