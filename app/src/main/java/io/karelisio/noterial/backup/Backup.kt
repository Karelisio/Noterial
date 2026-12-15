package io.karelisio.noterial.backup

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Base64
import androidx.core.app.NotificationCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker.Result
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.MainActivity
import io.karelisio.noterial.R
import io.karelisio.noterial.data.NoterialDb
import io.karelisio.noterial.data.SyncEntity
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.markdown.MarkdownCodec
import io.karelisio.noterial.ui.SaveStatus
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

data class BackupState(
    val repo: String? = null,
    val lastSentAt: Long = 0,
    val pending: Boolean = false,
    val sending: Boolean = false,
    val error: String? = null,
    val tokenRefused: Boolean = false,
    val conflicts: Int = 0,
    val copyFolder: String? = null,
    val lastCopyAt: Long = 0,
    val copyError: String? = null,
) {
    val status
        get() = when {
            repo == null -> SaveStatus.SAVED
            error != null -> SaveStatus.ERROR
            pending || sending -> SaveStatus.PENDING
            else -> SaveStatus.SENT
        }
}

/** Fichier Noterial trouvé dans un dépôt (Markdown avec un id dans le front matter). */
data class RemoteText(val path: String, val sha: String, val markdown: String)

/** Contenu Noterial d'un dépôt, lu à la connexion. */
class RemoteScan(val tree: Map<String, String>, val texts: List<RemoteText>)

/**
 * Sauvegarde : envoi GitHub (un commit par lot, Git Data API) et copie locale (SAF).
 * Le téléphone fait foi ; rien de distant n'est écrasé sans être d'abord importé comme un autre texte.
 */
@SuppressLint("StaticFieldLeak") // ne garde que le contexte de l'application
@OptIn(FlowPreview::class)
object Backup {
    const val EXTRA_OPEN = "open"
    const val OPEN_BACKUP = "backup"
    const val PUSH = "push"
    const val COPY = "copy"
    private const val REMIND = "remind"

    private const val TOKEN = "gh.token"
    private const val REPO = "gh.repo"
    private const val SENT_AT = "gh.sentAt"
    private const val SENT_UP_TO = "gh.sentUpTo"
    private const val ERROR = "gh.error"
    private const val REFUSED = "gh.refused"
    private const val CONFLICTS = "gh.conflicts"
    private const val CHANGED_AT = "changedAt"
    private const val COPY_URI = "copy.uri"
    private const val COPY_NAME = "copy.name"
    private const val COPY_AT = "copy.at"
    private const val COPY_UP_TO = "copy.upTo"
    private const val COPY_ERROR = "copy.error"
    private const val DEBOUNCE_MS = 30_000L

    private lateinit var app: Context // contexte de l'application
    private lateinit var db: NoterialDb
    private val prefs get() = AppGraph.prefs

    /** Envoi, fusion et changement de dépôt ne se chevauchent jamais. */
    private val pushLock = Mutex()
    private val copyLock = Mutex()
    private val sending = MutableStateFlow(false)
    private val _state = MutableStateFlow(BackupState())
    val state: StateFlow<BackupState> = _state

