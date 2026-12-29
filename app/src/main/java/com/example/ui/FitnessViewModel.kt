package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FitnessRepository
import com.example.data.firebase.UiState
import com.example.data.model.ActivityEntry
import com.example.data.model.BodyMeasurement
import com.example.data.model.CardioType
import com.example.data.model.CustomFood
import com.example.data.model.DailyStat
import com.example.data.model.FoodEntry
import com.example.data.model.IntensityLevel
import com.example.data.model.LoggedExercise
import com.example.data.model.NutritionDatabase
import com.example.data.model.PersonalRecord
import com.example.data.model.RoutineExercise
import com.example.data.model.SetEntry
import com.example.data.model.TrackingType
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutRoutine
import com.example.data.model.WorkoutStatus
import com.example.data.model.normalizeExerciseKey
import com.example.data.prefs.LocalPrefs
import com.example.util.DateUtils
import com.example.util.RestTimerController
import com.example.util.RestTimerState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveWorkoutSession(
    val dateKey: String,
    val routineId: String,
    val routineName: String,
    val dayNumber: Long,
    val exercises: List<LoggedExercise>,
    val notes: String = "",
    val elapsedSec: Long = 0L,
    val startedAtMs: Long = System.currentTimeMillis(),
    val isEditingHistory: Boolean = false,
    val timerRunning: Boolean = true,
    val lastSavedMs: Long = 0L
) {
    val totalSets: Int get() = exercises.sumOf { it.sets.size }
    val completedSets: Int get() = exercises.sumOf { ex -> ex.sets.count { it.completed } }
    val completionFraction: Float get() = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets.toFloat()
}

data class ExerciseHistoryPoint(
    val dateKey: String,
    val maxWeightKg: Double,
    val totalVolumeKg: Double,
    val bestReps: Int
)

