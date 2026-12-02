package com.puzzlegrinder.engine

import android.app.Activity
import android.content.Context
import android.graphics.Color
import com.puzzlegrinder.R
import com.puzzlegrinder.data.models.Rarity

object ThemeManager {

    private const val PREFS_NAME = "theme_prefs"
    private const val KEY_THEME  = "active_theme"

    private val themeResMap = mapOf(
        "default"  to R.style.Theme_PuzzleGrinder,
        "dark"     to R.style.Theme_PuzzleGrinder_Dark,
        "ocean"    to R.style.Theme_PuzzleGrinder_Ocean,
        "forest"   to R.style.Theme_PuzzleGrinder_Forest,
        "candy"    to R.style.Theme_PuzzleGrinder_Candy,
        "midnight" to R.style.Theme_PuzzleGrinder_Midnight,
        "sunset"   to R.style.Theme_PuzzleGrinder_Sunset,
        "lavender" to R.style.Theme_PuzzleGrinder_Lavender
    )

    var currentTheme: ColorTheme = ThemeRegistry.colorThemes[0]
        private set

    // Call BEFORE setContentView in MainActivity
    fun applyThemeStyle(activity: Activity) {
        val key = getSavedThemeKey(activity)
        currentTheme = ThemeRegistry.getColorTheme(key)
        activity.setTheme(themeResMap[key] ?: R.style.Theme_PuzzleGrinder)
    }

    // Call when user picks a theme — saves and recreates
    fun setTheme(activity: Activity, themeKey: String) {
        saveThemeKey(activity, themeKey)
        currentTheme = ThemeRegistry.getColorTheme(themeKey)
        activity.recreate()
    }

    fun getSavedThemeKey(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME, "default") ?: "default"

    fun saveThemeKey(context: Context, key: String) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_THEME, key).apply()

    // ── Grid color helpers — called from PuzzleFragment ───────────────────────
    fun rarityColor(rarity: Rarity): String = when (rarity) {
        Rarity.COMMON    -> currentTheme.commonColor
        Rarity.RARE      -> currentTheme.rareColor
        Rarity.EPIC      -> currentTheme.epicColor
        Rarity.LEGENDARY -> currentTheme.legendaryColor
    }

    fun cellEmptyColor():    Int = Color.parseColor(currentTheme.cellEmpty)
    fun cellMarkedColor():   Int = Color.parseColor(currentTheme.cellMarked)
    fun backgroundColor():   Int = Color.parseColor(currentTheme.background)
    fun clueTextColor():     Int = Color.parseColor(currentTheme.clueTextColor)
    fun gridBgColor():       Int = Color.parseColor(currentTheme.gridBackground)
    fun textPrimaryColor():  Int = Color.parseColor(currentTheme.textPrimary)
    fun accentColor():       Int = Color.parseColor(currentTheme.accent)
}