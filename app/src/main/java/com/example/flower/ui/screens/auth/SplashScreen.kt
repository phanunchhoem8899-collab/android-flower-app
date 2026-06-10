package com.example.flower.ui.screens.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay
import kotlin.math.*

// ─── Gold palette ────────────────────────────────────────────────────────────
private val GoldDeep   = Color(0xFF2A1800)
private val GoldDark   = Color(0xFF7A4A00)
private val GoldMid    = Color(0xFFB8860B)
private val GoldBright = Color(0xFFD4A017)
private val GoldLight  = Color(0xFFE8C44A)
private val GoldPale   = Color(0xFFF5E19A)
private val GoldWhite  = Color(0xFFFFF8DC)
private val DarkBg     = Color(0xFF060400)
private val DarkBg2    = Color(0xFF0D0900)

// ─── Brush helpers ────────────────────────────────────────────────────────────
private fun goldSweepBrush(width: Float) = Brush.linearGradient(
    colors = listOf(GoldDark, GoldMid, GoldPale, GoldWhite, GoldPale, GoldBright, GoldDark),
    start = Offset(0f, 0f), end = Offset(width, 0f)
)

// ─── Baroque ornament painter ─────────────────────────────────────────────────
private fun DrawScope.drawBaroqueOrnament(flip: Boolean, glowAlpha: Float) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    fun y(raw: Float) = if (flip) h - raw else raw
    fun oy(a: Float, b: Float) = Offset(a, y(b))

    val goldBrush = Brush.linearGradient(
        colors = listOf(
            GoldDark.copy(alpha = glowAlpha),
            GoldMid.copy(alpha = glowAlpha),
            GoldPale.copy(alpha = glowAlpha),
            GoldWhite.copy(alpha = glowAlpha),
            GoldPale.copy(alpha = glowAlpha),
            GoldBright.copy(alpha = glowAlpha),
            GoldDark.copy(alpha = glowAlpha)
        ),
        start = Offset(0f, 0f),
        end = Offset(w, h)
    )

    val strokeThick = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val strokeMid   = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val strokeThin  = Stroke(width = 2f,   cap = StrokeCap.Round, join = StrokeJoin.Round)

    val shellCx = cx
    val shellTy = y(h * 0.10f)
    val shellBy = y(h * 0.38f)
    val fanColors = listOf(
        GoldWhite.copy(alpha = glowAlpha),
        GoldPale.copy(alpha = glowAlpha * 0.85f),
        GoldLight.copy(alpha = glowAlpha * 0.6f),
        GoldMid.copy(alpha = glowAlpha * 0.45f)
    )
    val fanAngles = listOf(0f, -20f, 20f, -38f, 38f)
    fanAngles.forEachIndexed { i, angleDeg ->
        val angle = Math.toRadians(angleDeg.toDouble())
        val len = h * 0.18f * (1f - i * 0.05f)
        val ex = shellCx + len * sin(angle).toFloat()
        val ey = y(h * 0.10f - len * cos(angle).toFloat() * (if (flip) -1f else 1f))
        val color = fanColors.getOrElse(i) { GoldMid.copy(alpha = glowAlpha * 0.4f) }
        drawLine(color = color, start = oy(shellCx, h * 0.22f), end = Offset(ex, ey),
            strokeWidth = (3f - i * 0.4f).coerceAtLeast(1.2f))
    }
    drawOval(brush = goldBrush, topLeft = Offset(shellCx - w * 0.055f, minOf(shellTy, shellBy)),
        size = Size(w * 0.11f, abs(shellBy - shellTy) * 0.55f), style = strokeMid)

    val dropPath = Path().apply {
        moveTo(shellCx, y(h * 0.38f))
        cubicTo(shellCx - w * 0.03f, y(h * 0.50f),  shellCx - w * 0.02f, y(h * 0.60f), shellCx, y(h * 0.65f))
        cubicTo(shellCx + w * 0.02f, y(h * 0.60f),  shellCx + w * 0.03f, y(h * 0.50f), shellCx, y(h * 0.38f))
    }
    drawPath(path = dropPath, brush = goldBrush, style = strokeThin)

    val drop2 = Path().apply {
        moveTo(shellCx, y(h * 0.65f))
        cubicTo(shellCx - w * 0.025f, y(h * 0.75f), shellCx - w * 0.015f, y(h * 0.84f), shellCx, y(h * 0.88f))
        cubicTo(shellCx + w * 0.015f, y(h * 0.84f), shellCx + w * 0.025f, y(h * 0.75f), shellCx, y(h * 0.65f))
    }
    drawPath(path = drop2, brush = goldBrush, style = strokeThin)

    val lArm = Path().apply {
        moveTo(cx - w * 0.065f, y(h * 0.30f))
        cubicTo(cx - w * 0.16f, y(h * 0.27f), cx - w * 0.25f, y(h * 0.36f), cx - w * 0.30f, y(h * 0.55f))
        cubicTo(cx - w * 0.33f, y(h * 0.68f), cx - w * 0.28f, y(h * 0.80f), cx - w * 0.22f, y(h * 0.78f))
        cubicTo(cx - w * 0.16f, y(h * 0.76f), cx - w * 0.14f, y(h * 0.66f), cx - w * 0.18f, y(h * 0.61f))
        cubicTo(cx - w * 0.21f, y(h * 0.57f), cx - w * 0.26f, y(h * 0.60f), cx - w * 0.24f, y(h * 0.66f))
    }
    drawPath(path = lArm, brush = goldBrush, style = strokeThick)

    val lOuter = Path().apply {
        moveTo(cx - w * 0.30f, y(h * 0.55f))
        cubicTo(cx - w * 0.39f, y(h * 0.50f), cx - w * 0.47f, y(h * 0.53f), cx - w * 0.54f, y(h * 0.48f))
        cubicTo(cx - w * 0.62f, y(h * 0.43f), cx - w * 0.68f, y(h * 0.34f), cx - w * 0.64f, y(h * 0.24f))
        cubicTo(cx - w * 0.60f, y(h * 0.16f), cx - w * 0.52f, y(h * 0.13f), cx - w * 0.46f, y(h * 0.18f))
        cubicTo(cx - w * 0.40f, y(h * 0.23f), cx - w * 0.42f, y(h * 0.31f), cx - w * 0.47f, y(h * 0.33f))
    }
    drawPath(path = lOuter, brush = goldBrush, style = strokeMid)

    val lCurl = Path().apply {
        moveTo(cx - w * 0.64f, y(h * 0.24f))
        cubicTo(cx - w * 0.70f, y(h * 0.25f), cx - w * 0.74f, y(h * 0.33f), cx - w * 0.70f, y(h * 0.40f))
        cubicTo(cx - w * 0.66f, y(h * 0.47f), cx - w * 0.59f, y(h * 0.46f), cx - w * 0.57f, y(h * 0.40f))
    }
    drawPath(path = lCurl, brush = goldBrush, style = strokeThin)

    val lBottomCurl = Path().apply {
        moveTo(cx - w * 0.24f, y(h * 0.66f))
        cubicTo(cx - w * 0.26f, y(h * 0.75f), cx - w * 0.22f, y(h * 0.84f), cx - w * 0.17f, y(h * 0.83f))
        cubicTo(cx - w * 0.12f, y(h * 0.82f), cx - w * 0.10f, y(h * 0.76f), cx - w * 0.13f, y(h * 0.71f))
    }
    drawPath(path = lBottomCurl, brush = goldBrush, style = strokeThin)

    fun drawLeaf(lx: Float, ly: Float, rx: Float, ry: Float, mx: Float, my: Float) {
        val leaf = Path().apply {
            moveTo(lx, y(ly)); cubicTo(mx - w*0.01f, y(my - h*0.04f), rx - w*0.01f, y(ry - h*0.02f), rx, y(ry))
            cubicTo(rx + w*0.01f, y(ry + h*0.02f), mx + w*0.01f, y(my + h*0.03f), lx, y(ly))
            close()
        }
        drawPath(path = leaf, brush = goldBrush, alpha = 0.88f)
    }
    drawLeaf(cx - w*0.255f, h*0.30f, cx - w*0.155f, h*0.30f, cx - w*0.205f, h*0.24f)
    drawLeaf(cx - w*0.475f, h*0.525f, cx - w*0.375f, h*0.525f, cx - w*0.425f, h*0.465f)

    val rArm = Path().apply {
        moveTo(cx + w * 0.065f, y(h * 0.30f))
        cubicTo(cx + w * 0.16f, y(h * 0.27f), cx + w * 0.25f, y(h * 0.36f), cx + w * 0.30f, y(h * 0.55f))
        cubicTo(cx + w * 0.33f, y(h * 0.68f), cx + w * 0.28f, y(h * 0.80f), cx + w * 0.22f, y(h * 0.78f))
        cubicTo(cx + w * 0.16f, y(h * 0.76f), cx + w * 0.14f, y(h * 0.66f), cx + w * 0.18f, y(h * 0.61f))
        cubicTo(cx + w * 0.21f, y(h * 0.57f), cx + w * 0.26f, y(h * 0.60f), cx + w * 0.24f, y(h * 0.66f))
    }
    drawPath(path = rArm, brush = goldBrush, style = strokeThick)

    val rOuter = Path().apply {
        moveTo(cx + w * 0.30f, y(h * 0.55f))
        cubicTo(cx + w * 0.39f, y(h * 0.50f), cx + w * 0.47f, y(h * 0.53f), cx + w * 0.54f, y(h * 0.48f))
        cubicTo(cx + w * 0.62f, y(h * 0.43f), cx + w * 0.68f, y(h * 0.34f), cx + w * 0.64f, y(h * 0.24f))
        cubicTo(cx + w * 0.60f, y(h * 0.16f), cx + w * 0.52f, y(h * 0.13f), cx + w * 0.46f, y(h * 0.18f))
        cubicTo(cx + w * 0.40f, y(h * 0.23f), cx + w * 0.42f, y(h * 0.31f), cx + w * 0.47f, y(h * 0.33f))
    }
    drawPath(path = rOuter, brush = goldBrush, style = strokeMid)

    val rCurl = Path().apply {
        moveTo(cx + w * 0.64f, y(h * 0.24f))
        cubicTo(cx + w * 0.70f, y(h * 0.25f), cx + w * 0.74f, y(h * 0.33f), cx + w * 0.70f, y(h * 0.40f))
        cubicTo(cx + w * 0.66f, y(h * 0.47f), cx + w * 0.59f, y(h * 0.46f), cx + w * 0.57f, y(h * 0.40f))
    }
    drawPath(path = rCurl, brush = goldBrush, style = strokeThin)

    val rBottomCurl = Path().apply {
        moveTo(cx + w * 0.24f, y(h * 0.66f))
        cubicTo(cx + w * 0.26f, y(h * 0.75f), cx + w * 0.22f, y(h * 0.84f), cx + w * 0.17f, y(h * 0.83f))
        cubicTo(cx + w * 0.12f, y(h * 0.82f), cx + w * 0.10f, y(h * 0.76f), cx + w * 0.13f, y(h * 0.71f))
    }
    drawPath(path = rBottomCurl, brush = goldBrush, style = strokeThin)

    drawLeaf(cx + w*0.155f, h*0.30f, cx + w*0.255f, h*0.30f, cx + w*0.205f, h*0.24f)
    drawLeaf(cx + w*0.375f, h*0.525f, cx + w*0.475f, h*0.525f, cx + w*0.425f, h*0.465f)
}

