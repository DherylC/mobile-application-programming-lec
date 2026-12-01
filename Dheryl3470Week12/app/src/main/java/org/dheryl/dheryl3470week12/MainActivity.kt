package org.dheryl.dheryl3470week12

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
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
import org.dheryl.dheryl3470week12.ui.screens.LoginScreen
import org.dheryl.dheryl3470week12.ui.screens.RegisterScreen
import org.dheryl.dheryl3470week12.ui.screens.TempHomeScreen
import org.dheryl.dheryl3470week12.ui.theme.Dheryl3470Week12Theme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Dheryl3470Week12Theme {
                // Temporary switch for Part 2. Part 3 replaces it with a NavHost.
                val status by SupabaseConfig.client.auth.sessionStatus
                    .collectAsStateWithLifecycle()
                var showRegister by rememberSaveable { mutableStateOf(false) }


                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val padding = Modifier.padding(innerPadding)
                    when (val s = status) {
                        is SessionStatus.Authenticated ->
                            TempHomeScreen(email = s.session.user?.email, modifier = padding)


                        is SessionStatus.Initializing ->
                            Box(padding.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }


                        else ->
                            if (showRegister) {
                                RegisterScreen(
                                    onNavigateToLogin = { showRegister = false },
                                    modifier = padding
                                )
                            } else {
                                LoginScreen(
                                    onNavigateToRegister = { showRegister = true },
                                    modifier = padding
                                )
                            }
                    }
                }
            }
        }
    }
}
