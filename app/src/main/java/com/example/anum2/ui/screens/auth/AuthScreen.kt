package com.example.anum2.ui.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.anum2.R
import com.example.anum2.ui.general.design.GlassCard
import com.example.anum2.ui.theme.DarkPrimaryBlue
import com.example.anum2.ui.theme.LocalDarkTheme
import kotlinx.coroutines.delay

// Shared building blocks used by all the auth screens (Login / SignUp / CreateProfile /
// ForgotPassword) so they share one consistent look. Nothing here is a full screen.

// Which icon/colour a toast uses.
internal enum class ToastType { SUCCESS, MESSAGE, ERROR }

// Pill-shaped toast that slides up from the bottom and auto-dismisses after 2 seconds.
@Composable
internal fun StatusToast(
    visible: Boolean,
    message: String,
    type: ToastType = ToastType.SUCCESS,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(visible) {
        if (visible) {
            delay(2000)
            onDismiss()
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50.dp))
                .padding(horizontal = 20.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Icon(
                painter = painterResource(
                    when (type) {
                        ToastType.MESSAGE -> R.drawable.ic_mail
                        ToastType.SUCCESS -> R.drawable.ic_check_circle
                        ToastType.ERROR   -> R.drawable.info
                    }
                ),
                contentDescription = null,
                tint = when (type) {
                    ToastType.MESSAGE -> MaterialTheme.colorScheme.primary
                    ToastType.SUCCESS -> Color(0xFF4CAF50)
                    ToastType.ERROR   -> Color(0xFFE53935)
                },
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

// The big blue gradient header at the top of every auth screen (title + subtitle, optional back).
@Composable
internal fun AuthHeader(
    title: String,
    subtitle: String,
    onBackClick: (() -> Unit)? = null
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 40.dp
            )
            .height(148.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF2E73D8),
                        Color(0xFF5AA9F8)
                    )
                )
            )
    ) {

        if (onBackClick != null) {
            Icon(
                painter = painterResource(R.drawable.previous),
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 20.dp, top = 18.dp)
                    .size(24.dp)
                    .clickable(onClick = onBackClick)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 22.dp, bottom = 22.dp)
        ) {

            Text(
                text = title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 13.sp
            )
        }
    }
}

// Tappable card linking to another auth screen, e.g. "Don't have an account? -> Sign Up".
@Composable
internal fun AuthNavCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val isDark = LocalDarkTheme.current
    val gradientColors = if (isDark)
        listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant)
    else
        listOf(Color(0xFFEAF4FF), Color(0xFFDCEEFF))
    val borderColor = if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFB9D9FF)
    val titleColor = if (isDark) DarkPrimaryBlue else Color(0xFF1A4D8F)
    val subtitleColor = if (isDark) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f) else Color(0xFF5F84B1)
    val arrowColor = if (isDark) DarkPrimaryBlue else Color(0xFF5DA9F7)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(colors = gradientColors))
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = titleColor, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = subtitleColor, fontSize = 12.sp)
            }
            Text("›", color = arrowColor, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// Small info note with an (i) icon - used to explain things like the reset-email flow.
@Composable
internal fun AuthInfoCard(text: String) {
    val isDark = LocalDarkTheme.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                painter = painterResource(R.drawable.info),
                contentDescription = null,
                tint = if (isDark) DarkPrimaryBlue else Color(0xFF5DA9F7),
                modifier = Modifier.size(16.dp).padding(top = 1.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

// Labelled text input used on every auth form. Handles password show/hide and inline errors.
@Composable
internal fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    readOnly: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    errorMessage: String? = null
) {
    val isDark = LocalDarkTheme.current
    val accentColor = if (isDark) DarkPrimaryBlue else Color(0xFF5DA9F7)
    val borderColor = if (errorMessage != null) Color(0xFFE53935).copy(alpha = 0.8f)
                      else MaterialTheme.colorScheme.outline
    var passwordVisible by remember {
        mutableStateOf(false)
    }

    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = label,
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 15.sp,
                modifier = Modifier.width(82.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (readOnly) {
                    Text(
                        text = value,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                        fontSize = 13.sp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            singleLine = true,
                            visualTransformation =
                                if (isPassword && !passwordVisible)
                                    PasswordVisualTransformation()
                                else
                                    VisualTransformation.None,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
                            ),
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 13.sp
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        )
                        if (isPassword) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                painter = painterResource(
                                    if (passwordVisible) R.drawable.ic_visibility_off
                                    else R.drawable.ic_visibility
                                ),
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = accentColor.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { passwordVisible = !passwordVisible }
                            )
                        }
                    }
                }
            }
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color(0xFFE53935),
                fontSize = 10.sp,
                modifier = Modifier.padding(start = 86.dp, top = 3.dp)
            )
        }
    }
}

