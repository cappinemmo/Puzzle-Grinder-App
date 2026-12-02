package com.puzzlegrinder.ui.shop

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.puzzlegrinder.MainActivity
import com.puzzlegrinder.R
import com.puzzlegrinder.databinding.FragmentShopBinding
import com.puzzlegrinder.engine.ThemeRegistry

class ShopFragment : Fragment() {

    private var _binding: FragmentShopBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ShopViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentShopBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.playerProfile.observe(viewLifecycleOwner) { profile ->
            binding.tvGoldAmount.text = "${profile?.gold ?: 0} gold"
            val purchased = profile?.purchasedItems?.split(",") ?: emptyList()

            // ── Themes ────────────────────────────────────────────────────────
            val themeItems = ThemeRegistry.colorThemes.map { theme ->
                ShopItem(
                    key         = theme.key,
                    name        = theme.displayName,
                    description = theme.description,
                    cost        = theme.cost,
                    isPurchased = theme.key == "default" || theme.key in purchased,
                    accentHex   = theme.accent,
                    category    = "COLOR"
                )
            }

            binding.rvColorThemes.apply {
                layoutManager = GridLayoutManager(context, 2)
                adapter = ShopItemAdapter(
                    items = themeItems,
                    onBuy = { item ->
                        viewModel.purchaseColorTheme(item.key, item.cost) { success ->
                            activity?.runOnUiThread {
                                if (success) {
                                    (activity as? MainActivity)?.applyTheme(item.key)
                                    Toast.makeText(requireContext(), "${item.name} unlocked!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(requireContext(), "Not enough gold!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    onApply = { item ->
                        viewModel.applyColorTheme(item.key)
                        (activity as? MainActivity)?.applyTheme(item.key)
                        Toast.makeText(requireContext(), "${item.name} applied!", Toast.LENGTH_SHORT).show()
                    }
                )
                isNestedScrollingEnabled = false
            }

            // ── Puzzle types ──────────────────────────────────────────────────
            val puzzleItems = listOf(
                ShopItem("NONOGRAM", "Nonogram", "Classic logic puzzles",       0,   true,                                          "#AAAAAA", "PUZZLE"),
                ShopItem("BINAIRO",  "Binairo",  "Binary logic puzzles",        300, "BINAIRO" in (profile?.unlockedTypes ?: ""), "#7F77DD", "PUZZLE"),
                ShopItem("SUDOKU",   "Sudoku",   "Classic number grid puzzles", 500, "SUDOKU"  in (profile?.unlockedTypes ?: ""), "#378ADD", "PUZZLE"),
                ShopItem("KAKURO",   "Kakuro",   "Crossword-style sum puzzles", 800, "KAKURO"  in (profile?.unlockedTypes ?: ""), "#D4537E", "PUZZLE"),
                ShopItem("HITORI",   "Hitori",   "Shading logic puzzles",       800, "HITORI"  in (profile?.unlockedTypes ?: ""), "#1D9E75", "PUZZLE"),
            )

            binding.rvPuzzleTypes.apply {
                layoutManager = GridLayoutManager(context, 2)
                adapter = ShopItemAdapter(
                    items = puzzleItems,
                    onBuy = { item ->
                        viewModel.purchasePuzzleType(item.key, item.cost) { success ->
                            activity?.runOnUiThread {
                                if (success) {
                                    Toast.makeText(requireContext(), "${item.name} unlocked! Tap Apply to use it.", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(requireContext(), "Not enough gold!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    onApply = { item ->
                        when (item.key) {
                            "NONOGRAM", "BINAIRO" -> {
                                viewModel.setActivePuzzleType(item.key)
                                Toast.makeText(requireContext(), "${item.name} selected!", Toast.LENGTH_SHORT).show()
                                (requireActivity() as MainActivity).switchToTab(R.id.puzzleFragment)
                            }
                            else -> Toast.makeText(requireContext(), "${item.name} — coming soon!", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                isNestedScrollingEnabled = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}