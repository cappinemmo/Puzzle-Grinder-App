package com.puzzlegrinder.ui.binairo

import androidx.lifecycle.*
import androidx.lifecycle.viewModelScope
import com.puzzlegrinder.data.models.Rarity
import com.puzzlegrinder.engine.BinairoGenerator
import com.puzzlegrinder.engine.BinairoState
import kotlinx.coroutines.launch

data class BinairoGridState(
    val puzzle: BinairoState? = null,
    val userGrid: List<List<Int>> = emptyList(),
    val isLoading: Boolean = true,
    val isSolved: Boolean = false,
    val resultMessage: String = "",
    val showResult: Boolean = false
)

class BinairoViewModel : ViewModel() {

    private val _state = MutableLiveData(BinairoGridState())
    val state: LiveData<BinairoGridState> = _state

    private var loadedSeed = -1L

    fun loadPuzzle(rarity: Rarity, seed: Long) {
        if (seed == loadedSeed) return
        loadedSeed = seed
        _state.value = BinairoGridState(isLoading = true)
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val puzzle = BinairoGenerator.generate(rarity, seed)
            val userGrid = puzzle.given.map { it.toList() }
            _state.postValue(BinairoGridState(
                puzzle = puzzle,
                userGrid = userGrid,
                isLoading = false
            ))
        }
    }

    fun toggleCell(row: Int, col: Int) {
        val current = _state.value ?: return
        val puzzle = current.puzzle ?: return
        if (current.isSolved) return
        if (puzzle.given[row][col] != -1) return
        val grid = current.userGrid.map { it.toMutableList() }.toMutableList()
        grid[row][col] = when (grid[row][col]) { -1 -> 0; 0 -> 1; else -> -1 }
        _state.value = current.copy(userGrid = grid)
    }

    fun checkSolution() {
        val current = _state.value ?: return
        val puzzle = current.puzzle ?: return

        for (r in current.userGrid.indices)
            for (c in current.userGrid[r].indices)
                if (current.userGrid[r][c] == -1) {
                    _state.value = current.copy(resultMessage = "Fill all cells first!", showResult = true)
                    return
                }

        for (r in puzzle.solution.indices)
            for (c in puzzle.solution[r].indices)
                if (current.userGrid[r][c] != puzzle.solution[r][c]) {
                    _state.value = current.copy(resultMessage = "There are mistakes — keep trying!", showResult = true)
                    return
                }

        _state.value = current.copy(isSolved = true, showResult = false)
    }
}