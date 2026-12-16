package io.karelisio.noterial.audio

import io.karelisio.noterial.AppGraph
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Boucle A-B (ms). Un seul bouton la fait avancer : rien → A posé → A et B posés → rien. */
data class AbLoop(val a: Long? = null, val b: Long? = null) {
    val active get() = a != null && b != null

    /** Étape suivante depuis la position [pos] ; B avant A les échange, B trop près de A est ignoré. */
    fun next(pos: Long): AbLoop = when {
        a == null -> AbLoop(pos)
        b != null -> AbLoop()
        abs(pos - a) < MIN_LOOP_MS -> this
        else -> AbLoop(minOf(a, pos), maxOf(a, pos))
    }

    companion object {
        const val MIN_LOOP_MS = 250L
    }
}

const val MIN_SPEED = 0.5f
const val MAX_SPEED = 1.5f

/** Vitesse arrondie au cran de 0,05 et bornée à 0,5×–1,5×. */
fun snapSpeed(speed: Float) = ((speed * 20).roundToInt() / 20f).coerceIn(MIN_SPEED, MAX_SPEED)

fun formatSpeed(speed: Float) = String.format(Locale.FRENCH, "%.2f×", speed)

const val TAP_GAP_MS = 2_000L
private const val TAP_KEEP = 8

/** Tempo tapé : appuis (ms) depuis la dernière pause de plus de 2 s, les 8 derniers, moyenne des intervalles ; null sous deux appuis. */
fun tapTempo(taps: List<Long>): Int? {
    val start = taps.indices.lastOrNull { it > 0 && taps[it] - taps[it - 1] > TAP_GAP_MS } ?: 0
    val run = taps.drop(start).takeLast(TAP_KEEP)
    if (run.size < 2) return null
    return (60_000.0 * (run.size - 1) / (run.last() - run.first())).roundToInt()
}

/** « 1:05 », ou « 1:02:05 » au-delà d'une heure. */
fun formatDuration(ms: Long): String {
    val s = (ms.coerceAtLeast(0) + 500) / 1000
    return if (s >= 3600) String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
    else String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60)
}

/** Mémo vocal d'un bloc : `memos/<textId>/<blockId>_<epochMs>.m4a`. */
data class Memo(val file: File, val at: Long, val durationMs: Long = 0)

fun memoDir(textId: String) = File(AppGraph.memosRoot, textId)

fun memoFile(textId: String, blockId: String, at: Long) = File(memoDir(textId), "${blockId}_$at.m4a")

/** Mémos de [blockId] parmi les noms de fichiers d'un dossier, du plus ancien au plus récent : nom → date. */
fun memosOf(names: List<String>, blockId: String): List<Pair<String, Long>> =
    names.mapNotNull { name ->
        val at = name.removePrefix("${blockId}_").takeIf { it != name }?.removeSuffix(".m4a")?.toLongOrNull()
        if (at == null || !name.endsWith(".m4a")) null else name to at
    }.sortedBy { it.second }

/** Supprime les dossiers de mémos dont le texte n'existe plus (après une purge de la corbeille). */
suspend fun deleteOrphanMemos() {
    AppGraph.memosRoot.listFiles()?.forEach { if (AppGraph.dao.text(it.name) == null) it.deleteRecursively() }
}