    fun init(context: Context, database: NoterialDb) {
        app = context.applicationContext
        db = database
        refresh()
        // Toute écriture des textes marque des changements ; on envoie 30 s après la dernière.
        AppGraph.scope.launch {
            db.invalidationTracker.createFlow("texts", "blocks", emitInitialState = false)
                .onEach { onLocalChange() }
                .debounce(DEBOUNCE_MS)
                .collect { schedule() }
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) schedule() })
        schedule() // reste d'une session précédente
    }

    // --- état ---

    private fun refresh() {
        val changed = prefs.getLong(CHANGED_AT, 0)
        _state.value = BackupState(
            repo = prefs.getString(REPO, null),
            lastSentAt = prefs.getLong(SENT_AT, 0),
            pending = changed > prefs.getLong(SENT_UP_TO, 0),
            sending = sending.value,
            error = prefs.getString(ERROR, null),
            tokenRefused = prefs.getBoolean(REFUSED, false),
            conflicts = prefs.getInt(CONFLICTS, 0),
            copyFolder = prefs.getString(COPY_NAME, null),
            lastCopyAt = prefs.getLong(COPY_AT, 0),
            copyError = prefs.getString(COPY_ERROR, null),
        )
    }

    private fun edit(block: android.content.SharedPreferences.Editor.() -> Unit) {
        prefs.edit(commit = true, action = block)
        refresh()
    }

    /** Jeton déchiffré (aussi pour changer de dépôt sans le recoller). */
    fun savedToken() = prefs.getString(TOKEN, null)?.let(TokenCipher::decrypt)

    private fun onLocalChange() {
        val wasPending = _state.value.pending
        edit { putLong(CHANGED_AT, System.currentTimeMillis()) }
        if (!wasPending && _state.value.repo != null) enqueue(REMIND, delayMs = TimeUnit.HOURS.toMillis(24), policy = ExistingWorkPolicy.REPLACE)
    }

    /** Lance ce qui a des changements en attente (copie locale sans réseau, envoi avec réseau). */
    fun schedule() {
        val changed = prefs.getLong(CHANGED_AT, 0)
        if (prefs.contains(COPY_URI) && changed > prefs.getLong(COPY_UP_TO, 0)) enqueue(COPY)
        if (prefs.contains(REPO) && changed > prefs.getLong(SENT_UP_TO, 0)) enqueue(PUSH)
    }

    fun sendNow() {
        if (prefs.contains(COPY_URI)) enqueue(COPY)
        if (prefs.contains(REPO)) enqueue(PUSH)
    }

    fun dismissConflicts() = edit { remove(CONFLICTS) }

    private fun enqueue(kind: String, delayMs: Long = 0, policy: ExistingWorkPolicy = ExistingWorkPolicy.APPEND_OR_REPLACE) {
        val request = OneTimeWorkRequestBuilder<BackupWorker>()
            .setInputData(workDataOf("kind" to kind))
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .apply { if (kind == PUSH) setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED)) }
            .build()
        WorkManager.getInstance(app).enqueueUniqueWork(kind, policy, request)
    }

    // --- connexion ---

    /**
     * Enregistre le jeton et le dépôt (déjà vérifiés). Autre dépôt : l'ancien n'est pas touché et tout sera envoyé au nouveau.
     * Même dépôt (jeton remplacé) : l'état d'envoi est gardé.
     */
    suspend fun connect(token: String, repo: String) {
        WorkManager.getInstance(app).cancelUniqueWork(PUSH)
        pushLock.withLock {
            val newRepo = repo != prefs.getString(REPO, null)
            if (newRepo) {
                AppGraph.backup.resetRemote()
                AppGraph.backup.cleanup()
            }
            edit {
                putString(TOKEN, TokenCipher.encrypt(token))
                putString(REPO, repo)
                listOf(ERROR, REFUSED).forEach(::remove)
                if (newRepo) listOf(SENT_AT, SENT_UP_TO, CONFLICTS).forEach(::remove)
            }
        }
        notifications().cancel(NOTIF_TOKEN)
    }

    suspend fun disconnect() {
        listOf(PUSH, REMIND).forEach(WorkManager.getInstance(app)::cancelUniqueWork)
        pushLock.withLock {
            AppGraph.backup.resetRemote()
            AppGraph.backup.cleanup()
            edit { listOf(TOKEN, REPO, SENT_AT, SENT_UP_TO, ERROR, REFUSED, CONFLICTS).forEach(::remove) }
        }
    }

    /** Lit les textes Noterial déjà présents dans [repo] (dépôt vide : rien). */
    fun scan(gh: GitHub, repo: String): RemoteScan {
        val branch = (gh.get("/repos/$repo") as JSONObject).getString("default_branch")
        val head = headCommit(gh, repo, branch) ?: return RemoteScan(emptyMap(), emptyList())
        val tree = tree(gh, repo, treeOf(gh, repo, head))
        val texts = tree.filterKeys { it.endsWith(".md") && ".memos/" !in it }.mapNotNull { (path, sha) ->
            val md = String(gh.blob(repo, sha))
            if (hasId(md)) RemoteText(path, sha, md) else null
        }
        return RemoteScan(tree, texts)
    }

    private fun hasId(md: String) = md.startsWith("---") &&
        md.lineSequence().drop(1).takeWhile { it != "---" }.any { it.startsWith("id:") && it.length > 4 }

    /** Fusion sans rien écraser (voir [merge]). Les mémos absents du téléphone sont téléchargés. */
    suspend fun mergeFrom(gh: GitHub, repo: String, scan: RemoteScan) = pushLock.withLock {
        val dao = AppGraph.dao
        val now = System.currentTimeMillis()
        for (rt in scan.texts) {
            val (text, blocks) = runCatching { MarkdownCodec.decode(rt.markdown) }.getOrNull() ?: continue
            val local = dao.text(text.id)
            when (merge(local?.let { MarkdownCodec.encode(it, dao.blocks(it.id)) }, rt.markdown)) {
                Merge.IMPORT -> AppGraph.writeLock.withLock { dao.save(text, blocks) }
                Merge.COPY -> githubCopy(text, blocks, now).let { (t, b) -> AppGraph.writeLock.withLock { dao.save(t, b) } }
                Merge.SAME -> Unit
            }
            // Le texte local (ou importé) prend la place du fichier distant au prochain envoi : la version distante est gardée.
            AppGraph.backup.setRemote(text.id, rt.path, rt.sha)
            val memos = memosDir(rt.path)
            val dir = File(app.filesDir, "memos/${text.id}")
            scan.tree.filterKeys { it.startsWith(memos) && '/' !in it.removePrefix(memos) }.forEach { (path, sha) ->
                val file = File(dir, path.removePrefix(memos))
                if (!file.exists()) {
                    dir.mkdirs()
                    file.writeBytes(gh.blob(repo, sha))
                }
            }
        }
    }

    // --- envoi GitHub ---

    private fun headCommit(gh: GitHub, repo: String, branch: String): String? = try {
        (gh.get("/repos/$repo/git/ref/heads/$branch") as JSONObject).getJSONObject("object").getString("sha")
    } catch (e: GitHubError) {
        if (e.code == 404 || e.code == 409) null else throw e // 409 : dépôt vide
    }

    /** Dépôt vide : la Git Data API a besoin d'un premier commit (README). Renvoie ce commit. */
    private fun initEmpty(gh: GitHub, repo: String, branch: String): String {
        val readme = "# Textes Noterial\n\nSauvegarde automatique de l'appli Noterial : un fichier Markdown par texte.\n"
        gh.put("/repos/$repo/contents/README.md", JSONObject().put("message", "Initialisation de la sauvegarde Noterial")
            .put("content", Base64.encodeToString(readme.toByteArray(), Base64.NO_WRAP)))
        return headCommit(gh, repo, branch) ?: throw IOException("Dépôt pas encore prêt")
    }

    /**
     * Vrai test d'écriture du jeton (`permissions.push` ne dit que les droits du compte) : un petit blob, invisible
     * (aucun commit ne le référence). Dépôt vide (409) : le premier commit README sert de test.
     */
    fun checkWrite(gh: GitHub, repo: String, branch: String) {
        try {
            gh.post("/repos/$repo/git/blobs", JSONObject().put("content", "noterial").put("encoding", "utf-8"))
        } catch (e: GitHubError) {
            when (e.code) {
                409 -> try {
                    initEmpty(gh, repo, branch)
                } catch (e: GitHubError) {
                    throw if (e.code == 403 || e.code == 404) writeRefused(e.code) else e
                }
                403, 404 -> throw writeRefused(e.code)
                else -> throw e
            }
        }
    }

    private fun writeRefused(code: Int) = GitHubError(code, "Ce jeton ne peut pas écrire dans ce dépôt : coche Contents › Read and write.")

    private fun treeOf(gh: GitHub, repo: String, commit: String) =
        (gh.get("/repos/$repo/git/commits/$commit") as JSONObject).getJSONObject("tree").getString("sha")

    /** Arbre récursif : chemin → sha des fichiers. */
    private fun tree(gh: GitHub, repo: String, treeSha: String): Map<String, String> {
        // shortcut: un arbre tronqué (> 100 000 fichiers) serait lu en partie, bien au-delà d'un carnet de textes.
        val entries = (gh.get("/repos/$repo/git/trees/$treeSha?recursive=1") as JSONObject).getJSONArray("tree")
        return (0 until entries.length()).map(entries::getJSONObject)
            .filter { it.getString("type") == "blob" }
            .associate { it.getString("path") to it.getString("sha") }
    }

    private suspend fun push() = pushLock.withLock {
        val repo = prefs.getString(REPO, null) ?: return@withLock
        val gh = GitHub(savedToken() ?: throw GitHubError(401, "Jeton illisible : reconnecte GitHub."))
        val started = System.currentTimeMillis()
        val branch = (gh.get("/repos/$repo") as JSONObject).getString("default_branch")
        val head = headCommit(gh, repo, branch) ?: initEmpty(gh, repo, branch)
        val baseTree = treeOf(gh, repo, head)
        val remote = tree(gh, repo, baseTree)

        // 1. Conflits : chaque version distante modifiée ailleurs devient un autre texte avant tout envoi.
        val conflictTitles = mutableListOf<String>()
        val seen = HashSet<String>()
        for (item in items()) {
            for (path in plan(item, remote).conflicts.filter(seen::add)) {
                val (text, blocks) = runCatching { MarkdownCodec.decode(String(gh.blob(repo, remote.getValue(path)))) }.getOrNull() ?: continue
                val (copy, copyBlocks) = githubCopy(text, blocks, System.currentTimeMillis())
                AppGraph.writeLock.withLock { AppGraph.dao.save(copy, copyBlocks) }
                // Version distante désormais gardée : un nouvel essai après un échec ne la recopie pas.
                if (path == item.sync?.remotePath || item.sync?.remotePath == null) AppGraph.backup.setRemote(item.id, path, remote.getValue(path))
                conflictTitles += text.title.ifBlank { "Sans titre" }
            }
        }

        // 2. Arbre du commit : un chemin → une entrée (contenu, blob existant ou suppression).
        val entries = LinkedHashMap<String, JSONObject>()
        fun put(path: String, sha: String?, content: String? = null) {
            entries[path] = JSONObject().put("path", path).put("mode", "100644").put("type", "blob").apply {
                if (content != null) put("content", content) else put("sha", sha ?: JSONObject.NULL)
            }
        }
        val done = mutableListOf<suspend () -> Unit>()
        for (item in items()) {
            val p = plan(item, remote)
            val (desired, md) = item.desired to item.markdown
            if (p.upload) put(desired!!, null, md)
            if (p.delete != null) {
                put(p.delete, null)
                // Mémos : déplacés avec le texte (même blob) ou retirés avec lui.
                val old = memosDir(p.delete)
                remote.filterKeys { it.startsWith(old) }.forEach { (path, sha) ->
                    put(path, null)
                    if (desired != null) put(memosDir(desired) + path.removePrefix(old), sha)
                }
            }
            if (desired != null) File(app.filesDir, "memos/${item.id}").listFiles()?.filter { it.isFile }?.forEach { f ->
                val path = memosDir(desired) + f.name
                val bytes = f.readBytes()
                val sha = gitBlobSha(bytes)
                if (remote[path] != sha && entries[path]?.optString("sha") != sha) {
                    val blob = gh.post("/repos/$repo/git/blobs", JSONObject().put("content", Base64.encodeToString(bytes, Base64.NO_WRAP)).put("encoding", "base64"))
                    put(path, blob.getString("sha"))
                }
            }
            if (p.upload || desired != item.sync?.remotePath || item.sha != item.sync?.remoteSha) done += {
                AppGraph.backup.setRemote(item.id, desired, item.sha)
                if (p.upload) AppGraph.backup.addVersion(item.id, md!!, System.currentTimeMillis())
            }
        }

        // 3. Un seul commit, puis la branche avance (refusé si quelqu'un a poussé entre-temps : nouvel essai).
        if (entries.isNotEmpty()) {
            val tree = gh.post("/repos/$repo/git/trees", JSONObject().put("base_tree", baseTree).put("tree", JSONArray(entries.values)))
            val n = entries.size
            val commit = gh.post("/repos/$repo/git/commits", JSONObject()
                .put("message", "Sauvegarde Noterial ($n fichier${if (n > 1) "s" else ""})")
                .put("tree", tree.getString("sha"))
                .put("parents", JSONArray().put(head)))
            withContext(NonCancellable) {
                gh.patch("/repos/$repo/git/refs/heads/$branch", JSONObject().put("sha", commit.getString("sha")))
                done.forEach { it() }
            }
        } else withContext(NonCancellable) { done.forEach { it() } }
        AppGraph.backup.cleanup()

        WorkManager.getInstance(app).cancelUniqueWork(REMIND)
        notifications().cancel(NOTIF_PENDING)
        edit {
            putLong(SENT_AT, System.currentTimeMillis())
            putLong(SENT_UP_TO, started)
            remove(ERROR)
            remove(REFUSED)
            if (conflictTitles.isNotEmpty()) putInt(CONFLICTS, prefs.getInt(CONFLICTS, 0) + conflictTitles.size)
        }
        if (conflictTitles.isNotEmpty()) notify(
            NOTIF_CONFLICT,
            "Conflit : les deux versions sont gardées",
            if (conflictTitles.size == 1) "« ${conflictTitles.first()} » avait changé sur GitHub : sa version GitHub est gardée comme un nouveau texte."
            else "${conflictTitles.size} textes avaient changé sur GitHub : leurs versions GitHub sont gardées comme nouveaux textes.",
        )
    }

    /** Un texte (ou un texte supprimé dont un fichier existe encore) et ce qu'il devrait être en ligne. */
    private class Item(val id: String, val sync: SyncEntity?, val desired: String?, val markdown: String?) {
        val sha = markdown?.let { gitBlobSha(it.toByteArray()) }
    }

    private suspend fun items(): List<Item> {
        val texts = AppGraph.backup.texts().associateBy(TextEntity::id)
        val rows = AppGraph.backup.syncRows().associateBy(SyncEntity::textId)
        return (texts.keys + rows.keys).map { id ->
            val text = texts[id]?.takeIf { it.deletedAt == null }
            Item(id, rows[id], text?.let(::textPath), text?.let { MarkdownCodec.encode(it, AppGraph.dao.blocks(id)) })
        }
    }

    private fun plan(item: Item, remote: Map<String, String>) = plan(item.desired, item.sha, item.sync?.remotePath, item.sync?.remoteSha, remote)

    // --- copie locale ---

    /** Dossier choisi (permission déjà persistée) : tout y sera écrit. */
    suspend fun setCopyFolder(uri: String, name: String) {
        copyLock.withLock {
            prefs.getString(COPY_URI, null)?.let(::releaseFolder)
            AppGraph.backup.resetCopy()
            edit { putString(COPY_URI, uri); putString(COPY_NAME, name); remove(COPY_ERROR); remove(COPY_AT) }
        }
        enqueue(COPY)
    }

    suspend fun clearCopyFolder() = copyLock.withLock {
        prefs.getString(COPY_URI, null)?.let(::releaseFolder)
        AppGraph.backup.resetCopy()
        AppGraph.backup.cleanup()
        edit { listOf(COPY_URI, COPY_NAME, COPY_AT, COPY_UP_TO, COPY_ERROR).forEach(::remove) }
    }

    private fun releaseFolder(uri: String) = runCatching {
        app.contentResolver.releasePersistableUriPermission(uri.toUri(), Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    }

    private suspend fun copy() = copyLock.withLock {
        val uri = prefs.getString(COPY_URI, null) ?: return@withLock
        val root = DocumentFile.fromTreeUri(app, uri.toUri())?.takeIf { it.canWrite() }
            ?: throw IOException("Dossier de copie inaccessible : choisis-le à nouveau.")
        val started = System.currentTimeMillis()
        for (item in items()) {
            val old = item.sync?.copyPath
            val desired = item.desired
            if (desired != null && (desired != old || item.sha != item.sync?.copySha)) write(root, desired, item.markdown!!.toByteArray())
            if (old != null && old != desired) {
                find(root, old)?.delete()
                find(root, memosDir(old))?.delete()
            }
            if (desired != null) File(app.filesDir, "memos/${item.id}").listFiles()?.filter { it.isFile }?.takeIf { it.isNotEmpty() }?.let { files ->
                val dir = dir(root, memosDir(desired))
                val present = dir.listFiles().mapNotNull { it.name }.toSet()
                files.filter { it.name !in present }.forEach { f -> write(dir, f.name, f.readBytes()) }
            }
            if (desired != old || item.sha != item.sync?.copySha) AppGraph.backup.setCopy(item.id, desired, item.sha)
        }
        AppGraph.backup.cleanup()
        edit { putLong(COPY_AT, System.currentTimeMillis()); putLong(COPY_UP_TO, started); remove(COPY_ERROR) }
    }

    private fun dir(root: DocumentFile, path: String): DocumentFile = path.split('/').filter { it.isNotEmpty() }.fold(root) { d, name ->
        d.findFile(name)?.takeIf { it.isDirectory } ?: d.createDirectory(name) ?: throw IOException("Impossible de créer le dossier $name")
    }

    private fun find(root: DocumentFile, path: String): DocumentFile? =
        path.split('/').filter { it.isNotEmpty() }.fold<String, DocumentFile?>(root) { d, name -> d?.findFile(name) }

    private fun write(root: DocumentFile, path: String, bytes: ByteArray) {
        val parent = dir(root, path.substringBeforeLast('/', ""))
        val name = path.substringAfterLast('/')
        // octet-stream : le nom est gardé tel quel (pas d'extension ajoutée).
        val file = parent.findFile(name) ?: parent.createFile("application/octet-stream", name) ?: throw IOException("Impossible d'écrire $name")
        (app.contentResolver.openOutputStream(file.uri, "wt") ?: throw IOException("Impossible d'écrire $name")).use { it.write(bytes) }
    }

    // --- travail en arrière-plan ---

    internal suspend fun run(kind: String, attempt: Int): Result {
        val retry = Result.retry()
        val ok = Result.success()
        val fail = Result.failure()
        return when (kind) {
            REMIND -> {
                if (_state.value.repo != null && _state.value.pending) notify(
                    NOTIF_PENDING, "Textes pas encore sauvegardés",
                    "Des changements attendent d'être envoyés sur GitHub depuis 24 h. Vérifie ta connexion ou la sauvegarde.",
                )
                ok
            }
            COPY -> try {
                copy()
                ok
            } catch (e: Exception) {
                edit { putString(COPY_ERROR, e.message ?: "Copie locale impossible.") }
                if (e is IOException && attempt < 3) retry else fail
            }
            else -> try {
                sending.value = true
                refresh()
                push()
                ok
            } catch (e: GitHubError) {
                when {
                    e.code == 401 -> {
                        edit { putString(ERROR, e.message); putBoolean(REFUSED, true) }
                        notify(NOTIF_TOKEN, "Jeton GitHub refusé", "La sauvegarde est en pause : le jeton a expiré ou a été révoqué. Remplace-le dans Réglages › Sauvegarde.", "Remplacer le jeton")
                        fail
                    }
                    e.code == 403 && "limite" !in e.message.orEmpty() || e.code == 404 -> {
                        edit { putString(ERROR, e.message) }
                        fail
                    }
                    else -> { // 409/422 (branche qui a bougé), 429, 5xx : on réessaie
                        if (attempt >= 2) edit { putString(ERROR, e.message) }
                        retry
                    }
                }
            } catch (e: IOException) {
                if (attempt >= 2) edit { putString(ERROR, "Envoi impossible pour l'instant (réseau). Nouvel essai automatique.") }
                retry
            } catch (e: Exception) {
                edit { putString(ERROR, "Envoi impossible : ${e.message ?: e.javaClass.simpleName}") }
                fail
            } finally {
                sending.value = false
                refresh()
            }
        }
    }

    // --- notifications ---

    private const val CHANNEL = "sauvegarde"
    private const val NOTIF_TOKEN = 1
    private const val NOTIF_PENDING = 2
    private const val NOTIF_CONFLICT = 3

    private fun notifications() = app.getSystemService(NotificationManager::class.java)

    private fun notify(id: Int, title: String, text: String, action: String? = null) {
        if (_state.value.repo == null) return
        if (app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        notifications().createNotificationChannel(NotificationChannel(CHANNEL, "Sauvegarde", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(
            app, id,
            Intent(app, MainActivity::class.java).putExtra(EXTRA_OPEN, OPEN_BACKUP).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_backup)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .apply { if (action != null) addAction(0, action, open) }
            .build()
        notifications().notify(id, notification)
    }
}

class BackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork() = Backup.run(inputData.getString("kind") ?: Backup.PUSH, runAttemptCount)
}
