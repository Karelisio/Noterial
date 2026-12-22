package io.karelisio.noterial.backup

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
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
import io.karelisio.noterial.audio.isYouTube
import io.karelisio.noterial.audio.memoDir
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.NoterialDb
import io.karelisio.noterial.data.SyncEntity
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.markdown.MarkdownCodec
import io.karelisio.noterial.ui.SaveStatus
import io.karelisio.noterial.ui.editor.EditorViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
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
import java.io.OutputStream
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
    val sentUpTo: Long = 0,
    val progress: String? = null, // « 12 / 340 » pendant une grosse récupération
) {
    val status
        get() = when {
            error != null || copyError != null -> SaveStatus.ERROR
            repo == null -> SaveStatus.SAVED
            sending -> SaveStatus.SYNCING
            pending -> SaveStatus.PENDING
            else -> SaveStatus.SENT
        }
}

/**
 * Sauvegarde : synchro GitHub dans les deux sens (un commit par lot, Git Data API) et copie locale (SAF).
 * Rien n'est écrasé : changé d'un seul côté, le texte suit ; changé des deux côtés, les deux versions sont gardées.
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
    private const val RECEIVE_GAP_MS = 60_000L
    private const val MEMO_BATCH_BYTES = 20_000_000L // un envoi trop long serait coupé par Android (10 min)
    private const val PUBLIC = -1 // code de [GitHubError] : dépôt devenu public

    private lateinit var app: Context // contexte de l'application
    private lateinit var db: NoterialDb
    private val prefs get() = AppGraph.prefs

    /** Envoi, fusion et changement de dépôt ne se chevauchent jamais. */
    private val pushLock = Mutex()
    private val copyLock = Mutex()
    private val sending = MutableStateFlow(false)
    @Volatile private var progress: String? = null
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
        ProcessLifecycleOwner.get().lifecycle.addObserver(LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_STOP) schedule()
            if (e == Lifecycle.Event.ON_START) receiveSoon()
        })
        schedule() // reste d'une session précédente
        // Appli tuée juste après une écriture, avant d'avoir noté le changement : la copie compare tout (GitHub le fait à l'ouverture).
        if (prefs.contains(COPY_URI)) enqueue(COPY, policy = ExistingWorkPolicy.KEEP)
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
            sentUpTo = prefs.getLong(SENT_UP_TO, 0),
            progress = progress,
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

    /** Un mémo n'est pas dans la base : l'éditeur signale lui-même une prise rangée ou effacée. */
    fun memoChanged() {
        AppGraph.scope.launch {
            onLocalChange()
            schedule()
        }
    }

    /** Appli ouverte : prend ce qui a changé sur un autre téléphone. */
    private fun receiveSoon() {
        if (prefs.contains(REPO) && !prefs.getBoolean(REFUSED, false) && System.currentTimeMillis() - prefs.getLong(SENT_AT, 0) !in 0 until RECEIVE_GAP_MS)
            enqueue(PUSH, policy = ExistingWorkPolicy.KEEP)
    }

    /** Lance ce qui a des changements en attente (copie locale sans réseau, envoi avec réseau). */
    fun schedule() {
        val changed = prefs.getLong(CHANGED_AT, 0)
        if (prefs.contains(COPY_URI) && changed > prefs.getLong(COPY_UP_TO, 0)) enqueue(COPY)
        // Jeton refusé : inutile d'insister avant qu'il soit remplacé.
        if (prefs.contains(REPO) && !prefs.getBoolean(REFUSED, false) && changed > prefs.getLong(SENT_UP_TO, 0)) enqueue(PUSH)
    }

    /** Tout de suite : passe devant un nouvel essai repoussé à plus tard. */
    fun sendNow() {
        if (prefs.contains(COPY_URI)) enqueue(COPY, policy = ExistingWorkPolicy.REPLACE)
        if (prefs.contains(REPO)) enqueue(PUSH, policy = ExistingWorkPolicy.REPLACE)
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

    // --- réception ---

    /** Id d'un texte Noterial, null pour tout autre fichier (README…). */
    private fun idOf(md: String): String? {
        val lines = md.lines()
        val end = lines.drop(1).indexOf("---")
        if (lines.first() != "---" || end < 0) return null
        return lines.subList(1, end + 1).firstOrNull { it.startsWith("id:") }?.substringAfter(":")?.trim()
            ?.takeIf { it.matches(Regex("[\\w-]+")) } // l'id nomme aussi un dossier du téléphone
    }

    private fun decode(md: String) = runCatching { MarkdownCodec.decode(md) }.getOrNull()

    /** Shas des fichiers `.md` du dépôt qui ne sont pas des textes : lus une seule fois. */
    private val foreign = HashSet<String>()

    /** Fichier d'un texte sur GitHub ; [markdown] null : contenu déjà connu, pas téléchargé. */
    private class RemoteText(val path: String, val sha: String, val markdown: String?)

    /**
     * Prend sur GitHub ce qui a changé ailleurs, texte par texte : un arrêt au milieu reprend au prochain passage.
     * Renvoie les textes à laisser de côté cette fois (en cours d'écriture) ; [conflicts] reçoit les titres gardés en double.
     */
    private suspend fun receive(gh: GitHub, repo: String, remote: Map<String, String>, conflicts: MutableList<String>): Set<String> {
        val items = items().associateBy { it.id }
        val owners = HashMap<String, Item>()
        items.values.forEach { i -> i.desired?.let { owners[it] = i } }
        items.values.forEach { i -> i.sync?.remotePath?.let { owners[it] = i } }

        val found = HashSet<String>()
        val skipped = HashSet<String>()
        suspend fun settle(id: String, rt: RemoteText) {
            found += id
            if (!settle(gh, repo, id, items[id], rt, conflicts)) skipped += id
        }

        val (known, news) = remote.entries.filter { it.key.endsWith(".md") && ".memos/" !in it.key }
            .partition { (path, sha) -> owners[path]?.let { sha == it.sync?.remoteSha || sha == it.sha } == true }
        // Le fichier suivi d'abord : un second fichier avec le même id est un double.
        known.sortedBy { (path, _) -> path != owners.getValue(path).sync?.remotePath }.forEach { (path, sha) ->
            val id = owners.getValue(path).id
            if (id !in found) settle(id, RemoteText(path, sha, null))
        }
        val todo = news.filter { it.value !in foreign }.sortedBy { it.key !in owners }
        todo.forEachIndexed { n, (path, sha) ->
            if (todo.size > 5) {
                progress = "${n + 1} / ${todo.size}"
                refresh()
            }
            val md = String(gh.blob(repo, sha))
            val id = owners[path]?.id ?: idOf(md)
            when {
                id == null -> foreign += sha
                id !in found -> settle(id, RemoteText(path, sha, md))
                else -> keepCopy(md, path)?.let { AppGraph.backup.setRemote(it.id, path, sha) } ?: run { foreign += sha }
            }
        }

        val tracked = items.values.filter { it.sync?.remotePath != null }
        val gone = tracked.filter { it.id !in found }
        if (!wiped(gone.size, tracked.size, found.size)) gone.filter { incoming(it.sha, it.sync?.remoteSha, null) == Incoming.TRASH }.forEach { item ->
            val ok = AppGraph.writeLock.withLock {
                val text = AppGraph.dao.text(item.id)
                if (text == null || EditorViewModel.isOpen(item.id) || localSha(text) != item.sha) return@withLock false
                AppGraph.dao.update(text.copy(deletedAt = System.currentTimeMillis()))
                AppGraph.backup.setRemote(item.id, null, null)
                true
            }
            if (!ok) skipped += item.id
        }
        return skipped
    }

    /** Aligne le texte [id] ([item] null : inconnu ici) sur son fichier GitHub ; faux s'il est en cours d'écriture. */
    private suspend fun settle(gh: GitHub, repo: String, id: String, item: Item?, rt: RemoteText, conflicts: MutableList<String>): Boolean {
        val base = item?.sync?.remoteSha
        val action = incoming(item?.sha, base, rt.sha)
        if (action != Incoming.NONE) {
            val remote = decode(rt.markdown!!)
            val winner = when {
                remote == null -> Winner.BOTH // illisible : gardé tel quel
                action == Incoming.PULL -> Winner.REMOTE
                else -> winner(base?.let { oldVersion(gh, repo, it) }, MarkdownCodec.decode(item!!.markdown!!), remote)
            }
            if (winner == Winner.REMOTE) return pull(id, item?.sha, rt, remote!!)
            if (winner == Winner.BOTH) keepCopy(rt.markdown, rt.path)?.let { conflicts += remote?.first?.title.orEmpty().ifBlank { "Sans titre" } }
        }
        if (item?.sync?.remotePath != rt.path || base != rt.sha) AppGraph.backup.setRemote(id, rt.path, rt.sha)
        return true
    }

    /** Version du dernier échange, relue sur GitHub (null si elle n'y est plus). */
    private fun oldVersion(gh: GitHub, repo: String, sha: String) = try {
        decode(String(gh.blob(repo, sha)))
    } catch (e: GitHubError) {
        if (e.code == 404 || e.code == 422) null else throw e
    }

    /** Remplace le texte par sa version GitHub ; l'ancienne reste dans l'historique. Rien si le texte a changé depuis [expected]. */
    private suspend fun pull(id: String, expected: String?, rt: RemoteText, remote: Pair<TextEntity, List<BlockEntity>>): Boolean = AppGraph.writeLock.withLock {
        val dao = AppGraph.dao
        val local = dao.text(id)
        if (local?.takeIf { it.deletedAt == null }?.let { localSha(it) } != expected) return false
        // Une instru en fichier reste propre à ce téléphone (elle n'est pas dans le Markdown).
        val text = remote.first.copy(id = id, instruUri = remote.first.instruUri ?: local?.instruUri?.takeUnless(::isYouTube))
        val blocks = dao.withFreeIds(id, remote.second)
        if (!EditorViewModel.receive(id, text, blocks)) return false
        if (local != null) AppGraph.backup.addVersion(id, MarkdownCodec.encode(local, dao.blocks(id)), System.currentTimeMillis())
        dao.save(text, blocks)
        AppGraph.backup.setRemote(id, rt.path, rt.sha)
        true
    }

    private suspend fun localSha(text: TextEntity) = gitBlobSha(MarkdownCodec.encode(text, AppGraph.dao.blocks(text.id)).toByteArray())

    /** Garde [md] comme un autre texte (ou tel quel dans un bloc Vrac s'il est illisible) ; null si cette copie existe déjà. */
    private suspend fun keepCopy(md: String, path: String, origin: String = "GitHub"): TextEntity? {
        val now = System.currentTimeMillis()
        val (text, blocks) = decode(md) ?: TextEntity("", path.substringAfterLast('/'), createdAt = now, updatedAt = now)
            .let { it to listOf(BlockEntity("", "", BlockType.VRAC.name, 0, md)) }
        val (copy, copyBlocks) = otherVersion(text, blocks, now, origin = origin)
        return AppGraph.writeLock.withLock {
            fun writing(b: List<BlockEntity>) = b.map { it.type to it.content }
            val same = AppGraph.backup.texts().any { it.title == copy.title && it.deletedAt == null && writing(AppGraph.dao.blocks(it.id)) == writing(copyBlocks) }
            if (same) return null
            AppGraph.dao.save(copy, copyBlocks)
            copy
        }
    }

    /** Relit les textes et mémos d'une copie locale, sans rien écraser. Renvoie le nombre de textes ajoutés. */
    suspend fun importFolder(uri: Uri): Int = withContext(Dispatchers.IO) {
        var added = 0
        suspend fun read(dir: DocumentFile) {
            val files = dir.listFiles()
            for (f in files) {
                val name = f.name ?: continue
                if (f.isDirectory && !name.endsWith(".memos")) read(f)
                if (f.isDirectory || !name.endsWith(".md")) continue
                val md = app.contentResolver.openInputStream(f.uri)?.use { String(it.readBytes()) } ?: continue
                val id = idOf(md) ?: continue
                val (text, blocks) = decode(md) ?: continue
                val local = AppGraph.writeLock.withLock {
                    val here = AppGraph.dao.text(id)
                    if (here != null && here.deletedAt == null) return@withLock here
                    if (here != null) AppGraph.backup.addVersion(id, MarkdownCodec.encode(here, AppGraph.dao.blocks(id)), System.currentTimeMillis())
                    AppGraph.dao.save(text, AppGraph.dao.withFreeIds(id, blocks))
                    null
                }
                if (local == null) added++
                else if (winner(null, local to AppGraph.dao.blocks(id), text to blocks) == Winner.BOTH && keepCopy(md, name, "dossier") != null) added++
                files.firstOrNull { it.name == name.removeSuffix(".md") + ".memos" }?.listFiles()?.forEach { m ->
                    val memo = m.name ?: return@forEach
                    app.contentResolver.openInputStream(m.uri)?.use { input -> saveMemo(id, memo) { input.copyTo(it) } }
                }
            }
        }
        read(DocumentFile.fromTreeUri(app, uri) ?: throw IOException("Dossier inaccessible."))
        memoChanged()
        added
    }

    /** Écrit un mémo reçu, d'un bloc : jamais de fichier à moitié écrit dans le dossier des mémos. */
    private fun saveMemo(textId: String, name: String, write: (OutputStream) -> Unit) {
        val target = File(memoDir(textId), File(name).name)
        if (target.exists()) return
        target.parentFile?.mkdirs()
        val tmp = File.createTempFile("memo", null, app.cacheDir)
        try {
            tmp.outputStream().use(write)
            if (!tmp.renameTo(target)) throw IOException("Impossible d'écrire un mémo.")
        } finally {
            tmp.delete()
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
        sync(GitHub(savedToken() ?: throw GitHubError(401, "Jeton illisible : reconnecte GitHub.")), repo)
    }

    /** Un passage complet : reçoit ce qui a changé sur GitHub, puis envoie ce qui a changé ici. */
    internal suspend fun sync(gh: GitHub, connected: String) {
        val started = System.currentTimeMillis()
        val info = gh.get("/repos/$connected") as JSONObject
        if (!info.optBoolean("private")) throw GitHubError(PUBLIC, "Ton dépôt est devenu public : la sauvegarde est en pause. Repasse-le en privé sur GitHub, ou change de dépôt.")
        val repo = info.getString("full_name") // dépôt renommé : GitHub ne redirige que les lectures
        if (repo != connected) edit { putString(REPO, repo) }
        val branch = info.getString("default_branch")
        val head = headCommit(gh, repo, branch) ?: initEmpty(gh, repo, branch)
        val baseTree = treeOf(gh, repo, head)
        val remote = tree(gh, repo, baseTree)

        // 1. Réception : ce qui a changé ailleurs entre dans le téléphone avant tout envoi.
        val conflictTitles = mutableListOf<String>()
        val skipped = receive(gh, repo, remote, conflictTitles)

        // 2. Arbre du commit : un chemin → une entrée (contenu, blob existant ou suppression).
        val entries = LinkedHashMap<String, JSONObject>()
        fun put(path: String, sha: String?, content: String? = null) { entries[path] = GitHub.treeEntry(path, sha, content) }
        val done = mutableListOf<suspend () -> Unit>()
        val memoRows = AppGraph.backup.memoRows().groupBy({ it.textId }, { it.name })
        var budget = MEMO_BATCH_BYTES
        for (item in items()) {
            if (item.id in skipped) continue
            val stored = item.sync?.remotePath?.takeIf { it in remote }
            val p = plan(item.desired, item.sha, stored, remote)
            if (p.upload) put(item.desired!!, null, item.markdown)
            if (p.delete != null) put(p.delete, null)

            val from = stored?.let(::memosDir)
            val there = if (from == null) emptyMap() else remote.filterKeys { it.startsWith(from) }.mapKeys { it.key.removePrefix(from) }
            val known = memoRows[item.id].orEmpty().toSet()
            val memos: Set<String>
            if (item.desired == null) {
                there.keys.forEach { put(from + it, null) }
                memos = emptySet()
            } else {
                val dir = memoDir(item.id)
                val here = dir.list().orEmpty().filterTo(HashSet()) { it.substringBeforeLast('_') in item.blockIds }
                val m = memoPlan(here, there.keys, if (from == null) emptySet() else known, item.blockIds)
                m.deleteLocal.forEach { File(dir, it).delete() }
                m.download.forEach { name -> saveMemo(item.id, name) { it.write(gh.blob(repo, there.getValue(name))) } }
                m.deleteRemote.forEach { put(from + it, null) }
                val to = memosDir(item.desired)
                if (from != to) (there.keys - m.deleteRemote).forEach { // déplacés avec le texte (même blob)
                    put(from + it, null)
                    put(to + it, there[it])
                }
                val sent = m.upload.filter { name ->
                    if (budget <= 0) return@filter false
                    val bytes = File(dir, name).readBytes()
                    budget -= bytes.size
                    val blob = gh.post("/repos/$repo/git/blobs", JSONObject().put("content", Base64.encodeToString(bytes, Base64.NO_WRAP)).put("encoding", "base64"))
                    put(to + name, blob.getString("sha"))
                    true
                }
                memos = (there.keys intersect (here + m.download)) + sent
            }
            done += {
                if (item.desired != item.sync?.remotePath || item.sha != item.sync?.remoteSha) AppGraph.backup.setRemote(item.id, item.desired, item.sha)
                if (memos != known) AppGraph.backup.setMemos(item.id, memos)
                if (p.upload && AppGraph.dao.text(item.id) != null) AppGraph.backup.addVersion(item.id, item.markdown!!, System.currentTimeMillis())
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

        val more = budget <= 0 // il reste peut-être des mémos : un autre commit suit
        WorkManager.getInstance(app).cancelUniqueWork(REMIND)
        notifications().cancel(NOTIF_PENDING)
        edit {
            putLong(SENT_AT, System.currentTimeMillis())
            putLong(SENT_UP_TO, if (more) 0 else started)
            remove(ERROR)
            remove(REFUSED)
            if (conflictTitles.isNotEmpty()) putInt(CONFLICTS, prefs.getInt(CONFLICTS, 0) + conflictTitles.size)
        }
        if (more) enqueue(PUSH)
        if (conflictTitles.isNotEmpty()) notify(
            NOTIF_CONFLICT,
            "Conflit : les deux versions sont gardées",
            if (conflictTitles.size == 1) "« ${conflictTitles.first()} » a changé des deux côtés : la version GitHub est gardée comme un nouveau texte."
            else "${conflictTitles.size} textes ont changé des deux côtés : leurs versions GitHub sont gardées comme nouveaux textes.",
        )
    }

    /** Un texte (ou un texte supprimé dont un fichier existe encore) et ce qu'il devrait être en ligne. */
    private class Item(val id: String, val sync: SyncEntity?, val desired: String?, val markdown: String?, val blockIds: Set<String>) {
        val sha = markdown?.let { gitBlobSha(it.toByteArray()) }
    }

    private suspend fun items(): List<Item> {
        val texts = AppGraph.backup.texts().associateBy(TextEntity::id)
        val rows = AppGraph.backup.syncRows().associateBy(SyncEntity::textId)
        return (texts.keys + rows.keys).map { id ->
            val text = texts[id]?.takeIf { it.deletedAt == null }
            val blocks = if (text == null) emptyList() else AppGraph.dao.blocks(id)
            Item(id, rows[id], text?.let(::textPath), text?.let { MarkdownCodec.encode(it, blocks) }, blocks.mapTo(HashSet()) { it.id })
        }
    }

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
            if (desired != null && (desired != old || item.sha != item.sync.copySha)) write(root, desired, item.markdown!!.toByteArray())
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
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                edit { putString(COPY_ERROR, e.message ?: "Copie locale impossible.") }
                if (e is IOException && attempt < 3) retry else {
                    notify(NOTIF_COPY, "Copie locale en panne", "Tes textes ne sont plus copiés dans le dossier choisi. Vérifie-le dans Réglages › Sauvegarde.")
                    fail
                }
            }
            else -> try {
                sending.value = true
                refresh()
                push()
                ok
            } catch (e: CancellationException) {
                throw e // arrêté par Android ou remplacé : pas un échec
            } catch (e: GitHubError) {
                when {
                    e.code == PUBLIC -> {
                        edit { putString(ERROR, e.message) }
                        notify(NOTIF_TOKEN, "Dépôt GitHub public", e.message!!)
                        fail
                    }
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
                progress = null
                refresh()
            }
        }
    }

    // --- notifications ---

    private const val CHANNEL = "sauvegarde"
    private const val NOTIF_TOKEN = 1
    private const val NOTIF_PENDING = 2
    private const val NOTIF_CONFLICT = 3
    private const val NOTIF_COPY = 4

    private fun notifications() = app.getSystemService(NotificationManager::class.java)

    private fun notify(id: Int, title: String, text: String, action: String? = null) {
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
            .setOnlyAlertOnce(true) // même problème qui dure : pas de nouvelle alerte
            .apply { if (action != null) addAction(0, action, open) }
            .build()
        notifications().notify(id, notification)
    }
}

class BackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork() = Backup.run(inputData.getString("kind") ?: Backup.PUSH, runAttemptCount)
}
