package com.facilcomanda.mobile.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.facilcomanda.mobile.R
import com.facilcomanda.mobile.data.local.entity.RestaurantFloorEntity

class FloorAdapter(
    private val onClick: (RestaurantFloorEntity) -> Unit
) : RecyclerView.Adapter<FloorAdapter.FloorViewHolder>() {
    private var items: List<RestaurantFloorEntity> = emptyList()
    private var selectedId: Long? = null

    fun submit(items: List<RestaurantFloorEntity>, selectedId: Long?) {
        this.items = items
        this.selectedId = selectedId
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FloorViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_floor, parent, false) as TextView
        return FloorViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: FloorViewHolder, position: Int) = holder.bind(items[position])

    inner class FloorViewHolder(private val view: TextView) : RecyclerView.ViewHolder(view) {
        fun bind(item: RestaurantFloorEntity) {
            view.text = item.name
            val selected = item.id == selectedId
            view.setBackgroundResource(if (selected) R.drawable.bg_chip_selected else R.drawable.bg_chip)
            view.setTextColor(ContextCompat.getColor(view.context, if (selected) R.color.white else R.color.fc_green))
            view.setOnClickListener { onClick(item) }
        }
    }
}
