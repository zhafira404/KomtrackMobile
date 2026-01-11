package com.example.komtrackmobile.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// --- SKEMA WARNA (TETAP SAMA) ---
private val DarkColorScheme = darkColorScheme(
    primary = PurplePrimaryDark, secondary = PurpleSecondaryDark, tertiary = PurpleTertiaryDark,
    background = DarkBackground, surface = DarkSurface, surfaceVariant = DarkSurfaceVariant,
    onPrimary = DarkBackground, onSecondary = DarkBackground, onTertiary = DarkBackground,
    onBackground = Color(0xFFE6E1E5), onSurface = Color(0xFFE6E1E5),
)

private val LightColorScheme = lightColorScheme(
    primary = PurplePrimary, secondary = PurpleSecondary, tertiary = PurpleTertiary,
    background = WhiteBackground, surface = WhiteSurface,
    onPrimary = Color.White, onSecondary = Color.White, onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F), onSurface = Color(0xFF1C1B1F),
)

@Composable
fun KomtrackMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

// --- KOMPONEN BARU: ELEGANT LIGHT BOKEH (Pedaran Cahaya Bergerak) ---
@Composable
fun ElegantLightBokeh() {
    val infiniteTransition = rememberInfiniteTransition(label = "bokehAnim")

    // Animasi Gerakan Lambat Melingkar (Orbit)
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(25000, easing = LinearEasing), repeatMode = RepeatMode.Restart), label = "angle"
    )

    // Animasi Denyut (Pulsing) Ukuran
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.2f,
        animationSpec = infiniteRepeatable(animation = tween(8000, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse), label = "pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // --- BOLA CAHAYA 1 (Ungu Utama - Kiri Atas) ---
        // Bergerak orbit pelan
        val centerX1 = width * 0.3f + cos(angle) * 50f
        val centerY1 = height * 0.3f + sin(angle) * 100f

        // Menggunakan Radial Gradient agar pinggirannya pudar (glow effect)
        val brush1 = Brush.radialGradient(
            colors = listOf(PurplePrimary.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(centerX1, centerY1),
            radius = 500f * pulseScale // Ukuran ikut berdenyut
        )
        drawCircle(brush = brush1, center = Offset(centerX1, centerY1), radius = 500f * pulseScale)


        // --- BOLA CAHAYA 2 (Aksen Pink/Tertiary - Kanan Bawah) ---
        // Bergerak orbit arah berlawanan
        val centerX2 = width * 0.7f + cos(angle + PI.toFloat()) * 80f
        val centerY2 = height * 0.7f + sin(angle + PI.toFloat()) * 60f

        val brush2 = Brush.radialGradient(
            colors = listOf(PurpleTertiary.copy(alpha = 0.2f), Color.Transparent),
            center = Offset(centerX2, centerY2),
            radius = 400f * pulseScale
        )
        drawCircle(brush = brush2, center = Offset(centerX2, centerY2), radius = 400f * pulseScale)

        // --- BOLA CAHAYA 3 (Putih Terang - Tengah) ---
        // Bergerak naik turun pelan
        val centerY3 = height * 0.5f + sin(angle * 2) * 40f
        val brush3 = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.4f), Color.Transparent),
            center = Offset(width * 0.5f, centerY3),
            radius = 300f
        )
        drawCircle(brush = brush3, center = Offset(width * 0.5f, centerY3), radius = 300f)
    }
}


// --- BACKGROUND UTAMA (GRADASI + BOKEH) ---
@Composable
fun AnimatedElegantBackground(
    isDarkTheme: Boolean,
    content: @Composable () -> Unit
) {
    if (isDarkTheme) {
        // Mode Gelap: Polos Elegan
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    } else {
        // Mode Terang: Gradasi Halus + Efek Bokeh Cahaya
        val infiniteTransition = rememberInfiniteTransition(label = "bgAnim")
        val color1 by infiniteTransition.animateColor(
            initialValue = GradientStart, targetValue = GradientEnd,
            animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse), label = "c1"
        )
        val color2 by infiniteTransition.animateColor(
            initialValue = GradientEnd, targetValue = GradientStart,
            animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse), label = "c2"
        )

        Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(colors = listOf(color1, color2)))) {
            // 1. Layer Cahaya Bokeh Bergerak
            ElegantLightBokeh()

            // 2. Layer Putih Transparan Tipis (Penyatu)
            Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.2f)))

            // 3. Konten Aplikasi
            content()
        }
    }
}