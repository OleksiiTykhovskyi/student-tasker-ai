package com.example.studenttaskerai

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "request_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val createdAt: String,
    val mode: String,
    val inputSummary: String,
    val fullPrompt: String,
    val resultSummary: String,
    val fullAnswer: String,
    val status: String = "готово",
    val usedContext: Boolean = false,
    val contextSummary: String = ""
)

@Dao
interface HistoryDao {
    @Query("SELECT * FROM request_history ORDER BY id DESC")
    fun getAllHistory(): Flow<List<HistoryEntity>>

    @Insert
    suspend fun insertRecord(record: HistoryEntity)

    @Query("DELETE FROM request_history WHERE id = :recordId")
    suspend fun deleteById(recordId: Int)

    @Query("DELETE FROM request_history")
    suspend fun clearAll()
}

@Database(entities = [HistoryEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_tasker_history.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
