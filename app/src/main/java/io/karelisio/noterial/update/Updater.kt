package io.karelisio.noterial.update

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.core.content.IntentCompat
import androidx.core.content.edit
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// --- logique pure (testée sur la JVM) ---

/** Comparaison numérique de versions X.Y.Z ; « v » initial et suffixe « -beta » ignorés, parties absentes = 0. */
fun compareVersions(a: String, b: String): Int {
    fun parts(v: String) = v.trim().removePrefix("v").removePrefix("V").substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
    val x = parts(a)
    val y = parts(b)
    for (i in 0 until maxOf(x.size, y.size)) {
        val c = x.getOrElse(i) { 0 }.compareTo(y.getOrElse(i) { 0 })
        if (c != 0) return c
    }
    return 0
}

const val CHECK_INTERVAL_MS = 6 * 3600 * 1000L

/** Vérification due toutes les 6 h ; une horloge qui a reculé la déclenche aussi. */
fun checkDue(lastCheck: Long, now: Long) = now - lastCheck !in 0 until CHECK_INTERVAL_MS

data class Release(val version: String, val notes: String, val apkUrl: String, val size: Long)

/** Release de l'API GitHub → version, changelog et premier asset `.apk` (null sans asset APK). */
fun parseRelease(json: JSONObject): Release? {
    val assets = json.optJSONArray("assets") ?: return null
    val apk = (0 until assets.length()).map(assets::getJSONObject)
        .firstOrNull { it.optString("name").endsWith(".apk", ignoreCase = true) } ?: return null
    return Release(
        json.getString("tag_name").removePrefix("v"),
        json.optString("body").takeUnless { json.isNull("body") }.orEmpty(),
        apk.getString("browser_download_url"),
        apk.optLong("size"),
    )
}

// --- état et réseau ---

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val release: Release) : UpdateState
    data class Downloading(val release: Release, val progress: Float) : UpdateState
    data class NeedsPermission(val release: Release, val apk: File) : UpdateState
    data class Installing(val release: Release) : UpdateState
    /** [release] nul : la vérification elle-même a échoué. */
    data class Failed(val message: String, val release: Release?) : UpdateState
}

val UpdateState.release: Release?
    get() = when (this) {
        is UpdateState.Available -> release
        is UpdateState.Downloading -> release
        is UpdateState.NeedsPermission -> release
        is UpdateState.Installing -> release
        is UpdateState.Failed -> release
        else -> null
    }

/** Mise à jour in-app depuis les Releases GitHub de Noterial (sans jeton) ; rien ne bloque l'usage de l'appli. */
object Updater {
    private const val LATEST = "https://api.github.com/repos/Karelisio/Noterial/releases/latest"
    private const val CHECKED_AT = "update_checked_at"

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state

    /** Au lancement au plus toutes les 6 h ; [force] (À propos) vérifie tout de suite et dit le résultat. */
    fun check(force: Boolean) {
        val s = _state.value
        if (s is UpdateState.Downloading || s is UpdateState.Installing || s is UpdateState.Checking) return
        val now = System.currentTimeMillis()
        if (!force && !checkDue(AppGraph.prefs.getLong(CHECKED_AT, 0), now)) return
        if (force) _state.value = UpdateState.Checking
        AppGraph.scope.launch {
            _state.value = try {
                val release = fetchLatest()
                AppGraph.prefs.edit { putLong(CHECKED_AT, now) }
                when {
                    release != null && compareVersions(release.version, BuildConfig.VERSION_NAME) > 0 -> UpdateState.Available(release)
                    force -> UpdateState.UpToDate
                    else -> UpdateState.Idle
                }
            } catch (e: IOException) {
                if (force) UpdateState.Failed("Pas de réseau : impossible de vérifier les mises à jour.", null) else UpdateState.Idle
            } catch (e: org.json.JSONException) {
                if (force) UpdateState.Failed("Réponse de GitHub illisible : réessaie plus tard.", null) else UpdateState.Idle
            }
        }
    }

