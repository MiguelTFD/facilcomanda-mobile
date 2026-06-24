package com.facilcomanda.mobile.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.facilcomanda.mobile.R
import com.facilcomanda.mobile.ui.adapter.CartAdapter
import com.facilcomanda.mobile.ui.adapter.CategoryAdapter
import com.facilcomanda.mobile.ui.adapter.ProductAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OrderCreationDialogFragment : DialogFragment() {
    private val viewModel: OrderViewModel by viewModels()
    private val tableId: Long by lazy { requireArguments().getLong(ARG_TABLE_ID) }
    private val tableName: String by lazy { requireArguments().getString(ARG_TABLE_NAME).orEmpty() }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        Dialog(requireContext()).apply { requestWindowFeature(Window.FEATURE_NO_TITLE) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.dialog_order_creation, container, false)

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawableResource(android.R.color.transparent)
            setDimAmount(0.6f)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<TextView>(R.id.orderTableName).text = tableName.uppercase()
        val comments = view.findViewById<EditText>(R.id.commentsInput)
        val categoryAdapter = CategoryAdapter { viewModel.selectCategory(it.id) }
        val productAdapter = ProductAdapter { viewModel.addProduct(it) }
        val cartAdapter = CartAdapter { id, delta -> viewModel.updateCart(id, delta) }

        view.findViewById<RecyclerView>(R.id.categoriesRecycler).apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
            adapter = categoryAdapter
        }
        view.findViewById<RecyclerView>(R.id.productsRecycler).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = productAdapter
        }
        view.findViewById<RecyclerView>(R.id.cartRecycler).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cartAdapter
        }

        view.findViewById<Button>(R.id.cancelOrderButton).setOnClickListener { dismiss() }
        view.findViewById<Button>(R.id.createOrderButton).setOnClickListener {
            viewModel.setComments(comments.text.toString())
            viewModel.submit(tableId)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.categories.collect { categories ->
                        if (viewModel.state.value.selectedCategoryId == null && categories.isNotEmpty()) {
                            viewModel.selectCategory(categories.first().id)
                        }
                        categoryAdapter.submit(categories, viewModel.state.value.selectedCategoryId)
                    }
                }
                launch { viewModel.products.collect { productAdapter.submit(it) } }
                launch {
                    viewModel.state.collect { state ->
                        cartAdapter.submit(state.cart)
                        categoryAdapter.submit(viewModel.categories.value, state.selectedCategoryId)
                        view.findViewById<Button>(R.id.createOrderButton).isEnabled = !state.loading
                        state.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
                        if (state.created) {
                            Toast.makeText(requireContext(), "Comanda generada exitosamente", Toast.LENGTH_SHORT).show()
                            dismiss()
                        }
                    }
                }
            }
        }
    }

    companion object {
        private const val ARG_TABLE_ID = "table_id"
        private const val ARG_TABLE_NAME = "table_name"

        fun newInstance(tableId: Long, tableName: String) = OrderCreationDialogFragment().apply {
            arguments = Bundle().apply {
                putLong(ARG_TABLE_ID, tableId)
                putString(ARG_TABLE_NAME, tableName)
            }
        }
    }
}
