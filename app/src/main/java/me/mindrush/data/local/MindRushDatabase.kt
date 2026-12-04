package me.mindrush.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Challenger",
    val country: String = "US",
    val avatarColorIndex: Int = 0,
    val hasCompletedOnboarding: Boolean = false,
    val gradeIndex: Int = 0, // GRADE0 Chicken
    val rating: Int = 1000,
    val experience: Int = 0,
    val coins: Int = 50,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val lastHeartRefillEpochMs: Long = System.currentTimeMillis(),
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val winStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val colorblindMode: Boolean = false,
    // 6-Axis Cognitive Radar Scores (0 = uncalibrated until trained, max 1000)
    val speedScore: Int = 0,
    val judgmentScore: Int = 0,
    val calculationScore: Int = 0,
    val accuracyScore: Int = 0,
    val observationScore: Int = 0,
    val memoryScore: Int = 0,
    // Daily Challenge Tracking (local calendar day epoch)
    val lastDailySeedDay: Long = 0L,
    val bestDailyChallengeScore: Int = 0
)

@Entity(tableName = "game_records")
data class GameRecordEntity(
    @PrimaryKey val gameId: Int,
    val bestScore: Int = 0,
    val timesPlayed: Int = 0,
    val isFavorite: Boolean = false,
    val isUnlocked: Boolean = false
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val dayEpoch: Long, // local calendar day index
    val dayOfWeekIndex: Int,        // 0=Mon .. 6=Sun
    val sessionsPlayed: Int = 0,
    val totalScore: Int = 0,
    val expEarned: Int = 0
)

@Entity(tableName = "solo_history")
data class SoloHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameId: Int,
    val score: Int,
    val accuracyPercent: Int,
    val avgReactionTimeMs: Long,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "battle_history")
data class BattleHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long = System.currentTimeMillis(),
    val rivalName: String,
    val rivalCountry: String,
    val rivalGradeIndex: Int,
    val playerTotalScore: Int,
    val rivalTotalScore: Int,
    val round1Summary: String,
    val round2Summary: String,
    val round3Summary: String,
    val outcome: String, // "WIN", "LOSE", "DRAW"
    val ratingDelta: Int,
    val expEarned: Int,
    val avgReactionTimeMs: Long,
    val maxCombo: Int,
    val isRanked: Boolean,
    val isLiveMatch: Boolean = false
)

@Dao
interface MindRushDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM game_records")
    fun observeGameRecords(): Flow<List<GameRecordEntity>>

    @Query("SELECT * FROM game_records")
    suspend fun getAllGameRecordsOnce(): List<GameRecordEntity>

    @Query("SELECT * FROM game_records WHERE gameId = :gameId")
    suspend fun getGameRecordOnce(gameId: Int): GameRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameRecord(record: GameRecordEntity)

    @Query("DELETE FROM game_records")
    suspend fun clearGameRecords()

    @Query("SELECT * FROM daily_activity ORDER BY dayEpoch DESC LIMIT 14")
    fun observeDailyActivity(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE dayEpoch = :dayEpoch")
    suspend fun getDailyActivityOnce(dayEpoch: Long): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    @Query("DELETE FROM daily_activity")
    suspend fun clearDailyActivity()

    @Query("SELECT * FROM solo_history ORDER BY timestampMs DESC LIMIT 120")
    fun observeSoloHistory(): Flow<List<SoloHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSoloHistory(entry: SoloHistoryEntity)

    @Query("DELETE FROM solo_history")
    suspend fun clearSoloHistory()

    @Query("SELECT * FROM battle_history ORDER BY timestampMs DESC LIMIT 50")
    fun observeBattleHistory(): Flow<List<BattleHistoryEntity>>

    @Query("SELECT * FROM battle_history ORDER BY timestampMs DESC LIMIT 50")
    suspend fun getBattleHistoryOnce(): List<BattleHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBattleHistory(entry: BattleHistoryEntity)

    @Query("DELETE FROM battle_history")
    suspend fun clearBattleHistory()
}

@Database(
    entities = [
        PlayerProfileEntity::class,
        GameRecordEntity::class,
        DailyActivityEntity::class,
        SoloHistoryEntity::class,
        BattleHistoryEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class MindRushDatabase : RoomDatabase() {
    abstract fun mindRushDao(): MindRushDao

    companion object {
        @Volatile
        private var INSTANCE: MindRushDatabase? = null

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE player_profile ADD COLUMN avatarColorIndex INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE game_records ADD COLUMN isUnlocked INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE battle_history ADD COLUMN isLiveMatch INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getInstance(context: Context): MindRushDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MindRushDatabase::class.java,
                    "mindrush_offline.db"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
