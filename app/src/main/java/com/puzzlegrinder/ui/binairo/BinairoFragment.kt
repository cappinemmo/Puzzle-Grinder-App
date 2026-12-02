package com.puzzlegrinder.ui.binairo

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.puzzlegrinder.R
import com.puzzlegrinder.data.models.Rarity
import com.puzzlegrinder.engine.BinairoGenerator
import com.puzzlegrinder.engine.ThemeManager
import com.puzzlegrinder.databinding.FragmentBinairoBinding
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class BinairoFragment : Fragment() {

    private var _binding: FragmentBinairoBinding? = null
    private val binding get() = _binding!!

    private var puzzle: com.puzzlegrinder.engine.BinairoState? = null
    private var userGrid: MutableList<MutableList<Int>> = mutableListOf() // -1=empty,0=zero,1=one
    private var isSolved = false
    private var startTimeMs = 0L

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBinairoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadNewPuzzle()

        binding.btnCheck.setOnClickListener { checkSolution() }
        binding.btnSkip.setOnClickListener { loadNewPuzzle() }
        binding.btnNext.setOnClickListener { loadNewPuzzle() }
    }

    private fun loadNewPuzzle() {
        isSolved = false
        binding.btnNext.isVisible = false
        binding.tvResult.isVisible = false

        val rarity = Rarity.roll()
        val seed = System.currentTimeMillis() + Random.nextLong(0, 100_000)
        puzzle = BinairoGenerator.generate(rarity, seed)
        startTimeMs = System.currentTimeMillis()

        val p = puzzle!!
        userGrid = p.given.map { it.toMutableList() }.toMutableList()

        updateRarityBadge(rarity)
        binding.tvPuzzleLabel.text = "${rarity.displayName} Binairo · ${p.size}×${p.size}"
        buildGrid()
    }

    private fun updateRarityBadge(rarity: Rarity) {
        binding.tvRarityBadge.text = rarity.displayName
        val (bg, fg) = when (rarity) {
            Rarity.COMMON    -> Pair(R.color.rarity_common_bg,    R.color.rarity_common_fg)
            Rarity.RARE      -> Pair(R.color.rarity_rare_bg,      R.color.rarity_rare_fg)
            Rarity.EPIC      -> Pair(R.color.rarity_epic_bg,      R.color.rarity_epic_fg)
            Rarity.LEGENDARY -> Pair(R.color.rarity_legendary_bg, R.color.rarity_legendary_fg)
        }
        binding.tvRarityBadge.backgroundTintList = ContextCompat.getColorStateList(requireContext(), bg)
        binding.tvRarityBadge.setTextColor(ContextCompat.getColor(requireContext(), fg))
    }

    private fun buildGrid() {
        val p = puzzle ?: return
        val container = binding.gridContainer
        container.removeAllViews()

        val ctx = requireContext()
        val size = p.size

        val screenW = resources.displayMetrics.widthPixels
        val cellSize = ((screenW - dpToPx(32)) / size).coerceIn(dpToPx(28), dpToPx(48))

        val emptyColor  = ThemeManager.cellEmptyColor()
        val zeroColor   = Color.parseColor(ThemeManager.currentTheme.rareColor)
        val oneColor    = Color.parseColor(ThemeManager.currentTheme.commonColor)
        val givenAlpha  = 255
        val userAlpha   = 200

        val table = TableLayout(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val cardWrapper = androidx.cardview.widget.CardView(ctx).apply {
            radius = dpToPx(12).toFloat()
            cardElevation = 0f
            setCardBackgroundColor(ThemeManager.gridBgColor())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        for (r in 0 until size) {
            val tr = TableRow(ctx)
            for (c in 0 until size) {
                val isGiven = p.given[r][c] != -1
                val cellVal = userGrid[r][c]

                val tv = TextView(ctx).apply {
                    layoutParams = TableRow.LayoutParams(cellSize - dpToPx(2), cellSize - dpToPx(2)).apply {
                        setMargins(dpToPx(1), dpToPx(1), dpToPx(1), dpToPx(1))
                    }
                    gravity = Gravity.CENTER
                    textSize = if (size <= 8) 18f else 14f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)

                    when (cellVal) {
                        0 -> {
                            text = "0"
                            setBackgroundColor(zeroColor)
                            setTextColor(Color.WHITE)
                            alpha = if (isGiven) 1f else 0.85f
                        }
                        1 -> {
                            text = "1"
                            setBackgroundColor(oneColor)
                            setTextColor(Color.WHITE)
                            alpha = if (isGiven) 1f else 0.85f
                        }
                        else -> {
                            text = ""
                            setBackgroundColor(emptyColor)
                            alpha = 1f
                        }
                    }

                    if (!isGiven && !isSolved) {
                        setOnClickListener {
                            userGrid[r][c] = when (userGrid[r][c]) {
                                -1 -> 0
                                0  -> 1
                                else -> -1
                            }
                            buildGrid()
                        }
                    }
                }
                tr.addView(tv)
            }
            table.addView(tr)
        }

        cardWrapper.addView(table)
        container.gravity = Gravity.CENTER
        container.addView(cardWrapper)
    }

    private fun checkSolution() {
        val p = puzzle ?: return

        // Check all cells filled
        for (r in p.given.indices) {
            for (c in p.given[r].indices) {
                if (userGrid[r][c] == -1) {
                    binding.tvResult.text = "Fill all cells first!"
                    binding.tvResult.isVisible = true
                    return
                }
            }
        }

        // Check against solution
        var correct = true
        for (r in p.solution.indices) {
            for (c in p.solution[r].indices) {
                if (userGrid[r][c] != p.solution[r][c]) {
                    correct = false
                    break
                }
            }
        }

        if (correct) {
            isSolved = true
            val solveTime = System.currentTimeMillis() - startTimeMs
            val min = solveTime / 60000
            val sec = (solveTime / 1000) % 60
            binding.tvResult.text = "✓ Solved in %d:%02d!".format(min, sec)
            binding.tvResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.rarity_common_fg))
            binding.tvResult.isVisible = true
            binding.btnNext.isVisible = true
            buildGrid()
        } else {
            binding.tvResult.text = "There are mistakes — keep trying!"
            binding.tvResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.skip_button_text))
            binding.tvResult.isVisible = true
        }
    }

    private fun dpToPx(dp: Int) = (dp * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}