package com.puzzlegrinder.ui.home

import android.os.Bundle
import android.view.*
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.puzzlegrinder.PuzzleGrinderApp
import com.puzzlegrinder.data.models.PuzzleType
import com.puzzlegrinder.databinding.DialogPuzzlePickerBinding

class PuzzlePickerDialog : BottomSheetDialogFragment() {

    private var _binding: DialogPuzzlePickerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogPuzzlePickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repo = (requireActivity().application as PuzzleGrinderApp).repository

        repo.playerProfile.observe(viewLifecycleOwner) { profile ->
            val unlocked = profile?.unlockedTypes?.split(",") ?: listOf("NONOGRAM")

            binding.btnNonogram.isEnabled = true
            binding.btnSudoku.isEnabled = "SUDOKU" in unlocked
            binding.btnKakuro.isEnabled = "KAKURO" in unlocked
            binding.btnHitori.isEnabled = "HITORI" in unlocked

            binding.tvSudokuStatus.text  = if ("SUDOKU" in unlocked) "Unlocked" else "${PuzzleType.SUDOKU.shopCost}g"
            binding.tvKakuroStatus.text  = if ("KAKURO" in unlocked) "Unlocked" else "${PuzzleType.KAKURO.shopCost}g"
            binding.tvHitoriStatus.text  = if ("HITORI" in unlocked) "Unlocked" else "${PuzzleType.HITORI.shopCost}g"
        }

        binding.btnNonogram.setOnClickListener { dismiss() }
        binding.btnSudoku.setOnClickListener { if (binding.btnSudoku.isEnabled) dismiss() }
        binding.btnKakuro.setOnClickListener { if (binding.btnKakuro.isEnabled) dismiss() }
        binding.btnHitori.setOnClickListener { if (binding.btnHitori.isEnabled) dismiss() }
        binding.btnClose.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
