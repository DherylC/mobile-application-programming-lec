package org.umn.dheryl3470_b.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    @SerialName("product_id")
    val productId: Int = 0,

    @SerialName("category_id")
    val categoryId: Int? = null,

    @SerialName("product_name")
    val productName: String = "",

    @SerialName("price")
    val price: Double = 0.0,

    @SerialName("stock")
    val stock: Int = 0,

    @SerialName("image")
    val image: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null
)
