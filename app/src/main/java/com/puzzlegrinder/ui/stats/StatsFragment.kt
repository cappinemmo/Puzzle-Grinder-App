package com.puzzlegrinder.ui.stats

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import com.puzzlegrinder.PuzzleGrinderApp
import com.puzzlegrinder.databinding.FragmentStatsBinding

class StatsFragment : Fragment() {

    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repo = (requireActivity().application as PuzzleGrinderApp).repository

        repo.playerProfile.observe(viewLifecycleOwner) { p ->
            if (p == null) return@observe

            // Overview
            binding.tvTotalSolved.text     = p.totalSolved.toString()
            binding.tvTotalGoldEarned.text = "${p.totalGoldEarned}g"
            binding.tvCurrentGold.text     = "${p.gold}g"

            // Solved per rarity
            binding.tvCommonSolved.text    = p.commonSolved.toString()
            binding.tvRareSolved.text      = p.rareSolved.toString()
            binding.tvEpicSolved.text      = p.epicSolved.toString()
            binding.tvLegendarySolved.text = p.legendarySolved.toString()

            // Skipped per rarity
            binding.tvCommonSkipped.text    = p.commonSkipped.toString()
            binding.tvRareSkipped.text      = p.rareSkipped.toString()
            binding.tvEpicSkipped.text      = p.epicSkipped.toString()
            binding.tvLegendarySkipped.text = p.legendarySkipped.toString()

            // Fastest times
            binding.tvFastestCommon.text    = formatTime(p.fastestCommonMs)
            binding.tvFastestRare.text      = formatTime(p.fastestRareMs)
            binding.tvFastestEpic.text      = formatTime(p.fastestEpicMs)
            binding.tvFastestLegendary.text = formatTime(p.fastestLegendaryMs)
        }
    }

    private fun formatTime(ms: Long): String {
        if (ms == Long.MAX_VALUE) return "--:--"
        val min = ms / 60000
        val sec = (ms / 1000) % 60
        return "%d:%02d".format(min, sec)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}