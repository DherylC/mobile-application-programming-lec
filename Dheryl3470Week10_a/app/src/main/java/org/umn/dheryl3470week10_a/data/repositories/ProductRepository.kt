package org.umn.dheryl3470week10_a.data.repositories

import android.R.attr.order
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
        val uploadedPath = if (imageFile != null) {
            imageRepository.uploadImage(imageFile)
        } else {
            null
        }
        val finalPayload = payload.copy(
            image = uploadedPath
        )
        supabase
            .from("tbl_products")
            .insert(finalPayload)
    }
}