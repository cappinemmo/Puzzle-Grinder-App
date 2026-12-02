package com.puzzlegrinder.ui.puzzle

import android.app.Application
import android.os.CountDownTimer
import androidx.lifecycle.*
import com.puzzlegrinder.PuzzleGrinderApp
import com.puzzlegrinder.data.models.*
import com.puzzlegrinder.engine.NonogramGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.random.Random

data class PuzzleUiState(
    val puzzle: NonogramPuzzle? = null,
    val userGrid: List<List<CellState>> = emptyList(),
    val isLoading: Boolean = true,
    val checkMessage: String = "",
    val showCheckMessage: Boolean = false,
    val isSolved: Boolean = false,
    val skipTokens: Int = 3,
    val msUntilNextSkip: Long = 0L,
    val goldEarned: Int = 0,
    val lootDrop: LootDrop? = null,
    val solveTimeMs: Long = 0L,
    val elapsedMs: Long = 0L
)

enum class LootDrop(val displayText: String) {
    GOLD_BUNDLE("Gold Bundle — +500 bonus gold!"),
    FREE_PUZZLE("Free Puzzle — next puzzle skip free!"),
    FREEPLAY("Freeplay Unlocked — unlimited skips for 1 hour!")
}

class PuzzleViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as PuzzleGrinderApp).repository

    private val _state = MutableLiveData(PuzzleUiState())
    val state: LiveData<PuzzleUiState> = _state

    private var puzzleStartTime = 0L
    private var pendingFreePuzzle = false

    init {
        loadNextPuzzle()
    }

    fun loadNextPuzzle(rarity: Rarity? = null) {
        _state.value = _state.value?.copy(
            isLoading = true, checkMessage = "",
            showCheckMessage = false, isSolved = false,
            goldEarned = 0, lootDrop = null
        )
        viewModelScope.launch(Dispatchers.Default) {
            val tokens = repo.refreshSkips()
            val msNext = repo.msUntilNextSkip()

            val rolledRarity = rarity ?: Rarity.roll()
            val seed = System.currentTimeMillis() + Random.nextLong(0, 100_000)
            val puzzle = NonogramGenerator.generate(rolledRarity, seed)

            val emptyGrid = List(puzzle.size) { List(puzzle.size) { CellState.EMPTY } }
            puzzleStartTime = System.currentTimeMillis()

            _state.postValue(
                _state.value?.copy(
                    puzzle = puzzle,
                    userGrid = emptyGrid,
                    isLoading = false,
                    skipTokens = tokens,
                    msUntilNextSkip = msNext,
                    elapsedMs = 0L
                )
            )
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                startPuzzleTimer()
            }
        }
    }

    // ── Cell interaction ──────────────────────────────────────────────────────

    fun toggleCell(row: Int, col: Int) {
        val current = _state.value ?: return
        if (current.isSolved || current.puzzle == null) return

        val grid = current.userGrid.map { it.toMutableList() }.toMutableList()
        grid[row][col] = when (grid[row][col]) {
            CellState.EMPTY  -> CellState.FILLED
            CellState.FILLED -> CellState.MARKED
            CellState.MARKED -> CellState.EMPTY
        }

        _state.value = current.copy(userGrid = grid, showCheckMessage = false)
        checkAutoComplete(grid, current.puzzle)
    }

    private fun checkAutoComplete(grid: List<List<CellState>>, puzzle: NonogramPuzzle) {
        for (r in 0 until puzzle.size) {
            for (c in 0 until puzzle.size) {
                if ((grid[r][c] == CellState.FILLED) != puzzle.solution[r][c]) return
            }
        }
        triggerSolve(puzzle)
    }

    // ── Done button ───────────────────────────────────────────────────────────

    fun onDonePressed() {
        val current = _state.value ?: return
        val puzzle = current.puzzle ?: return
        if (current.isSolved) return

        val userFilled = current.userGrid.map { row -> row.map { it == CellState.FILLED } }

        var wrongCells = 0
        var missingFills = 0
        for (r in 0 until puzzle.size) {
            for (c in 0 until puzzle.size) {
                val u = userFilled[r][c]
                val s = puzzle.solution[r][c]
                if (u && !s) wrongCells++
                if (!u && s) missingFills++
            }
        }

        when {
            wrongCells > 0 -> _state.value = current.copy(
                checkMessage = "There are mistakes in the puzzle solution.",
                showCheckMessage = true
            )
            missingFills > 0 -> _state.value = current.copy(
                checkMessage = "So Far So Good. $missingFills to go.",
                showCheckMessage = true
            )
            else -> triggerSolve(puzzle)
        }
    }

    private fun triggerSolve(puzzle: NonogramPuzzle) {
        val solveTime = System.currentTimeMillis() - puzzleStartTime
        val goldBase = (puzzle.rarity.goldMin..puzzle.rarity.goldMax).random()

        var lootDrop: LootDrop? = null
        var bonusGold = 0

        if (puzzle.rarity == Rarity.LEGENDARY) {
            lootDrop = when ((0..99).random()) {
                in 0..54  -> LootDrop.GOLD_BUNDLE
                in 55..84 -> LootDrop.FREE_PUZZLE
                else      -> LootDrop.FREEPLAY
            }
            if (lootDrop == LootDrop.GOLD_BUNDLE) bonusGold = 500
            if (lootDrop == LootDrop.FREE_PUZZLE) pendingFreePuzzle = true
        }

        val totalGold = goldBase + bonusGold

        viewModelScope.launch {
            repo.recordSolve(
                seed = puzzle.seed,
                rarity = puzzle.rarity,
                puzzleType = "NONOGRAM",
                goldEarned = totalGold,
                solveTimeMs = solveTime
            )
            if (lootDrop == LootDrop.GOLD_BUNDLE) repo.addGold(500)
        }

        puzzleTimer?.cancel()
        _state.value = _state.value?.copy(
            isSolved = true,
            goldEarned = totalGold,
            lootDrop = lootDrop,
            solveTimeMs = solveTime,
            showCheckMessage = false
        )
    }

    // ── Skip ──────────────────────────────────────────────────────────────────

    fun skipPuzzle(): Boolean {
        val tokens = _state.value?.skipTokens ?: 0
        if (tokens <= 0) return false
        val currentRarity = _state.value?.puzzle?.rarity
        viewModelScope.launch {
            val used = repo.useSkip()
            if (used) {
                currentRarity?.let { repo.recordSkip(it) }
                loadNextPuzzle()
            }
        }
        return true
    }

    // ── Buy and skip with gold ────────────────────────────────────────────────

    fun buyAndSkip(cost: Int, onResult: (String) -> Unit) {
        val currentRarity = _state.value?.puzzle?.rarity ?: Rarity.COMMON
        viewModelScope.launch {
            val profile = repo.getProfileOnce()
            if ((profile?.gold ?: 0) < cost) {
                onResult("no_gold")
                return@launch
            }
            repo.spendGold(cost)
            repo.recordSkip(currentRarity)
            loadNextPuzzle()
            onResult("ok")
        }
    }

    fun hasPendingFreePuzzle(): Boolean {
        val has = pendingFreePuzzle
        pendingFreePuzzle = false
        return has
    }

    // ── Cheat ─────────────────────────────────────────────────────────────────

    fun cheatGold() {
        viewModelScope.launch { repo.cheatGold() }
    }

    // ── Timers ────────────────────────────────────────────────────────────────

    private var puzzleTimer: CountDownTimer? = null
    private var skipTimer: CountDownTimer? = null

    private fun startPuzzleTimer() {
        puzzleTimer?.cancel()
        puzzleTimer = object : CountDownTimer(Long.MAX_VALUE, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val elapsed = System.currentTimeMillis() - puzzleStartTime
                _state.value = _state.value?.copy(elapsedMs = elapsed)
            }
            override fun onFinish() {}
        }.start()
    }

    fun startSkipTimer() {
        skipTimer?.cancel()
        viewModelScope.launch {
            val ms = repo.msUntilNextSkip()
            skipTimer = object : CountDownTimer(ms, 1000L) {
                override fun onTick(millisUntilFinished: Long) {
                    _state.value = _state.value?.copy(msUntilNextSkip = millisUntilFinished)
                }
                override fun onFinish() {
                    viewModelScope.launch {
                        val tokens = repo.refreshSkips()
                        _state.value = _state.value?.copy(skipTokens = tokens, msUntilNextSkip = 0)
                    }
                }
            }.start()
        }
    }

    override fun onCleared() {
        super.onCleared()
        puzzleTimer?.cancel()
        skipTimer?.cancel()
    }
}