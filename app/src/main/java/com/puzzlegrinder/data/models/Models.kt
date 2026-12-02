package com.puzzlegrinder.data.models

enum class Rarity(
    val displayName: String,
    val weight: Float,
    val gridSize: Int,
    val goldMin: Int,
    val goldMax: Int,
    val colorKey: String
) {
    COMMON   ("Common",    0.50f, 5,  5,   15,  "common"),
    RARE     ("Rare",      0.30f, 7,  30,  60,  "rare"),
    EPIC     ("Epic",      0.15f, 10, 80,  150, "epic"),
    LEGENDARY("Legendary", 0.05f, 15, 250, 400, "legendary");

    companion object {
        fun roll(): Rarity {
            val r = Math.random().toFloat()
            var cumulative = 0f
            for (rarity in values()) {
                cumulative += rarity.weight
                if (r < cumulative) return rarity
            }
            return COMMON
        }
    }
}

enum class PuzzleType(val displayName: String, val shopCost: Int) {
    NONOGRAM  ("Nonogram",  0),       // free/default
    BINAIRO   ("Binairo",   300),     // purchasable
    SUDOKU    ("Sudoku",    500),
    KAKURO    ("Kakuro",    800),
    HITORI    ("Hitori",    800);
}

enum class CellState { EMPTY, FILLED, MARKED }

data class NonogramPuzzle(
    val seed: Long,
    val size: Int,
    val rarity: Rarity,
    val solution: List<List<Boolean>>,   // true = filled
    val rowClues: List<List<Int>>,
    val colClues: List<List<Int>>
)