package com.puzzlegrinder.data.repository

import android.content.Context
import com.puzzlegrinder.data.db.*
import com.puzzlegrinder.data.models.Rarity
import com.puzzlegrinder.engine.SkipManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GameRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val playerDao = db.playerDao()
    private val leaderboardDao = db.leaderboardDao()
    private val completedDao = db.completedPuzzleDao()

    // ── Player ────────────────────────────────────────────────────────────────

    val playerProfile = playerDao.getProfile()

    suspend fun getProfileOnce() = playerDao.getProfileOnce()

    suspend fun setDisplayName(name: String) = withContext(Dispatchers.IO) {
        val profile = playerDao.getProfileOnce() ?: return@withContext
        playerDao.upsertProfile(profile.copy(displayName = name))
    }

    suspend fun addGold(amount: Int) = withContext(Dispatchers.IO) {
        playerDao.addGold(amount)
    }

    suspend fun cheatGold() = withContext(Dispatchers.IO) {
        playerDao.addGold(9999)
    }

    suspend fun spendGold(amount: Int): Boolean = withContext(Dispatchers.IO) {
        val profile = playerDao.getProfileOnce() ?: return@withContext false
        if (profile.gold < amount) return@withContext false
        playerDao.spendGold(amount)
        true
    }

    suspend fun recordSolve(
        seed: Long,
        rarity: Rarity,
        puzzleType: String,
        goldEarned: Int,
        solveTimeMs: Long
    ) = withContext(Dispatchers.IO) {
        val c = if (rarity == Rarity.COMMON)    1 else 0
        val r = if (rarity == Rarity.RARE)      1 else 0
        val e = if (rarity == Rarity.EPIC)      1 else 0
        val l = if (rarity == Rarity.LEGENDARY) 1 else 0

        // Increment solve counts and total gold earned
        playerDao.incrementSolved(c, r, e, l, goldEarned)
        playerDao.addGold(goldEarned)

        // Update fastest time for this rarity
        when (rarity) {
            Rarity.COMMON    -> playerDao.updateFastestCommon(solveTimeMs, 1)
            Rarity.RARE      -> playerDao.updateFastestRare(solveTimeMs, 1)
            Rarity.EPIC      -> playerDao.updateFastestEpic(solveTimeMs, 1)
            Rarity.LEGENDARY -> playerDao.updateFastestLegendary(solveTimeMs, 1)
        }

        completedDao.insert(
            CompletedPuzzleEntity(
                seed = seed, rarity = rarity.name,
                puzzleType = puzzleType, goldEarned = goldEarned,
                solveTimeMs = solveTimeMs
            )
        )
        // Update leaderboard
        val profile = playerDao.getProfileOnce() ?: return@withContext
        leaderboardDao.upsert(
            LeaderboardEntity(
                displayName = profile.displayName,
                totalSolved = profile.totalSolved,
                legendarySolved = profile.legendarySolved
            )
        )
    }

    // Record a skip for a rarity
    suspend fun recordSkip(rarity: Rarity) = withContext(Dispatchers.IO) {
        val c = if (rarity == Rarity.COMMON)    1 else 0
        val r = if (rarity == Rarity.RARE)      1 else 0
        val e = if (rarity == Rarity.EPIC)      1 else 0
        val l = if (rarity == Rarity.LEGENDARY) 1 else 0
        playerDao.incrementSkipped(c, r, e, l)
    }

    // ── Skip tokens ───────────────────────────────────────────────────────────

    suspend fun refreshSkips() = SkipManager.refreshAndGetTokens(playerDao)
    suspend fun useSkip() = SkipManager.useSkip(playerDao)
    suspend fun msUntilNextSkip() = SkipManager.msUntilNextToken(playerDao)

    // ── Shop ──────────────────────────────────────────────────────────────────

    suspend fun unlockPuzzleType(type: String): Boolean = withContext(Dispatchers.IO) {
        val profile = playerDao.getProfileOnce() ?: return@withContext false
        val types = profile.unlockedTypes.split(",").toMutableList()
        if (type in types) return@withContext true // already unlocked
        types.add(type)
        playerDao.updateUnlockedTypes(types.joinToString(","))
        true
    }

    suspend fun purchaseItem(key: String, cost: Int): Boolean = withContext(Dispatchers.IO) {
        val profile = playerDao.getProfileOnce() ?: return@withContext false
        val items = if (profile.purchasedItems.isEmpty()) mutableListOf()
        else profile.purchasedItems.split(",").toMutableList()
        if (key in items) return@withContext true
        if (profile.gold < cost) return@withContext false
        playerDao.spendGold(cost)
        items.add(key)
        playerDao.updatePurchasedItems(items.joinToString(","))
        true
    }

    suspend fun isPurchased(key: String): Boolean = withContext(Dispatchers.IO) {
        val profile = playerDao.getProfileOnce() ?: return@withContext false
        profile.purchasedItems.split(",").contains(key)
    }

    suspend fun setColorTheme(key: String) = withContext(Dispatchers.IO) {
        playerDao.setColorTheme(key)
    }

    suspend fun setSkin(key: String) = withContext(Dispatchers.IO) {
        playerDao.setSkin(key)
    }

    suspend fun setActivePuzzleType(type: String) = withContext(Dispatchers.IO) {
        playerDao.setActivePuzzleType(type)
    }

    suspend fun getActivePuzzleType(): String = withContext(Dispatchers.IO) {
        playerDao.getProfileOnce()?.activePuzzleType ?: "NONOGRAM"
    }

    // ── Reset ─────────────────────────────────────────────────────────────────

    suspend fun resetProfile(displayName: String) = withContext(Dispatchers.IO) {
        playerDao.upsertProfile(
            PlayerProfileEntity(
                id                 = 1,
                displayName        = displayName,
                gold               = 100,
                totalSolved        = 0,
                commonSolved       = 0,
                rareSolved         = 0,
                epicSolved         = 0,
                legendarySolved    = 0,
                commonSkipped      = 0,
                rareSkipped        = 0,
                epicSkipped        = 0,
                legendarySkipped   = 0,
                fastestCommonMs    = Long.MAX_VALUE,
                fastestRareMs      = Long.MAX_VALUE,
                fastestEpicMs      = Long.MAX_VALUE,
                fastestLegendaryMs = Long.MAX_VALUE,
                totalGoldEarned    = 0,
                skipTokens         = 3,
                lastSkipRegenTime  = System.currentTimeMillis(),
                unlockedTypes      = "NONOGRAM",
                activeColorTheme   = "default",
                activeSkin         = "default",
                purchasedItems     = ""
            )
        )
    }

    // ── Leaderboard ───────────────────────────────────────────────────────────

    val leaderboard = leaderboardDao.getTopPlayers()
}