// The light-blue rounded container that groups the fields on each auth screen.
@Composable
fun AuthCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(28.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalDarkTheme.current
    val gradientColors = if (isDark)
        listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant)
    else
        listOf(Color(0xFFEAF4FF), Color(0xFFDCEEFF))
    val borderColor = if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFB9D9FF)

    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(colors = gradientColors))
            .border(width = 1.dp, color = borderColor, shape = shape)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

// The main submit button on auth screens; shows a spinner and blocks taps while isLoading.
@Composable
fun AuthOutlineButton(
    text: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onClick: () -> Unit = {}
) {
    val isDark = LocalDarkTheme.current
    val bgColor = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFEAF4FF)
    val borderColor = if (isDark) MaterialTheme.colorScheme.outline else Color(0xFF9BC9FF)
    val textColor = if (isDark) DarkPrimaryBlue else Color(0xFF5DA9F7)

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(18.dp))
            .clickable(enabled = !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = textColor,
                strokeWidth = 2.dp
            )
        } else {
            Text(text = text, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// Dropdown version of AuthField - used to pick the company location from sarawakTowns.
@Composable
internal fun AuthDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null
) {
    val isDark = LocalDarkTheme.current
    val accentColor = if (isDark) DarkPrimaryBlue else Color(0xFF5DA9F7)
    val borderColor = if (errorMessage != null) Color(0xFFE53935).copy(alpha = 0.8f)
                      else MaterialTheme.colorScheme.outline
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = label,
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 15.sp,
                modifier = Modifier.width(82.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                    .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = if (selected.isBlank()) "Select location..." else selected,
                    color = if (selected.isBlank()) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.38f)
                            else MaterialTheme.colorScheme.onBackground,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth().padding(end = 24.dp)
                )
                Text(
                    text = "▾",
                    color = accentColor,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .heightIn(max = 280.dp)
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontSize = 13.sp) },
                            onClick = { onSelect(option); expanded = false }
                        )
                    }
                }
            }
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color(0xFFE53935),
                fontSize = 10.sp,
                modifier = Modifier.padding(start = 86.dp, top = 3.dp)
            )
        }
    }
}

// Live checklist under the password field - each rule turns green as the password meets it.
@Composable
internal fun PasswordRequirements(password: String) {
    val metColor = Color(0xFF4CAF50)
    val unmetColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)

    val requirements = listOf(
        "8+ characters"    to (password.length >= 8),
        "Uppercase (A–Z)"  to password.any { it.isUpperCase() },
        "Lowercase (a–z)"  to password.any { it.isLowerCase() },
        "Number (0–9)"     to password.any { it.isDigit() },
        "Symbol (!@#\$...)" to password.any { !it.isLetterOrDigit() }
    )

    Column(
        modifier = Modifier.padding(start = 86.dp, top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        requirements.forEach { (label, met) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (met) "✓" else "·",
                    color = if (met) metColor else unmetColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(14.dp)
                )
                Text(
                    text = label,
                    color = if (met) metColor else unmetColor,
                    fontSize = 11.sp
                )
            }
        }
    }
}
