package com.puzzlegrinder.ui.shop

import android.app.Application
import androidx.lifecycle.*
import com.puzzlegrinder.PuzzleGrinderApp
import com.puzzlegrinder.engine.ThemeRegistry
import kotlinx.coroutines.launch

class ShopViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as PuzzleGrinderApp).repository
    val playerProfile = repo.playerProfile

    fun purchaseColorTheme(key: String, cost: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repo.purchaseItem(key, cost)
            if (success) repo.setColorTheme(key)
            onResult(success)
        }
    }
    fun setActivePuzzleType(key: String) {
        viewModelScope.launch {
            repo.setActivePuzzleType(key) // saves to PlayerProfileEntity
        }
    }

    fun purchaseSkin(key: String, cost: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repo.purchaseItem(key, cost)
            if (success) repo.setSkin(key)
            onResult(success)
        }
    }

    fun purchasePuzzleType(typeKey: String, cost: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val paid = repo.spendGold(cost)
            if (paid) {
                repo.unlockPuzzleType(typeKey)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun applyColorTheme(key: String) {
        viewModelScope.launch { repo.setColorTheme(key) }
    }

    fun applySkin(key: String) {
        viewModelScope.launch { repo.setSkin(key) }
    }

    fun isPurchased(key: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch { callback(repo.isPurchased(key)) }
    }
}
