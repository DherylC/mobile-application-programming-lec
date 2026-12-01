package org.dheryl.dheryl3470week12.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.dheryl.dheryl3470week12.viewmodels.AuthViewModel
import org.dheryl.dheryl3470week12.viewmodels.AuthViewModelFactory


/**
 * Temporary screen for Part 2: proves that sign up / sign in worked.
 * It will be replaced by the real Home screen and navigation in Part 3.
 */
@Composable
fun TempHomeScreen(
    email: String?,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "You are signed in",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = email ?: "(no email)",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = { viewModel.signOut() }) {
            Text("Sign out")
        }
    }
}
