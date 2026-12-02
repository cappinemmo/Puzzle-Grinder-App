package com.puzzlegrinder.ui.profile

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.puzzlegrinder.MainActivity
import com.puzzlegrinder.PuzzleGrinderApp
import com.puzzlegrinder.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repo = (requireActivity().application as PuzzleGrinderApp).repository

        repo.playerProfile.observe(viewLifecycleOwner) { p ->
            if (p == null) return@observe

            binding.tvDisplayName.text     = p.displayName
            binding.tvGold.text            = "${p.gold} gold"
            binding.tvTotalSolved.text     = p.totalSolved.toString()
            binding.tvLegendarySolved.text = p.legendarySolved.toString()

            // Rarity solved
            binding.tvCommonSolved.text    = p.commonSolved.toString()
            binding.tvRareSolved.text      = p.rareSolved.toString()
            binding.tvEpicSolved.text      = p.epicSolved.toString()
            binding.tvLegSolved.text       = p.legendarySolved.toString()

            // Rarity skipped
            binding.tvCommonSkipped.text   = p.commonSkipped.toString()
            binding.tvRareSkipped.text     = p.rareSkipped.toString()
            binding.tvEpicSkipped.text     = p.epicSkipped.toString()
            binding.tvLegSkipped.text      = p.legendarySkipped.toString()

            // Total gold earned
            binding.tvTotalGold.text       = "${p.totalGoldEarned}g"
        }

        binding.btnCheatGold.setOnClickListener {
            lifecycleScope.launch { repo.cheatGold() }
        }

        binding.btnReset.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Reset all progress?")
                .setMessage("This will clear all gold, stats, and purchases. Cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset") { _, _ ->
                    lifecycleScope.launch {
                        repo.resetProfile("Player")
                        (activity as? MainActivity)?.applyTheme("default")
                        // Navigate back to name selection
                        val intent = android.content.Intent(requireContext(), com.puzzlegrinder.ui.onboarding.OnboardingActivity::class.java)
                        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}