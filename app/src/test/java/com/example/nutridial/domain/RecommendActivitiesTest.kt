package com.example.nutridial.domain

import com.example.nutridial.domain.model.ActivityLevel
import com.example.nutridial.domain.model.KidneyStage
import com.example.nutridial.domain.model.NutrientBasis
import com.example.nutridial.domain.model.NutrientType
import com.example.nutridial.domain.model.NutrientUnit
import com.example.nutridial.domain.model.UserNutritionLimit
import com.example.nutridial.domain.model.UserProfile
import com.example.nutridial.domain.usecase.ActivityRecommendation
import com.example.nutridial.domain.usecase.RecommendActivities
import com.example.nutridial.domain.usecase.RequiredData
import com.example.nutridial.domain.usecase.SuggestedActivity
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendActivitiesTest {
    private val today = LocalDate.of(2027, 1, 2)
    private val recommend = RecommendActivities { today }

    private fun limits(amount: Double) = NutrientType.entries.map {
        UserNutritionLimit(it, amount, NutrientUnit.MILLIGRAM, NutrientBasis.PER_SERVING)
    }

    private val complete = UserProfile(
        birthDate = today.minusYears(40),
        kidneyStage = KidneyStage.STAGE_3A,
        isOnDialysis = false,
        activityLevel = ActivityLevel.SOMETIMES,
        hasActivityRestriction = false,
        limits = limits(500.0)
    )

    private fun suggestion(profile: UserProfile) =
        recommend(profile) as ActivityRecommendation.Suggestion

    @Test
    fun emptyProfileListsEverythingThatIsNeeded() {
        assertEquals(
            ActivityRecommendation.MissingData(RequiredData.entries.toSet()),
            recommend(UserProfile())
        )
    }

    @Test
    fun eachMissingAnswerIsNamed() {
        mapOf(
            RequiredData.BIRTH_DATE to complete.copy(birthDate = null),
            RequiredData.KIDNEY_STAGE to complete.copy(kidneyStage = null),
            RequiredData.DIALYSIS to complete.copy(isOnDialysis = null),
            RequiredData.ACTIVITY_LEVEL to complete.copy(activityLevel = null),
            RequiredData.ACTIVITY_RESTRICTION to complete.copy(hasActivityRestriction = null),
            RequiredData.NUTRITION_LIMITS to complete.copy(limits = limits(500.0).drop(1))
        ).forEach { (data, profile) ->
            assertEquals(ActivityRecommendation.MissingData(setOf(data)), recommend(profile))
        }
    }

    @Test
    fun doctorsRestrictionOverridesEverything() {
        listOf(complete, UserProfile(), complete.copy(birthDate = today.minusYears(10))).forEach {
            assertEquals(
                ActivityRecommendation.FollowDoctorOnly,
                recommend(it.copy(hasActivityRestriction = true))
            )
        }
    }

    @Test
    fun adviceStartsOnThe18thBirthday() {
        val birthday = today.minusYears(18)
        assertEquals(
            ActivityRecommendation.NotForChildren,
            recommend(complete.copy(birthDate = birthday.plusDays(1)))
        )
        assertTrue(
            recommend(complete.copy(birthDate = birthday)) is ActivityRecommendation.Suggestion
        )
    }

    @Test
    fun balanceTrainingStartsOnThe65thBirthday() {
        val birthday = today.minusYears(65)
        suggestion(complete.copy(birthDate = birthday.plusDays(1))).let {
            assertFalse(it.isOlderAdult)
            assertFalse(SuggestedActivity.BALANCE in it.activities)
        }
        suggestion(complete.copy(birthDate = birthday)).let {
            assertTrue(it.isOlderAdult)
            assertTrue(SuggestedActivity.BALANCE in it.activities)
        }
    }

    @Test
    fun activitiesDependOnHowUsedToActivityTheUserIs() {
        val stretching = SuggestedActivity.STRETCHING
        val strengthening = SuggestedActivity.STRENGTHENING
        val walking = SuggestedActivity.WALKING
        val cycling = SuggestedActivity.CYCLING
        mapOf(
            ActivityLevel.RARELY to listOf(stretching, strengthening, walking),
            ActivityLevel.SOMETIMES to listOf(stretching, strengthening, walking, cycling),
            ActivityLevel.REGULARLY to listOf(walking, cycling, strengthening)
        ).forEach { (level, activities) ->
            assertEquals(activities, suggestion(complete.copy(activityLevel = level)).activities)
        }
    }

    @Test
    fun dialysisIsPassedOn() {
        assertFalse(suggestion(complete).isOnDialysis)
        assertTrue(suggestion(complete.copy(isOnDialysis = true)).isOnDialysis)
    }

    @Test
    fun stageAndLimitAmountsDoNotChangeTheAdvice() {
        KidneyStage.entries.forEach { stage ->
            assertEquals(
                recommend(complete),
                recommend(complete.copy(kidneyStage = stage, limits = limits(1.0)))
            )
        }
    }
}
