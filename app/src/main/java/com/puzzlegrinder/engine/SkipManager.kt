package com.puzzlegrinder.engine

import com.puzzlegrinder.data.db.PlayerDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SkipManager {
    private const val MAX_TOKENS = 3
    private const val REGEN_MS = 10 * 60 * 1000L // 10 minutes

    /**
     * Recalculates skip tokens based on elapsed time since last regen,
     * updates DB, and returns current token count.
     */
    suspend fun refreshAndGetTokens(dao: PlayerDao): Int = withContext(Dispatchers.IO) {
        val profile = dao.getProfileOnce() ?: return@withContext 0
        val now = System.currentTimeMillis()
        val elapsed = now - profile.lastSkipRegenTime
        val tokensToAdd = (elapsed / REGEN_MS).toInt()

        if (tokensToAdd > 0 && profile.skipTokens < MAX_TOKENS) {
            val newTokens = minOf(MAX_TOKENS, profile.skipTokens + tokensToAdd)
            val newTime = profile.lastSkipRegenTime + tokensToAdd * REGEN_MS
            dao.updateSkips(newTokens, newTime)
            newTokens
        } else {
            profile.skipTokens
        }
    }

    /**
     * Consume one skip token. Returns true if successful.
     */
    suspend fun useSkip(dao: PlayerDao): Boolean = withContext(Dispatchers.IO) {
        val profile = dao.getProfileOnce() ?: return@withContext false
        val tokens = refreshAndGetTokens(dao)
        if (tokens <= 0) return@withContext false
        dao.updateSkips(tokens - 1, profile.lastSkipRegenTime)
        true
    }

    /** Returns milliseconds until next token regenerates. */
    suspend fun msUntilNextToken(dao: PlayerDao): Long = withContext(Dispatchers.IO) {
        val profile = dao.getProfileOnce() ?: return@withContext REGEN_MS
        if (profile.skipTokens >= MAX_TOKENS) return@withContext 0L
        val elapsed = System.currentTimeMillis() - profile.lastSkipRegenTime
        val remaining = REGEN_MS - (elapsed % REGEN_MS)
        remaining
    }
}
