package org.umn.dheryl3470week10_a.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json
import io.github.jan.supabase.storage.Storage

object SupabaseConfig {
    private const val SUPABASE_URL =
        "https://sqlldcphyupbshsqquth.supabase.co"
    private const val SUPABASE_KEY =
        "sb_publishable_cGI0dEGhsiKeuw5YDjFu6A_Ve9xa1hM"

    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        defaultSerializer = KotlinXSerializer(
            Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            }
        )
        install(Postgrest)
        install(Storage)
    }
}
