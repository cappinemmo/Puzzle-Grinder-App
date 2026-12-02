package com.puzzlegrinder.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PlayerProfileEntity::class, LeaderboardEntity::class, CompletedPuzzleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun leaderboardDao(): LeaderboardDao
    abstract fun completedPuzzleDao(): CompletedPuzzleDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "puzzlegrinder.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.execSQL("""
                                INSERT INTO player_profile (id, displayName, gold, totalSolved,
                                commonSolved, rareSolved, epicSolved, legendarySolved,
                                commonSkipped, rareSkipped, epicSkipped, legendarySkipped,
                                fastestCommonMs, fastestRareMs, fastestEpicMs, fastestLegendaryMs,
                                totalGoldEarned, skipTokens, lastSkipRegenTime, unlockedTypes,
                                activeColorTheme, activeSkin, purchasedItems, activePuzzleType)
                                VALUES (1, 'Player', 100, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                                ${Long.MAX_VALUE}, ${Long.MAX_VALUE}, ${Long.MAX_VALUE}, ${Long.MAX_VALUE},
                                0, 3, ${System.currentTimeMillis()}, 'NONOGRAM', 'default', 'default', '', 'NONOGRAM')
                            """.trimIndent())
                            val fakeEntries = listOf(
                                Triple("GridMaster99", 1240, 12),
                                Triple("PuzzleKing",   987,  7),
                                Triple("NanoQueen",    834,  5),
                                Triple("LogicWolf",    612,  3),
                                Triple("CellFiller",   589,  2),
                                Triple("SolveBot99",   401,  1),
                                Triple("NanoPro",      320,  1),
                                Triple("GridGhost",    218,  0),
                                Triple("PuzzleNerd",   99,   0),
                            )
                            for ((name, solved, leg) in fakeEntries) {
                                db.execSQL(
                                    "INSERT INTO leaderboard_entry (displayName, totalSolved, legendarySolved, timestamp) VALUES ('$name', $solved, $leg, ${System.currentTimeMillis()})"
                                )
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}