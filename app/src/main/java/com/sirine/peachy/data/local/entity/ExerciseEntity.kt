package com.sirine.peachy.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sirine.peachy.domain.model.PlanType

/** An exercise that belongs to plan A or B. Rows are seeded on first launch. */
@Entity(tableName = "exercises", indices = [Index("plan")])
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plan: PlanType,
    val name: String,
    @ColumnInfo(name = "set_count") val setCount: Int,
    @ColumnInfo(name = "target_reps") val targetReps: String,
    val position: Int,
)
