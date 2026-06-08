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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.anum2.ui.general.design.ScreenBackground

// First step of registration: collect email + password (with a live strength checklist).
// It doesn't create the account yet - it passes them on to CreateProfileScreen via onSignupSuccess.
@Composable
fun SignUpScreen(
    onLoginClick: () -> Unit,
    onSignupSuccess: (email: String, password: String) -> Unit = { _, _ -> }
) {
    var email           by rememberSaveable { mutableStateOf("") }
    var password        by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var emailError      by remember { mutableStateOf<String?>(null) }
    var passwordError   by remember { mutableStateOf<String?>(null) }
    var confirmError    by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        emailError = when {
            email.isBlank()       -> "*Required"
            !email.isValidEmail() -> "Invalid email format"
            else -> null
        }
        passwordError = when {
            password.isBlank()                    -> "*Required"
            !password.isStrongPassword()          -> "Password doesn't meet all requirements"
            else -> null
        }
        confirmError = when {
            confirmPassword.isBlank()       -> "*Required"
            confirmPassword != password     -> "Passwords don't match"
            else -> null
        }
        return emailError == null && passwordError == null && confirmError == null
    }

    ScreenBackground {
        AuthHeader("Sign Up", "Start your water tracking journey")

        Column(
            modifier = Modifier
                .padding(top = 210.dp, bottom = 96.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AuthNavCard("Log In", "Already have an account?", onClick = onLoginClick)

            AuthCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    AuthField(
                        label = "Email",
                        value = email,
                        onValueChange = { email = it; emailError = null },
                        keyboardType = KeyboardType.Email,
                        errorMessage = emailError
                    )
                    AuthField(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it; passwordError = null },
                        isPassword = true,
                        errorMessage = passwordError
                    )
                    // Live requirements checker
                    PasswordRequirements(password = password)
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
            text = "Signup",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            onClick = {
                if (validate()) onSignupSuccess(email, password)
            }
        )
    }
}

private fun String.isValidEmail() = contains("@") && contains(".")

// Strong = 8+ chars with at least one upper, lower, digit and symbol.
private fun String.isStrongPassword() =
    length >= 8 &&
    any { it.isUpperCase() } &&
    any { it.isLowerCase() } &&
    any { it.isDigit() } &&
    any { !it.isLetterOrDigit() }
