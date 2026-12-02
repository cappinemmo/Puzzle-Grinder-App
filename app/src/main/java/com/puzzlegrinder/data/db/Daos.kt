package com.puzzlegrinder.data.db

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface PlayerDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun getProfile(): LiveData<PlayerProfileEntity>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("UPDATE player_profile SET gold = gold + :amount WHERE id = 1")
    suspend fun addGold(amount: Int)

    @Query("UPDATE player_profile SET gold = gold - :amount WHERE id = 1")
    suspend fun spendGold(amount: Int)

    @Query("""
        UPDATE player_profile 
        SET totalSolved = totalSolved + 1,
            commonSolved = commonSolved + :c,
            rareSolved = rareSolved + :r,
            epicSolved = epicSolved + :e,
            legendarySolved = legendarySolved + :l,
            totalGoldEarned = totalGoldEarned + :gold
        WHERE id = 1
    """)
    suspend fun incrementSolved(c: Int, r: Int, e: Int, l: Int, gold: Int)

    @Query("""
        UPDATE player_profile
        SET commonSkipped = commonSkipped + :c,
            rareSkipped = rareSkipped + :r,
            epicSkipped = epicSkipped + :e,
            legendarySkipped = legendarySkipped + :l
        WHERE id = 1
    """)
    suspend fun incrementSkipped(c: Int, r: Int, e: Int, l: Int)

    @Query("""
        UPDATE player_profile
        SET fastestCommonMs = CASE WHEN :ms < fastestCommonMs THEN :ms ELSE fastestCommonMs END
        WHERE id = 1 AND :isCommon = 1
    """)
    suspend fun updateFastestCommon(ms: Long, isCommon: Int)

    @Query("""
        UPDATE player_profile
        SET fastestRareMs = CASE WHEN :ms < fastestRareMs THEN :ms ELSE fastestRareMs END
        WHERE id = 1 AND :isRare = 1
    """)
    suspend fun updateFastestRare(ms: Long, isRare: Int)

    @Query("""
        UPDATE player_profile
        SET fastestEpicMs = CASE WHEN :ms < fastestEpicMs THEN :ms ELSE fastestEpicMs END
        WHERE id = 1 AND :isEpic = 1
    """)
    suspend fun updateFastestEpic(ms: Long, isEpic: Int)

    @Query("""
        UPDATE player_profile
        SET fastestLegendaryMs = CASE WHEN :ms < fastestLegendaryMs THEN :ms ELSE fastestLegendaryMs END
        WHERE id = 1 AND :isLegendary = 1
    """)
    suspend fun updateFastestLegendary(ms: Long, isLegendary: Int)

    @Query("UPDATE player_profile SET skipTokens = :tokens, lastSkipRegenTime = :time WHERE id = 1")
    suspend fun updateSkips(tokens: Int, time: Long)

    @Query("UPDATE player_profile SET unlockedTypes = :types WHERE id = 1")
    suspend fun updateUnlockedTypes(types: String)

    @Query("UPDATE player_profile SET activeColorTheme = :theme WHERE id = 1")
    suspend fun setColorTheme(theme: String)

    @Query("UPDATE player_profile SET activeSkin = :skin WHERE id = 1")
    suspend fun setSkin(skin: String)

    @Query("UPDATE player_profile SET purchasedItems = :items WHERE id = 1")
    suspend fun updatePurchasedItems(items: String)

    @Query("UPDATE player_profile SET activePuzzleType = :type WHERE id = 1")
    suspend fun setActivePuzzleType(type: String)
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard_entry ORDER BY totalSolved DESC LIMIT 100")
    fun getTopPlayers(): LiveData<List<LeaderboardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: LeaderboardEntity)
}

@Dao
interface CompletedPuzzleDao {
    @Insert
    suspend fun insert(puzzle: CompletedPuzzleEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM completed_puzzles WHERE seed = :seed)")
    suspend fun isCompleted(seed: Long): Boolean
}