package org.umn.dheryl3470week10_a.data.repositories

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import org.umn.dheryl3470week10_a.data.models.Category
import org.umn.dheryl3470week10_a.data.models.Product
import org.umn.dheryl3470week10_a.data.models.ProductPayload
import org.umn.dheryl3470week10_a.data.remote.SupabaseConfig
import java.io.File

class ProductRepository {
    private val supabase = SupabaseConfig.client
    private val imageRepository = ImageRepository()

    // READ CATEGORIES
    suspend fun getCategories(): List<Category> {
        return supabase
            .from("tbl_categories")
            .select()
            .decodeList<Category>()
    }

    // READ PRODUCTS
    suspend fun getProducts(): List<Product> {
        return supabase
            .from("tbl_products")
            .select {
                order(
                    column = "product_id",
                    order = Order.DESCENDING
                )
            }
            .decodeList<Product>()
    }

    // CREATE PRODUCT + IMAGE
    suspend fun insertProduct(
        payload: ProductPayload,
        imageFile: File?
    ) {
        var uploadedPath: String? = null
        try {
            // Upload the image if selected
            if (imageFile != null) {
                uploadedPath = imageRepository.uploadImage(imageFile)
            }
            // Save the image path into the products table.
            val finalPayload = payload.copy(
                image = uploadedPath
            )
            supabase
                .from("tbl_products")
                .insert(finalPayload)
        } catch (e: Exception) {
            // Rollback the uploaded file if database insert fails
            if (uploadedPath != null) {
                runCatching {
                    imageRepository.deleteImage(uploadedPath)
                }
            }
            throw e
        }
    }

    // UPDATE PRODUCT + IMAGE
    suspend fun updateProduct(product: Product, payload: ProductPayload, newImageFile: File?) {
        var uploadedPath: String? = null
        try {
            if (newImageFile != null) {
                uploadedPath = imageRepository.uploadImage(newImageFile)
            }
            val finalPayload = payload.copy(image = uploadedPath ?: product.image)

            supabase.from("tbl_products").update(finalPayload) {
                filter {
                    eq("product_id", product.productId)
                }
            }

            if (uploadedPath != null && !product.image.isNullOrBlank()
            ) {
                runCatching {
                    imageRepository.deleteImage(product.image)
                }
            }
        } catch (e: Exception) {
            if (uploadedPath != null) {
                runCatching { imageRepository.deleteImage(uploadedPath) }
            }
            throw e
        }
    }

    // DELETE PRODUCT + IMAGE
    suspend fun deleteProduct(product: Product) {
        // Delete the database row first
        supabase
            .from("tbl_products")
            .delete {
                filter {
                    eq("product_id", product.productId)
                }
            }
        // Delete the image file after the deletion succeeds
        imageRepository.deleteImage(product.image)
    }
}