// ─── SplashScreen ─────────────────────────────────────────────────────────────
@Composable
fun SplashScreen(onNavigateToLogin: () -> Unit) {
    var visible by remember { mutableStateOf(false) }

    val glowAnim = rememberInfiniteTransition(label = "glow")
    val glowAlpha by glowAnim.animateFloat(
        initialValue = 0.65f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowAlpha"
    )

    val sweepAnim = rememberInfiniteTransition(label = "sweep")
    val sweepOffset by sweepAnim.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Reverse),
        label = "sweep"
    )

    val orbAnim = rememberInfiniteTransition(label = "orb")
    val orbAngle by orbAnim.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "orbAngle"
    )

    val barAnim = rememberInfiniteTransition(label = "bar")
    val barOffset by barAnim.animateFloat(
        initialValue = -0.4f, targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "bar"
    )

    LaunchedEffect(Unit) {
        delay(300); visible = true
        delay(2500); onNavigateToLogin()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1C1200).copy(alpha = 0.4f), 
                            Color(0xFF090600).copy(alpha = 0.8f), 
                            Color(0xFF020100)
                        ),
                        center = Offset.Unspecified, radius = 5000f
                    )
                )
        )

        val screenWidth  = this.maxWidth
        val screenHeight = this.maxHeight
        val ornW = screenWidth
        val ornH = screenHeight * 0.16f

        Canvas(
            modifier = Modifier
                .width(ornW)
                .height(ornH)
                .align(Alignment.TopCenter)
        ) {
            drawBaroqueOrnament(flip = false, glowAlpha = glowAlpha)
        }

        Canvas(
            modifier = Modifier
                .width(ornW)
                .height(ornH)
                .align(Alignment.BottomCenter)
        ) {
            drawBaroqueOrnament(flip = true, glowAlpha = glowAlpha)
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(900)) + scaleIn(tween(900), initialScale = 0.88f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                OrbLogo(orbAngle = orbAngle, glowAlpha = glowAlpha, size = 110.dp)
                Spacer(Modifier.height(28.dp))
                GoldShimmerText(
                    text = "FLOWER",
                    sweepOffset = sweepOffset,
                    fontSize = 44.sp,
                    letterSpacing = 12.sp,
                    fontWeight = FontWeight.Light
                )
                Spacer(Modifier.height(4.dp))
                GoldShimmerText(
                    text = "CONDO  ·  HOTEL",
                    sweepOffset = sweepOffset,
                    fontSize = 10.sp,
                    letterSpacing = 9.sp,
                    fontWeight = FontWeight.Normal
                )
                Spacer(Modifier.height(22.dp))
                DiamondDivider(glowAlpha = glowAlpha)
                Spacer(Modifier.height(18.dp))
                GoldShimmerText(
                    text = "Where Luxury Meets Home",
                    sweepOffset = sweepOffset,
                    fontSize = 14.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Light,
                    italic = true
                )
            }
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(800, 800)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp)
        ) {
            Canvas(modifier = Modifier.size(width = 80.dp, height = 1.dp)) {
                drawRect(color = GoldMid.copy(alpha = 0.18f))
                val rayW = size.width * 0.35f
                val x = size.width * barOffset - rayW
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, GoldPale, GoldWhite, GoldPale, Color.Transparent),
                        startX = x, endX = x + rayW
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    var visible by remember { mutableStateOf(true) }
    SplashScreen {}
}

