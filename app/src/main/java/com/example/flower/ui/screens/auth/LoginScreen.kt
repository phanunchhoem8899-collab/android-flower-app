package com.example.flower.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flower.ui.components.LuxuryTextField
import com.example.flower.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*
import kotlin.random.Random

// ─── Particle / star data (created once) ─────────────────────────────────────

private data class Star(
    val x: Float, val y: Float,
    val radius: Float, val phase: Float, val speed: Float
)

private data class Diamond(
    val x: Float, val y: Float,
    val size: Float, val phase: Float, val speed: Float
)

private data class Floater(
    val x: Float, val radius: Float, val speed: Float, var progress: Float
)

private val bgStars = List(55) {
    Star(
        x      = Random.nextFloat(),
        y      = Random.nextFloat(),
        radius = Random.nextFloat() * 1.8f + 0.5f,
        phase  = Random.nextFloat() * 6.28f,
        speed  = Random.nextFloat() * 1.5f + 0.8f
    )
}

private val bgDiamonds = List(8) {
    Diamond(
        x     = Random.nextFloat() * 0.85f + 0.05f,
        y     = Random.nextFloat() * 0.85f + 0.05f,
        size  = Random.nextFloat() * 5f + 4f,
        phase = Random.nextFloat() * 6.28f,
        speed = Random.nextFloat() * 1.2f + 0.6f
    )
}

private val bgFloaters = List(22) {
    Floater(
        x        = Random.nextFloat(),
        radius   = Random.nextFloat() * 3f + 1.5f,
        speed    = Random.nextFloat() * 0.0008f + 0.0004f,
        progress = Random.nextFloat()
    )
}

// ─── Screen ───────────────────────────────────────────────────────────────────

