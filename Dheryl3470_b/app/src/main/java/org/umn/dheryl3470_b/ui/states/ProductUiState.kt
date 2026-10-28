package org.umn.dheryl3470_b.ui.states

import org.umn.dheryl3470_b.data.models.Product

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedProduct: Product? = null
)