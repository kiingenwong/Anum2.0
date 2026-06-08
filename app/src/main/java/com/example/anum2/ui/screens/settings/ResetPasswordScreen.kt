package com.example.anum2.ui.screens.settings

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
import androidx.compose.ui.unit.dp
import com.example.anum2.core.repository.AuthRepo
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import com.example.anum2.ui.screens.auth.AuthField
import com.example.anum2.ui.screens.auth.AuthOutlineButton
import com.example.anum2.ui.screens.auth.PasswordRequirements
import com.example.anum2.ui.screens.auth.StatusToast
import com.example.anum2.ui.screens.auth.ToastType
import kotlinx.coroutines.launch

// Change-password screen for a signed-in user. Needs the old password (Firebase re-auth),
// a new strong password, and a matching confirmation. A wrong old password is shown inline.
@Composable
fun ResetPasswordScreen(onBackClick: () -> Unit) {
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var oldPasswordError by remember { mutableStateOf<String?>(null) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }
    var showToast by remember { mutableStateOf(false) }
    var serverError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val authRepo = remember { AuthRepo() }

    // All three fields must be filled, the new one strong and different, and confirm must match.
    fun validate(): Boolean {
        oldPasswordError = if (oldPassword.isBlank()) "Required" else null
        newPasswordError = when {
            newPassword.isBlank() -> "Required"
            !newPassword.isStrongPassword() -> "Password doesn't meet all requirements"
            newPassword == oldPassword -> "Must differ from old password"
            else -> null
        }
        confirmError = when {
            confirmPassword.isBlank() -> "Required"
            confirmPassword != newPassword -> "Passwords don't match"
            else -> null
        }
        return oldPasswordError == null && newPasswordError == null && confirmError == null
    }

    ScreenBackground {
        FigmaTopBar(title = "Reset Password", showBack = true, onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .padding(top = 140.dp, bottom = 96.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    AuthField(
                        label = "Old\nPassword",
                        value = oldPassword,
                        onValueChange = { oldPassword = it; oldPasswordError = null; serverError = null },
                        isPassword = true,
                        errorMessage = oldPasswordError
                    )
                    AuthField(
                        label = "New\nPassword",
                        value = newPassword,
                        onValueChange = { newPassword = it; newPasswordError = null; serverError = null },
                        isPassword = true,
                        errorMessage = newPasswordError
                    )
                    PasswordRequirements(password = newPassword)
                    AuthField(
                        label = "Confirm\nPassword",
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; confirmError = null; serverError = null },
                        isPassword = true,
                        errorMessage = confirmError
                    )
                }
            }
        }

        AuthOutlineButton(
            text = "Reset",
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
                        authRepo.changePassword(oldPassword, newPassword).fold(
                            onSuccess = {
                                isLoading = false
                                oldPassword = ""
                                newPassword = ""
                                confirmPassword = ""
                                showToast = true
                            },
                            onFailure = {
                                isLoading = false
                                val msg = it.message ?: "Could not update password."
                                if (msg == "Current password is incorrect.") {
                                    oldPasswordError = msg
                                } else {
                                    serverError = msg
                                }
                            }
                        )
                    }
                }
            }
        )

        StatusToast(
            visible = showToast,
            message = "Password updated.",
            type = ToastType.SUCCESS,
            onDismiss = { showToast = false },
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

// Same strength rule as sign-up: 8+ chars with upper, lower, digit and symbol.
private fun String.isStrongPassword() =
    length >= 8 &&
    any { it.isUpperCase() } &&
    any { it.isLowerCase() } &&
    any { it.isDigit() } &&
    any { !it.isLetterOrDigit() }