// ─── Orb logo ─────────────────────────────────────────────────────────────────
@Composable
private fun OrbLogo(orbAngle: Float, glowAlpha: Float, size: Dp) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = Modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r  = this.size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldMid.copy(alpha = glowAlpha * 0.22f), Color.Transparent),
                center = Offset(cx, cy), radius = r * 1.5f
            ),
            center = Offset(cx, cy), radius = r * 1.5f
        )

        drawCircle(
            color = GoldBright.copy(alpha = glowAlpha * 0.5f),
            center = Offset(cx, cy), radius = r * 0.98f,
            style = Stroke(width = 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 12f)))
        )

        drawCircle(
            color = GoldMid.copy(alpha = glowAlpha * 0.25f),
            center = Offset(cx, cy), radius = r * 0.84f,
            style = Stroke(1f)
        )
        drawCircle(
            color = GoldLight.copy(alpha = glowAlpha * 0.35f),
            center = Offset(cx, cy), radius = r * 0.70f,
            style = Stroke(1f)
        )

        rotate(orbAngle, pivot = Offset(cx, cy)) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(GoldDeep, GoldDark, GoldMid, GoldLight, GoldPale, GoldWhite, GoldPale, GoldBright, GoldMid, GoldDeep),
                    center = Offset(cx, cy)
                ),
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(cx - r * 0.60f, cy - r * 0.60f),
                size = Size(r * 1.20f, r * 1.20f),
                style = Stroke(width = r * 0.12f, cap = StrokeCap.Round)
            )
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1A1000), Color(0xFF050300)),
                center = Offset(cx * 0.9f, cy * 0.85f), radius = r * 0.55f
            ),
            center = Offset(cx, cy), radius = r * 0.52f
        )

        val style = TextStyle(
            fontFamily = FontFamily.Serif,
            fontSize = (r * 0.38f).toSp(),
            fontWeight = FontWeight.Light,
            color = GoldPale,
            letterSpacing = (r * 0.06f).toSp()
        )
        val measured = textMeasurer.measure("FC", style)
        drawText(
            textMeasurer = textMeasurer, text = "FC", style = style,
            topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f)
        )
    }
}

