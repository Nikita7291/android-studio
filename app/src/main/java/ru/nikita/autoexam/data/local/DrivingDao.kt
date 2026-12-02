package ru.nikita.autoexam.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ru.nikita.autoexam.data.ChecklistItem
import ru.nikita.autoexam.data.DrivingExercise
import ru.nikita.autoexam.data.QuizQuestion

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM driving_exercises ORDER BY id")
    fun observeAll(): Flow<List<DrivingExercise>>

    @Query("SELECT COUNT(*) FROM driving_exercises")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DrivingExercise): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DrivingExercise>)

    @Update
    suspend fun update(item: DrivingExercise)

    @Delete
    suspend fun delete(item: DrivingExercise)
}

@Dao
interface QuizQuestionDao {
    @Query("SELECT * FROM quiz_questions ORDER BY id")
    fun observeAll(): Flow<List<QuizQuestion>>

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: QuizQuestion): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<QuizQuestion>)

    @Update
    suspend fun update(item: QuizQuestion)

    @Delete
    suspend fun delete(item: QuizQuestion)
}

@Dao
interface ChecklistDao {
    @Query("SELECT * FROM checklist_items ORDER BY id")
    fun observeAll(): Flow<List<ChecklistItem>>

    @Query("SELECT COUNT(*) FROM checklist_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ChecklistItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ChecklistItem>)

    @Update
    suspend fun update(item: ChecklistItem)

    @Delete
    suspend fun delete(item: ChecklistItem)
}
