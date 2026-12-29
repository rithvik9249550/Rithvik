package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class WeightUnit { KG, LB }
enum class ActivityLevel { SEDENTARY, LIGHT, MODERATE, ACTIVE, VERY_ACTIVE }
enum class FitnessGoal { CUT, MAINTAIN, LEAN_BULK, STRENGTH }
enum class TrackingType { WEIGHTED, BODYWEIGHT, ASSISTED, UNILATERAL, PULLUP }
enum class WorkoutStatus { COMPLETED, PARTIAL, MISSED, REST }
enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    EVENING_SNACK("Evening Snacks"),
    DINNER("Dinner"),
    OTHER("Additional Meals")
}
enum class FoodSourceType(val label: String) {
    VERIFIED("Verified Ref"),
    ESTIMATE("Estimate"),
    CUSTOM("Custom")
}
enum class CardioType(val label: String, val metLow: Double, val metMod: Double, val metHigh: Double) {
    WALKING("Walking", 2.8, 3.5, 4.5),
    RUNNING("Running", 7.0, 9.8, 12.0),
    CYCLING("Cycling", 4.0, 6.8, 9.5),
    OTHER("Other Activity", 3.5, 5.5, 7.5)
}
enum class IntensityLevel(val label: String) { LOW("Low"), MODERATE("Moderate"), HIGH("High") }

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "main",
    val name: String = "Athlete",
    val email: String = "",
    val age: Long = 24L,
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 75.0,
    val targetWeightKg: Double = 78.0,
    val activityLevel: String = ActivityLevel.MODERATE.name,
    val fitnessGoal: String = FitnessGoal.LEAN_BULK.name,
    val weightUnit: String = WeightUnit.KG.name,
    val dailyCaloriesTarget: Double = 2500.0,
    val proteinTargetG: Double = 160.0,
    val carbsTargetG: Double = 280.0,
    val fatTargetG: Double = 75.0,
    val waterTargetMl: Long = 3000L,
    val stepTarget: Long = 10000L,
    val workoutFreqPerWeek: Long = 6L,
    val darkTheme: Boolean = true,
    val dynamicReflections: Boolean = true,
    val reducedMotion: Boolean = false,
    val restAutoStart: Boolean = true,
    val restSound: Boolean = true,
    val restVibration: Boolean = true,
    val defaultRestSec: Long = 90L,
    val reminderWorkout: Boolean = false,
    val reminderWater: Boolean = false,
    val reminderMeal: Boolean = false,
    val reminderRest: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "name" to name.take(80),
        "email" to email.take(160),
        "age" to age.coerceIn(0L, 120L),
        "heightCm" to heightCm.coerceIn(0.0, 300.0),
        "currentWeightKg" to currentWeightKg.coerceIn(0.0, 500.0),
        "targetWeightKg" to targetWeightKg.coerceIn(0.0, 500.0),
        "activityLevel" to activityLevel,
        "fitnessGoal" to fitnessGoal,
        "weightUnit" to weightUnit,
        "dailyCaloriesTarget" to dailyCaloriesTarget.coerceIn(500.0, 15000.0),
        "proteinTargetG" to proteinTargetG.coerceIn(0.0, 1000.0),
        "carbsTargetG" to carbsTargetG.coerceIn(0.0, 2000.0),
        "fatTargetG" to fatTargetG.coerceIn(0.0, 600.0),
        "waterTargetMl" to waterTargetMl.coerceIn(0L, 20000L),
        "stepTarget" to stepTarget.coerceIn(0L, 100000L),
        "workoutFreqPerWeek" to workoutFreqPerWeek.coerceIn(1L, 7L),
        "darkTheme" to darkTheme,
        "dynamicReflections" to dynamicReflections,
        "reducedMotion" to reducedMotion,
        "restAutoStart" to restAutoStart,
        "restSound" to restSound,
        "restVibration" to restVibration,
        "defaultRestSec" to defaultRestSec.coerceIn(10L, 600L),
        "reminderWorkout" to reminderWorkout,
        "reminderWater" to reminderWater,
        "reminderMeal" to reminderMeal,
        "reminderRest" to reminderRest,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = toCreateMap() - "createdAt"
}

