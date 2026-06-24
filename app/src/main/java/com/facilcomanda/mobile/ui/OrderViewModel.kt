package com.facilcomanda.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facilcomanda.mobile.data.local.entity.ProductEntity
import com.facilcomanda.mobile.data.remote.dto.OrderItemRequestDto
import com.facilcomanda.mobile.data.repository.AppResult
import com.facilcomanda.mobile.data.repository.CatalogRepository
import com.facilcomanda.mobile.data.repository.OrderRepository
import com.facilcomanda.mobile.ui.model.CartItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrderUiState(
    val cart: List<CartItem> = emptyList(),
    val comments: String = "",
    val selectedCategoryId: Long? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val created: Boolean = false
)

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {
    private val _state = MutableStateFlow(OrderUiState())
    val state: StateFlow<OrderUiState> = _state

    val categories = catalogRepository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val products = combine(
        catalogRepository.observeProducts(),
        _state
    ) { products, state ->
        val categoryName = categories.value.firstOrNull { it.id == state.selectedCategoryId }?.name
        products.filter { product ->
            categoryName != null &&
                product.categoryNames.contains(categoryName) &&
                state.cart.none { it.product.id == product.id }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectCategory(categoryId: Long) {
        _state.value = _state.value.copy(selectedCategoryId = categoryId)
    }

    fun addProduct(product: ProductEntity) {
        val cart = _state.value.cart.toMutableList()
        val index = cart.indexOfFirst { it.product.id == product.id }
        if (index >= 0) cart[index] = cart[index].copy(quantity = cart[index].quantity + 1)
        else cart.add(CartItem(product, 1))
        _state.value = _state.value.copy(cart = cart)
    }

    fun updateCart(productId: Long, delta: Int) {
        val cart = _state.value.cart
            .map { if (it.product.id == productId) it.copy(quantity = it.quantity + delta) else it }
            .filter { it.quantity > 0 }
        _state.value = _state.value.copy(cart = cart)
    }

    fun setComments(value: String) {
        _state.value = _state.value.copy(comments = value)
    }

    fun submit(tableId: Long) {
        val current = _state.value
        if (current.cart.isEmpty()) {
            _state.value = current.copy(error = "Agregue al menos un producto.")
            return
        }
        viewModelScope.launch {
            _state.value = current.copy(loading = true)
            val items = current.cart.map {
                OrderItemRequestDto(
                    productId = it.product.id,
                    quantity = it.quantity,
                    comments = current.comments.takeIf { comment -> comment.isNotBlank() }
                )
            }
            when (val result = orderRepository.createOrder(tableId, items)) {
                is AppResult.Success -> _state.value = OrderUiState(created = true)
                is AppResult.Error -> _state.value = current.copy(loading = false, error = result.message)
            }
        }
    }
}
