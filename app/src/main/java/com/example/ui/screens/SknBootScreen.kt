package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SknBootScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.background
    val onBg = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    // Choreographed boot sequence animatables
    val logoScale = remember { Animatable(0.72f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringExpand = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val lineWidthFrac = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val bootProgress = remember { Animatable(0f) }
    val footerAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "boot_ambient")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val scanLinePos by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_line"
    )

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        launch {
            ringExpand.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }
        launch {
            delay(260)
            titleAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            delay(460)
            lineWidthFrac.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            delay(680)
            taglineAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            delay(420)
            footerAlpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        }
        launch {
            delay(200)
            bootProgress.animateTo(1f, tween(2250, easing = FastOutSlowInEasing))
        }
        delay(2750)
        onFinished()
    }

    val statusText = when {
        bootProgress.value < 0.35f -> "BOOTING SL8 CORE…"
        bootProgress.value < 0.72f -> "MOUNTING SKN STORE…"
        bootProgress.value < 0.96f -> "CALIBRATING SHADERS…"
        else -> "SYSTEM READY"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("skn_boot_screen")
    ) {
        // Animated cyber grid, corner HUD brackets, pulse rings, and laser scanline
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.43f

            // Subtle technical grid
            val step = w / 10f
            val gridColor = accent.copy(alpha = 0.06f)
            var gx = 0f
            while (gx <= w) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += step
            }
            var gy = 0f
            while (gy <= h) {
                drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += step
            }

            // Central radial aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.22f * logoAlpha.value),
                        accent.copy(alpha = 0.05f * logoAlpha.value),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = w * 0.62f
                ),
                center = Offset(cx, cy),
                radius = w * 0.62f
            )

            // Expanding cyber shockwave hexagon
            val hexRadius = (w * 0.20f) + (w * 0.26f * ringExpand.value)
            val hexAlpha = (1f - ringExpand.value).coerceIn(0f, 1f) * 0.75f
            if (hexAlpha > 0.01f) {
                val hexPath = Path()
                for (i in 0 until 6) {
                    val angle = (PI / 3.0) * i - PI / 6.0
                    val px = cx + (hexRadius * cos(angle)).toFloat()
                    val py = cy + (hexRadius * sin(angle)).toFloat()
                    if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
                }
                hexPath.close()
                drawPath(
                    path = hexPath,
                    color = accent.copy(alpha = hexAlpha),
                    style = Stroke(width = 3f)
                )
            }

            // Rotating dual gyroscopic arcs around the emblem
            val innerR = w * 0.24f
            val outerR = w * 0.30f
            drawArc(
                color = accent.copy(alpha = 0.7f * logoAlpha.value),
                startAngle = orbitAngle,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(cx - innerR, cy - innerR),
                size = Size(innerR * 2f, innerR * 2f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
            drawArc(
                color = onBg.copy(alpha = 0.35f * logoAlpha.value),
                startAngle = orbitAngle + 180f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(cx - innerR, cy - innerR),
                size = Size(innerR * 2f, innerR * 2f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
            drawArc(
                color = accent.copy(alpha = 0.32f * logoAlpha.value),
                startAngle = -orbitAngle * 0.7f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - outerR, cy - outerR),
                size = Size(outerR * 2f, outerR * 2f),
                style = Stroke(width = 2f, cap = StrokeCap.Round)
            )

            // Subtle sweeping laser scanline
            val scanY = scanLinePos * h
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, accent.copy(alpha = 0.14f), Color.Transparent),
                    startY = scanY - 40f,
                    endY = scanY + 40f
                ),
                topLeft = Offset(0f, scanY - 40f),
                size = Size(w, 80f)
            )
        }

        // Top HUD status pill
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 24.dp)
                .alpha(titleAlpha.value),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = "SL8 OS // BOOT SEQUENCE",
                style = MaterialTheme.typography.labelSmall,
                color = muted,
                letterSpacing = 1.6.sp
            )
        }

        // Center Brand Emblem, Wordmark, Tagline, & Telemetry Bar
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF07090C),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.75f)),
                modifier = Modifier
                    .size(104.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_skn_logo_src_1796175971557),
                    contentDescription = "SKN Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(titleAlpha.value)
            ) {
                Text(
                    text = "SKN",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    letterSpacing = 6.sp,
                    color = onBg
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated horizontal cyber laser accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.56f * lineWidthFrac.value.coerceAtLeast(0.01f))
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, accent, Color.Transparent)
                        )
                    )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Tagline: "Re-Defining the User"
            Text(
                text = stringResource(R.string.boot_tagline),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                letterSpacing = 1.8.sp,
                color = onBg.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(taglineAlpha.value)
                    .testTag("boot_tagline_text")
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Slim SL8 progress telemetry bar
            Column(
                modifier = Modifier
                    .width(210.dp)
                    .alpha(titleAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(bootProgress.value)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                Brush.horizontalGradient(listOf(accent.copy(alpha = 0.6f), accent))
                            )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "$statusText  ${(bootProgress.value * 100).toInt()}%",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    color = accent.copy(alpha = 0.85f)
                )
            }
        }

        // Bottom Footer: "Designed by IO TechTronix 2026"
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp, start = 20.dp, end = 20.dp)
                .alpha(footerAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(1.dp)
                        .background(accent.copy(alpha = 0.55f))
                )
                Text(
                    text = stringResource(R.string.boot_footer),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    letterSpacing = 1.1.sp,
                    color = muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("boot_footer_text")
                )
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(1.dp)
                        .background(accent.copy(alpha = 0.55f))
                )
            }
        }
    }
}
