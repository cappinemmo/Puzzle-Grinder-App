package com.puzzlegrinder.engine

import com.puzzlegrinder.data.models.NonogramPuzzle
import com.puzzlegrinder.data.models.Rarity
import kotlin.random.Random
import android.util.Log

object NonogramGenerator {

    // How filled each rarity's grid should be (roughly)
    private val DENSITY = mapOf(
        Rarity.COMMON    to 0.55f,
        Rarity.RARE      to 0.55f,
        Rarity.EPIC      to 0.55f,
        Rarity.LEGENDARY to 0.55f
    )

    // -------------------------------------------------------------------------
    // PUBLIC: Generate a puzzle with exactly one solution.
    // Tries up to 200 different seeds before giving up.
    // -------------------------------------------------------------------------
    fun generate(rarity: Rarity, baseSeed: Long = System.currentTimeMillis()): NonogramPuzzle {
        var seed = baseSeed
        repeat(200) {
            val puzzle = tryBuildPuzzle(rarity, seed)
            if (puzzle != null) return puzzle
            seed++
        }
        Log.d("GENERATE", "fall back generation")
        return buildFallback(rarity, seed)
    }

    // -------------------------------------------------------------------------
    // STEP 1: Build a random filled grid
    // STEP 2: Compute clues directly from that grid  <-- clues are ALWAYS correct
    // STEP 3: Verify the clues have exactly ONE solution
    // -------------------------------------------------------------------------
    private fun tryBuildPuzzle(rarity: Rarity, seed: Long): NonogramPuzzle? {
        val size    = rarity.gridSize
        val density = DENSITY[rarity] ?: 0.5f
        val rng     = Random(seed)

        val solution = buildGrid(size, density, rng)

        // Clues are computed from the solution — they are guaranteed to match it
        val rowClues = (0 until size).map { r -> getRunLengths(solution[r]) }
        val colClues = (0 until size).map { c ->
            getRunLengths(List(size) { r -> solution[r][c] })
        }
        Log.d("NONOGRAM", "=== NEW PUZZLE size=$size ===")
        Log.d("NONOGRAM", "Solution:")
        solution.forEach { row ->
            Log.d("NONOGRAM", row.map { if (it) "█" else "." }.joinToString(""))
        }
        Log.d("NONOGRAM", "Row clues: $rowClues")
        Log.d("NONOGRAM", "Col clues: $colClues")

        // We only keep puzzles where the clues lead to exactly one solution
        if (!hasUniqueSolution(size, rowClues, colClues)) return null

        return NonogramPuzzle(
            seed     = seed,
            size     = size,
            rarity   = rarity,
            solution = solution,
            rowClues = rowClues,
            colClues = colClues
        )
    }

    // -------------------------------------------------------------------------
    // Build a random boolean grid.
    // Forces at least one filled cell per row and column so no clue is trivially [0].
    // -------------------------------------------------------------------------
    private fun buildGrid(size: Int, density: Float, rng: Random): List<List<Boolean>> {
        val grid = Array(size) { BooleanArray(size) { rng.nextFloat() < density } }

        for (r in 0 until size) {
            if (grid[r].none { it }) grid[r][rng.nextInt(size)] = true
        }
        for (c in 0 until size) {
            if ((0 until size).none { grid[it][c] }) grid[rng.nextInt(size)][c] = true
        }

        return grid.map { it.toList() }
    }

    // -------------------------------------------------------------------------
    // Convert a row or column into its nonogram clue numbers.
    // Example: [T, T, F, T, F] → [2, 1]
    //          [F, F, F, F, F] → [0]
    // -------------------------------------------------------------------------
    private fun getRunLengths(line: List<Boolean>): List<Int> {
        val runs = mutableListOf<Int>()
        var count = 0
        for (cell in line) {
            if (cell) {
                count++
            } else {
                if (count > 0) { runs.add(count); count = 0 }
            }
        }
        if (count > 0) runs.add(count)
        return if (runs.isEmpty()) listOf(0) else runs
    }

