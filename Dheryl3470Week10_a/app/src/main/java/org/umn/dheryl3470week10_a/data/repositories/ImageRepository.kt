package org.umn.dheryl3470week10_a.data.repositories

import io.github.jan.supabase.storage.*
import org.umn.dheryl3470week10_a.data.remote.SupabaseConfig
import java.io.File
import java.util.UUID

class ImageRepository {
    private val supabase = SupabaseConfig.client
    private val bucketName = "product-images"

    suspend fun uploadImage(file: File): String {
        val extension = file.extension
            .ifBlank { "jpg" }
        val fileName = "products/${UUID.randomUUID()}.$extension"
        supabase.storage
            .from(bucketName)
            .upload(path = fileName, file = file) {
                upsert = false
            }
        return fileName
    }

    fun getImageUrl(path: String): String {
        return supabase.storage
            .from(bucketName)
            .publicUrl(path)
    }

    suspend fun deleteImage(path: String?){

        if (path.isNullOrBlank()) return

        supabase.storage
            .from(bucketName)
            .delete(path)
    }
}