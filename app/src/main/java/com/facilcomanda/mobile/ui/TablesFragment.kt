package com.facilcomanda.mobile.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.facilcomanda.mobile.MainActivity
import com.facilcomanda.mobile.R
import com.facilcomanda.mobile.ui.adapter.FloorAdapter
import com.facilcomanda.mobile.ui.adapter.TableAdapter
import com.facilcomanda.mobile.ui.model.UiTable
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TablesFragment : Fragment() {
    private val viewModel: TablesViewModel by viewModels()
    private var selectedFloorId: Long? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_tables, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val freeCount = view.findViewById<TextView>(R.id.freeCount)
        val occupiedCount = view.findViewById<TextView>(R.id.occupiedCount)
        val progress = view.findViewById<ProgressBar>(R.id.tablesProgress)
        val empty = view.findViewById<TextView>(R.id.emptyTables)
        val floorsRecycler = view.findViewById<RecyclerView>(R.id.floorsRecycler)
        val tablesRecycler = view.findViewById<RecyclerView>(R.id.tablesRecycler)
        (requireActivity() as MainActivity).setUserInfo(viewModel.displayName)

        val floorAdapter = FloorAdapter {
            selectedFloorId = it.id
            viewModel.selectFloor(it.id)
        }
        val tableAdapter = TableAdapter { table ->
            if (table.isOccupied) showActiveOrder(table) else showOrderCreation(table)
        }

        floorsRecycler.layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
        floorsRecycler.adapter = floorAdapter
        tablesRecycler.layoutManager = GridLayoutManager(requireContext(), 2)
        tablesRecycler.adapter = tableAdapter

        viewModel.refresh()

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.floors.collect { floors ->
                        if (selectedFloorId == null && floors.isNotEmpty()) {
                            selectedFloorId = floors.first().id
                            viewModel.selectFloor(selectedFloorId)
                        }
                        floorAdapter.submit(floors, selectedFloorId)
                    }
                }
                launch {
                    viewModel.tables.collect { tables ->
                        tableAdapter.submit(tables)
                        freeCount.text = "Libres: ${tables.count { !it.isOccupied }}"
                        occupiedCount.text = "Ocupados: ${tables.count { it.isOccupied }}"
                        empty.visibility = if (tables.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    viewModel.state.collect { state ->
                        progress.visibility = if (state.loading) View.VISIBLE else View.GONE
                        state.error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
                    }
                }
            }
        }
        (requireActivity() as MainActivity).setLogoutAction {
            viewModel.logout()
            (requireActivity() as MainActivity).showLogin()
        }
    }

    private fun showActiveOrder(table: UiTable) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_active_order, null)
        dialogView.findViewById<TextView>(R.id.orderNumber).text = viewModel.orderLabel(table.orderId)
        dialogView.findViewById<TextView>(R.id.activeTableName).text = table.name.uppercase()
        dialogView.findViewById<TextView>(R.id.orderMeta).text =
            "Hora: ${viewModel.timeLabel(table.orderDate)}    Tiempo: ${viewModel.elapsedLabel(table.orderDate)}"
        dialogView.findViewById<TextView>(R.id.orderItems).text =
            table.items.joinToString("\n") { "${it.name}        ${it.quantity}" }.ifBlank { "No hay ítems registrados." }
        dialogView.findViewById<TextView>(R.id.orderComments).text = table.comments.ifBlank { "Sin comentarios." }
        AlertDialog.Builder(requireContext()).setView(dialogView).show()
    }

    private fun showOrderCreation(table: UiTable) {
        OrderCreationDialogFragment.newInstance(table.id, table.name).show(childFragmentManager, "orderCreation")
    }
}
