package org.umn.dheryl3470week10_a.viewmodels

import org.umn.dheryl3470week10_a.data.models.Product
import org.umn.dheryl3470week10_a.data.models.Category

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)