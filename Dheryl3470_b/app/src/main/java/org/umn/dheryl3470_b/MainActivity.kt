package org.umn.dheryl3470_b

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.umn.dheryl3470_b.ui.theme.Dheryl3470_bTheme

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.umn.dheryl3470_b.ui.screens.ProductScreen
import org.umn.dheryl3470_b.ui.viewmodels.ProductViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Dheryl3470_bTheme {
                val viewModel: ProductViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                Surface(modifier = Modifier) {
                    ProductScreen(
                        uiState = uiState,
                        onSearchChange = viewModel::searchProducts,
                        onProductClick = viewModel::selectProduct,
                        onBackToList = {
                            viewModel.selectProduct(productId = -1)
                        },
                        onRetry = viewModel::loadProducts
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductScreenPreview() {
    Dheryl3470_bTheme {
        ProductScreen(
            uiState = org.umn.dheryl3470_b.ui.states.ProductUiState(
                products = listOf(
                    org.umn.dheryl3470_b.data.models.Product(
                        productId = 1,
                        categoryId = 1,
                        productName = "Sample Product 1",
                        price = 150000.0,
                        stock = 10,
                        image = null
                    ),
                    org.umn.dheryl3470_b.data.models.Product(
                        productId = 2,
                        categoryId = 1,
                        productName = "Sample Product 2",
                        price = 250000.0,
                        stock = 5,
                        image = null
                    )
                ),
                isLoading = false,
                errorMessage = null
            ),
            onSearchChange = {},
            onProductClick = {},
            onBackToList = {},
            onRetry = {}
        )
    }
}