package org.dheryl.dheryl3470week12.data.repositories

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import org.dheryl.dheryl3470week12.data.remote.SupabaseConfig


class SupabaseAuthRepository(
    private val client: SupabaseClient = SupabaseConfig.client
) : AuthRepository {


    override suspend fun signUp(email: String, password: String): Boolean {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        // With "Confirm email" turned off, Supabase returns a session right away
        return client.auth.currentSessionOrNull() != null
    }


    override suspend fun signIn(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }


    override suspend fun signOut() {
        client.auth.signOut()
    }


    override fun currentUserEmail(): String? =
        client.auth.currentUserOrNull()?.email
}
