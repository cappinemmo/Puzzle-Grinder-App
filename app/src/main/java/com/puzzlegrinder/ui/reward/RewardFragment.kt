package com.puzzlegrinder.ui.reward

import android.os.Bundle
import android.view.*
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.puzzlegrinder.R
import com.puzzlegrinder.data.models.Rarity
import com.puzzlegrinder.databinding.FragmentRewardBinding
import com.puzzlegrinder.ui.puzzle.LootDrop
import com.puzzlegrinder.ui.puzzle.PuzzleViewModel

class RewardFragment : Fragment() {

    private var _binding: FragmentRewardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PuzzleViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRewardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val state = viewModel.state.value ?: return
        val puzzle = state.puzzle ?: return

        val headerColor = when (puzzle.rarity) {
            Rarity.COMMON    -> R.color.rarity_common_fg
            Rarity.RARE      -> R.color.rarity_rare_fg
            Rarity.EPIC      -> R.color.rarity_epic_fg
            Rarity.LEGENDARY -> R.color.rarity_legendary_fg
        }
        binding.tvSolvedLabel.setTextColor(resources.getColor(headerColor, null))

        binding.tvSolvedLabel.text = when (puzzle.rarity) {
            Rarity.LEGENDARY -> "★ LEGENDARY CLEAR! ★"
            Rarity.EPIC      -> "◆ Epic Clear!"
            Rarity.RARE      -> "Rare Clear!"
            Rarity.COMMON    -> "Puzzle Solved!"
        }

        binding.tvRarityName.text = "${puzzle.rarity.displayName} Nonogram · ${puzzle.size}×${puzzle.size}"
        binding.tvGoldEarned.text = "+${state.goldEarned}"

        val solveMin = state.solveTimeMs / 60000
        val solveSec = (state.solveTimeMs / 1000) % 60
        binding.tvSolveTime.text = "Solved in %d:%02d".format(solveMin, solveSec)

        if (state.lootDrop != null) {
            binding.lootDropCard.isVisible = true
            binding.tvLootDrop.text = state.lootDrop.displayText
        } else {
            binding.lootDropCard.isVisible = false
        }

        binding.btnNextPuzzle.setOnClickListener {
            viewModel.loadNextPuzzle()
            findNavController().navigate(R.id.action_reward_to_puzzle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}