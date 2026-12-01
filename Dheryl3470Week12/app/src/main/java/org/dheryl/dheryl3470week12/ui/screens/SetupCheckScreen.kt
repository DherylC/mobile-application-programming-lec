package org.dheryl.dheryl3470week12.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import org.dheryl.dheryl3470week12.data.remote.SupabaseConfig

@Composable
fun SetupCheckScreen(modifier: Modifier = Modifier) {
    val status by SupabaseConfig.client.auth.sessionStatus
        .collectAsStateWithLifecycle()

    var showRegister by rememberSaveable { mutableStateOf(false) }

    when (val s = status) {
        is SessionStatus.Authenticated -> {
            TempHomeScreen(email = s.session.user?.email, modifier = modifier)
        }
        is SessionStatus.NotAuthenticated -> {
            if (showRegister) {
                RegisterScreen(
                    onNavigateToLogin = { showRegister = false },
                    modifier = modifier
                )
            } else {
                LoginScreen(
                    onNavigateToRegister = { showRegister = true },
                    modifier = modifier
                )
            }
        }
        else -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
