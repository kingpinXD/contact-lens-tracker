package com.example.contactlenstracker.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

enum class Eye { LEFT, RIGHT }

@Entity(tableName = "lens_changes")
data class LensChange(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val changedAt: Long, // epoch millis
    val eye: Eye
)

@Dao
interface LensChangeDao {
    @Insert
    suspend fun insert(change: LensChange)

    @Delete
    suspend fun delete(change: LensChange)

    @Query("SELECT * FROM lens_changes ORDER BY changedAt DESC, id DESC")
    fun observeAll(): Flow<List<LensChange>>

    @Query("SELECT * FROM lens_changes WHERE eye = :eye ORDER BY changedAt DESC, id DESC LIMIT 1")
    suspend fun latest(eye: Eye): LensChange?
}

@Database(entities = [LensChange::class], version = 1, exportSchema = false)
abstract class LensDatabase : RoomDatabase() {

    abstract fun lensChangeDao(): LensChangeDao

    companion object {
        @Volatile
        private var INSTANCE: LensDatabase? = null

        fun getInstance(context: Context): LensDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LensDatabase::class.java,
                    "lens.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
