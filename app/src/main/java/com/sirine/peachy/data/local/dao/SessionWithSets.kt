package com.sirine.peachy.data.local.dao

import androidx.room.Embedded
import androidx.room.Relation
import com.sirine.peachy.data.local.entity.WorkoutSessionEntity
import com.sirine.peachy.data.local.entity.WorkoutSetEntity

/**
 * A session together with its sets. @Relation makes Room run the second query for us
 * (sets WHERE session_id = session.id), so there is no manual join to write.
 */
data class SessionWithSets(
    @Embedded val session: WorkoutSessionEntity,
    @Relation(parentColumn = "id", entityColumn = "session_id")
    val sets: List<WorkoutSetEntity>,
)
