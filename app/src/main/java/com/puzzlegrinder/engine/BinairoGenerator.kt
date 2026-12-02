package com.puzzlegrinder.engine

import com.puzzlegrinder.data.models.Rarity
import kotlin.random.Random

data class BinairoCell(val value: Int)  // 0, 1, or -1 (empty)

data class BinairoState(
    val size: Int,
    val solution: List<List<Int>>,   // full solved grid (0s and 1s)
    val given: List<List<Int>>,      // puzzle clues (-1 = empty, 0 or 1 = given)
    val rarity: Rarity,
    val seed: Long
)

object BinairoGenerator {

    fun generate(rarity: Rarity, seed: Long): BinairoState {
        val rng = Random(seed)
        val size = when (rarity) {
            Rarity.COMMON    -> 6
            Rarity.RARE      -> 8
            Rarity.EPIC      -> 10
            Rarity.LEGENDARY -> 12
        }

        // 1. Generate a valid complete solution
        val solution = generateSolution(size, rng)

        // 2. Remove cells until puzzle is minimal but still uniquely solvable
        val given = createPuzzle(solution, size, rng)

        return BinairoState(
            size     = size,
            solution = solution,
            given    = given,
            rarity   = rarity,
            seed     = seed
        )
    }

    // ── Step 1: Generate a valid complete grid ────────────────────────────────

    private fun generateSolution(size: Int, rng: Random): List<List<Int>> {
        repeat(1000) {
            val grid = Array(size) { IntArray(size) { -1 } }
            if (fillGrid(grid, size, 0, 0, rng)) {
                return grid.map { it.toList() }
            }
        }
        // Fallback — generate a known valid grid systematically
        return buildFallback(size)
    }

    private fun fillGrid(grid: Array<IntArray>, size: Int, row: Int, col: Int, rng: Random): Boolean {
        if (row == size) return isValidComplete(grid, size)

        val nextRow = if (col + 1 == size) row + 1 else row
        val nextCol = if (col + 1 == size) 0 else col + 1

        val values = if (rng.nextBoolean()) intArrayOf(0, 1) else intArrayOf(1, 0)
        for (v in values) {
            grid[row][col] = v
            if (isValidPartial(grid, size, row, col)) {
                if (fillGrid(grid, size, nextRow, nextCol, rng)) return true
            }
            grid[row][col] = -1
        }
        return false
    }

    // ── Step 2: Remove cells to create puzzle ─────────────────────────────────

    private fun createPuzzle(solution: List<List<Int>>, size: Int, rng: Random): List<List<Int>> {
        val given = solution.map { it.toMutableList() }.toMutableList()

        // How many cells to reveal based on size
        val totalCells = size * size
        val targetGiven = when (size) {
            6  -> totalCells / 3        // ~12 given
            8  -> totalCells / 3        // ~21 given
            10 -> totalCells / 4        // ~25 given
            else -> totalCells / 4      // ~36 given
        }

        // Shuffle cell positions and try removing each one
        val positions = (0 until size).flatMap { r -> (0 until size).map { c -> Pair(r, c) } }
            .shuffled(rng).toMutableList()

        var revealed = totalCells
        for ((r, c) in positions) {
            if (revealed <= targetGiven) break
            val backup = given[r][c]
            given[r][c] = -1
            if (hasUniqueSolution(given, solution, size)) {
                revealed--
            } else {
                given[r][c] = backup
            }
        }

        return given
    }

    // ── Uniqueness check ──────────────────────────────────────────────────────

    private fun hasUniqueSolution(given: List<MutableList<Int>>, solution: List<List<Int>>, size: Int): Boolean {
        val grid = given.map { it.toMutableList() }.toMutableList()
        var count = 0
        solve(grid, size, 0, 0) { count++ }
        return count == 1
    }

    private fun solve(
        grid: MutableList<MutableList<Int>>,
        size: Int,
        row: Int,
        col: Int,
        onSolution: () -> Unit
    ) {
        if (row == size) {
            onSolution()
            return
        }
        val nextRow = if (col + 1 == size) row + 1 else row
        val nextCol = if (col + 1 == size) 0 else col + 1

        if (grid[row][col] != -1) {
            solve(grid, size, nextRow, nextCol, onSolution)
            return
        }

        for (v in 0..1) {
            grid[row][col] = v
            if (isValidPartial(grid.map { it.toIntArray() }.toTypedArray(), size, row, col)) {
                solve(grid, size, nextRow, nextCol, onSolution)
            }
            grid[row][col] = -1
        }
    }

    // ── Validation helpers ────────────────────────────────────────────────────

    private fun isValidPartial(grid: Array<IntArray>, size: Int, row: Int, col: Int): Boolean {
        // Check no 3 in a row horizontally
        if (col >= 2 && grid[row][col] == grid[row][col-1] && grid[row][col] == grid[row][col-2]) return false
        // Check no 3 in a row vertically
        if (row >= 2 && grid[row][col] == grid[row-1][col] && grid[row][col] == grid[row-2][col]) return false

        // Check row balance (can't have more than size/2 of either)
        val rowVals = grid[row].filter { it >= 0 }
        if (rowVals.count { it == 0 } > size / 2) return false
        if (rowVals.count { it == 1 } > size / 2) return false

        // Check col balance
        val colVals = (0..row).map { grid[it][col] }.filter { it >= 0 }
        if (colVals.count { it == 0 } > size / 2) return false
        if (colVals.count { it == 1 } > size / 2) return false

        return true
    }

    private fun isValidComplete(grid: Array<IntArray>, size: Int): Boolean {
        val rows = mutableSetOf<String>()
        val cols = mutableSetOf<String>()

        for (i in 0 until size) {
            val row = grid[i].toList().joinToString("")
            val col = (0 until size).map { grid[it][i] }.joinToString("")

            // Check equal counts
            if (grid[i].count { it == 0 } != size / 2) return false
            if ((0 until size).count { grid[it][i] == 0 } != size / 2) return false

            // Check uniqueness
            if (!rows.add(row)) return false
            if (!cols.add(col)) return false
        }
        return true
    }

    private fun buildFallback(size: Int): List<List<Int>> {
        // Build a simple valid alternating pattern as absolute fallback
        return List(size) { r ->
            List(size) { c ->
                if (r % 2 == 0) c % 2 else (c + 1) % 2
            }
        }
    }
}