package com.facilcomanda.mobile.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.facilcomanda.mobile.R
import com.facilcomanda.mobile.data.local.entity.ProductEntity

class ProductAdapter(
    private val onAdd: (ProductEntity) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {
    private var items: List<ProductEntity> = emptyList()

    fun submit(items: List<ProductEntity>) {
        this.items = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) = holder.bind(items[position])

    inner class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val name = view.findViewById<TextView>(R.id.productName)
        private val add = view.findViewById<View>(R.id.addProduct)
        fun bind(item: ProductEntity) {
            name.text = item.name
            add.setOnClickListener { onAdd(item) }
        }
    }
}
