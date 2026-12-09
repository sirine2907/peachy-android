package com.sirine.peachy.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.sirine.peachy.domain.model.PlanType
import java.time.Instant
import java.time.LocalDate

/** One workout per day at most, which the unique index on [date] enforces. */
@Entity(tableName = "workout_sessions", indices = [Index(value = ["date"], unique = true)])
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val plan: PlanType,
    @ColumnInfo(name = "finished_at") val finishedAt: Instant? = null,
)
