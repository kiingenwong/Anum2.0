package com.example.anum2.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.anum2.core.model.UserProfile
import com.example.anum2.core.repository.AuthRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.example.anum2.ui.general.design.FigmaTopBar
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.general.design.ScreenBackground
import com.example.anum2.ui.screens.auth.AuthField
import com.example.anum2.ui.screens.auth.AuthInfoCard
import com.example.anum2.ui.screens.auth.AuthOutlineButton
import com.example.anum2.ui.screens.auth.StatusToast
import com.example.anum2.ui.screens.auth.ToastType
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private const val USERNAME_MIN = 3
private const val USERNAME_MAX = 20

// Lets the user change only their username; company fields are shown read-only (those have to
// be changed by contacting support). Reuses the shared Auth* widgets for a consistent look.
@Composable
fun EditProfileScreen(onBackClick: () -> Unit) {
    val currentUser = FirebaseAuth.getInstance().currentUser

    var username     by rememberSaveable { mutableStateOf(currentUser?.displayName ?: "") }
    var usernameError by remember { mutableStateOf<String?>(null) }
    var companyName  by remember { mutableStateOf("") }
    var companyCode  by remember { mutableStateOf("") }
    var location     by remember { mutableStateOf("") }
    var isLoading    by remember { mutableStateOf(false) }
    var showToast    by remember { mutableStateOf(false) }
    var serverError  by remember { mutableStateOf<String?>(null) }

    val scope       = rememberCoroutineScope()
    val authRepo    = remember { AuthRepo() }
    val profileRepo = remember { UserProfileRepo() }

    // Load the existing company info so we can display it (read-only) alongside the username.
    LaunchedEffect(Unit) {
        val uid = currentUser?.uid ?: return@LaunchedEffect
        profileRepo.loadProfile(uid).fold(
            onSuccess = { profile ->
                companyName = profile?.companyName ?: ""
                companyCode = profile?.companyCode ?: ""
                location    = profile?.location    ?: ""
            },
            onFailure = {}
        )
    }

    ScreenBackground {
        FigmaTopBar(title = "Edit Profile", showBack = true, onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .padding(top = 140.dp, bottom = 96.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AuthInfoCard(
                "Only the username can be changed ($USERNAME_MIN–$USERNAME_MAX characters). " +
                "To update company info, contact anumapp0727@gmail.com."
            )

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    AuthField(
                        label = "Username",
                        value = username,
                        onValueChange = {
                            if (it.length <= USERNAME_MAX) { username = it; usernameError = null }
                        },
                        errorMessage = usernameError
                    )
                    AuthField("Company\nName", companyName, {}, readOnly = true)
                    AuthField("Company\nCode", companyCode, {}, readOnly = true)
                    AuthField("Location",      location,    {}, readOnly = true)
                }
            }
        }

        AuthOutlineButton(
            text = "Save",
            isLoading = isLoading,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            onClick = {
                usernameError = when {
                    username.isBlank()               -> "*Required"
                    username.length < USERNAME_MIN   -> "Min. $USERNAME_MIN characters"
                    else -> null
                }
                if (usernameError == null) {
                    scope.launch {
                        isLoading = true
                        val uid = currentUser?.uid ?: run {
                            isLoading = false
                            return@launch
                        }
                        val dn = authRepo.updateDisplayName(username)
                        val pf = profileRepo.saveProfile(
                            uid,
                            UserProfile(
                                username = username,
                                companyName = companyName,
                                companyCode = companyCode,
                                location = location
                            )
                        )
                        isLoading = false
                        when {
                            dn.isFailure -> serverError = dn.exceptionOrNull()?.message
                            pf.isFailure -> serverError = pf.exceptionOrNull()?.message
                            else         -> showToast = true
                        }
                    }
                }
            }
        )

        StatusToast(
            visible = showToast,
            message = "Profile updated.",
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
