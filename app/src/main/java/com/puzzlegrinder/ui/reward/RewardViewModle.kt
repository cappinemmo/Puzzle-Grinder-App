package com.puzzlegrinder.ui.reward

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.puzzlegrinder.data.models.Rarity
import com.puzzlegrinder.ui.puzzle.LootDrop

data class RewardData(
    val rarity: Rarity,
    val puzzleLabel: String,
    val goldEarned: Int,
    val solveTimeMs: Long,
    val lootDrop: LootDrop? = null
)

class RewardViewModel : ViewModel() {
    val rewardData = MutableLiveData<RewardData>()
}