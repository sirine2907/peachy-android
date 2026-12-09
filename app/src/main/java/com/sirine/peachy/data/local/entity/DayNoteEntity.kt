package com.sirine.peachy.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

/** A short note per day, so the date itself is the primary key. */
@Entity(tableName = "day_notes")
data class DayNoteEntity(
    @PrimaryKey val date: LocalDate,
    val text: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
)