class FitnessViewModel(
    private val app: Application,
    private val repository: FitnessRepository,
    private val localPrefs: LocalPrefs,
    private val currentUserId: String,
    private val displayName: String?,
    private val email: String?
) : ViewModel() {

    val restTimer = RestTimerController(app, viewModelScope)
    val restTimerState: StateFlow<RestTimerState> = restTimer.state

    private val _selectedDateKey = MutableStateFlow(DateUtils.todayKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveWorkoutSession?>(null)
    val activeSession: StateFlow<ActiveWorkoutSession?> = _activeSession.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var sessionTickerJob: Job? = null
    private var autoSaveJob: Job? = null

    private fun <T> Flow<T>.toUiStateFlow(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w("FitnessVM", "Error observing $tag", root)
                emit(UiState.Error(root.message ?: "Failed to load $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile().toUiStateFlow("profile")
    val routinesState: StateFlow<UiState<List<WorkoutRoutine>>> = repository.observeRoutines().toUiStateFlow("routines")
    val workoutLogsState: StateFlow<UiState<List<WorkoutLog>>> = repository.observeWorkoutLogs().toUiStateFlow("workouts")
    val foodLogsState: StateFlow<UiState<List<FoodEntry>>> = repository.observeFoodLogs().toUiStateFlow("food")
    val activityLogsState: StateFlow<UiState<List<ActivityEntry>>> = repository.observeActivityLogs().toUiStateFlow("activities")
    val dailyStatsState: StateFlow<UiState<List<DailyStat>>> = repository.observeDailyStats().toUiStateFlow("dailyStats")
    val measurementsState: StateFlow<UiState<List<BodyMeasurement>>> = repository.observeMeasurements().toUiStateFlow("measurements")
    val prsState: StateFlow<UiState<List<PersonalRecord>>> = repository.observePersonalRecords().toUiStateFlow("prs")
    val customFoodsState: StateFlow<UiState<List<CustomFood>>> = repository.observeCustomFoods().toUiStateFlow("customFoods")

    val currentProfile: UserProfile
        get() = (profileState.value as? UiState.Success)?.data ?: UserProfile(
            name = displayName?.ifBlank { "Athlete" } ?: "Athlete",
            email = email ?: ""
        )

    val allRoutines: List<WorkoutRoutine>
        get() = (routinesState.value as? UiState.Success)?.data.orEmpty()

    val allWorkoutLogs: List<WorkoutLog>
        get() = (workoutLogsState.value as? UiState.Success)?.data.orEmpty()

    val allPrs: Map<String, PersonalRecord>
        get() = (prsState.value as? UiState.Success)?.data.orEmpty().associateBy { it.exerciseKey }

    init {
        viewModelScope.launch {
            repository.ensureSeeded(displayName, email)
        }
        viewModelScope.launch {
            profileState.collect { state ->
                val p = (state as? UiState.Success)?.data ?: return@collect
                restTimer.configureAlerts(sound = p.restSound, vibration = p.restVibration)
                localPrefs.update(
                    darkTheme = p.darkTheme,
                    dynamicReflections = p.dynamicReflections,
                    reducedMotion = p.reducedMotion,
                    defaultRestSec = p.defaultRestSec.toInt()
                )
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun selectDate(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun routineForDate(dateKey: String): WorkoutRoutine? {
        val list = allRoutines
        if (list.isEmpty()) return null
        val targetDay = DateUtils.splitDayNumberFor(dateKey).toLong()
        return list.firstOrNull { it.dayNumber == targetDay } ?: list.firstOrNull()
    }

    fun findPreviousSets(exerciseName: String, beforeDateKey: String): List<SetEntry> {
        val key = normalizeExerciseKey(exerciseName)
        val matchLog = allWorkoutLogs
            .filter { it.dateKey < beforeDateKey }
            .sortedByDescending { it.dateKey }
            .firstOrNull { log -> log.parsedExercises().any { normalizeExerciseKey(it.name) == key } }
            ?: return emptyList()
        return matchLog.parsedExercises()
            .firstOrNull { normalizeExerciseKey(it.name) == key }
            ?.sets
            .orEmpty()
    }

    fun exerciseHistory(exerciseName: String): List<ExerciseHistoryPoint> {
        val key = normalizeExerciseKey(exerciseName)
        return allWorkoutLogs
            .sortedBy { it.dateKey }
            .mapNotNull { log ->
                val ex = log.parsedExercises().firstOrNull { normalizeExerciseKey(it.name) == key } ?: return@mapNotNull null
                val doneSets = ex.sets.filter { it.completed }
                if (doneSets.isEmpty()) return@mapNotNull null
                val bw = currentProfile.currentWeightKg
                val maxW = doneSets.maxOfOrNull {
                    when (ex.trackingEnum) {
                        TrackingType.PULLUP -> (bw + it.addedWeightKg - it.assistanceKg).coerceAtLeast(0.0)
                        TrackingType.BODYWEIGHT -> bw
                        TrackingType.ASSISTED -> (bw - it.assistanceKg).coerceAtLeast(0.0)
                        else -> it.weightKg
                    }
                } ?: 0.0
                val vol = doneSets.sumOf { it.effectiveVolumeKg(bw, ex.trackingEnum) }
                val reps = doneSets.maxOfOrNull { it.reps } ?: 0
                ExerciseHistoryPoint(log.dateKey, maxW, vol, reps)
            }
    }

    /** Suggests progressive overload without modifying the user's routine automatically. */
    fun overloadSuggestion(exercise: LoggedExercise, targetRepsHint: String = "8-12"): String? {
        val prev = findPreviousSets(exercise.name, _activeSession.value?.dateKey ?: DateUtils.todayKey())
        val refSets = if (exercise.sets.any { it.completed }) exercise.sets.filter { it.completed } else prev.filter { it.completed }
        if (refSets.isEmpty()) return null
        val topReps = targetRepsHint.substringAfter("-").toIntOrNull() ?: 12
        val avgReps = refSets.map { it.reps }.average()
        val refWeight = refSets.maxOfOrNull { it.weightKg } ?: 0.0
        return when {
            exercise.trackingEnum == TrackingType.WEIGHTED && refWeight > 0.0 && avgReps >= topReps ->
                "Ready for +2.5 kg (${(refWeight + 2.5)} kg)"
            exercise.trackingEnum == TrackingType.PULLUP && avgReps >= topReps ->
                "Ready to add +2.5 kg belt weight"
            exercise.trackingEnum == TrackingType.UNILATERAL && refWeight > 0.0 && avgReps >= topReps ->
                "Ready for +1–2 kg per side"
            else -> null
        }
    }

    fun startWorkout(routine: WorkoutRoutine, dateKey: String = DateUtils.todayKey()) {
        val existingLog = allWorkoutLogs.firstOrNull { it.dateKey == dateKey && it.routineId == routine.id }
        val exercises = if (existingLog != null && existingLog.parsedExercises().isNotEmpty()) {
            existingLog.parsedExercises()
        } else {
            routine.parsedExercises().map { rex ->
                val prevSets = findPreviousSets(rex.name, dateKey)
                val count = rex.targetSets.toInt().coerceIn(1, 10)
                val sets = (1..count).map { idx ->
                    val prev = prevSets.getOrNull(idx - 1) ?: prevSets.lastOrNull()
                    SetEntry(
                        setNumber = idx,
                        weightKg = prev?.weightKg ?: 0.0,
                        addedWeightKg = prev?.addedWeightKg ?: 0.0,
                        assistanceKg = prev?.assistanceKg ?: 0.0,
                        reps = prev?.reps ?: rex.targetReps.substringBefore("-").toIntOrNull() ?: 10,
                        completed = false,
                        prevWeightKg = prev?.weightKg ?: 0.0,
                        prevReps = prev?.reps ?: 0
                    )
                }
                LoggedExercise(
                    id = rex.id.ifBlank { normalizeExerciseKey(rex.name) },
                    name = rex.name,
                    muscleGroup = rex.muscleGroup,
                    trackingType = rex.trackingType,
                    notes = rex.notes,
                    sets = sets
                )
            }
        }
        _activeSession.value = ActiveWorkoutSession(
            dateKey = dateKey,
            routineId = routine.id,
            routineName = routine.name,
            dayNumber = routine.dayNumber,
            exercises = exercises,
            notes = existingLog?.notes ?: "",
            elapsedSec = existingLog?.durationSec ?: 0L,
            isEditingHistory = dateKey != DateUtils.todayKey(),
            timerRunning = dateKey == DateUtils.todayKey()
        )
        startSessionTicker()
    }

    fun openHistoricalWorkout(log: WorkoutLog) {
        _activeSession.value = ActiveWorkoutSession(
            dateKey = log.dateKey,
            routineId = log.routineId,
            routineName = log.routineName,
            dayNumber = log.dayNumber,
            exercises = log.parsedExercises(),
            notes = log.notes,
            elapsedSec = log.durationSec,
            isEditingHistory = true,
            timerRunning = false
        )
        sessionTickerJob?.cancel()
    }

    fun updateSessionExerciseNotes(exerciseIndex: Int, notes: String) {
        mutateActiveSession { session ->
            val updated = session.exercises.toMutableList()
            if (exerciseIndex in updated.indices) {
                updated[exerciseIndex] = updated[exerciseIndex].copy(notes = notes.take(300))
            }
            session.copy(exercises = updated)
        }
    }

    fun updateSet(
        exerciseIndex: Int,
        setIndex: Int,
        weightKg: Double? = null,
        addedWeightKg: Double? = null,
        assistanceKg: Double? = null,
        reps: Int? = null,
        completed: Boolean? = null
    ) {
        var justCompleted = false
        mutateActiveSession { session ->
            val exList = session.exercises.toMutableList()
            val ex = exList.getOrNull(exerciseIndex) ?: return@mutateActiveSession session
            val setList = ex.sets.toMutableList()
            val cur = setList.getOrNull(setIndex) ?: return@mutateActiveSession session
            val nextCompleted = completed ?: cur.completed
            if (!cur.completed && nextCompleted) justCompleted = true
            setList[setIndex] = cur.copy(
                weightKg = (weightKg ?: cur.weightKg).coerceIn(0.0, 1000.0),
                addedWeightKg = (addedWeightKg ?: cur.addedWeightKg).coerceIn(0.0, 500.0),
                assistanceKg = (assistanceKg ?: cur.assistanceKg).coerceIn(0.0, 500.0),
                reps = (reps ?: cur.reps).coerceIn(0, 500),
                completed = nextCompleted
            )
            exList[exerciseIndex] = ex.copy(sets = setList)
            session.copy(exercises = exList)
        }
        if (justCompleted && currentProfile.restAutoStart && _activeSession.value?.isEditingHistory == false) {
            restTimer.start(currentProfile.defaultRestSec.toInt())
        }
    }

    fun addSet(exerciseIndex: Int) {
        mutateActiveSession { session ->
            val exList = session.exercises.toMutableList()
            val ex = exList.getOrNull(exerciseIndex) ?: return@mutateActiveSession session
            val last = ex.sets.lastOrNull()
            val newSet = SetEntry(
                setNumber = ex.sets.size + 1,
                weightKg = last?.weightKg ?: 0.0,
                addedWeightKg = last?.addedWeightKg ?: 0.0,
                assistanceKg = last?.assistanceKg ?: 0.0,
                reps = last?.reps ?: 10,
                completed = false,
                prevWeightKg = last?.prevWeightKg ?: 0.0,
                prevReps = last?.prevReps ?: 0
            )
            exList[exerciseIndex] = ex.copy(sets = (ex.sets + newSet).take(30))
            session.copy(exercises = exList)
        }
    }

    fun removeLastSet(exerciseIndex: Int) {
        mutateActiveSession { session ->
            val exList = session.exercises.toMutableList()
            val ex = exList.getOrNull(exerciseIndex) ?: return@mutateActiveSession session
            if (ex.sets.size <= 1) return@mutateActiveSession session
            exList[exerciseIndex] = ex.copy(sets = ex.sets.dropLast(1))
            session.copy(exercises = exList)
        }
    }

    fun copyPreviousSets(exerciseIndex: Int) {
        val session = _activeSession.value ?: return
        val ex = session.exercises.getOrNull(exerciseIndex) ?: return
        val prev = findPreviousSets(ex.name, session.dateKey)
        if (prev.isEmpty()) {
            showToast("No previous history yet for ${ex.name}")
            return
        }
        mutateActiveSession { cur ->
            val exList = cur.exercises.toMutableList()
            val target = exList.getOrNull(exerciseIndex) ?: return@mutateActiveSession cur
            val copied = prev.mapIndexed { idx, p ->
                SetEntry(
                    setNumber = idx + 1,
                    weightKg = p.weightKg,
                    addedWeightKg = p.addedWeightKg,
                    assistanceKg = p.assistanceKg,
                    reps = p.reps,
                    completed = false,
                    prevWeightKg = p.weightKg,
                    prevReps = p.reps
                )
            }
            exList[exerciseIndex] = target.copy(sets = copied)
            cur.copy(exercises = exList)
        }
        showToast("Copied previous sets for ${ex.name}")
    }

    fun addExerciseToActiveSession(name: String, muscleGroup: String, trackingType: TrackingType) {
        if (name.isBlank()) return
        mutateActiveSession { session ->
            val prev = findPreviousSets(name, session.dateKey)
            val ex = LoggedExercise(
                id = normalizeExerciseKey(name),
                name = name.trim().take(100),
                muscleGroup = muscleGroup,
                trackingType = trackingType.name,
                sets = (1..3).map { idx ->
                    val p = prev.getOrNull(idx - 1)
                    SetEntry(
                        setNumber = idx,
                        weightKg = p?.weightKg ?: 0.0,
                        reps = p?.reps ?: 10,
                        prevWeightKg = p?.weightKg ?: 0.0,
                        prevReps = p?.reps ?: 0
                    )
                }
            )
            session.copy(exercises = session.exercises + ex)
        }
    }

    fun finishAndSaveSession(explicitStatus: WorkoutStatus? = null) {
        val session = _activeSession.value ?: return
        sessionTickerJob?.cancel()
        autoSaveJob?.cancel()
        viewModelScope.launch {
            val result = repository.saveWorkoutLog(
                dateKey = session.dateKey,
                routineId = session.routineId,
                routineName = session.routineName,
                dayNumber = session.dayNumber,
                durationSec = session.elapsedSec,
                notes = session.notes,
                exercises = session.exercises,
                userBodyweightKg = currentProfile.currentWeightKg,
                explicitStatus = explicitStatus,
                existingPrs = allPrs
            )
            result.onSuccess { newPrs ->
                _toastMessage.value = if (newPrs.isNotEmpty()) {
                    "Workout saved! NEW PR: ${newPrs.take(2).joinToString(", ")}"
                } else {
                    "Workout saved for ${DateUtils.formatShortDate(session.dateKey)}"
                }
                _activeSession.value = null
            }.onFailure {
                _toastMessage.value = "Could not save workout right now."
            }
        }
    }

    fun discardActiveSession() {
        sessionTickerJob?.cancel()
        autoSaveJob?.cancel()
        _activeSession.value = null
    }

    fun markDateStatus(dateKey: String, status: WorkoutStatus, routine: WorkoutRoutine?) {
        viewModelScope.launch {
            repository.saveWorkoutLog(
                dateKey = dateKey,
                routineId = routine?.id ?: "manual",
                routineName = routine?.name ?: if (status == WorkoutStatus.REST) "Rest / Recovery" else "Scheduled Workout",
                dayNumber = routine?.dayNumber ?: DateUtils.splitDayNumberFor(dateKey).toLong(),
                durationSec = 0L,
                notes = "Marked as ${status.name.lowercase()}",
                exercises = emptyList(),
                userBodyweightKg = currentProfile.currentWeightKg,
                explicitStatus = status
            ).onSuccess {
                _toastMessage.value = "Updated ${DateUtils.formatShortDate(dateKey)} as ${status.name}"
            }
        }
    }

    private fun mutateActiveSession(transform: (ActiveWorkoutSession) -> ActiveWorkoutSession) {
        _activeSession.update { cur -> cur?.let(transform) }
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(900L)
            val s = _activeSession.value ?: return@launch
            repository.saveWorkoutLog(
                dateKey = s.dateKey,
                routineId = s.routineId,
                routineName = s.routineName,
                dayNumber = s.dayNumber,
                durationSec = s.elapsedSec,
                notes = s.notes,
                exercises = s.exercises,
                userBodyweightKg = currentProfile.currentWeightKg,
                existingPrs = allPrs
            ).onSuccess {
                _activeSession.update { cur -> cur?.copy(lastSavedMs = System.currentTimeMillis()) }
            }
        }
    }

    private fun startSessionTicker() {
        sessionTickerJob?.cancel()
        sessionTickerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _activeSession.update { s ->
                    if (s != null && s.timerRunning) s.copy(elapsedSec = s.elapsedSec + 1) else s
                }
            }
        }
    }

    // Routine management
    fun duplicateRoutine(routine: WorkoutRoutine) {
        viewModelScope.launch {
            val copy = routine.copy(
                id = "custom_${System.currentTimeMillis() % 100000}",
                name = "${routine.name} (Copy)".take(80),
                sortOrder = (allRoutines.maxOfOrNull { it.sortOrder } ?: 7L) + 1L
            )
            repository.saveRoutine(copy, routine.parsedExercises())
                .onSuccess { showToast("Duplicated ${routine.name}") }
        }
    }

    fun createOrUpdateRoutine(routine: WorkoutRoutine, exercises: List<RoutineExercise>) {
        viewModelScope.launch {
            repository.saveRoutine(routine, exercises)
                .onSuccess { showToast("Saved routine: ${routine.name}") }
        }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            repository.deleteRoutine(routineId)
                .onSuccess { showToast("Routine removed (history preserved)") }
        }
    }

    // Nutrition & hydration
    fun addFood(entry: FoodEntry) {
        viewModelScope.launch {
            repository.addFoodEntry(entry)
                .onSuccess { showToast("Added ${entry.foodName}") }
                .onFailure { showToast("Failed to save food entry") }
        }
    }

    fun updateFood(entry: FoodEntry) {
        viewModelScope.launch {
            repository.updateFoodEntry(entry)
                .onSuccess { showToast("Updated ${entry.foodName}") }
        }
    }

    fun deleteFood(entryId: String) {
        viewModelScope.launch {
            repository.deleteFoodEntry(entryId)
                .onSuccess { showToast("Removed food entry") }
        }
    }

    fun addCustomFood(food: CustomFood) {
        viewModelScope.launch {
            repository.saveCustomFood(food)
                .onSuccess { showToast("Saved custom food: ${food.name}") }
        }
    }

    fun addActivity(dateKey: String, type: CardioType, title: String, durationMin: Double, intensity: IntensityLevel) {
        val calories = NutritionDatabase.estimateCardioCalories(type, durationMin, intensity, currentProfile.currentWeightKg)
        val steps = when (type) {
            CardioType.WALKING -> (durationMin * 105).toLong()
            CardioType.RUNNING -> (durationMin * 155).toLong()
            else -> 0L
        }
        viewModelScope.launch {
            repository.addActivityEntry(
                ActivityEntry(
                    dateKey = dateKey,
                    activityType = type.name,
                    title = title.ifBlank { type.label },
                    durationMin = durationMin,
                    intensity = intensity.name,
                    caloriesEst = calories,
                    stepsAdded = steps
                )
            ).onSuccess {
                if (steps > 0) {
                    val curStat = currentDailyStat(dateKey)
                    repository.saveDailyStat(curStat.copy(steps = curStat.steps + steps))
                }
                showToast("Logged ${title.ifBlank { type.label }} (~${calories.toInt()} kcal est.)")
            }
        }
    }

    fun deleteActivity(entryId: String) {
        viewModelScope.launch {
            repository.deleteActivityEntry(entryId)
        }
    }

    fun currentDailyStat(dateKey: String): DailyStat {
        val list = (dailyStatsState.value as? UiState.Success)?.data.orEmpty()
        return list.firstOrNull { it.dateKey == dateKey } ?: DailyStat(dateKey = dateKey)
    }

    fun adjustWater(dateKey: String, deltaMl: Long) {
        val cur = currentDailyStat(dateKey)
        val next = (cur.waterMl + deltaMl).coerceIn(0L, 20000L)
        viewModelScope.launch {
            repository.saveDailyStat(cur.copy(waterMl = next))
        }
    }

    fun updateDailyRecovery(
        dateKey: String,
        steps: Long? = null,
        sleepHours: Double? = null,
        fatigue: Long? = null,
        soreness: Long? = null,
        restingHr: Long? = null,
        hrvMs: Long? = null,
        notes: String? = null
    ) {
        val cur = currentDailyStat(dateKey)
        viewModelScope.launch {
            repository.saveDailyStat(
                cur.copy(
                    steps = steps ?: cur.steps,
                    sleepHours = sleepHours ?: cur.sleepHours,
                    fatigueRating = fatigue ?: cur.fatigueRating,
                    sorenessRating = soreness ?: cur.sorenessRating,
                    restingHrBpm = restingHr ?: cur.restingHrBpm,
                    hrvMs = hrvMs ?: cur.hrvMs,
                    notes = notes ?: cur.notes
                )
            ).onSuccess { showToast("Saved daily recovery log") }
        }
    }

    fun saveMeasurement(m: BodyMeasurement) {
        viewModelScope.launch {
            repository.saveMeasurement(m).onSuccess {
                if (m.weightKg > 0.0) {
                    repository.saveProfile(currentProfile.copy(currentWeightKg = m.weightKg))
                }
                showToast("Saved body measurements")
            }
        }
    }

    fun saveProgressPhoto(uri: Uri, dateKey: String) {
        viewModelScope.launch {
            val path = repository.copyProgressPhotoPrivately(app, uri, dateKey)
            if (path != null) {
                val list = (measurementsState.value as? UiState.Success)?.data.orEmpty()
                val cur = list.firstOrNull { it.dateKey == dateKey }
                    ?: BodyMeasurement(dateKey = dateKey, weightKg = currentProfile.currentWeightKg)
                repository.saveMeasurement(cur.copy(photoPath = path))
                    .onSuccess { showToast("Saved private progress photo") }
            } else {
                showToast("Could not copy progress photo")
            }
        }
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
                .onSuccess { showToast("Profile & settings saved") }
                .onFailure { showToast("Failed to save profile") }
        }
    }

    fun buildExportCsv(): String {
        val sb = StringBuilder()
        sb.append("Date,Routine,Status,DurationMin,TotalVolumeKg,CompletedSets,EstCalories,Exercise,Set,WeightKg,Reps,Done\n")
        allWorkoutLogs.sortedByDescending { it.dateKey }.forEach { log ->
            val exs = log.parsedExercises()
            if (exs.isEmpty()) {
                sb.append("${log.dateKey},\"${log.routineName}\",${log.status},${log.durationSec / 60},${log.totalVolumeKg.toInt()},${log.completedSets},${log.activeCaloriesEst.toInt()},,,,,\n")
            } else {
                exs.forEach { ex ->
                    ex.sets.forEach { s ->
                        sb.append("${log.dateKey},\"${log.routineName}\",${log.status},${log.durationSec / 60},${log.totalVolumeKg.toInt()},${log.completedSets},${log.activeCaloriesEst.toInt()},\"${ex.name}\",${s.setNumber},${s.weightKg},${s.reps},${s.completed}\n")
                    }
                }
            }
        }
        return sb.toString()
    }
}
