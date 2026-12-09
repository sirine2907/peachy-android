package com.sirine.peachy.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sirine.peachy.data.local.entity.ExerciseEntity
import com.sirine.peachy.domain.model.PlanType

/**
 * Runs once, right after the database file is created, to fill plans A and B with a
 * no-equipment starter routine. Everything can be edited afterwards in the app.
 */
object SeedExercisesCallback : RoomDatabase.Callback() {

    val defaultExercises = listOf(
        ExerciseEntity(plan = PlanType.A, name = "Push-ups", setCount = 3, targetReps = "8–12", position = 0),
        ExerciseEntity(plan = PlanType.A, name = "Bodyweight squats", setCount = 3, targetReps = "12–15", position = 1),
        ExerciseEntity(plan = PlanType.A, name = "Pike push-ups", setCount = 3, targetReps = "6–10", position = 2),
        ExerciseEntity(plan = PlanType.A, name = "Glute bridges", setCount = 3, targetReps = "12–15", position = 3),
        ExerciseEntity(plan = PlanType.A, name = "Plank", setCount = 3, targetReps = "30–45 s", position = 4),
        ExerciseEntity(plan = PlanType.B, name = "Reverse lunges", setCount = 3, targetReps = "10 each leg", position = 0),
        ExerciseEntity(plan = PlanType.B, name = "Backpack rows", setCount = 3, targetReps = "10–12", position = 1),
        ExerciseEntity(plan = PlanType.B, name = "Chair dips", setCount = 3, targetReps = "8–12", position = 2),
        ExerciseEntity(plan = PlanType.B, name = "Bulgarian split squats", setCount = 3, targetReps = "8–10 each leg", position = 3),
        ExerciseEntity(plan = PlanType.B, name = "Dead bugs", setCount = 3, targetReps = "10 each side", position = 4),
    )

    override fun onCreate(db: SupportSQLiteDatabase) {
        defaultExercises.forEach { exercise ->
            db.execSQL(
                "INSERT INTO exercises (plan, name, set_count, target_reps, position) VALUES (?, ?, ?, ?, ?)",
                arrayOf(exercise.plan.name, exercise.name, exercise.setCount, exercise.targetReps, exercise.position),
            )
        }
    }
}