    fun dismiss() {
        _state.value = UpdateState.Idle
    }

    private fun fetchLatest(): Release? {
        val c = URL(LATEST).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 15_000
            c.readTimeout = 15_000
            c.setRequestProperty("Accept", "application/vnd.github+json")
            c.setRequestProperty("User-Agent", "Noterial")
            if (c.responseCode == 404) return null // aucune release publiée
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
            return parseRelease(JSONObject(c.inputStream.bufferedReader().use { it.readText() }))
        } finally {
            c.disconnect()
        }
    }

    /** « Mettre à jour » : téléchargement dans le cache avec progression, puis installation. */
    fun start(context: Context, release: Release) {
        val app = context.applicationContext
        _state.value = UpdateState.Downloading(release, 0f)
        AppGraph.scope.launch {
            val apk = try {
                download(app, release)
            } catch (e: IOException) {
                _state.value = UpdateState.Failed("Téléchargement interrompu : vérifie ta connexion, puis réessaie.", release)
                return@launch
            }
            install(app, release, apk)
        }
    }

    private fun download(context: Context, r: Release): File {
        val dir = File(context.cacheDir, "update").apply { deleteRecursively(); mkdirs() }
        val file = File(dir, "noterial-${r.version}.apk")
        val c = URL(r.apkUrl).openConnection() as HttpURLConnection // suit la redirection vers le stockage GitHub
        try {
            c.connectTimeout = 15_000
            c.readTimeout = 30_000
            c.setRequestProperty("User-Agent", "Noterial")
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
            val total = c.contentLengthLong.takeIf { it > 0 } ?: r.size
            var done = 0L
            c.inputStream.use { input ->
                file.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) _state.value = UpdateState.Downloading(r, (done.toFloat() / total).coerceAtMost(1f))
                    }
                }
            }
            if (total > 0 && done != total) throw IOException("Téléchargement incomplet")
        } finally {
            c.disconnect()
        }
        return file
    }

    /** Installation par session PackageInstaller ; sans l'autorisation d'installer, on la demande puis on reprend ici. */
    fun install(context: Context, release: Release, apk: File) {
        val app = context.applicationContext
        if (!app.packageManager.canRequestPackageInstalls()) {
            _state.value = UpdateState.NeedsPermission(release, apk)
            return
        }
        _state.value = UpdateState.Installing(release)
        AppGraph.scope.launch {
            try {
                val installer = app.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                    setAppPackageName(app.packageName)
                    // Sans confirmation quand Noterial a elle-même installé la version en place (sinon Android demande).
                    setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }
                val id = installer.createSession(params)
                installer.openSession(id).use { session ->
                    session.openWrite("noterial.apk", 0, apk.length()).use { out ->
                        apk.inputStream().use { it.copyTo(out) }
                        session.fsync(out)
                    }
                    val status = PendingIntent.getBroadcast(
                        app, id, Intent(app, UpdateReceiver::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE, // le système y ajoute le statut
                    )
                    session.commit(status.intentSender)
                }
            } catch (e: Exception) {
                _state.value = UpdateState.Failed("Installation impossible : ${e.message ?: "erreur inconnue"}.", release)
            }
        }
    }

    internal fun onStatus(context: Context, intent: Intent) {
        val release = _state.value.release
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION ->
                IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
                    ?.let { context.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            PackageInstaller.STATUS_SUCCESS -> _state.value = UpdateState.Idle
            PackageInstaller.STATUS_FAILURE_ABORTED -> _state.value = release?.let { UpdateState.Available(it) } ?: UpdateState.Idle
            PackageInstaller.STATUS_FAILURE_STORAGE ->
                _state.value = UpdateState.Failed("Pas assez de place sur le téléphone pour installer la mise à jour.", release)
            else -> _state.value = UpdateState.Failed(
                "Installation impossible : ${intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE) ?: "erreur inconnue"}.",
                release,
            )
        }
    }
}

/** Statut de la session d'installation (dont l'écran de confirmation d'Android). */
class UpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = Updater.onStatus(context, intent)
}
