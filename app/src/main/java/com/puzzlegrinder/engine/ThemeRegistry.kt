package com.puzzlegrinder.engine

data class ColorTheme(
    val key: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val background: String,      // app background
    val surface: String,         // card/surface color
    val textPrimary: String,     // main text
    val textSecondary: String,   // secondary text
    val accent: String,          // buttons, highlights
    val commonColor: String,     // filled cell - common
    val rareColor: String,       // filled cell - rare
    val epicColor: String,       // filled cell - epic
    val legendaryColor: String,  // filled cell - legendary
    val navBackground: String,
    val navActive: String,
    val cellEmpty: String,       // empty cell inside the grid
    val cellMarked: String,      // X marked cell
    val clueTextColor: String,   // row/col clue numbers
    val gridBackground: String   // area behind the grid cells
)

data class SkinTheme(
    val key: String,
    val displayName: String,
    val cost: Int,
    val description: String,
    val backgroundDrawableRes: Int,
    val fontKey: String,
    val cellStyleKey: String
)

object ThemeRegistry {

    val colorThemes = listOf(

        // ── Classic: white board, grey cells, dark numbers ────────────────────
        ColorTheme(
            key            = "default",
            displayName    = "Classic",
            cost           = 0,
            description    = "Clean light theme",
            background     = "#F4F3EE",
            surface        = "#FFFFFF",
            textPrimary    = "#1A1A2E",
            textSecondary  = "#888780",
            accent         = "#534AB7",
            commonColor    = "#3D7A0A",
            rareColor      = "#1565C0",
            epicColor      = "#534AB7",
            legendaryColor = "#BA7517",
            navBackground  = "#FFFFFF",
            navActive      = "#534AB7",
            cellEmpty      = "#E8E6E0",
            cellMarked     = "#C4C2BC",
            clueTextColor  = "#1A1A2E",
            gridBackground = "#D8D6D0"    // light grey border
        ),

        // ── Dark: near-black board, dark grey cells, light numbers ────────────
        ColorTheme(
            key            = "dark",
            displayName    = "Dark",
            cost           = 300,
            description    = "Dark theme",
            background     = "#1A1A26",
            surface        = "#1E1E28",
            textPrimary    = "#E8E4DC",
            textSecondary  = "#7A7888",
            accent         = "#8F87E8",
            commonColor    = "#5EA80E",
            rareColor      = "#4A9FE8",
            epicColor      = "#9F97F0",
            legendaryColor = "#F0A820",
            navBackground  = "#1E1E28",
            navActive      = "#8F87E8",
            cellEmpty      = "#2A2A38",   // dark blue-grey empty cells
            cellMarked     = "#3A3A4A",
            clueTextColor  = "#C8C4DC",   // soft lavender-white numbers
            gridBackground = "#1E1E2C"    // dark border around grid
        ),

        // ── Ocean: deep navy board, pale blue cells, teal numbers ─────────────
        ColorTheme(
            key            = "ocean",
            displayName    = "Ocean",
            cost           = 400,
            description    = "Deep blue ocean theme",
            background     = "#D8EEFF",
            surface        = "#E8F4FF",
            textPrimary    = "#0D2B3E",
            textSecondary  = "#4A7A96",
            accent         = "#0077B6",
            commonColor    = "#2E9E6B",
            rareColor      = "#0096C7",
            epicColor      = "#4361EE",
            legendaryColor = "#E07B00",
            navBackground  = "#E8F4FF",
            navActive      = "#0077B6",
            cellEmpty      = "#C0DCF0",   // pale blue empty cells
            cellMarked     = "#90BCDC",
            clueTextColor  = "#002A40",   // deep navy numbers
            gridBackground = "#3080AA"    // lighter ocean border
        ),

        // ── Forest: dark bark board, pale green cells, brown numbers ──────────
        ColorTheme(
            key            = "forest",
            displayName    = "Forest",
            cost           = 400,
            description    = "Earthy forest theme",
            background     = "#D8EECE",
            surface        = "#E8F4DC",
            textPrimary    = "#1A2C18",
            textSecondary  = "#5A7050",
            accent         = "#2D6A4F",
            commonColor    = "#52A829",
            rareColor      = "#2980B9",
            epicColor      = "#6A4FC2",
            legendaryColor = "#C8900A",
            navBackground  = "#E8F4DC",
            navActive      = "#2D6A4F",
            cellEmpty      = "#C4DFB0",   // very light green empty cells
            cellMarked     = "#A0C090",
            clueTextColor  = "#1A2800",   // very dark green numbers
            gridBackground = "#4A7A50"    // lighter forest green border
        ),

        // ── Candy: deep pink board, pale pink cells, dark rose numbers ────────
        ColorTheme(
            key            = "candy",
            displayName    = "Candy",
            cost           = 500,
            description    = "Sweet pink theme",
            background     = "#FAD8EC",
            surface        = "#FFF0F8",
            textPrimary    = "#2E0A1A",
            textSecondary  = "#A05070",
            accent         = "#D4186C",
            commonColor    = "#3DAA3D",
            rareColor      = "#2060CC",
            epicColor      = "#9B30CC",
            legendaryColor = "#E08000",
            navBackground  = "#FFF0F8",
            navActive      = "#D4186C",
            cellEmpty      = "#F8D8EC",   // blush pink empty cells
            cellMarked     = "#F0B0D0",
            clueTextColor  = "#4A0020",   // deep rose numbers
            gridBackground = "#C84080"    // lighter rose border
        ),

        // ── Midnight: pitch black board, navy cells, gold numbers ─────────────
        ColorTheme(
            key            = "midnight",
            displayName    = "Midnight",
            cost           = 600,
            description    = "Dark navy with gold",
            background     = "#0E1222",
            surface        = "#131726",
            textPrimary    = "#DDD8C8",
            textSecondary  = "#5E6680",
            accent         = "#C8A830",
            commonColor    = "#4A9E30",
            rareColor      = "#3880D0",
            epicColor      = "#8860CC",
            legendaryColor = "#D4A800",
            navBackground  = "#131726",
            navActive      = "#C8A830",
            cellEmpty      = "#151C30",   // deep navy empty cells
            cellMarked     = "#202840",
            clueTextColor  = "#C8A830",   // gold numbers
            gridBackground = "#141828"    // dark navy border
        ),

        // ── Sunset: warm amber board, cream cells, burnt orange numbers ───────
        ColorTheme(
            key            = "sunset",
            displayName    = "Sunset",
            cost           = 500,
            description    = "Warm sunset tones",
            background     = "#F0D8A8",
            surface        = "#FDF3E3",
            textPrimary    = "#2C1A08",
            textSecondary  = "#9A6840",
            accent         = "#C85A00",
            commonColor    = "#4A9A20",
            rareColor      = "#1A6FCC",
            epicColor      = "#8040BC",
            legendaryColor = "#D4600A",
            navBackground  = "#FDF3E3",
            navActive      = "#C85A00",
            cellEmpty      = "#F5E4C4",   // warm cream empty cells
            cellMarked     = "#E8CC98",
            clueTextColor  = "#3A1000",   // dark brown numbers
            gridBackground = "#C86820"    // lighter burnt orange border
        ),

        // ── Lavender: deep purple board, pale lilac cells, plum numbers ───────
        ColorTheme(
            key            = "lavender",
            displayName    = "Lavender",
            cost           = 400,
            description    = "Soft purple theme",
            background     = "#DDD0F8",
            surface        = "#F5F0FF",
            textPrimary    = "#1E1430",
            textSecondary  = "#7060A0",
            accent         = "#6040B0",
            commonColor    = "#3A9020",
            rareColor      = "#1A60C0",
            epicColor      = "#7050C8",
            legendaryColor = "#B07010",
            navBackground  = "#F5F0FF",
            navActive      = "#6040B0",
            cellEmpty      = "#DDD0F8",   // pale lilac empty cells
            cellMarked     = "#C0A8F0",
            clueTextColor  = "#1A0840",   // deep plum numbers
            gridBackground = "#6040A8"    // lighter purple border
        )
    )

    val skinThemes = listOf(
        SkinTheme("default", "Standard",    0,   "Clean square cells", 0, "default", "square"),
        SkinTheme("rounded", "Rounded",     350, "Soft rounded cells",  0, "default", "rounded"),
        SkinTheme("paper",   "Graph Paper", 500, "Pencil puzzle feel",  0, "default", "square"),
        SkinTheme("neon",    "Neon",        700, "Glowing neon cells",  0, "mono",    "rounded")
    )

    fun getColorTheme(key: String) = colorThemes.find { it.key == key } ?: colorThemes[0]
    fun getSkinTheme(key: String)  = skinThemes.find  { it.key == key } ?: skinThemes[0]
}