package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface ChessDao {
    // Accounts
    @Query("SELECT * FROM local_accounts ORDER BY createdAtMillis ASC")
    fun observeAccounts(): Flow<List<LocalAccountEntity>>

    @Query("SELECT * FROM local_accounts WHERE userId = :uid LIMIT 1")
    suspend fun getAccountById(uid: String): LocalAccountEntity?

    @Query("SELECT * FROM local_accounts WHERE usernameNormalized = :norm LIMIT 1")
    suspend fun getAccountByUsername(norm: String): LocalAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: LocalAccountEntity)

    // Profiles
    @Query("SELECT * FROM user_profiles WHERE userId = :uid LIMIT 1")
    fun observeProfile(uid: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE userId = :uid LIMIT 1")
    suspend fun getProfile(uid: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Session Progress
    @Query("SELECT * FROM session_progress WHERE userId = :uid")
    fun observeSessionProgress(uid: String): Flow<List<SessionProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessionProgress(entity: SessionProgressEntity)

    // Phase Records
    @Query("SELECT * FROM phase_records WHERE userId = :uid ORDER BY createdAtMillis DESC")
    fun observePhaseRecords(uid: String): Flow<List<PhaseRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhaseRecord(entity: PhaseRecordEntity)

    // Exam Results
    @Query("SELECT * FROM exam_results WHERE userId = :uid ORDER BY createdAtMillis DESC")
    fun observeExamResults(uid: String): Flow<List<ExamResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamResult(entity: ExamResultEntity)

    @Query("UPDATE exam_results SET skippedConfirmed = 1 WHERE id = :examId AND userId = :uid")
    suspend fun markExamSkipped(uid: String, examId: String)

    // Rapid Games
    @Query("SELECT * FROM rapid_games WHERE userId = :uid ORDER BY createdAtMillis DESC")
    fun observeRapidGames(uid: String): Flow<List<RapidGameEntity>>

    @Query("SELECT * FROM rapid_games WHERE id = :gameId AND userId = :uid LIMIT 1")
    suspend fun getRapidGame(uid: String, gameId: String): RapidGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRapidGame(entity: RapidGameEntity)

    // Elo History
    @Query("SELECT * FROM elo_history WHERE userId = :uid ORDER BY createdAtMillis ASC")
    fun observeEloHistory(uid: String): Flow<List<EloEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEloEntry(entity: EloEntryEntity)

    // Coach Messages
    @Query("SELECT * FROM coach_messages WHERE userId = :uid ORDER BY createdAtMillis ASC")
    fun observeCoachMessages(uid: String): Flow<List<CoachMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoachMessage(entity: CoachMessageEntity)
}

@Database(
    entities = [
        LocalAccountEntity::class,
        UserProfileEntity::class,
        SessionProgressEntity::class,
        PhaseRecordEntity::class,
        ExamResultEntity::class,
        RapidGameEntity::class,
        EloEntryEntity::class,
        CoachMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChessRoomDatabase : RoomDatabase() {
    abstract fun chessDao(): ChessDao

    companion object {
        @Volatile
        private var INSTANCE: ChessRoomDatabase? = null

        fun getInstance(context: Context): ChessRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChessRoomDatabase::class.java,
                    "ajedrez168_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
