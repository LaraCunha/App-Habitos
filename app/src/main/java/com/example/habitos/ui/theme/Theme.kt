package com.example.habitos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Paleta do tema claro
private val LightColorScheme = lightColorScheme(

    primary = Color(0xFF7855B4),
    onPrimary = Color.White,

    primaryContainer = Color(0xFFE9DDFB),
    onPrimaryContainer = Color(0xFF35244F),

    secondary = Color(0xFFA66D8E),
    onSecondary = Color.White,

    secondaryContainer = Color(0xFFF6E2EB),
    onSecondaryContainer = Color(0xFF573448),

    tertiary = Color(0xFF4F806C),
    tertiaryContainer = Color(0xFFDCEFE4),

    background = Color(0xFFFAF7FC),
    onBackground = Color(0xFF35244F),

    surface = Color.White,
    onSurface = Color(0xFF35244F),

    surfaceVariant = Color(0xFFF0EBF5),
    onSurfaceVariant = Color(0xFF625A70),

    surfaceContainer = Color(0xFFF7F2FA),
    surfaceContainerHigh = Color(0xFFF4EFF8),
    surfaceContainerHighest = Color.White,

    outline = Color(0xFF9589A3),
    outlineVariant = Color(0xFFE7DFED),

    error = Color(0xFFBA4358)
)

// Paleta do tema escuro
private val DarkColorScheme = darkColorScheme(

    primary = Color(0xFFC9ABF5),
    onPrimary = Color(0xFF382454),

    primaryContainer = Color(0xFF584075),
    onPrimaryContainer = Color(0xFFECDCFF),

    secondary = Color(0xFFE8AFCC),
    secondaryContainer = Color(0xFF593C4E),

    tertiary = Color(0xFF9DD3B8),

    background = Color(0xFF17141D),
    onBackground = Color(0xFFF1E8FA),

    surface = Color(0xFF231E2C),
    onSurface = Color(0xFFF1E8FA),

    surfaceVariant = Color(0xFF322B3C),
    onSurfaceVariant = Color(0xFFCCC0D8),

    surfaceContainer = Color(0xFF231E2C),
    surfaceContainerHigh = Color(0xFF292333),
    surfaceContainerHighest = Color(0xFF2D2637),

    outline = Color(0xFF91859F),
    outlineVariant = Color(0xFF42394E),

    error = Color(0xFFF1A0AE)
)

// Bordas arredondadas utilizadas no aplicativo
private val HabitosShapes = Shapes(

    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HabitosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HabitosTypography,
        shapes = HabitosShapes,
        content = content
    )
}