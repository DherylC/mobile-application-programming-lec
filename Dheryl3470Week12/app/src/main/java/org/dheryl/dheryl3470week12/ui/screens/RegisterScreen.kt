package org.dheryl.dheryl3470week12.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import org.dheryl.dheryl3470week12.ui.components.EmailTextField
import org.dheryl.dheryl3470week12.ui.components.MessageBanner
import org.dheryl.dheryl3470week12.ui.components.PasswordTextField
import org.dheryl.dheryl3470week12.viewmodels.AuthViewModel
import org.dheryl.dheryl3470week12.viewmodels.AuthViewModelFactory


@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()


    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }


    val submit = { viewModel.signUp(email, password, confirm) }


    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Create account",
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = "Sign up with your email and a password",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))


        EmailTextField(
            value = email,
            onValueChange = {
                email = it
                viewModel.clearMessages()
            },
            error = ui.emailError
        )
        Spacer(Modifier.height(8.dp))
        PasswordTextField(
            value = password,
            onValueChange = {
                password = it
                viewModel.clearMessages()
            },
            label = "Password",
            error = ui.passwordError,
            imeAction = ImeAction.Next,
            onImeAction = {}
        )
        Spacer(Modifier.height(8.dp))
        PasswordTextField(
            value = confirm,
            onValueChange = {
                confirm = it
                viewModel.clearMessages()
            },
            label = "Confirm password",
            error = ui.confirmError,
            imeAction = ImeAction.Done,
            onImeAction = { submit() }
        )


        ui.error?.let {
            Spacer(Modifier.height(8.dp))
            MessageBanner(message = it, isError = true)
        }
        ui.info?.let {
            Spacer(Modifier.height(8.dp))
            MessageBanner(message = it, isError = false)
        }


        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { submit() },
            enabled = !ui.loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (ui.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Sign up")
            }
        }
        TextButton(
            onClick = onNavigateToLogin,
            enabled = !ui.loading
        ) {
            Text("I already have an account")
        }
    }
}
