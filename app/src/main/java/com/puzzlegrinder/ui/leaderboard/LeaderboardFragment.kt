package com.puzzlegrinder.ui.leaderboard

import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.puzzlegrinder.PuzzleGrinderApp
import com.puzzlegrinder.R
import com.puzzlegrinder.data.db.LeaderboardEntity
import com.puzzlegrinder.databinding.FragmentLeaderboardBinding

class LeaderboardFragment : Fragment() {

    private var _binding: FragmentLeaderboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLeaderboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val repo = (requireActivity().application as PuzzleGrinderApp).repository

        var playerName = ""
        repo.playerProfile.observe(viewLifecycleOwner) { profile ->
            playerName = profile?.displayName ?: ""
        }

        repo.leaderboard.observe(viewLifecycleOwner) { entries ->
            val adapter = LeaderboardAdapter(entries, playerName)
            binding.rvLeaderboard.layoutManager = LinearLayoutManager(requireContext())
            binding.rvLeaderboard.adapter = adapter

            // Find player rank
            val rank = entries.indexOfFirst { it.displayName == playerName }
            if (rank >= 0) {
                binding.tvYourRank.text = "Your rank: #${rank + 1}"
            } else {
                binding.tvYourRank.text = "Complete puzzles to rank up!"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class LeaderboardAdapter(
    private val entries: List<LeaderboardEntity>,
    private val playerName: String
) : RecyclerView.Adapter<LeaderboardAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvRank:    TextView = view.findViewById(R.id.tvRank)
        val tvName:    TextView = view.findViewById(R.id.tvPlayerName)
        val tvScore:   TextView = view.findViewById(R.id.tvScore)
        val tvLeg:     TextView = view.findViewById(R.id.tvLegendary)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_leaderboard, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val entry = entries[position]
        val rank = position + 1
        holder.tvRank.text = when (rank) {
            1 -> "🥇"
            2 -> "🥈"
            3 -> "🥉"
            else -> "#$rank"
        }
        holder.tvName.text = if (entry.displayName == playerName) "${entry.displayName} (you)" else entry.displayName
        holder.tvScore.text = "${entry.totalSolved} solved"
        holder.tvLeg.text   = "★${entry.legendarySolved}"

        // Highlight player's own row
        val ctx = holder.itemView.context
        holder.itemView.setBackgroundColor(
            if (entry.displayName == playerName)
                ctx.getColor(R.color.player_row_highlight)
            else
                ctx.getColor(R.color.surface)
        )
    }

    override fun getItemCount() = entries.size
}