    // -------------------------------------------------------------------------
    // UNIQUENESS CHECK
    // Solves the puzzle from scratch using only the clues.
    // Returns true only if exactly one solution exists.
    // Stops as soon as a second solution is found (early exit).
    // -------------------------------------------------------------------------
    private fun hasUniqueSolution(
        size: Int,
        rowClues: List<List<Int>>,
        colClues: List<List<Int>>
    ): Boolean {
        // -1 = unknown, 0 = empty, 1 = filled
        val grid = Array(size) { IntArray(size) { -1 } }

        // Fill in cells we can deduce with logic alone (no guessing)
        applyLogic(grid, size, rowClues, colClues)

        // Count solutions via backtracking — stop at 2
        var count = 0

        fun backtrack(pos: Int) {
            if (count >= 2) return
            if (pos == size * size) {
                if (gridMatchesClues(grid, size, rowClues, colClues)) count++
                return
            }

            val r = pos / size
            val c = pos % size

            // Cell already decided by logic — move on
            if (grid[r][c] != -1) { backtrack(pos + 1); return }

            // Try filled then empty
            for (value in intArrayOf(1, 0)) {
                grid[r][c] = value
                if (stillPossible(grid, r, c, size, rowClues, colClues)) {
                    backtrack(pos + 1)
                }
                if (count >= 2) { grid[r][c] = -1; return }
            }
            grid[r][c] = -1
        }

        backtrack(0)
        return count == 1
    }

    // -------------------------------------------------------------------------
    // LOGIC PASS
    // For each row/column, find cells that MUST be filled or empty given the clues.
    // Repeats until nothing new can be deduced.
    // -------------------------------------------------------------------------
    private fun applyLogic(
        grid: Array<IntArray>,
        size: Int,
        rowClues: List<List<Int>>,
        colClues: List<List<Int>>
    ) {
        repeat(20) {
            var changed = false

            for (r in 0 until size) {
                val deduced = deduceLine(IntArray(size) { grid[r][it] }, rowClues[r])
                for (c in 0 until size) {
                    if (grid[r][c] == -1 && deduced[c] != -1) {
                        grid[r][c] = deduced[c]; changed = true
                    }
                }
            }

            for (c in 0 until size) {
                val deduced = deduceLine(IntArray(size) { grid[it][c] }, colClues[c])
                for (r in 0 until size) {
                    if (grid[r][c] == -1 && deduced[r] != -1) {
                        grid[r][c] = deduced[r]; changed = true
                    }
                }
            }

            if (!changed) return // nothing new found — stop early
        }
    }

    // -------------------------------------------------------------------------
    // DEDUCE A SINGLE LINE
    // Find every possible way to place the clues in this line.
    // Any cell that has the same value in ALL arrangements is definitely that value.
    // Returns: -1 = unknown, 0 = must be empty, 1 = must be filled
    // -------------------------------------------------------------------------
    private fun deduceLine(line: IntArray, clues: List<Int>): IntArray {
        val size = line.size
        val validArrangements = mutableListOf<IntArray>()

        fun tryPlace(clueIndex: Int, startPos: Int, current: IntArray) {
            if (validArrangements.size > 600) return // safety cap

            if (clueIndex == clues.size) {
                // No more clues — mark remaining cells as empty
                val arr = current.copyOf()
                for (i in startPos until size) arr[i] = 0

                // Only keep if consistent with already-known cells
                val ok = (0 until size).all { i -> line[i] == -1 || line[i] == arr[i] }
                if (ok) validArrangements.add(arr)
                return
            }

            val clueLen = clues[clueIndex]

            // Minimum space needed for all clues after this one (each needs its length + 1 gap)
            val spaceAfter = clues.drop(clueIndex + 1).sumOf { it + 1 }

            // Last possible starting position for this clue
            val lastStart = size - clueLen - spaceAfter

            for (pos in startPos..lastStart) {
                // The gap BEFORE the clue (startPos..pos-1) must have no known-filled cells
                // If we find one, no later position can fix it either — break
                if ((startPos until pos).any { line[it] == 1 }) break

                // The clue BLOCK (pos..pos+clueLen-1) must have no known-empty cells
                if ((pos until pos + clueLen).any { line[it] == 0 }) continue

                // The cell RIGHT AFTER the block must not be known-filled (would extend the run)
                val afterBlock = pos + clueLen
                if (afterBlock < size && line[afterBlock] == 1) continue

                // This placement is valid — write it and recurse
                val arr = current.copyOf()
                for (i in startPos until pos)         arr[i] = 0  // gap before = empty
                for (i in pos until pos + clueLen)    arr[i] = 1  // clue block = filled
                if (afterBlock < size)                arr[afterBlock] = 0  // separator after

                tryPlace(clueIndex + 1, afterBlock + 1, arr)
            }
        }

        tryPlace(0, 0, IntArray(size) { -1 })

        if (validArrangements.isEmpty()) return IntArray(size) { -1 }

        // Cell is fixed only when every valid arrangement agrees on its value
        return IntArray(size) { col ->
            val values = validArrangements.map { it[col] }.toSet()
            if (values.size == 1) values.first() else -1
        }
    }

