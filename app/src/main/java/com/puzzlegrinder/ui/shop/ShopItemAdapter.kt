package com.puzzlegrinder.ui.shop

import android.graphics.Color
import android.view.*
import android.widget.Button
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.puzzlegrinder.R

data class ShopItem(
    val key: String,
    val name: String,
    val description: String,
    val cost: Int,
    val isPurchased: Boolean,
    val accentHex: String,
    val category: String
)

class ShopItemAdapter(
    private val items: List<ShopItem>,
    private val onBuy: (ShopItem) -> Unit,
    private val onApply: (ShopItem) -> Unit
) : RecyclerView.Adapter<ShopItemAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName:   TextView = view.findViewById(R.id.tvItemName)
        val tvDesc:   TextView = view.findViewById(R.id.tvItemDesc)
        val tvCost:   TextView = view.findViewById(R.id.tvItemCost)
        val btnBuy:   Button   = view.findViewById(R.id.btnBuy)
        val btnApply: Button   = view.findViewById(R.id.btnApply)
        val colorBar: View     = view.findViewById(R.id.viewColorBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shop, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvDesc.text = item.description

        try { holder.colorBar.setBackgroundColor(Color.parseColor(item.accentHex)) }
        catch (e: Exception) { }

        when {
            item.isPurchased || item.cost == 0 -> {
                // Owned — show Apply only
                holder.tvCost.text = if (item.cost == 0) "Free" else "✓ Owned"
                holder.btnBuy.isVisible = false
                holder.btnApply.isVisible = true
                holder.btnApply.setOnClickListener { onApply(item) }
            }
            else -> {
                // Not owned — show Buy only
                holder.tvCost.text = "${item.cost}g"
                holder.btnBuy.isVisible = true
                holder.btnBuy.text = "Buy"
                holder.btnApply.isVisible = false
                holder.btnBuy.setOnClickListener { onBuy(item) }
            }
        }
    }

    override fun getItemCount() = items.size
}