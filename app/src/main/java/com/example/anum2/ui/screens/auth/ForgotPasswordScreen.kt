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

// Lets a user request a password-reset email via Firebase. We always show success once the
// send call returns - Firebase doesn't reveal whether the email actually exists.
@Composable
fun ForgotPasswordScreen(onBackClick: () -> Unit = {}) {
    var email by rememberSaveable { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var showSuccess by remember { mutableStateOf(false) }
    var serverError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val authRepo = remember { AuthRepo() }

    fun validate(): Boolean {
        emailError = when {
            email.isBlank() -> "*Required"
            !email.isValidEmail() -> "Invalid email format"
            else -> null
        }
        return emailError == null
    }

    ScreenBackground {
        AuthHeader("Forgot Password", "Reset your password", onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .padding(top = 210.dp, bottom = 96.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AuthInfoCard("A password reset link will be sent to your email. Follow the link to create a new password.")

            AuthCard(modifier = Modifier.fillMaxWidth()) {
                AuthField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it; emailError = null; serverError = null },
                    keyboardType = KeyboardType.Email,
                    errorMessage = emailError
                )
            }
        }

        AuthOutlineButton(
            text = "Send",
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
                        authRepo.sendPasswordReset(email).fold(
                            onSuccess = {
                                isLoading = false
                                showSuccess = true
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
            visible = showSuccess,
            message = "Reset email sent. Check your inbox.",
            type = ToastType.MESSAGE,
            onDismiss = { showSuccess = false },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 20.dp, end = 20.dp, bottom = 96.dp)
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

// Same lightweight email check used across the auth screens.
private fun String.isValidEmail() = contains("@") && contains(".")
