package org.umn.dheryl3470week10_a.data.models

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@kotlinx.serialization.Serializable
data class Category(
    @SerialName("category_id")
    val categoryId: Int,
    @SerialName("category_name")
    val categoryName: String,
    val description: String? = null
) {
    companion object {
    }
}

@kotlinx.serialization.Serializable
data class Product(
    @SerialName("product_id")
    val productId: Int,
    @SerialName("category_id")
    val categoryId: Int,
    @SerialName("product_name")
    val productName: String,
    val price: Double,
    val stock: Int,
    val image: String? = null
) {

}

@Serializable
data class ProductPayload(
    @SerialName("category_id")
    val categoryId: Int,

    @SerialName("product_name")
    val productName: String,

    val price: Double,
    val stock: Int,
    val image: String? = null
) {
    companion object {
    }
}