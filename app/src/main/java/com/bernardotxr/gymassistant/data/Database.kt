package com.bernardotxr.gymassistant.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "sessions", indices = [Index("date")])
data class SessionEntity(
    @PrimaryKey val id: String,
    val date: String,
    val type: String,
    val durationSeconds: Long? = null,
    val distanceMeters: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "session_exercises",
    primaryKeys = ["sessionId", "exerciseId"],
    foreignKeys = [ForeignKey(entity = SessionEntity::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("sessionId")]
)
data class SessionExerciseEntity(
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String,
    val primaryMuscle: String,
    val sets: Int
)

@Entity(tableName = "weights")
data class WeightEntity(@PrimaryKey val date: String, val grams: Long)

data class SessionWithExercises(
    @Embedded val session: SessionEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionId") val exercises: List<SessionExerciseEntity>
)

@Dao
interface GymDao {
    @Transaction
    @Query("SELECT * FROM sessions ORDER BY date DESC, createdAt DESC")
    fun observeSessions(): Flow<List<SessionWithExercises>>

    @Transaction
    @Query("SELECT * FROM sessions ORDER BY date DESC, createdAt DESC")
    suspend fun getSessions(): List<SessionWithExercises>

    @Query("SELECT * FROM weights ORDER BY date ASC")
    fun observeWeights(): Flow<List<WeightEntity>>

    @Query("SELECT * FROM weights ORDER BY date ASC")
    suspend fun getWeights(): List<WeightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSession(session: SessionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun putExercises(exercises: List<SessionExerciseEntity>)

    @Query("DELETE FROM session_exercises WHERE sessionId = :sessionId")
    suspend fun deleteExercises(sessionId: String)

    @Query("DELETE FROM sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putWeight(weight: WeightEntity)

    @Query("DELETE FROM weights WHERE date = :date")
    suspend fun deleteWeight(date: String)

    @Query("DELETE FROM sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM weights")
    suspend fun clearWeights()
}

@Database(entities = [SessionEntity::class, SessionExerciseEntity::class, WeightEntity::class], version = 1, exportSchema = false)
abstract class GymDatabase : RoomDatabase() {
    abstract fun dao(): GymDao
    companion object {
        @Volatile private var instance: GymDatabase? = null
        fun get(context: Context): GymDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, GymDatabase::class.java, "gym_assistant.db").build().also { instance = it }
        }
    }
}
