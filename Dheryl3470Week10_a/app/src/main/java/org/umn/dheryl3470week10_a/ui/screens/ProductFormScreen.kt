package org.umn.dheryl3470week10_a.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.umn.dheryl3470week10_a.data.models.Category
import org.umn.dheryl3470week10_a.data.models.Product
import org.umn.dheryl3470week10_a.data.models.ProductPayload
import org.umn.dheryl3470week10_a.data.repositories.ImageRepository
import org.umn.dheryl3470week10_a.ui.components.CameraCaptureScreen
import org.umn.dheryl3470week10_a.ui.components.uriToFile

import java.io.File
import kotlin.collections.find

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    categories: List<Category>,
    product: Product?,
    onBack: () -> Unit,
    onSave: (ProductPayload, File?) -> Unit
) {
    val context = LocalContext.current
    val imageRepository = remember { ImageRepository() }

    var selectedCategory by remember(product, categories) {
        mutableStateOf(
            categories.find {
                it.categoryId == product?.categoryId
            }
        )
    }

    var productName by remember(product) {
        mutableStateOf(product?.productName ?: "")
    }

    var quantity by remember(product) {
        mutableStateOf(product?.stock?.toString() ?: "")
    }

    var price by remember(product) {
        mutableStateOf(product?.price?.toString() ?: "")
    }

    var selectedImageFile by remember(product) {
        mutableStateOf<File?>(null)
    }

    var expanded by remember { mutableStateOf(false) }
    var showCamera by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                selectedImageFile = uriToFile(context, uri)
                errorMessage = ""
            } catch (e: Exception) {
                errorMessage = e.message ?: "Unable to read image"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (product == null) {
                            "Add Product"
                        } else {
                            "Edit Product"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            val stockValue = quantity.toIntOrNull()
                            val priceValue = price.toDoubleOrNull()

                            when {
                                selectedCategory == null ->
                                    errorMessage = "Please select a category"

                                productName.isBlank() ->
                                    errorMessage = "Product name is required"

                                stockValue == null || stockValue < 0 ->
                                    errorMessage = "Quantity must be 0 or greater"

                                priceValue == null ||
                                        !priceValue.isFinite() ||
                                        priceValue < 0 ->
                                    errorMessage = "Price must be 0 or greater"

                                else -> {
                                    val payload = ProductPayload(
                                        categoryId = selectedCategory!!.categoryId,
                                        productName = productName.trim(),
                                        price = priceValue,
                                        stock = stockValue,
                                        image = product?.image
                                    )

                                    onSave(payload, selectedImageFile)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Product")
                    }
                }
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                "Product Information",
                style = MaterialTheme.typography.titleLarge
            )

            // Image preview
            val imageModel: Any? = selectedImageFile
                ?: product?.image?.let {
                    imageRepository.getImageUrl(it)
                }

            if (imageModel != null) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = "Product Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.large
                ) {
                    Box(
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        Text("No Image Selected")
                    }
                }
            }

            // Gallery and Camera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Gallery")
                }

                OutlinedButton(
                    onClick = {
                        showCamera = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Camera")
                }
            }

            // Category
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedCategory?.categoryName ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    placeholder = { Text("Select Category") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = expanded
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            ExposedDropdownMenuAnchorType.PrimaryNotEditable
                        )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.categoryName) },
                            onClick = {
                                selectedCategory = category
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Product Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = quantity,
                onValueChange = {
                    quantity = it.filter { char -> char.isDigit() }
                },
                label = { Text("Quantity") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = price,
                onValueChange = {
                    price = it.filter { char ->
                        char.isDigit() || char == '.'
                    }
                },
                label = { Text("Price") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    if (showCamera) {
        CameraCaptureScreen(
            onImageCaptured = { file ->
                selectedImageFile = file
                showCamera = false
            },
            onDismiss = {
                showCamera = false
            }
        )
    }
}