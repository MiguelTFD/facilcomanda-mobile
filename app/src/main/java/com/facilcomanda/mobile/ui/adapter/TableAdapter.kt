package com.facilcomanda.mobile.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.facilcomanda.mobile.R
import com.facilcomanda.mobile.ui.model.UiTable

class TableAdapter(
    private val onClick: (UiTable) -> Unit
) : RecyclerView.Adapter<TableAdapter.TableViewHolder>() {
    private var items: List<UiTable> = emptyList()

    fun submit(items: List<UiTable>) {
        this.items = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TableViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_table, parent, false)
        return TableViewHolder(view)
    }

    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: TableViewHolder, position: Int) = holder.bind(items[position])

    inner class TableViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val card = view.findViewById<View>(R.id.tableCard)
        private val name = view.findViewById<TextView>(R.id.tableName)
        private val status = view.findViewById<TextView>(R.id.tableStatus)
        private val icon = view.findViewById<TextView>(R.id.tableIcon)

        fun bind(item: UiTable) {
            name.text = item.name.uppercase()
            status.text = if (item.isOccupied) "(Ocupada)" else "(Libre)"
            icon.text = if (item.isOccupied) "◉" else "+"
            card.setBackgroundResource(if (item.isOccupied) R.drawable.bg_table_occupied else R.drawable.bg_table_free)
            card.setOnClickListener { onClick(item) }
        }
    }
}
