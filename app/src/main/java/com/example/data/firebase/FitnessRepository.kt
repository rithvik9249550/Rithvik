package com.example.data.firebase

import android.content.Context
import android.net.Uri
import com.example.R
import com.example.data.model.ActivityEntry
import com.example.data.model.BodyMeasurement
import com.example.data.model.CustomFood
import com.example.data.model.DailyStat
import com.example.data.model.DefaultSplit
import com.example.data.model.FoodEntry
import com.example.data.model.LoggedExercise
import com.example.data.model.PersonalRecord
import com.example.data.model.RoutineExercise
import com.example.data.model.TrackingType
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutRoutine
import com.example.data.model.WorkoutStatus
import com.example.data.model.normalizeExerciseKey
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class FitnessRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        createConfiguredFirestore(context.applicationContext)
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid/profile/main"
        emitAll(
            userDoc(uid).collection("profile").document("main")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeRoutines(): Flow<List<WorkoutRoutine>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/routines"
        emitAll(
            userDoc(uid).collection("routines")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutRoutine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy({ it.sortOrder }, { it.dayNumber }))
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeWorkoutLogs(): Flow<List<WorkoutLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/workoutLogs"
        emitAll(
            userDoc(uid).collection("workoutLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeFoodLogs(): Flow<List<FoodEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/foodLogs"
        emitAll(
            userDoc(uid).collection("foodLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FoodEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeActivityLogs(): Flow<List<ActivityEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/activityLogs"
        emitAll(
            userDoc(uid).collection("activityLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ActivityEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeDailyStats(): Flow<List<DailyStat>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/dailyStats"
        emitAll(
            userDoc(uid).collection("dailyStats")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailyStat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMeasurements(): Flow<List<BodyMeasurement>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/measurements"
        emitAll(
            userDoc(uid).collection("measurements")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BodyMeasurement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.dateKey }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observePersonalRecords(): Flow<List<PersonalRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/personalRecords"
        emitAll(
            userDoc(uid).collection("personalRecords")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PersonalRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.estimated1RmKg }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCustomFoods(): Flow<List<CustomFood>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/customFoods"
        emitAll(
            userDoc(uid).collection("customFoods")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomFood::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    /**
     * Seeds the user's profile and exact 6-day workout split + Day 7 Rest on first sign-in.
     * Never overwrites existing routines or historical logs.
     */
    suspend fun ensureSeeded(displayName: String?, email: String?): Result<Unit> = runSafe(OperationType.WRITE, "seed") {
        val uid = requireUserId()
        val profileRef = userDoc(uid).collection("profile").document("main")
        val profileSnap = profileRef.get().await()
        if (!profileSnap.exists()) {
            val initialProfile = UserProfile(
                name = displayName?.take(80)?.ifBlank { "Athlete" } ?: "Athlete",
                email = email?.take(160) ?: ""
            )
            profileRef.set(initialProfile.toCreateMap()).await()
        }

        val routinesCol = userDoc(uid).collection("routines")
        val routinesSnap = routinesCol.limit(1).get().await()
        if (routinesSnap.isEmpty) {
            val batch = db.batch()
            DefaultSplit.buildRoutines().forEach { (routine, exercises) ->
                val ref = routinesCol.document(routine.id)
                batch.set(ref, routine.toCreateMap(exercises))
            }
            batch.commit().await()
        }
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/profile/main"
        return runSafe(OperationType.WRITE, path) {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("profile").document("main")
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(profile.toUpdateMap()).await()
            } else {
                ref.set(profile.toCreateMap()).await()
            }
        }
    }

    suspend fun saveRoutine(routine: WorkoutRoutine, exercises: List<RoutineExercise>): Result<Unit> {
        val id = routine.id.ifBlank { "custom_${UUID.randomUUID().toString().take(8)}" }
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/routines/$id"
        return runSafe(OperationType.WRITE, path) {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("routines").document(id)
            val snap = ref.get().await()
            val payload = routine.toCreateMap(exercises)
            if (snap.exists()) {
                ref.update(payload - "createdAt").await()
            } else {
                ref.set(payload).await()
            }
        }
    }

    suspend fun deleteRoutine(routineId: String): Result<Unit> =
        runSafe(OperationType.DELETE, "routines/$routineId") {
            val uid = requireUserId()
            userDoc(uid).collection("routines").document(routineId).delete().await()
        }

    suspend fun saveWorkoutLog(
        dateKey: String,
        routineId: String,
        routineName: String,
        dayNumber: Long,
        durationSec: Long,
        notes: String,
        exercises: List<LoggedExercise>,
        userBodyweightKg: Double,
        explicitStatus: WorkoutStatus? = null,
        existingPrs: Map<String, PersonalRecord> = emptyMap()
    ): Result<List<String>> = runSafe(OperationType.WRITE, "workoutLogs/$dateKey") {
        val uid = requireUserId()
        var totalSets = 0L
        var completedSets = 0L
        var completedExercises = 0L
        var totalVolumeKg = 0.0
        val newPrNames = mutableListOf<String>()

        val prUpdates = mutableListOf<Pair<String, Map<String, Any>>>()

        val processedExercises = exercises.map { ex ->
            val type = ex.trackingEnum
            val exKey = normalizeExerciseKey(ex.name)
            val existingPr = existingPrs[exKey]
            var bestLoadInSession = existingPr?.bestWeightKg ?: 0.0
            var bestRepsInSession = existingPr?.bestReps?.toInt() ?: 0
            var best1RmInSession = existingPr?.estimated1RmKg ?: 0.0
            var exVolume = 0.0
            var anyPrHit = false

            val setsUpdated = ex.sets.map { set ->
                totalSets += 1
                if (set.completed) {
                    completedSets += 1
                    exVolume += set.effectiveVolumeKg(userBodyweightKg, type)
                    val effectiveLoad = when (type) {
                        TrackingType.PULLUP -> (userBodyweightKg + set.addedWeightKg - set.assistanceKg).coerceAtLeast(0.0)
                        TrackingType.BODYWEIGHT -> userBodyweightKg
                        TrackingType.ASSISTED -> (userBodyweightKg - set.assistanceKg).coerceAtLeast(0.0)
                        TrackingType.WEIGHTED, TrackingType.UNILATERAL -> set.weightKg
                    }
                    val est1Rm = if (set.reps > 1) effectiveLoad * (1.0 + set.reps / 30.0) else effectiveLoad
                    val isNewPr = set.reps > 0 && effectiveLoad > 0.0 &&
                        (est1Rm > best1RmInSession + 0.05 || (effectiveLoad > bestLoadInSession + 0.05 && set.reps >= 1))
                    if (isNewPr) {
                        best1RmInSession = maxOf(best1RmInSession, est1Rm)
                        bestLoadInSession = maxOf(bestLoadInSession, effectiveLoad)
                        bestRepsInSession = maxOf(bestRepsInSession, set.reps)
                        anyPrHit = true
                    }
                    set.copy(personalRecord = isNewPr || set.personalRecord)
                } else set
            }
            if (ex.sets.isNotEmpty() && ex.sets.all { it.completed }) {
                completedExercises += 1
            }
            totalVolumeKg += exVolume

            if (anyPrHit && best1RmInSession > 0.0) {
                newPrNames.add(ex.name)
                val prPayload = mapOf<String, Any>(
                    "exerciseKey" to exKey,
                    "exerciseName" to ex.name.take(100),
                    "muscleGroup" to ex.muscleGroup.take(60),
                    "bestWeightKg" to bestLoadInSession,
                    "bestReps" to bestRepsInSession.toLong(),
                    "bestVolumeKg" to maxOf(existingPr?.bestVolumeKg ?: 0.0, exVolume),
                    "estimated1RmKg" to best1RmInSession,
                    "dateKey" to dateKey,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                prUpdates.add(exKey to prPayload)
            }

            ex.copy(sets = setsUpdated)
        }

        val status = explicitStatus ?: when {
            exercises.isEmpty() -> WorkoutStatus.REST
            completedSets == 0L -> WorkoutStatus.PARTIAL
            completedSets >= totalSets && totalSets > 0L -> WorkoutStatus.COMPLETED
            else -> WorkoutStatus.PARTIAL
        }

        // Honest workout energy estimate based on completed sets & active duration (~5.5 kcal/min + volume factor)
        val estCalories = if (status == WorkoutStatus.REST || status == WorkoutStatus.MISSED) 0.0
        else ((durationSec / 60.0) * 5.2 + completedSets * 3.8).coerceAtMost(2500.0)

        val docRef = userDoc(uid).collection("workoutLogs").document(dateKey)
        val existingSnap = docRef.get().await()
        val payload = mapOf<String, Any>(
            "dateKey" to dateKey,
            "routineId" to routineId.take(128).ifBlank { "custom" },
            "routineName" to routineName.take(80).ifBlank { "Workout" },
            "dayNumber" to dayNumber.coerceIn(0L, 30L),
            "status" to status.name,
            "durationSec" to durationSec.coerceIn(0L, 86400L),
            "activeCaloriesEst" to estCalories,
            "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 500000.0),
            "totalSets" to totalSets,
            "completedSets" to completedSets,
            "completedExercises" to completedExercises,
            "totalExercises" to exercises.size.toLong(),
            "notes" to notes.take(1000),
            "exercises" to processedExercises.take(40).map { it.toMap() },
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (existingSnap.exists()) {
            docRef.update(payload - "dateKey").await()
        } else {
            docRef.set(payload + ("createdAt" to FieldValue.serverTimestamp())).await()
        }

        // Persist any new PRs
        prUpdates.forEach { (key, prData) ->
            val prRef = userDoc(uid).collection("personalRecords").document(key)
            val snap = prRef.get().await()
            if (snap.exists()) {
                prRef.update(prData - "exerciseKey").await()
            } else {
                prRef.set(prData + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
        }
        newPrNames.distinct()
    }

    suspend fun addFoodEntry(entry: FoodEntry): Result<Unit> =
        runSafe(OperationType.CREATE, "foodLogs") {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("foodLogs").document()
            ref.set(entry.toCreateMap()).await()
        }

    suspend fun updateFoodEntry(entry: FoodEntry): Result<Unit> =
        runSafe(OperationType.UPDATE, "foodLogs/${entry.id}") {
            val uid = requireUserId()
            require(entry.id.isNotBlank()) { "Food entry id blank" }
            userDoc(uid).collection("foodLogs").document(entry.id)
                .update(entry.toCreateMap() - "createdAt").await()
        }

    suspend fun deleteFoodEntry(entryId: String): Result<Unit> =
        runSafe(OperationType.DELETE, "foodLogs/$entryId") {
            val uid = requireUserId()
            userDoc(uid).collection("foodLogs").document(entryId).delete().await()
        }

    suspend fun saveCustomFood(food: CustomFood): Result<Unit> =
        runSafe(OperationType.CREATE, "customFoods") {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("customFoods").document()
            ref.set(
                mapOf(
                    "name" to food.name.take(100).ifBlank { "Custom Food" },
                    "category" to food.category.take(60).ifBlank { "Custom" },
                    "caloriesPer100g" to food.caloriesPer100g.coerceIn(0.0, 2000.0),
                    "proteinPer100g" to food.proteinPer100g.coerceIn(0.0, 200.0),
                    "carbsPer100g" to food.carbsPer100g.coerceIn(0.0, 200.0),
                    "fatPer100g" to food.fatPer100g.coerceIn(0.0, 200.0),
                    "fibrePer100g" to food.fibrePer100g.coerceIn(0.0, 200.0),
                    "defaultServingG" to food.defaultServingG.coerceIn(1.0, 5000.0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun addActivityEntry(entry: ActivityEntry): Result<Unit> =
        runSafe(OperationType.CREATE, "activityLogs") {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("activityLogs").document()
            ref.set(entry.toCreateMap()).await()
        }

    suspend fun deleteActivityEntry(entryId: String): Result<Unit> =
        runSafe(OperationType.DELETE, "activityLogs/$entryId") {
            val uid = requireUserId()
            userDoc(uid).collection("activityLogs").document(entryId).delete().await()
        }

    suspend fun saveDailyStat(stat: DailyStat): Result<Unit> =
        runSafe(OperationType.WRITE, "dailyStats/${stat.dateKey}") {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("dailyStats").document(stat.dateKey)
            val snap = ref.get().await()
            val payload = mapOf<String, Any>(
                "dateKey" to stat.dateKey,
                "waterMl" to stat.waterMl.coerceIn(0L, 30000L),
                "steps" to stat.steps.coerceIn(0L, 200000L),
                "sleepHours" to stat.sleepHours.coerceIn(0.0, 24.0),
                "fatigueRating" to stat.fatigueRating.coerceIn(0L, 5L),
                "sorenessRating" to stat.sorenessRating.coerceIn(0L, 5L),
                "restingHrBpm" to stat.restingHrBpm.coerceIn(0L, 250L),
                "hrvMs" to stat.hrvMs.coerceIn(0L, 300L),
                "notes" to stat.notes.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(payload - "dateKey").await()
            } else {
                ref.set(payload + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
        }

    suspend fun saveMeasurement(m: BodyMeasurement): Result<Unit> =
        runSafe(OperationType.WRITE, "measurements/${m.dateKey}") {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("measurements").document(m.dateKey)
            val snap = ref.get().await()
            val payload = mapOf<String, Any>(
                "dateKey" to m.dateKey,
                "weightKg" to m.weightKg.coerceIn(0.0, 500.0),
                "bodyFatPct" to m.bodyFatPct.coerceIn(0.0, 80.0),
                "chestCm" to m.chestCm.coerceIn(0.0, 300.0),
                "waistCm" to m.waistCm.coerceIn(0.0, 300.0),
                "armsCm" to m.armsCm.coerceIn(0.0, 150.0),
                "forearmsCm" to m.forearmsCm.coerceIn(0.0, 150.0),
                "shouldersCm" to m.shouldersCm.coerceIn(0.0, 300.0),
                "thighsCm" to m.thighsCm.coerceIn(0.0, 200.0),
                "calvesCm" to m.calvesCm.coerceIn(0.0, 150.0),
                "photoPath" to m.photoPath.take(500),
                "notes" to m.notes.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(payload - "dateKey").await()
            } else {
                ref.set(payload + ("createdAt" to FieldValue.serverTimestamp())).await()
            }
        }

    /**
     * Copies a Photo Picker URI into app-private storage (zero broad storage permissions needed).
     */
    suspend fun copyProgressPhotoPrivately(context: Context, uri: Uri, dateKey: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val dir = File(context.filesDir, "progress_photos").apply { mkdirs() }
                val dest = File(dir, "progress_$dateKey.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                dest.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    private suspend fun <T> runSafe(
        op: OperationType,
        path: String,
        block: suspend () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(e)
    }

    companion object {
        @Volatile
        private var configuredDb: FirebaseFirestore? = null

        fun createConfiguredFirestore(appContext: Context): FirebaseFirestore {
            configuredDb?.let { return it }
            synchronized(this) {
                configuredDb?.let { return it }
                val databaseId = appContext.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                try {
                    db.firestoreSettings = firestoreSettings {
                        setLocalCacheSettings(
                            PersistentCacheSettings.newBuilder().build()
                        )
                    }
                } catch (_: IllegalStateException) {
                    // Settings already initialized for this instance
                }
                configuredDb = db
                return db
            }
        }
    }
}
