package io.karelisio.noterial.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Palette de l'appli, utilisée quand l'utilisateur coupe les couleurs du fond d'écran.
private val Light = lightColorScheme(
    primary = Color(0xFF4F3FB8), onPrimary = Color.White,
    primaryContainer = Color(0xFFE4DFFF), onPrimaryContainer = Color(0xFF170065),
    secondary = Color(0xFF8A4A00), secondaryContainer = Color(0xFFFFDCC2),
    tertiary = Color(0xFF006B5E), tertiaryContainer = Color(0xFF9EF2DF),
    background = Color(0xFFFDF8FF), surface = Color(0xFFFDF8FF),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFC6BFFF), onPrimary = Color(0xFF2A1690),
    primaryContainer = Color(0xFF3F2EA5), onPrimaryContainer = Color(0xFFE4DFFF),
    secondary = Color(0xFFFFB77C), secondaryContainer = Color(0xFF693700),
    tertiary = Color(0xFF82D5C3), tertiaryContainer = Color(0xFF005047),
    background = Color(0xFF141218), surface = Color(0xFF141218),
)

@Composable
fun NoterialTheme(dynamic: Boolean = true, content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = when {
        dynamic && dark -> dynamicDarkColorScheme(context)
        dynamic -> dynamicLightColorScheme(context)
        dark -> Dark
        else -> Light
    }
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        typography = NoterialTypography,
        content = content,
    )
}
