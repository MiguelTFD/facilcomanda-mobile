package com.facilcomanda.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facilcomanda.mobile.data.repository.AppResult
import com.facilcomanda.mobile.data.repository.AuthRepository
import com.facilcomanda.mobile.data.repository.CatalogRepository
import com.facilcomanda.mobile.data.repository.OrderRepository
import com.facilcomanda.mobile.ui.model.UiOrderItem
import com.facilcomanda.mobile.ui.model.UiTable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class TablesUiState(
    val loading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TablesViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val catalogRepository: CatalogRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {
    private val selectedFloorId = MutableStateFlow<Long?>(null)
    private val _state = MutableStateFlow(TablesUiState())
    val state: StateFlow<TablesUiState> = _state

    val displayName: String = authRepository.displayName().orEmpty()
    val floors = catalogRepository.observeFloors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tables = combine(
        catalogRepository.observeTables(),
        orderRepository.observeActiveOrders(),
        selectedFloorId
    ) { tables, orders, floorId ->
        val activeOrders = orders.associateBy { it.restaurantTableId }
        tables.filter { floorId == null || it.floorId == floorId }
            .map { table ->
                val order = activeOrders[table.id]
                val items = order?.itemSummary?.lineSequence()
                    ?.filter { it.isNotBlank() }
                    ?.map {
                        val parts = it.split("|")
                        UiOrderItem(
                            name = parts.getOrNull(0).orEmpty(),
                            quantity = parts.getOrNull(1)?.toIntOrNull() ?: 0,
                            comments = parts.getOrNull(2)?.takeIf { comment -> comment.isNotBlank() }
                        )
                    }
                    ?.toList()
                    .orEmpty()
                UiTable(
                    id = table.id,
                    name = table.name,
                    floorId = table.floorId,
                    floorName = table.floorName,
                    isOccupied = table.state == "OCCUPIED" || order != null,
                    orderId = order?.id,
                    orderDate = order?.orderDate,
                    items = items,
                    comments = order?.commentsSummary.orEmpty()
                )
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectFloor(id: Long?) {
        selectedFloorId.value = id
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = TablesUiState(loading = true)
            val catalog = catalogRepository.syncCatalog()
            val orders = orderRepository.syncOrders()
            _state.value = when {
                catalog is AppResult.Error -> TablesUiState(error = catalog.message)
                orders is AppResult.Error -> TablesUiState(error = orders.message)
                else -> TablesUiState()
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun orderLabel(orderId: Long?): String = orderId?.let { "#${it.toString().padStart(4, '0')}" } ?: "#----"

    fun timeLabel(orderDate: String?): String = orderDate?.substringAfter("T")?.take(5) ?: "--:--"

    fun elapsedLabel(orderDate: String?): String {
        return try {
            val date = LocalDateTime.parse(orderDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            "${Duration.between(date, LocalDateTime.now()).toMinutes()} min"
        } catch (_: Exception) {
            "--"
        }
    }

}
