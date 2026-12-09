package com.sirine.peachy.presentation.workout

import com.sirine.peachy.domain.model.WorkoutDay
import com.sirine.peachy.domain.model.WorkoutSession

data class WorkoutUiState(
    val isLoading: Boolean = true,
    val day: WorkoutDay? = null,
    /** Past sessions, newest first. Today's session is not repeated here. */
    val recent: List<WorkoutSession> = emptyList(),
    /** The add / edit exercise dialog, or null when it is closed. */
    val editor: ExerciseEditorState? = null,
) {
    /** The plan's exercises can only be changed before today's workout starts. */
    val canEditPlan: Boolean get() = day != null && day.session == null
}

data class ExerciseEditorState(
    val id: Long = 0,
    val position: Int = 0,
    val name: String = "",
    val targetReps: String = "",
    val setCount: Int = 3,
    val showError: Boolean = false,
    /** Deleting takes two taps, because it also removes the exercise's past sets. */
    val confirmDelete: Boolean = false,
) {
    val isEditing: Boolean get() = id != 0L
}