// ─── Gold shimmer text ────────────────────────────────────────────────────────
@Composable
private fun GoldShimmerText(
    text: String,
    sweepOffset: Float,
    fontSize: TextUnit,
    letterSpacing: TextUnit,
    fontWeight: FontWeight,
    italic: Boolean = false
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = Modifier
            .wrapContentSize()
            .height(with(localDensity()) { fontSize.toDp() * 2f })
            .fillMaxWidth()
    ) {
        val w = size.width
        val shift = (sweepOffset - 0.5f) * w * 1.2f
        val brush = Brush.linearGradient(
            colors = listOf(GoldDark, GoldMid, GoldBright, GoldPale, GoldWhite, GoldPale, GoldBright, GoldMid, GoldDark),
            start  = Offset(shift, 0f),
            end    = Offset(shift + w * 1.5f, 0f)
        )
        val style = TextStyle(
            brush = brush,
            fontFamily = FontFamily.Serif,
            fontStyle  = if (italic) FontStyle.Italic else FontStyle.Normal,
            fontSize   = fontSize,
            fontWeight = fontWeight,
            letterSpacing = letterSpacing
        )
        val measured = textMeasurer.measure(text, style)
        drawText(
            textMeasurer = textMeasurer, text = text, style = style,
            topLeft = Offset((w - measured.size.width) / 2f, (size.height - measured.size.height) / 2f)
        )
    }
}

