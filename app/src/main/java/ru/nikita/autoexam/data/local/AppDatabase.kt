package ru.nikita.autoexam.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ru.nikita.autoexam.data.ChecklistItem
import ru.nikita.autoexam.data.DrivingExercise
import ru.nikita.autoexam.data.QuizQuestion

@Database(
    entities = [DrivingExercise::class, QuizQuestion::class, ChecklistItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun quizQuestionDao(): QuizQuestionDao
    abstract fun checklistDao(): ChecklistDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "driving_exam_database"
                ).build().also { instance = it }
            }
        }
    }
}
