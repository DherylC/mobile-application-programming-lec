package org.dheryl.dheryl3470week12.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json
import org.dheryl.dheryl3470week12.BuildConfig

object SupabaseConfig {

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            defaultSerializer = KotlinXSerializer(
                Json { ignoreUnknownKeys = true }
            )

            install(Postgrest)

            install(Auth) {
                // Reload the saved session when the app starts
                autoLoadFromStorage = true
                // Refresh the access token in the background before it expires
                alwaysAutoRefresh = true
            }
        }
    }
}
