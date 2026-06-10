package com.example.flower.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.flower.ui.components.*
import com.example.flower.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var agreeTerms by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }
    if (androidx.compose.ui.platform.LocalInspectionMode.current) {
        visible = true
    }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        delay(100)
        visible = true
    }

    fun validate(): Boolean {
        nameError = if (fullName.isBlank()) "Full name is required" else null
        emailError = if (email.isBlank()) "Email is required"
            else if (!email.contains("@")) "Enter a valid email" else null
        passwordError = if (password.length < 6) "Minimum 6 characters" else null
        confirmError = if (password != confirmPassword) "Passwords do not match" else null
        return nameError == null && emailError == null && passwordError == null && confirmError == null && agreeTerms
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Background Image
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data("https://images.unsplash.com/photo-1545324418-f1d3c59cd471?auto=format&fit=crop&w=1000&q=60")
                .crossfade(true)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.6f
        )

        // Dark Overlay Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.6f),
                            DarkBg
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))

            // Header (matched with Login)
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(1000)) + slideInVertically(tween(1000)) { -it / 2 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "FLOWER CONDO",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 4.sp,
                            color = GoldPrimary
                        )
                    )
                    Text(
                        text = "JOIN THE EXPERIENCE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 3.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = GoldPrimary.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
            AnimatedVisibility(visible = visible, enter = fadeIn(tween(1000, 200))) {
                GoldDivider()
            }
            Spacer(Modifier.height(40.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(1000, 400)) + slideInVertically(tween(1000, 400)) { it / 4 }
            ) {
                Column {
                    LuxuryTextField(
                        value = fullName,
                        onValueChange = { fullName = it; nameError = null },
                        label = "FULL NAME",
                        leadingIcon = Icons.Default.Person,
                        error = nameError
                    )
                    Spacer(Modifier.height(16.dp))
                    LuxuryTextField(
                        value = email,
                        onValueChange = { email = it; emailError = null },
                        label = "EMAIL ADDRESS",
                        leadingIcon = Icons.Default.AlternateEmail,
                        keyboardType = KeyboardType.Email,
                        error = emailError
                    )
                    Spacer(Modifier.height(16.dp))
                    LuxuryTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "PHONE NUMBER (OPTIONAL)",
                        leadingIcon = Icons.Default.Phone,
                        keyboardType = KeyboardType.Phone
                    )
                    Spacer(Modifier.height(16.dp))
                    LuxuryTextField(
                        value = password,
                        onValueChange = { password = it; passwordError = null },
                        label = "PASSWORD",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        error = passwordError
                    )
                    Spacer(Modifier.height(16.dp))
                    LuxuryTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; confirmError = null },
                        label = "CONFIRM PASSWORD",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        error = confirmError
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            AnimatedVisibility(visible = visible, enter = fadeIn(tween(1000, 600))) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = agreeTerms,
                        onCheckedChange = { agreeTerms = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = GoldPrimary,
                            checkmarkColor = DarkBg,
                            uncheckedColor = DarkBorder
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "I agree to the ",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Terms & Privacy Policy",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldPrimary,
                        modifier = Modifier.clickable {
                            // Show terms (mock)
                        }
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            AnimatedVisibility(visible = visible, enter = fadeIn(tween(1000, 800))) {
                GoldButton(
                    text = "Create Account",
                    onClick = {
                        if (validate()) {
                            scope.launch {
                                isLoading = true
                                delay(1500)
                                isLoading = false
                                onRegisterSuccess()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    isLoading = isLoading,
                    enabled = agreeTerms
                )
            }

            Spacer(Modifier.height(24.dp))

            AnimatedVisibility(visible = visible, enter = fadeIn(tween(1000, 1000))) {
                Row(horizontalArrangement = Arrangement.Center) {
                    Text("Already have an account? ", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Sign in",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldPrimary,
                        modifier = Modifier.clickable { onNavigateToLogin() }
                    )
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    CondoHotelTheme {
        RegisterScreen(onRegisterSuccess = {}, onNavigateToLogin = {})
    }
}
