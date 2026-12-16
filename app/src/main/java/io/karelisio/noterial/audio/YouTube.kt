package io.karelisio.noterial.audio

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Appli YouTube officielle, après Morphe. */
private const val YOUTUBE_PACKAGE = "com.google.android.youtube"

/** Morphe (YouTube patché, lecture en arrière-plan) ; la build expérimentale porte le suffixe `.exp`. */
val MORPHE_PACKAGES = listOf("app.morphe.android.youtube", "app.morphe.android.youtube.exp")

private val ID = Regex("[A-Za-z0-9_-]{11}")
private val HOSTS = setOf("youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com")
private val URL = Regex("""https?://\S+""")

/** Identifiant de la vidéo d'un lien YouTube (youtube.com, youtu.be, music.youtube.com), sinon null. */
fun youTubeId(url: String): String? {
    val m = Regex("""^https?://([^/?#]+)(/[^?#]*)?(\?[^#]*)?""").find(url.trim()) ?: return null
    val host = m.groupValues[1].lowercase()
    val path = m.groupValues[2]
    val query = m.groupValues[3].removePrefix("?").split('&').associate { it.substringBefore('=') to it.substringAfter('=', "") }
    val id = when {
        host == "youtu.be" -> path.removePrefix("/").substringBefore('/')
        host !in HOSTS -> null
        path == "/watch" -> query["v"]
        else -> Regex("^/(?:shorts|embed|live)/([^/]+)").find(path)?.groupValues?.get(1)
    }
    return id?.takeIf { ID.matches(it) }
}

fun isYouTube(uri: String?) = uri != null && youTubeId(uri) != null

/** Premier lien YouTube d'un texte partagé (« Regarde ça : https://youtu.be/… »), ponctuation finale retirée. */
fun youTubeLink(text: String): String? =
    URL.findAll(text).map { it.value.trimEnd('.', ',', ';', ':', '!', '?', ')', ']', '»', '"', '\'') }.firstOrNull { youTubeId(it) != null }

fun hasMorphe(context: Context) = MORPHE_PACKAGES.any { runCatching { context.packageManager.getPackageInfo(it, 0) }.isSuccess }

/** Lien de la vidéo [id] à la seconde [ms] (`&t=32s`), sans `t` au début. */
fun youTubeWatchUrl(id: String, ms: Long = 0): String {
    val s = ms / 1000
    return "https://www.youtube.com/watch?v=$id" + if (s > 0) "&t=${s}s" else ""
}

/** Ouvre la vidéo à [ms] dans Morphe, sinon l'appli YouTube, sinon le navigateur (au premier plan : Android ne permet pas d'y lancer une lecture en arrière-plan). */
fun openYouTube(context: Context, link: String, ms: Long = 0): Boolean {
    val id = youTubeId(link) ?: return false
    val intent = Intent(Intent.ACTION_VIEW, youTubeWatchUrl(id, ms).toUri())
    // Absent : ActivityNotFoundException ; activité non exportée : SecurityException.
    return (MORPHE_PACKAGES + YOUTUBE_PACKAGE + null).any { pkg -> runCatching { context.startActivity(Intent(intent).setPackage(pkg)) }.isSuccess }
}
