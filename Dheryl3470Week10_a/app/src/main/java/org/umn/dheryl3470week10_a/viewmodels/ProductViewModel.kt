package org.umn.dheryl3470week10_a.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.dheryl3470week10_a.data.models.Product
import org.umn.dheryl3470week10_a.data.models.ProductPayload
import org.umn.dheryl3470week10_a.data.repositories.ProductRepository
import java.io.File

class ProductViewModel(
    private val repository: ProductRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    // READ
    fun loadData() {
        viewModelScope.launch {
            fetchData()
        }
    }

    private suspend fun fetchData() {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null
        )

        try {
            coroutineScope {
                val categoriesDeferred = async {
                    repository.getCategories()
                }
                val productsDeferred = async {
                    repository.getProducts()
                }

                val categories = categoriesDeferred.await()
                val products = productsDeferred.await()

                _uiState.value = _uiState.value.copy(
                    categories = categories,
                    products = products,
                    isLoading = false,
                    errorMessage = null
                )
            }
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = e.message ?: "Failed to retrieve data"
            )
        }
    }
    // CREATE
    fun insertProduct(payload: ProductPayload, imageFile: File?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            try {
                repository.insertProduct(payload, imageFile)
                fetchData()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to save the product"
                )
            }
        }
    }

    // CLEAR ERROR
    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }

    fun updateProduct(
        product: Product,
        payload: ProductPayload,
        imageFile: File?
    ) {
        viewModelScope.launch {
            try {
                repository.updateProduct(
                    product,
                    payload,
                    newImageFile = imageFile
                )
                loadData()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to update product"
                )
            }
        }
    }

    // DELETE
    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            try {
                repository.deleteProduct(product)
                loadData()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to delete product"
                )
            }
        }
    }
}
