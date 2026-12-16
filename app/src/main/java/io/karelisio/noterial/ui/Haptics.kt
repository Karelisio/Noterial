package io.karelisio.noterial.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import io.karelisio.noterial.AppGraph

/** Clé SharedPreferences : « Vibrations de l'interface » (activées par défaut). Jamais pendant la frappe. */
const val PREF_HAPTICS = "vibrations_interface"
const val PREF_RHYME_BAR = "bandeau_rimes"
const val PREF_REPEATS = "reperes_repetitions"

private fun View.haptic(constant: Int) {
    if (AppGraph.prefs.getBoolean(PREF_HAPTICS, true)) performHapticFeedback(constant)
}

/** Cran : onglet, filtre, dossier, page, curseur. */
fun View.tick() = haptic(if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_TICK else HapticFeedbackConstants.CLOCK_TICK)

/** Bascule, insertion d'une rime. */
fun View.click() = haptic(HapticFeedbackConstants.CONTEXT_CLICK)

/** Prise d'un élément au début d'un glisser-déposer. */
fun View.grab() = haptic(if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.DRAG_START else HapticFeedbackConstants.LONG_PRESS)

/** Validation (dépôt connecté, import terminé, idée enregistrée…). */
fun View.confirm() = haptic(HapticFeedbackConstants.CONFIRM)

/** Erreur montrée à l'utilisateur. */
fun View.reject() = haptic(HapticFeedbackConstants.REJECT)

/** Lance [action] à chaque changement de [value], pas à la première composition (ni au retour sur l'écran). */
@Composable
fun <T> OnChange(value: T, action: (T) -> Unit) {
    val first = remember { booleanArrayOf(true) }
    val latest by rememberUpdatedState(action)
    LaunchedEffect(value) { if (first[0]) first[0] = false else latest(value) }
}