    // -------------------------------------------------------------------------
    // QUICK CHECK during backtracking
    // After placing grid[r][c], is that row/column still satisfiable?
    // -------------------------------------------------------------------------
    private fun stillPossible(
        grid: Array<IntArray>,
        r: Int, c: Int,
        size: Int,
        rowClues: List<List<Int>>,
        colClues: List<List<Int>>
    ): Boolean {
        // Check row
        val rowLine = grid[r]
        if (rowLine.none { it == -1 }) {
            if (getRunLengths(rowLine.map { it == 1 }) != rowClues[r]) return false
        } else {
            if (!lineCouldMatch(rowLine, rowClues[r])) return false
        }

        // Check column
        val colLine = IntArray(size) { grid[it][c] }
        if (colLine.none { it == -1 }) {
            if (getRunLengths(colLine.map { it == 1 }) != colClues[c]) return false
        } else {
            if (!lineCouldMatch(colLine, colClues[c])) return false
        }

        return true
    }

    // -------------------------------------------------------------------------
    // Quick sanity check: can a partially-filled line still match the clues?
    // Not a full solve — just catches obvious failures fast.
    // -------------------------------------------------------------------------
    private fun lineCouldMatch(line: IntArray, clues: List<Int>): Boolean {
        val runs = mutableListOf<Int>()
        var current = 0
        var hasUnknown = false

        for (cell in line) {
            when (cell) {
                1    -> current++
                0    -> { if (current > 0) { runs.add(current); current = 0 } }
                else -> { if (current > 0) { runs.add(current); current = 0 }; hasUnknown = true }
            }
        }
        if (current > 0) runs.add(current)

        if (runs.size > clues.size) return false
        for (i in runs.indices) {
            if (runs[i] > clues[i]) return false
            if (!hasUnknown && runs[i] != clues[i]) return false
        }
        return true
    }

    // -------------------------------------------------------------------------
    // Final check: does a fully-filled grid satisfy all clues?
    // -------------------------------------------------------------------------
    private fun gridMatchesClues(
        grid: Array<IntArray>,
        size: Int,
        rowClues: List<List<Int>>,
        colClues: List<List<Int>>
    ): Boolean {
        for (r in 0 until size) {
            if (getRunLengths(grid[r].map { it == 1 }) != rowClues[r]) return false
        }
        for (c in 0 until size) {
            if (getRunLengths((0 until size).map { grid[it][c] == 1 }) != colClues[c]) return false
        }
        return true
    }

    // -------------------------------------------------------------------------
    // Fallback puzzle (checkerboard) if generation truly fails after 200 tries
    // -------------------------------------------------------------------------
    private fun buildFallback(rarity: Rarity, seed: Long): NonogramPuzzle {
        val size     = rarity.gridSize
        val solution = List(size) { r -> List(size) { c -> (r + c) % 2 == 0 } }
        val rowClues = (0 until size).map { r -> getRunLengths(solution[r]) }
        val colClues = (0 until size).map { c -> getRunLengths(List(size) { r -> solution[r][c] }) }
        return NonogramPuzzle(seed, size, rarity, solution, rowClues, colClues)
    }
}