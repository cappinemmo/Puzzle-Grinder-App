package com.puzzlegrinder.ui.puzzle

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
import com.puzzlegrinder.data.models.CellState
import com.puzzlegrinder.data.models.NonogramPuzzle
import com.puzzlegrinder.data.models.Rarity
import com.puzzlegrinder.engine.ThemeManager
import com.puzzlegrinder.databinding.FragmentPuzzleBinding
import java.util.concurrent.TimeUnit

class PuzzleFragment : Fragment() {

    private var _binding: FragmentPuzzleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PuzzleViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPuzzleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.state.observe(viewLifecycleOwner) { state ->
            if (state.isLoading) {
                binding.loadingGroup.isVisible = true
                binding.puzzleGroup.isVisible = false
                return@observe
            }
            binding.loadingGroup.isVisible = false
            binding.puzzleGroup.isVisible = true

            val puzzle = state.puzzle ?: return@observe

            updateRarityBadge(puzzle.rarity)
            binding.tvPuzzleLabel.text = "${puzzle.rarity.displayName} Nonogram · ${puzzle.size}×${puzzle.size}"

            val min = state.elapsedMs / 60000
            val sec = (state.elapsedMs / 1000) % 60
            binding.tvPuzzleTimer.text = "%d:%02d".format(min, sec)

            updateSkipUI(state.skipTokens, state.msUntilNextSkip)
            buildGrid(puzzle, state.userGrid)

            binding.tvCheckMessage.isVisible = state.showCheckMessage
            binding.tvCheckMessage.text = state.checkMessage

            if (state.isSolved) {
                findNavController().navigate(R.id.action_puzzle_to_reward)
            }
        }

        binding.btnDone.setOnClickListener { viewModel.onDonePressed() }

