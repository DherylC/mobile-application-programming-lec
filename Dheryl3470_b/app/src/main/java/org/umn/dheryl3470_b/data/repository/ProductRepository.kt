package org.umn.dheryl3470_b.data.repository

import org.umn.dheryl3470_b.data.models.Product
import org.umn.dheryl3470_b.data.remote.ProductRemoteDataSource

class ProductRepository(
    private val remoteDataSource: ProductRemoteDataSource =
        ProductRemoteDataSource()
) {
    suspend fun getProducts(): List<Product> {
        return remoteDataSource.fetchProducts()
    }
}