package com.puzzlegrinder.ui.home

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.puzzlegrinder.MainActivity
import com.puzzlegrinder.PuzzleGrinderApp
import com.puzzlegrinder.databinding.FragmentHomeBinding
import com.puzzlegrinder.engine.ThemeManager
import com.puzzlegrinder.ui.puzzle.PuzzleViewModel
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val puzzleViewModel: PuzzleViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as PuzzleGrinderApp

        // Observe player profile for gold and stats
        app.repository.playerProfile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                binding.tvGold.text = "${profile.gold} gold"
                binding.tvTotalSolved.text = profile.totalSolved.toString()
                binding.tvLegendarySolved.text = profile.legendarySolved.toString()
                binding.tvDisplayName.text = profile.displayName
            }
        }


    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}