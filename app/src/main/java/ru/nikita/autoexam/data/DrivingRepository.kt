package ru.nikita.autoexam.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import ru.nikita.autoexam.data.local.AppDatabase

class DrivingRepository(private val database: AppDatabase, context: Context) {
    private val appContext = context.applicationContext
    fun observeExercises(): Flow<List<DrivingExercise>> = database.exerciseDao().observeAll()
    fun observeQuestions(): Flow<List<QuizQuestion>> = database.quizQuestionDao().observeAll()
    fun observeChecklist(): Flow<List<ChecklistItem>> = database.checklistDao().observeAll()

    suspend fun initialize() {
        val noExercises = database.exerciseDao().count() == 0
        val noQuestions = database.quizQuestionDao().count() == 0
        val noChecklistItems = database.checklistDao().count() == 0

        if (noExercises && noQuestions && noChecklistItems) {
            database.exerciseDao().insertAll(drivingExercises(appContext))
            database.quizQuestionDao().insertAll(quizQuestions(appContext))
            database.checklistDao().insertAll(preDriveChecklist(appContext).map { ChecklistItem(title = it) })
        }
    }

    suspend fun addExercise(item: DrivingExercise) = database.exerciseDao().insert(item)
    suspend fun updateExercise(item: DrivingExercise) = database.exerciseDao().update(item)
    suspend fun deleteExercise(item: DrivingExercise) = database.exerciseDao().delete(item)

    suspend fun addQuestion(item: QuizQuestion) = database.quizQuestionDao().insert(item)
    suspend fun updateQuestion(item: QuizQuestion) = database.quizQuestionDao().update(item)
    suspend fun deleteQuestion(item: QuizQuestion) = database.quizQuestionDao().delete(item)

    suspend fun addChecklistItem(item: ChecklistItem) = database.checklistDao().insert(item)
    suspend fun updateChecklistItem(item: ChecklistItem) = database.checklistDao().update(item)
    suspend fun deleteChecklistItem(item: ChecklistItem) = database.checklistDao().delete(item)
}
