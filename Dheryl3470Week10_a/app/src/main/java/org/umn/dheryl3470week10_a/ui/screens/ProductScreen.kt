package org.umn.dheryl3470week10_a.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.dheryl3470week10_a.data.models.Product
import org.umn.dheryl3470week10_a.ui.screens.ProductFormScreen
import org.umn.dheryl3470week10_a.ui.screens.ProductItem
import org.umn.dheryl3470week10_a.viewmodels.ProductViewModel
import org.umn.dheryl3470week10_a.viewmodels.ProductViewModelFactory


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen() {
    val viewModel: ProductViewModel = viewModel(
        factory = ProductViewModelFactory()
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var searchText by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var deleteProduct by remember { mutableStateOf<Product?>(null )}

    if (showForm) {
        ProductFormScreen(
            categories = uiState.categories,
            product = selectedProduct,
            onBack = {
                showForm = false
                selectedProduct = null
            },
            onSave = { payload, imageFile ->

                if (selectedProduct == null) {
                    viewModel.insertProduct(payload, imageFile)
                } else {
                    selectedProduct?.let { product ->
                        viewModel.updateProduct(
                            product,
                            payload,
                            imageFile
                        )
                    }
                }

                showForm = false
                selectedProduct = null
            }
        )
        return
    }

    val filteredProducts = remember(
        uiState.products,
        searchText
    ) {
        uiState.products.filter {
            it.productName.contains(
                searchText,
                ignoreCase = true
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Product Management")
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedProduct = null
                    showForm = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Product"
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Search product...")
                },
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            uiState.errorMessage?.let { message ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )

                        TextButton(
                            onClick = { viewModel.clearError() }
                        ) {
                            Text("Close")
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!uiState.isLoading && filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (searchText.isBlank()) {
                            "No products available"
                        } else {
                            "Product not found"
                        }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredProducts,
                        key = { it.productId }
                    ) { product ->

                        val categoryName =
                            uiState.categories.find {
                                it.categoryId == product.categoryId
                            }?.categoryName ?: "Unknown Category"

                        ProductItem(
                            product = product,
                            categoryName = categoryName,
                            onEdit = {
                                selectedProduct = product
                                showForm = true
                            },
                            onDelete = {
                                deleteProduct = product
                            }
                        )
                    }
                }
            }
        }
    }

    // Confirm product deletion.
    deleteProduct?.let { product ->
        AlertDialog(
            onDismissRequest = { deleteProduct = null },
            title = { Text("Delete Product") },
            text = { Text("Are you sure you want to delete ${product.productName}?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteProduct(product)
                        deleteProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteProduct = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