        binding.btnSkip.setOnClickListener {
            val success = viewModel.skipPuzzle()
            if (!success) {
                // No free skips — offer to buy one for 50 gold
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("No skips left")
                    .setMessage("Purchase 1 skip for 50 gold?")
                    .setNegativeButton("No", null)
                    .setPositiveButton("Yes") { _, _ ->
                        viewModel.buyAndSkip(50) { result ->
                            if (result == "no_gold") {
                                Toast.makeText(requireContext(), "Not enough gold!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .show()
            }
        }

        binding.btnNextPuzzle.setOnClickListener {
            viewModel.loadNextPuzzle()
        }

        viewModel.startSkipTimer()
    }

    // ── Rarity badge ──────────────────────────────────────────────────────────

    private fun updateRarityBadge(rarity: Rarity) {
        binding.tvRarityBadge.text = rarity.displayName
        val (bg, fg) = when (rarity) {
            Rarity.COMMON    -> Pair(R.color.rarity_common_bg,    R.color.rarity_common_fg)
            Rarity.RARE      -> Pair(R.color.rarity_rare_bg,      R.color.rarity_rare_fg)
            Rarity.EPIC      -> Pair(R.color.rarity_epic_bg,      R.color.rarity_epic_fg)
            Rarity.LEGENDARY -> Pair(R.color.rarity_legendary_bg, R.color.rarity_legendary_fg)
        }
        binding.tvRarityBadge.backgroundTintList =
            ContextCompat.getColorStateList(requireContext(), bg)
        binding.tvRarityBadge.setTextColor(ContextCompat.getColor(requireContext(), fg))
    }

    // ── Skip UI ───────────────────────────────────────────────────────────────

    private fun updateSkipUI(tokens: Int, msUntilNext: Long) {
        binding.tvSkipTokens.text = "Skips: $tokens/3"
        if (tokens < 3 && msUntilNext > 0) {
            val min = TimeUnit.MILLISECONDS.toMinutes(msUntilNext)
            val sec = TimeUnit.MILLISECONDS.toSeconds(msUntilNext) % 60
            binding.tvSkipTimer.text = "Next in %02d:%02d".format(min, sec)
            binding.tvSkipTimer.isVisible = true
        } else {
            binding.tvSkipTimer.isVisible = false
        }
        // Skip button always enabled — if no tokens, shows purchase dialog instead
        binding.btnSkip.isEnabled = true
        binding.btnSkip.alpha = if (tokens > 0) 1f else 0.6f
    }

    // ── Grid builder ──────────────────────────────────────────────────────────

    private fun buildGrid(puzzle: NonogramPuzzle, userGrid: List<List<CellState>>) {
        val container = binding.gridContainer
        container.removeAllViews()
        container.setBackgroundColor(ThemeManager.gridBgColor())

        val size = puzzle.size
        val ctx = requireContext()

        val screenW = resources.displayMetrics.widthPixels
        val availW = screenW - dpToPx(32)
        val clueSpace = dpToPx(if (size <= 5) 40 else if (size <= 10) 48 else 56)
        val cellSize = ((availW - clueSpace) / size).coerceIn(dpToPx(14), dpToPx(40))
        val clueTextSize = if (size <= 7) 12f else if (size <= 10) 10f else 8f
        val maxClueLines = when (size) { 5 -> 3; 7 -> 4; 9 -> 5; else -> 7 }
        val clueHeaderHeight = dpToPx((clueTextSize * 1.6f * maxClueLines).toInt())

        val fillColor   = rarityFillColor(puzzle.rarity)
        val emptyColor  = ThemeManager.cellEmptyColor()
        val clueColor   = ThemeManager.clueTextColor()
        val clueBgColor = emptyColor

        val cardWrapper = androidx.cardview.widget.CardView(ctx).apply {
            radius = dpToPx(12).toFloat()
            cardElevation = 0f
            setCardBackgroundColor(ThemeManager.gridBgColor())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val table = TableLayout(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }

        container.gravity = Gravity.CENTER

        // Column clues row
        val clueRow = TableRow(ctx)
        clueRow.addView(View(ctx).apply {
            layoutParams = TableRow.LayoutParams(clueSpace, clueHeaderHeight)
            setBackgroundColor(clueBgColor)
        })
        for (c in 0 until size) {
            val clues = puzzle.colClues[c]
            val padding = "\n".repeat(maxClueLines - clues.size)
            val tv = TextView(ctx).apply {
                text = padding + clues.joinToString("\n")
                textSize = clueTextSize
                gravity = Gravity.CENTER_HORIZONTAL or Gravity.TOP
                includeFontPadding = false
                setTextColor(clueColor)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                layoutParams = TableRow.LayoutParams(cellSize, clueHeaderHeight)
                setBackgroundColor(clueBgColor)
            }
            clueRow.addView(tv)
        }
        table.addView(clueRow)

        // Puzzle rows
        for (r in 0 until size) {
            val tr = TableRow(ctx)

            val clues = puzzle.rowClues[r]
            val clueView = TextView(ctx).apply {
                text = clues.joinToString(" ")
                textSize = clueTextSize
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
                setTextColor(clueColor)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, 0, dpToPx(4), 0)
                layoutParams = TableRow.LayoutParams(clueSpace, cellSize)
                setBackgroundColor(clueBgColor)
            }
            tr.addView(clueView)

            for (c in 0 until size) {
                val cellState = userGrid[r][c]
                val cell = object : View(ctx) {
                    override fun onDraw(canvas: android.graphics.Canvas) {
                        super.onDraw(canvas)
                        if (cellState == CellState.MARKED) {
                            val paint = android.graphics.Paint().apply {
                                color = clueColor
                                strokeWidth = dpToPx(2).toFloat()
                                isAntiAlias = true
                                style = android.graphics.Paint.Style.STROKE
                            }
                            val margin = width * 0.25f
                            canvas.drawLine(margin, margin, width - margin, height - margin, paint)
                            canvas.drawLine(width - margin, margin, margin, height - margin, paint)
                        }
                    }
                }.apply {
                    layoutParams = TableRow.LayoutParams(cellSize - dpToPx(2), cellSize - dpToPx(2)).apply {
                        setMargins(dpToPx(1), dpToPx(1), dpToPx(1), dpToPx(1))
                    }
                    setBackgroundColor(when (cellState) {
                        CellState.FILLED -> fillColor
                        CellState.MARKED -> emptyColor
                        CellState.EMPTY  -> emptyColor
                    })
                    tag = Pair(r, c)
                    setOnClickListener { viewModel.toggleCell(r, c) }
                }
                tr.addView(cell)
            }
            table.addView(tr)
        }

        cardWrapper.addView(table)
        container.addView(cardWrapper)
    }

    private fun rarityFillColor(rarity: Rarity): Int =
        android.graphics.Color.parseColor(ThemeManager.rarityColor(rarity))

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}