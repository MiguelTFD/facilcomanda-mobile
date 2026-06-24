package com.facilcomanda.mobile.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.facilcomanda.mobile.R
import com.facilcomanda.mobile.ui.model.CartItem

class CartAdapter(
    private val onDelta: (Long, Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {
    private var items: List<CartItem> = emptyList()

    fun submit(items: List<CartItem>) {
        this.items = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: CartViewHolder, position: Int) = holder.bind(items[position])

    inner class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val name = view.findViewById<TextView>(R.id.cartName)
        private val qty = view.findViewById<TextView>(R.id.cartQty)
        private val minus = view.findViewById<View>(R.id.minusCart)
        private val plus = view.findViewById<View>(R.id.plusCart)
        fun bind(item: CartItem) {
            name.text = item.product.name
            qty.text = item.quantity.toString()
            minus.setOnClickListener { onDelta(item.product.id, -1) }
            plus.setOnClickListener { onDelta(item.product.id, 1) }
        }
    }
}
