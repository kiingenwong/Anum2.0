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
import androidx.compose.ui.unit.dp
import com.example.anum2.core.model.UserProfile
import com.example.anum2.core.repository.AuthRepo
import com.example.anum2.core.repository.UserProfileRepo
import com.example.anum2.ui.general.design.ScreenBackground
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// The towns offered in the Location dropdown - drives which water tariff a company gets.
internal val sarawakTowns = listOf(
    "Asajaya", "Balingian", "Baram", "Bau", "Bekenu", "Belaga", "Belawai",
    "Betong", "Bintangor", "Bintulu", "Dalat", "Daro", "Debak", "Engkilili",
    "Julau", "Kabong", "Kanowit", "Kapit", "Kota Samarahan", "Kuching",
    "Lawas", "Limbang", "Lingga", "Long Lama", "Lubok Antu", "Lundu",
    "Lutong", "Matu", "Miri", "Mukah", "Nanga Medamit", "Niah", "Pusa",
    "Roban", "Saratok", "Sarikei", "Sebauh", "Sebuyau", "Serian", "Sibu",
    "Siburan", "Simunjan", "Song", "Spaoh", "Sri Aman", "Sundar", "Tatau"
)

private const val USERNAME_MIN = 3
private const val USERNAME_MAX = 20

// Second step of registration. Takes the email/password from SignUpScreen, actually
// creates the Firebase account, then saves the company profile under users/{uid}.
@Composable
fun CreateProfileScreen(
    pendingEmail: String = "",
    pendingPassword: String = "",
    onDoneClick: () -> Unit
) {
    var username    by rememberSaveable { mutableStateOf("") }
    var companyName by rememberSaveable { mutableStateOf("") }
    var companyCode by rememberSaveable { mutableStateOf("") }
    var location    by rememberSaveable { mutableStateOf("") }

    var usernameError    by remember { mutableStateOf<String?>(null) }
    var companyNameError by remember { mutableStateOf<String?>(null) }
    var companyCodeError by remember { mutableStateOf<String?>(null) }
    var locationError    by remember { mutableStateOf<String?>(null) }
    var isLoading        by remember { mutableStateOf(false) }
    var serverError      by remember { mutableStateOf<String?>(null) }
    var showSuccess      by remember { mutableStateOf(false) }

    val scope       = rememberCoroutineScope()
    val authRepo    = remember { AuthRepo() }
    val profileRepo = remember { UserProfileRepo() }

    fun validate(): Boolean {
        usernameError = when {
            username.isBlank()          -> "*Required"
            username.length < USERNAME_MIN -> "Min. $USERNAME_MIN characters"
            else -> null
        }
        companyNameError = if (companyName.isBlank()) "*Required" else null
        companyCodeError = if (companyCode.isBlank()) "*Required" else null
        locationError    = if (location.isBlank())    "*Required" else null
        return listOf(usernameError, companyNameError, companyCodeError, locationError).all { it == null }
    }

    ScreenBackground {
        AuthHeader("Create Profile", "Introduce yourself")

        Column(
            modifier = Modifier
                .padding(top = 210.dp, bottom = 96.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AuthCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    AuthField(
                        label = "Username",
                        value = username,
                        onValueChange = {
                            if (it.length <= USERNAME_MAX) { username = it; usernameError = null }
                        },
                        errorMessage = usernameError
                    )
                    AuthField(
                        label = "Company\nName",
                        value = companyName,
                        onValueChange = { companyName = it; companyNameError = null },
                        errorMessage = companyNameError
                    )
                    AuthField(
                        label = "Company\nCode",
                        value = companyCode,
                        onValueChange = {
                            companyCode = it.filterNot { ch -> ch.isWhitespace() }
                            companyCodeError = null
                        },
                        errorMessage = companyCodeError
                    )
                    AuthDropdownField(
                        label = "Location",
                        selected = location,
                        options = sarawakTowns,
                        onSelect = { location = it; locationError = null },
                        errorMessage = locationError
                    )
                }
            }
        }

        AuthOutlineButton(
            text = "Done",
            isLoading = isLoading,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            onClick = {
                if (validate()) {
                    // Create account -> set display name -> save profile. Each step only
                    // runs if the previous one succeeded; any failure shows an error toast.
                    scope.launch {
                        isLoading = true
                        authRepo.signUp(pendingEmail, pendingPassword).fold(
                            onSuccess = {
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                authRepo.updateDisplayName(username)
                                profileRepo.saveProfile(
                                    uid,
                                    UserProfile(
                                        username = username,
                                        companyName = companyName,
                                        companyCode = companyCode,
                                        location = location
                                    )
                                )
                                    .fold(
                                        onSuccess = { isLoading = false; showSuccess = true },
                                        onFailure = { isLoading = false; serverError = it.message }
                                    )
                            },
                            onFailure = { isLoading = false; serverError = it.message }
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

        StatusToast(
            visible = showSuccess,
            message = "Account created.",
            type = ToastType.SUCCESS,
            onDismiss = { showSuccess = false; onDoneClick() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 20.dp, end = 20.dp, bottom = 96.dp)
        )
    }
}
