package com.puzzlegrinder.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Player",
    val gold: Int = 100,
    val totalSolved: Int = 0,
    val commonSolved: Int = 0,
    val rareSolved: Int = 0,
    val epicSolved: Int = 0,
    val legendarySolved: Int = 0,
    val commonSkipped: Int = 0,
    val rareSkipped: Int = 0,
    val epicSkipped: Int = 0,
    val legendarySkipped: Int = 0,
    val fastestCommonMs: Long = Long.MAX_VALUE,
    val fastestRareMs: Long = Long.MAX_VALUE,
    val fastestEpicMs: Long = Long.MAX_VALUE,
    val fastestLegendaryMs: Long = Long.MAX_VALUE,
    val totalGoldEarned: Int = 0,
    val skipTokens: Int = 3,
    val lastSkipRegenTime: Long = System.currentTimeMillis(),
    val unlockedTypes: String = "NONOGRAM",
    val activeColorTheme: String = "default",
    val activeSkin: String = "default",
    val purchasedItems: String = "",
    val activePuzzleType: String = "NONOGRAM"
)

@Entity(tableName = "leaderboard_entry")
data class LeaderboardEntity(
    @PrimaryKey val displayName: String,
    val totalSolved: Int,
    val legendarySolved: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "completed_puzzles")
data class CompletedPuzzleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val seed: Long,
    val rarity: String,
    val puzzleType: String,
    val goldEarned: Int,
    val solveTimeMs: Long,
    val completedAt: Long = System.currentTimeMillis()
)