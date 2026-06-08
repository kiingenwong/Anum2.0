package com.example.anum2.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.anum2.core.repository.AuthRepo
import com.example.anum2.ui.general.design.ScreenBackground
import kotlinx.coroutines.launch

// Email/password login. Validates the fields, calls AuthRepo.signIn, and on success
// hands control back to the navigator via onLoginClick. Shared auth UI lives in AuthScreen.kt.
@Composable
fun LoginScreen(
    onSignupClick: () -> Unit,
    onForgotClick: () -> Unit,
    onLoginClick: () -> Unit = {}
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var serverError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val authRepo = remember { AuthRepo() }

    // Checks the inputs and stashes any error messages; returns true only if both are OK.
    fun validate(): Boolean {
        emailError = when {
            email.isBlank() -> "*Required"
            !email.isValidEmail() -> "Invalid email format"
            else -> null
        }
        passwordError = if (password.isBlank()) "*Required" else null
        return emailError == null && passwordError == null
    }

    ScreenBackground {
        AuthHeader("Login", "Welcome back to Anum")

        Column(
            modifier = Modifier
                .padding(top = 210.dp, bottom = 96.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AuthNavCard("Sign Up", "Don't have an account?", onClick = onSignupClick)

            AuthCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    AuthField(
                        label = "Email",
                        value = email,
                        onValueChange = { email = it; emailError = null; serverError = null },
                        keyboardType = KeyboardType.Email,
                        errorMessage = emailError
                    )
                    AuthField(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it; passwordError = null; serverError = null },
                        isPassword = true,
                        errorMessage = passwordError
                    )
                }
            }

            AuthNavCard("Forgot Password", "Forget your password?", onClick = onForgotClick)
        }

        AuthOutlineButton(
            text = "Login",
            isLoading = isLoading,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            onClick = {
                if (validate()) {
                    scope.launch {
                        isLoading = true
                        serverError = null
                        authRepo.signIn(email, password).fold(
                            onSuccess = {
                                isLoading = false
                                onLoginClick()
                            },
                            onFailure = {
                                isLoading = false
                                serverError = it.message
                            }
                        )
                    }
                }
            }
        )

        StatusToast(
            visible = serverError != null,
            message = serverError ?: "",
            type = ToastType.ERROR,
            onDismiss = { serverError = null },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 20.dp, end = 20.dp, bottom = 96.dp)
        )
    }
}

// Good-enough email check: just needs an "@" and a "." somewhere.
private fun String.isValidEmail() = contains("@") && contains(".")