@Keep
@IgnoreExtraProperties
data class RoutineExercise(
    val id: String = "",
    val name: String = "",
    val muscleGroup: String = "Full Body",
    val targetSets: Long = 3L,
    val targetReps: String = "8-12",
    val trackingType: String = TrackingType.WEIGHTED.name,
    val notes: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name.take(100),
        "muscleGroup" to muscleGroup.take(60),
        "targetSets" to targetSets.coerceIn(1L, 20L),
        "targetReps" to targetReps.take(20),
        "trackingType" to trackingType,
        "notes" to notes.take(300)
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutRoutine(
    @DocumentId val id: String = "",
    val dayNumber: Long = 1L,
    val name: String = "",
    val focus: String = "",
    val restDay: Boolean = false,
    val sortOrder: Long = 1L,
    val exercises: List<Map<String, Any?>> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun parsedExercises(): List<RoutineExercise> = exercises.map { map ->
        RoutineExercise(
            id = map["id"] as? String ?: "",
            name = map["name"] as? String ?: "",
            muscleGroup = map["muscleGroup"] as? String ?: "Other",
            targetSets = (map["targetSets"] as? Number)?.toLong() ?: 3L,
            targetReps = map["targetReps"] as? String ?: "8-12",
            trackingType = map["trackingType"] as? String ?: TrackingType.WEIGHTED.name,
            notes = map["notes"] as? String ?: ""
        )
    }

    fun toCreateMap(typedExercises: List<RoutineExercise>): Map<String, Any> = mapOf(
        "dayNumber" to dayNumber.coerceIn(1L, 30L),
        "name" to name.take(80).ifBlank { "Workout" },
        "focus" to focus.take(100),
        "restDay" to restDay,
        "sortOrder" to sortOrder.coerceIn(0L, 100L),
        "exercises" to typedExercises.take(40).map { it.toMap() },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SetEntry(
    val setNumber: Int = 1,
    val weightKg: Double = 0.0,
    val addedWeightKg: Double = 0.0,
    val assistanceKg: Double = 0.0,
    val reps: Int = 10,
    val completed: Boolean = false,
    val prevWeightKg: Double = 0.0,
    val prevReps: Int = 0,
    val personalRecord: Boolean = false
) {
    fun effectiveVolumeKg(userBodyweightKg: Double, trackingType: TrackingType): Double {
        if (!completed || reps <= 0) return 0.0
        val load = when (trackingType) {
            TrackingType.PULLUP -> (userBodyweightKg + addedWeightKg - assistanceKg).coerceAtLeast(0.0)
            TrackingType.BODYWEIGHT -> userBodyweightKg.coerceAtLeast(1.0)
            TrackingType.ASSISTED -> (userBodyweightKg - assistanceKg).coerceAtLeast(0.0)
            TrackingType.WEIGHTED, TrackingType.UNILATERAL -> weightKg.coerceAtLeast(0.0)
        }
        val mult = if (trackingType == TrackingType.UNILATERAL) 2.0 else 1.0
        return load * reps * mult
    }

    fun toMap(): Map<String, Any> = mapOf(
        "setNumber" to setNumber,
        "weightKg" to weightKg.coerceIn(0.0, 1000.0),
        "addedWeightKg" to addedWeightKg.coerceIn(0.0, 500.0),
        "assistanceKg" to assistanceKg.coerceIn(0.0, 500.0),
        "reps" to reps.coerceIn(0, 500),
        "completed" to completed,
        "prevWeightKg" to prevWeightKg.coerceIn(0.0, 1000.0),
        "prevReps" to prevReps.coerceIn(0, 500),
        "personalRecord" to personalRecord
    )
}

@Keep
@IgnoreExtraProperties
data class LoggedExercise(
    val id: String = "",
    val name: String = "",
    val muscleGroup: String = "Other",
    val trackingType: String = TrackingType.WEIGHTED.name,
    val notes: String = "",
    val sets: List<SetEntry> = emptyList()
) {
    val trackingEnum: TrackingType
        get() = enumValues<TrackingType>().firstOrNull { it.name == trackingType } ?: TrackingType.WEIGHTED

    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "name" to name.take(100),
        "muscleGroup" to muscleGroup.take(60),
        "trackingType" to trackingType,
        "notes" to notes.take(300),
        "sets" to sets.take(30).map { it.toMap() }
    )
}

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val routineId: String = "",
    val routineName: String = "",
    val dayNumber: Long = 1L,
    val status: String = WorkoutStatus.PARTIAL.name,
    val durationSec: Long = 0L,
    val activeCaloriesEst: Double = 0.0,
    val totalVolumeKg: Double = 0.0,
    val totalSets: Long = 0L,
    val completedSets: Long = 0L,
    val completedExercises: Long = 0L,
    val totalExercises: Long = 0L,
    val notes: String = "",
    val exercises: List<Map<String, Any?>> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun parsedExercises(): List<LoggedExercise> = exercises.map { map ->
        @Suppress("UNCHECKED_CAST")
        val rawSets = map["sets"] as? List<Map<String, Any?>> ?: emptyList()
        val parsedSets = rawSets.map { s ->
            SetEntry(
                setNumber = (s["setNumber"] as? Number)?.toInt() ?: 1,
                weightKg = (s["weightKg"] as? Number)?.toDouble() ?: 0.0,
                addedWeightKg = (s["addedWeightKg"] as? Number)?.toDouble() ?: 0.0,
                assistanceKg = (s["assistanceKg"] as? Number)?.toDouble() ?: 0.0,
                reps = (s["reps"] as? Number)?.toInt() ?: 0,
                completed = s["completed"] as? Boolean ?: false,
                prevWeightKg = (s["prevWeightKg"] as? Number)?.toDouble() ?: 0.0,
                prevReps = (s["prevReps"] as? Number)?.toInt() ?: 0,
                personalRecord = s["personalRecord"] as? Boolean ?: false
            )
        }
        LoggedExercise(
            id = map["id"] as? String ?: "",
            name = map["name"] as? String ?: "",
            muscleGroup = map["muscleGroup"] as? String ?: "Other",
            trackingType = map["trackingType"] as? String ?: TrackingType.WEIGHTED.name,
            notes = map["notes"] as? String ?: "",
            sets = parsedSets
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FoodEntry(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val mealType: String = MealType.BREAKFAST.name,
    val foodName: String = "",
    val servingGrams: Double = 100.0,
    val quantity: Double = 1.0,
    val calories: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fibreG: Double = 0.0,
    val sourceType: String = FoodSourceType.VERIFIED.name,
    val favorite: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "dateKey" to dateKey,
        "mealType" to mealType,
        "foodName" to foodName.take(100).ifBlank { "Food" },
        "servingGrams" to servingGrams.coerceIn(1.0, 10000.0),
        "quantity" to quantity.coerceIn(0.1, 100.0),
        "calories" to calories.coerceIn(0.0, 20000.0),
        "proteinG" to proteinG.coerceIn(0.0, 1000.0),
        "carbsG" to carbsG.coerceIn(0.0, 2000.0),
        "fatG" to fatG.coerceIn(0.0, 1000.0),
        "fibreG" to fibreG.coerceIn(0.0, 500.0),
        "sourceType" to sourceType,
        "favorite" to favorite,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ActivityEntry(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val activityType: String = CardioType.WALKING.name,
    val title: String = "",
    val durationMin: Double = 30.0,
    val intensity: String = IntensityLevel.MODERATE.name,
    val caloriesEst: Double = 0.0,
    val stepsAdded: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "dateKey" to dateKey,
        "activityType" to activityType,
        "title" to title.take(100).ifBlank { "Activity" },
        "durationMin" to durationMin.coerceIn(1.0, 1440.0),
        "intensity" to intensity,
        "caloriesEst" to caloriesEst.coerceIn(0.0, 15000.0),
        "stepsAdded" to stepsAdded.coerceIn(0L, 150000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class DailyStat(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val waterMl: Long = 0L,
    val steps: Long = 0L,
    val sleepHours: Double = 0.0,
    val fatigueRating: Long = 0L,
    val sorenessRating: Long = 0L,
    val restingHrBpm: Long = 0L,
    val hrvMs: Long = 0L,
    val notes: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BodyMeasurement(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val weightKg: Double = 0.0,
    val bodyFatPct: Double = 0.0,
    val chestCm: Double = 0.0,
    val waistCm: Double = 0.0,
    val armsCm: Double = 0.0,
    val forearmsCm: Double = 0.0,
    val shouldersCm: Double = 0.0,
    val thighsCm: Double = 0.0,
    val calvesCm: Double = 0.0,
    val photoPath: String = "",
    val notes: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PersonalRecord(
    @DocumentId val id: String = "",
    val exerciseKey: String = "",
    val exerciseName: String = "",
    val muscleGroup: String = "",
    val bestWeightKg: Double = 0.0,
    val bestReps: Long = 0L,
    val bestVolumeKg: Double = 0.0,
    val estimated1RmKg: Double = 0.0,
    val dateKey: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomFood(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "Custom",
    val caloriesPer100g: Double = 0.0,
    val proteinPer100g: Double = 0.0,
    val carbsPer100g: Double = 0.0,
    val fatPer100g: Double = 0.0,
    val fibrePer100g: Double = 0.0,
    val defaultServingG: Double = 100.0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
