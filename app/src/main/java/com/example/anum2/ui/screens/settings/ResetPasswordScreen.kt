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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import com.example.anum2.ui.screens.auth.AuthField
import com.example.anum2.ui.screens.auth.AuthOutlineButton
import com.example.anum2.ui.screens.auth.StatusToast
import com.example.anum2.ui.screens.auth.ToastType

@Composable
fun ResetPasswordScreen(onBackClick: () -> Unit) {
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var oldPasswordError by remember { mutableStateOf<String?>(null) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }
    var showToast by remember { mutableStateOf(false) }

    fun validate(): Boolean {
        oldPasswordError = if (oldPassword.isBlank()) "Required" else null
        newPasswordError = when {
            newPassword.isBlank() -> "Required"
            newPassword.length < 6 -> "Min. 6 characters"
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
                        onValueChange = { oldPassword = it; oldPasswordError = null },
                        isPassword = true,
                        errorMessage = oldPasswordError
                    )
                    AuthField(
                        label = "New\nPassword",
                        value = newPassword,
                        onValueChange = { newPassword = it; newPasswordError = null },
                        isPassword = true,
                        errorMessage = newPasswordError
                    )
                    AuthField(
                        label = "Confirm\nPassword",
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; confirmError = null },
                        isPassword = true,
                        errorMessage = confirmError
                    )
                }
            }
        }

        AuthOutlineButton(
            text = "Reset",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            onClick = { if (validate()) showToast = true }
        )

        StatusToast(
            visible = showToast,
            message = "Done reset.",
            type = ToastType.SUCCESS,
            onDismiss = { showToast = false },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 20.dp, end = 20.dp, bottom = 96.dp)
        )
    }
}