@Composable
fun LoginScreen(
    onLoginSuccess: (isAdmin: Boolean) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var emailError      by remember { mutableStateOf<String?>(null) }
    var passwordError   by remember { mutableStateOf<String?>(null) }
    var isLoading       by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    val scope           = rememberCoroutineScope()

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(120); visible = true }

    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) { delay(16); time += 0.012f }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "luxury")

    val sheenOffset by infiniteTransition.animateFloat(
        initialValue  = -1f,
        targetValue   = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label         = "sheen"
    )

    val logoGlow by infiniteTransition.animateFloat(
        initialValue  = 0f,
        targetValue   = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label         = "logoGlow"
    )

    val ring1Scale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = 1.06f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label         = "ring1"
    )

    val ring2Scale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = 1.06f,
        animationSpec = infiniteRepeatable(
            tween(2400, delayMillis = 400, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "ring2"
    )

    val ring3Scale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = 1.06f,
        animationSpec = infiniteRepeatable(
            tween(2400, delayMillis = 800, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "ring3"
    )

    val shimmerX by infiniteTransition.animateFloat(
        initialValue  = -400f,
        targetValue   = 400f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label         = "shimmerX"
    )

    val btnGradX by infiniteTransition.animateFloat(
        initialValue  = 0f,
        targetValue   = 1f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
        label         = "btnGrad"
    )

    val btnShineX by infiniteTransition.animateFloat(
        initialValue  = -300f,
        targetValue   = 300f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart),
        label         = "btnShine"
    )

    fun validate(): Boolean {
        emailError    = if (email.isBlank()) "Email is required"
        else if (!email.contains("@")) "Enter a valid email"
        else null
        passwordError = if (password.isBlank()) "Password is required"
        else if (password.length < 6) "At least 6 characters"
        else null
        return emailError == null && passwordError == null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Animated canvas background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawGoldBackground(
                drawScope  = this,
                time       = time,
                sheenShift = sheenOffset
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(52.dp))

            // Logo section
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(900)) + scaleIn(tween(900, easing = OvershootEasing))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier        = Modifier.size(110.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Ring 3 (outermost)
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .scale(ring3Scale)
                                .clip(CircleShape)
                                .border(0.5.dp, GoldPrimary.copy(alpha = 0.07f), CircleShape)
                        )
                        // Ring 2
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .scale(ring2Scale)
                                .clip(CircleShape)
                                .border(0.7.dp, GoldPrimary.copy(alpha = 0.18f), CircleShape)
                        )
                        // Ring 1
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .scale(ring1Scale)
                                .clip(CircleShape)
                                .border(
                                    1.dp,
                                    GoldPrimary.copy(alpha = 0.5f + logoGlow * 0.3f),
                                    CircleShape
                                )
                        )
                        // Core
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(
                                            Color(0xFF3D2900),
                                            Color(0xFF8A6800),
                                            GoldPrimary,
                                            GoldLight,
                                            GoldPrimary,
                                            Color(0xFF7A5800),
                                            Color(0xFF3D2900)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector       = Icons.Default.Spa,
                                contentDescription = null,
                                tint              = Color(0xFF1A0F00),
                                modifier          = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Brand name with shimmer
                    Box {
                        Text(
                            text  = "FLOWER CONDO",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight    = FontWeight.Black,
                                letterSpacing = 4.sp,
                                color         = GoldPrimary
                            )
                        )
                        Text(
                            text  = "FLOWER CONDO",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight    = FontWeight.Black,
                                letterSpacing = 4.sp,
                                brush         = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFFFFF5B4).copy(alpha = 0.9f),
                                        Color.Transparent
                                    ),
                                    start = Offset(shimmerX - 150f, 0f),
                                    end   = Offset(shimmerX + 150f, 0f)
                                )
                            )
                        )
                    }

                    Text(
                        text  = "LUXURY SUITES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 5.sp,
                            fontWeight    = FontWeight.Light,
                            fontStyle     = FontStyle.Italic
                        ),
                        color = GoldPrimary.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Decorative divider
            AnimatedVisibility(visible = visible, enter = fadeIn(tween(800, 300))) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, GoldPrimary.copy(alpha = 0.4f), Color.Transparent)
                            )
                        )
                )
            }

            Spacer(Modifier.height(28.dp))

            // Welcome text
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(800, 400)) + slideInHorizontally(tween(800, 400)) { -it / 4 }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text  = "Welcome Back",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Light,
                            fontSize   = 30.sp
                        ),
                        color = Color(0xFFF0E8D0)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text  = "YOUR SANCTUARY AWAITS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp),
                        color = GoldPrimary.copy(alpha = 0.45f)
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // Form fields
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(800, 600)) + slideInVertically(tween(800, 600)) { it / 4 }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LuxuryTextField(
                        value         = email,
                        onValueChange = { email = it; emailError = null },
                        label         = "EMAIL ADDRESS",
                        leadingIcon   = Icons.Default.AlternateEmail,
                        keyboardType  = KeyboardType.Email,
                        error         = emailError
                    )

                    Spacer(Modifier.height(16.dp))

                    LuxuryTextField(
                        value            = password,
                        onValueChange    = { password = it; passwordError = null },
                        label            = "PASSWORD",
                        leadingIcon      = Icons.Default.Lock,
                        isPassword       = true,
                        error            = passwordError
                    )

                    Spacer(Modifier.height(10.dp))

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Text(
                            text     = "Forgot password?",
                            style    = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                            color    = GoldPrimary.copy(alpha = 0.6f),
                            modifier = Modifier.clickable { }
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Gold CTA button
            AnimatedVisibility(
                visible = visible,
                enter   = fadeIn(tween(800, 800)) + expandVertically(tween(800, 800))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0f   to Color(0xFF5C3D00),
                                    0.2f to Color(0xFFA07020),
                                    0.4f to GoldPrimary,
                                    0.5f to GoldLight,
                                    0.6f to GoldPrimary,
                                    0.8f to Color(0xFFA07020),
                                    1f   to Color(0xFF5C3D00)
                                ),
                                startX = -600f * btnGradX,
                                endX   = 600f * (1f + btnGradX)
                            )
                        )
                        .clickable(enabled = !isLoading) {
                            if (validate()) {
                                scope.launch {
                                    isLoading = true
                                    delay(1600)
                                    isLoading = false
                                    onLoginSuccess(email.contains("admin"))
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Shine sweep overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.3f),
                                        Color.Transparent
                                    ),
                                    start = Offset(btnShineX - 150f, 0f),
                                    end   = Offset(btnShineX + 150f, 100f)
                                )
                            )
                    )
                    if (isLoading) {
                        CircularProgressIndicator(
                            color       = Color(0xFF0D0900),
                            modifier    = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text  = "BEGIN EXPERIENCE",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight    = FontWeight.ExtraBold,
                                letterSpacing = 5.sp,
                                fontSize      = 12.sp
                            ),
                            color = Color(0xFF0D0900)
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // OR divider
            AnimatedVisibility(visible = visible, enter = fadeIn(tween(800, 900))) {
                Row(
                    modifier          = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(0.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, GoldPrimary.copy(alpha = 0.15f))
                                )
                            )
                    )
                    Text(
                        text  = "  OR  ",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                        color = GoldPrimary.copy(alpha = 0.3f)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(0.5.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(GoldPrimary.copy(alpha = 0.15f), Color.Transparent)
                                )
                            )
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Register row
            AnimatedVisibility(visible = visible, enter = fadeIn(tween(800, 1000))) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier              = Modifier.padding(bottom = 20.dp)
                ) {
                    Text(
                        "New to Flower? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF0E8D0).copy(alpha = 0.4f)
                    )
                    Text(
                        text     = "Create Account",
                        style    = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight    = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color    = GoldPrimary,
                        modifier = Modifier.clickable { onNavigateToRegister() }
                    )
                }
            }

            // Hint card
            AnimatedVisibility(visible = visible, enter = fadeIn(tween(800, 1200))) {
                Card(
                    colors   = CardDefaults.cardColors(containerColor = GoldPrimary.copy(alpha = 0.03f)),
                    border   = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.1f)),
                    shape    = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 48.dp)
                ) {
                    Row(
                        modifier          = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint     = GoldPrimary.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text  = "QUICK ACCESS",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                                color = GoldPrimary.copy(alpha = 0.6f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "guest@email.com",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldPrimary.copy(alpha = 0.35f)
                            )
                            Text(
                                "admin@condohotel.com",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldPrimary.copy(alpha = 0.35f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Canvas background drawing ────────────────────────────────────────────────

private fun drawGoldBackground(drawScope: DrawScope, time: Float, sheenShift: Float) {
    with(drawScope) {
        val w = size.width
        val h = size.height

        drawRect(color = Color.Black)

        drawCircle(
            brush = Brush.radialGradient(
                colors  = listOf(Color(0x992A1C00), Color(0x40120A00), Color.Transparent),
                center  = Offset(w * 0.5f, h * 0.5f),
                radius  = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        val sheenX = w * 0.5f + sheenShift * w * 0.4f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0x12D4AF37),
                    Color(0x1FF0D060),
                    Color(0x12D4AF37),
                    Color.Transparent
                ),
                start = Offset(sheenX - w * 0.3f, 0f),
                end   = Offset(sheenX + w * 0.3f, h)
            )
        )

        bgStars.forEach { star ->
            val alpha = ((sin(time * star.speed + star.phase) + 1f) / 2f).coerceIn(0.05f, 1f)
            drawCircle(
                color  = Color(0xFFD4AF37).copy(alpha = alpha * 0.9f),
                radius = star.radius * (0.7f + alpha * 0.6f),
                center = Offset(star.x * w, star.y * h)
            )
        }

        bgDiamonds.forEach { d ->
            val alpha = ((sin(time * d.speed + d.phase) + 1f) / 2f).coerceIn(0f, 1f)
            val sz    = d.size * (0.6f + alpha * 0.6f)
            rotate(degrees = 45f, pivot = Offset(d.x * w, d.y * h)) {
                drawRect(
                    color   = Color(0xFFD4AF37).copy(alpha = alpha * 0.55f),
                    topLeft = Offset(d.x * w - sz / 2f, d.y * h - sz / 2f),
                    size    = Size(sz, sz),
                    style   = Stroke(width = 0.8f)
                )
            }
        }

        bgFloaters.forEach { f ->
            f.progress += f.speed
            if (f.progress > 1f) f.progress = 0f
            val yPos = h * (1f - f.progress)
            val aIn  = if (f.progress < 0.12f) f.progress / 0.12f else 1f
            val aOut = if (f.progress > 0.85f) (1f - f.progress) / 0.15f else 1f
            val alpha = minOf(aIn, aOut) * 0.65f
            drawCircle(
                color  = Color(0xFFF5E082).copy(alpha = alpha),
                radius = f.radius,
                center = Offset(f.x * w, yPos)
            )
        }
    }
}

private val OvershootEasing = Easing { t ->
    android.view.animation.OvershootInterpolator().getInterpolation(t)
}
