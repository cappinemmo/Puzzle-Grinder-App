package com.puzzlegrinder

import android.app.Application
import com.puzzlegrinder.data.repository.GameRepository

class PuzzleGrinderApp : Application() {
    val repository by lazy { GameRepository(this) }
}
