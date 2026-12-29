package com.example.data.model

import java.util.Locale

fun normalizeExerciseKey(name: String): String =
    name.trim().lowercase(Locale.US)
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .take(64)
        .ifBlank { "exercise" }

/**
 * Exact 6-day bodybuilding split + Day 7 Rest/Recovery imported verbatim from the user's brief.
 */
object DefaultSplit {
    fun buildRoutines(): List<Pair<WorkoutRoutine, List<RoutineExercise>>> = listOf(
        routine(
            dayNumber = 1,
            name = "Back & Biceps",
            focus = "Lat Width, Thickness & Arms",
            exercises = listOf(
                ex("Lat Pulldown", "Back", 3, "8-12", TrackingType.WEIGHTED),
                ex("V-Grip Lat Pulldown", "Back", 3, "10-12", TrackingType.WEIGHTED),
                ex("Back Rows", "Back", 3, "8-12", TrackingType.WEIGHTED),
                ex("Wide-Grip Back Rows", "Back", 3, "10-12", TrackingType.WEIGHTED),
                ex("Single-Arm Lat Pulldown", "Back", 3, "10-12", TrackingType.UNILATERAL),
                ex("Rear Delts", "Shoulders", 3, "12-15", TrackingType.WEIGHTED),
                ex("Back Extensions", "Back", 3, "12-15", TrackingType.BODYWEIGHT),
                ex("Biceps Curls", "Biceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("Preacher Curls", "Biceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("Hammer Curls", "Biceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("Forearm Curls", "Forearms", 3, "15-20", TrackingType.WEIGHTED)
            )
        ),
        routine(
            dayNumber = 2,
            name = "Chest & Triceps",
            focus = "Press Power & Triceps Pump",
            exercises = listOf(
                ex("Flat Bench Press", "Chest", 3, "6-10", TrackingType.WEIGHTED),
                ex("Incline Bench Press", "Chest", 3, "8-12", TrackingType.WEIGHTED),
                ex("Cable Fly Up", "Chest", 3, "12-15", TrackingType.WEIGHTED),
                ex("Cable Fly Down", "Chest", 3, "12-15", TrackingType.WEIGHTED),
                ex("Chest Machine Fly", "Chest", 3, "12-15", TrackingType.WEIGHTED),
                ex("Single-Arm Triceps", "Triceps", 3, "10-12", TrackingType.UNILATERAL),
                ex("Overhead Triceps", "Triceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("Reverse-Grip Triceps", "Triceps", 3, "12-15", TrackingType.WEIGHTED),
                ex("Triceps Pushdown", "Triceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("Forearms", "Forearms", 3, "15-20", TrackingType.WEIGHTED)
            )
        ),
        routine(
            dayNumber = 3,
            name = "Legs",
            focus = "Quads, Posterior Chain & Calves",
            exercises = listOf(
                ex("Leg Warm-up", "Legs", 2, "15-20", TrackingType.BODYWEIGHT),
                ex("Squat Machine", "Quads", 3, "8-12", TrackingType.WEIGHTED),
                ex("Leg Press", "Quads", 3, "10-12", TrackingType.WEIGHTED),
                ex("Leg Raises", "Abs", 3, "12-15", TrackingType.BODYWEIGHT),
                ex("Hamstrings", "Hamstrings", 3, "10-12", TrackingType.WEIGHTED),
                ex("Glutes", "Glutes", 3, "10-12", TrackingType.WEIGHTED),
                ex("Calf Raises", "Calves", 3, "15-20", TrackingType.WEIGHTED)
            )
        ),
        routine(
            dayNumber = 4,
            name = "Shoulders & Abs",
            focus = "3D Delts & Core Stability",
            exercises = listOf(
                ex("Lateral Raises", "Shoulders", 3, "12-15", TrackingType.WEIGHTED),
                ex("Cable Lateral Raises", "Shoulders", 3, "12-15", TrackingType.UNILATERAL),
                ex("Dumbbell Shoulder Press", "Shoulders", 3, "8-12", TrackingType.WEIGHTED),
                ex("Arnold Press", "Shoulders", 3, "8-12", TrackingType.WEIGHTED),
                ex("Front Raises", "Shoulders", 3, "12-15", TrackingType.WEIGHTED),
                ex("Rear Delts", "Shoulders", 3, "12-15", TrackingType.WEIGHTED),
                ex("Forearm Exercise", "Forearms", 3, "15-20", TrackingType.WEIGHTED),
                ex("Ab Crunches", "Abs", 3, "15-20", TrackingType.BODYWEIGHT),
                ex("Russian Twists", "Abs", 3, "20", TrackingType.BODYWEIGHT),
                ex("Leg Raises", "Abs", 3, "12-15", TrackingType.BODYWEIGHT)
            )
        ),
        routine(
            dayNumber = 5,
            name = "Back & Biceps II",
            focus = "Heavy Pulls, Deadlift & Arms",
            exercises = listOf(
                ex("Leg Warm-up", "Legs", 2, "12-15", TrackingType.BODYWEIGHT),
                ex("Pull-ups", "Back", 3, "6-10", TrackingType.PULLUP),
                ex("Cable Rows", "Back", 3, "10-12", TrackingType.WEIGHTED),
                ex("Wide Cable Rows", "Back", 3, "10-12", TrackingType.WEIGHTED),
                ex("Landmine Rows", "Back", 3, "8-12", TrackingType.WEIGHTED),
                ex("Barbell Rows", "Back", 3, "8-10", TrackingType.WEIGHTED),
                ex("Deadlift", "Back", 3, "5-8", TrackingType.WEIGHTED),
                ex("Lat Pushdown", "Back", 3, "12-15", TrackingType.WEIGHTED),
                ex("Serratus Exercise", "Core", 3, "12-15", TrackingType.WEIGHTED),
                ex("Biceps Curls", "Biceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("Preacher Curls", "Biceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("Hammer Curls", "Biceps", 3, "10-12", TrackingType.WEIGHTED)
            )
        ),
        routine(
            dayNumber = 6,
            name = "Chest & Triceps II",
            focus = "Hypertrophy Angles & Core",
            exercises = listOf(
                ex("Dumbbell Chest Fly", "Chest", 3, "12-15", TrackingType.WEIGHTED),
                ex("Incline Dumbbell Chest Press", "Chest", 3, "8-12", TrackingType.WEIGHTED),
                ex("Cable Fly Up", "Chest", 3, "12-15", TrackingType.WEIGHTED),
                ex("Cable Fly Down", "Chest", 3, "12-15", TrackingType.WEIGHTED),
                ex("Chest Machine Fly", "Chest", 3, "12-15", TrackingType.WEIGHTED),
                ex("Single-Arm Triceps", "Triceps", 3, "10-12", TrackingType.UNILATERAL),
                ex("Overhead Triceps", "Triceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("Reverse-Grip Triceps", "Triceps", 3, "12-15", TrackingType.WEIGHTED),
                ex("Triceps Pushdown", "Triceps", 3, "10-12", TrackingType.WEIGHTED),
                ex("ABS", "Abs", 3, "15-20", TrackingType.BODYWEIGHT)
            )
        ),
        routine(
            dayNumber = 7,
            name = "Rest / Recovery",
            focus = "Active Recovery, Mobility & Sleep",
            restDay = true,
            exercises = emptyList()
        )
    )

    private fun routine(
        dayNumber: Int,
        name: String,
        focus: String,
        restDay: Boolean = false,
        exercises: List<RoutineExercise>
    ): Pair<WorkoutRoutine, List<RoutineExercise>> =
        WorkoutRoutine(
            id = "day_$dayNumber",
            dayNumber = dayNumber.toLong(),
            name = name,
            focus = focus,
            restDay = restDay,
            sortOrder = dayNumber.toLong()
        ) to exercises

    private fun ex(
        name: String,
        muscleGroup: String,
        sets: Long,
        reps: String,
        type: TrackingType
    ) = RoutineExercise(
        id = normalizeExerciseKey(name),
        name = name,
        muscleGroup = muscleGroup,
        targetSets = sets,
        targetReps = reps,
        trackingType = type.name
    )
}
