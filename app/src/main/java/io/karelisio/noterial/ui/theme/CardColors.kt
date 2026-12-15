package io.karelisio.noterial.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

val cardColorNames = listOf("Rouge", "Orange", "Jaune", "Vert", "Turquoise", "Bleu", "Violet", "Rose")
private val hues = floatArrayOf(4f, 26f, 48f, 125f, 175f, 212f, 268f, 328f)

/**
 * Couleur de fond d'un texte (0 = aucune). Teinte tournée d'au plus 15° vers la couleur
 * principale (comme MaterialColors.harmonize), tons clairs en thème clair, sombres en thème sombre :
 * le texte onSurface reste lisible dans les deux cas.
 */
@Composable
fun cardColor(index: Int): Color {
    val scheme = MaterialTheme.colorScheme
    if (index !in 1..8) return scheme.surfaceContainerHigh
    val primaryHsl = FloatArray(3).also { ColorUtils.colorToHSL(scheme.primary.toArgb(), it) }
    val hue = hues[index - 1]
    val delta = (primaryHsl[0] - hue + 540f) % 360f - 180f
    val harmonized = (hue + (delta * 0.5f).coerceIn(-15f, 15f) + 360f) % 360f
    return if (scheme.surface.luminance() < 0.5f) Color.hsl(harmonized, 0.32f, 0.24f)
    else Color.hsl(harmonized, 0.70f, 0.87f)
}