// ─── Diamond divider ──────────────────────────────────────────────────────────
@Composable
private fun DiamondDivider(glowAlpha: Float) {
    Canvas(modifier = Modifier
        .width(160.dp)
        .height(12.dp)
    ) {
        val w = size.width; val cy = size.height / 2f
        val dw = 9f
        val lineBrush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, GoldBright.copy(alpha = glowAlpha), Color.Transparent)
        )
        drawLine(brush = lineBrush, start = Offset(0f, cy), end = Offset(w / 2f - dw - 6f, cy), strokeWidth = 1f)
        drawLine(brush = lineBrush, start = Offset(w / 2f + dw + 6f, cy), end = Offset(w, cy), strokeWidth = 1f)
        val diamond = Path().apply {
            moveTo(w / 2f, cy - dw); lineTo(w / 2f + dw, cy)
            lineTo(w / 2f, cy + dw); lineTo(w / 2f - dw, cy); close()
        }
        drawPath(
            path = diamond,
            brush = Brush.linearGradient(
                colors = listOf(GoldBright, GoldWhite.copy(alpha = glowAlpha), GoldBright),
                start = Offset(w / 2f - dw, cy - dw), end = Offset(w / 2f + dw, cy + dw)
            )
        )
        drawPath(
            path = diamond,
            color = GoldPale.copy(alpha = glowAlpha * 0.4f),
            style = Stroke(width = 2f)
        )
    }
}

@Composable
private fun localDensity() = androidx.compose.ui.platform.LocalDensity.current
