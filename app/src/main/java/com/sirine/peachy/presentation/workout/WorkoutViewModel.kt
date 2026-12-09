package com.sirine.peachy.presentation.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sirine.peachy.core.util.MinuteTicker
import com.sirine.peachy.domain.model.Exercise
import com.sirine.peachy.domain.model.PlanType
import com.sirine.peachy.domain.model.WorkoutSet
import com.sirine.peachy.domain.usecase.workout.DeleteExerciseUseCase
import com.sirine.peachy.domain.usecase.workout.FinishWorkoutUseCase
import com.sirine.peachy.domain.usecase.workout.ObserveRecentWorkoutsUseCase
import com.sirine.peachy.domain.usecase.workout.ObserveWorkoutDayUseCase
import com.sirine.peachy.domain.usecase.workout.SaveExerciseUseCase
import com.sirine.peachy.domain.usecase.workout.StartWorkoutUseCase
import com.sirine.peachy.domain.usecase.workout.UpdateSetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Two kinds of state meet here, like a Cubit that listens to a repository stream
 * and also keeps a little state of its own:
 * - the workout itself comes from Room, so ticking a set writes to the database
 *   and the new state flows back in by itself;
 * - the chosen plan and the exercise dialog only live in this ViewModel ([MutableStateFlow]s).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WorkoutViewModel @Inject constructor(
    observeWorkoutDay: ObserveWorkoutDayUseCase,
    observeRecentWorkouts: ObserveRecentWorkoutsUseCase,
    private val startWorkout: StartWorkoutUseCase,
    private val updateSet: UpdateSetUseCase,
    private val finishWorkout: FinishWorkoutUseCase,
    private val saveExercise: SaveExerciseUseCase,
    private val deleteExercise: DeleteExerciseUseCase,
    ticker: MinuteTicker,
) : ViewModel() {

    /** Null means "follow the A/B alternation". */
    private val chosenPlan = MutableStateFlow<PlanType?>(null)
    private val editor = MutableStateFlow<ExerciseEditorState?>(null)

    private val today = ticker.ticks().map { it.toLocalDate() }.distinctUntilChanged()

    private val workoutDay = combine(today, chosenPlan) { date, plan -> date to plan }
        .flatMapLatest { (date, plan) -> observeWorkoutDay(date, plan) }

    val uiState: StateFlow<WorkoutUiState> = combine(
        workoutDay,
        observeRecentWorkouts(limit = RECENT_COUNT + 1),
        editor,
    ) { day, recent, editor ->
        WorkoutUiState(
            isLoading = false,
            day = day,
            recent = recent.filter { it.date != day.date }.take(RECENT_COUNT),
            editor = editor,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutUiState())

    fun switchPlan() {
        val day = uiState.value.day ?: return
        if (day.session != null) return
        val next = day.plan.other()
        // Picking the suggested plan again is the same as not picking at all.
        chosenPlan.value = next.takeIf { it != day.suggestedPlan }
    }

    fun start() {
        val day = uiState.value.day ?: return
        if (day.session != null || day.exercises.isEmpty()) return
        viewModelScope.launch { startWorkout(day.date, day.plan) }
    }

    fun toggleSet(set: WorkoutSet) {
        viewModelScope.launch { updateSet(set.id, done = !set.done, reps = set.reps) }
    }

    fun changeReps(set: WorkoutSet, text: String) {
        viewModelScope.launch { updateSet(set.id, done = set.done, reps = text.toIntOrNull()) }
    }

    fun finish() = setFinished(true)

    fun undoFinish() = setFinished(false)

    private fun setFinished(finished: Boolean) {
        val session = uiState.value.day?.session ?: return
        viewModelScope.launch { finishWorkout(session.id, finished) }
    }

    // region Exercise dialog

    fun addExercise() {
        editor.value = ExerciseEditorState()
    }

    fun editExercise(exercise: Exercise) {
        editor.value = ExerciseEditorState(
            id = exercise.id,
            position = exercise.position,
            name = exercise.name,
            targetReps = exercise.targetReps,
            setCount = exercise.setCount,
        )
    }

    fun onEditorNameChange(name: String) = editor.update { it?.copy(name = name, showError = false) }

    fun onEditorTargetChange(target: String) = editor.update { it?.copy(targetReps = target, showError = false) }

    fun changeEditorSets(delta: Int) = editor.update {
        it?.copy(setCount = (it.setCount + delta).coerceIn(SET_RANGE))
    }

    fun saveEditor() {
        val state = editor.value ?: return
        val plan = uiState.value.day?.plan ?: return
        viewModelScope.launch {
            val saved = saveExercise(
                Exercise(
                    id = state.id,
                    plan = plan,
                    name = state.name,
                    setCount = state.setCount,
                    targetReps = state.targetReps,
                    position = state.position,
                ),
            )
            if (saved) editor.value = null else editor.update { it?.copy(showError = true) }
        }
    }

    fun deleteEditing() {
        val state = editor.value ?: return
        if (!state.confirmDelete) {
            editor.value = state.copy(confirmDelete = true)
            return
        }
        viewModelScope.launch {
            deleteExercise(state.id)
            editor.value = null
        }
    }

    fun dismissEditor() {
        editor.value = null
    }

    // endregion

    companion object {
        const val RECENT_COUNT = 5
        val SET_RANGE = 1..10
    }
}
