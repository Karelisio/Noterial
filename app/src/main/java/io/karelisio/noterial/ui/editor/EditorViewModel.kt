package io.karelisio.noterial.ui.editor

import android.database.SQLException
import android.os.SystemClock
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.ui.text.TextRange
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.audio.memoDir
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.markdown.MarkdownCodec
import io.karelisio.noterial.rhyme.RhymeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

const val TITLE = "title"
private const val VERSION_GAP_MS = 5 * 60_000L

data class Doc(val text: TextEntity, val blocks: List<BlockEntity>) {
    val isEmpty get() = text.title.isBlank() && blocks.all { it.content.isBlank() }
    val size get() = text.title.length + blocks.sumOf { it.content.length }
}

/** Parties d'un bloc séparées par des lignes vides. */
fun stanzas(content: String) = content.split(Regex("\\n[ \\t]*\\n\\s*")).map { it.trim('\n') }.filter { it.isNotBlank() }

/** Partie changée entre deux états : début commun, puis fin commune (longueurs). */
fun changedRange(old: CharSequence, new: CharSequence): Pair<Int, Int> {
    val start = old.commonPrefixWith(new).length
    return start to old.drop(start).commonSuffixWith(new.drop(start)).length
}

/** Remplace seulement la partie qui change : le curseur va là où le texte a bougé, pas à la fin. */
private fun TextFieldState.changeTo(new: String) {
    if (text.contentEquals(new)) return
    val (start, tail) = changedRange(text, new)
    edit {
        replace(start, length - tail, new.substring(start, new.length - tail))
        selection = TextRange(new.length - tail)
    }
}

/** Charge (ou crée) le texte [id] ; chaque modification est écrite tout de suite dans Room. */
class EditorViewModel(private val id: String) : ViewModel() {
    private val dao = AppGraph.dao
    private val history = History<Doc>()
    private var saved: Doc? = null // dernier état écrit, protégé par AppGraph.writeLock
    private var fullest: Doc? = null // état le plus rempli de la session, protégé par AppGraph.writeLock
    private var touchedAt = 0L // dernière modification des paroles ou du titre, protégé par AppGraph.writeLock
    private var discarded = false
    private var versionCheckedAt = 0L

    var doc by mutableStateOf<Doc?>(null)
        private set
    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set

    /** Dernière écriture du texte, pour dire s'il est déjà envoyé. */
    var savedAt by mutableLongStateOf(0)
        private set
    /** Écriture refusée (téléphone plein) : nouvel essai toutes les 3 s. */
    var saveFailed by mutableStateOf(false)
        private set

    // Champs de saisie : alimentent [doc] à chaque frappe, et sont réalignés après annuler/rétablir.
    val title = TextFieldState()
    private val fields = HashMap<String, TextFieldState>()
    fun field(block: BlockEntity) = fields.getOrPut(block.id) { TextFieldState(block.content) }

    /** Champ à focaliser une fois affiché : [TITLE] pour un nouveau texte, sinon id du bloc tout juste ajouté. */
    var focusBlock by mutableStateOf<String?>(null)

    init {
        viewModelScope.launch {
            val loaded = AppGraph.writeLock.withLock { dao.text(id)?.let { Doc(it, dao.blocks(id)) } }
            val now = System.currentTimeMillis()
            doc = loaded ?: Doc(TextEntity(id = id, createdAt = now, updatedAt = now), listOf(newBlock(BlockType.COUPLET)))
            saved = doc
            fullest = loaded?.takeIf { !it.isEmpty }
            savedAt = loaded?.text?.updatedAt ?: 0
            touchedAt = doc!!.text.updatedAt
            open[id] = this@EditorViewModel
            title.setTextAndPlaceCursorAtEnd(doc!!.text.title)
            if (loaded == null || loaded.isEmpty) focusBlock = TITLE // aussi un texte créé par Partager, avec son instru
        }
    }

    /** Vrai si le titre a changé. */
    fun setTitle(title: String): Boolean {
        if (doc == null || doc?.text?.title == title) return false
        typed { it.copy(text = it.text.copy(title = title)) }
        return true
    }

    /** Vrai si le bloc a changé. */
    fun setContent(blockId: String, content: String): Boolean {
        val block = doc?.blocks?.find { it.id == blockId } ?: return false
        if (block.content == content) return false
        typed { it.mapBlock(blockId) { copy(content = content) } }
        return true
    }

    /** Insère [word] juste après le mot sous le curseur du bloc, séparé par des espaces. */
    fun insertWord(blockId: String, word: String) {
        val state = fields[blockId] ?: return
        val text = state.text
        val cursor = state.selection.start
        val at = RhymeEngine.wordAt(text, cursor)?.let { it.last + 1 } ?: cursor
        val before = if (at > 0 && !text[at - 1].isWhitespace()) " " else ""
        val after = if (at < text.length && !text[at].isWhitespace()) " " else ""
        state.edit {
            insert(at, before + word + after)
            selection = TextRange(at + before.length + word.length)
        }
        setContent(blockId, state.text.toString())
    }

    fun setType(blockId: String, type: BlockType) = structural { it.mapBlock(blockId) { copy(type = type.name) } }
    /** Repère de section dans l'instru (ms), null pour le retirer ; annulable. */
    fun setCue(blockId: String, ms: Long?) = structural { it.mapBlock(blockId) { copy(cueMs = ms) } }
    fun toggleCollapsed(blockId: String) = update { it.mapBlock(blockId) { copy(collapsed = !collapsed) } }
    fun delete(blockId: String) = structural { it.copy(blocks = it.blocks.filterNot { b -> b.id == blockId }) }

    fun duplicate(blockId: String) = structural { d ->
        val i = d.blocks.indexOfFirst { it.id == blockId }
        if (i < 0) d else d.copy(blocks = d.blocks.toMutableList().apply { add(i + 1, this[i].copy(id = UUID.randomUUID().toString())) })
    }

    /** Découpe un bloc à ses lignes vides ; les mémos et le repère restent sur le premier. */
    fun split(blockId: String) {
        val block = doc?.blocks?.find { it.id == blockId } ?: return
        val parts = stanzas(block.content)
        if (parts.size < 2) return
        structural { d ->
            d.copy(blocks = d.blocks.flatMap { b ->
                if (b.id != blockId) listOf(b)
                else parts.mapIndexed { i, part -> if (i == 0) b.copy(content = part) else newBlock(BlockType.valueOf(b.type)).copy(content = part) }
            })
        }
        syncFields()
    }

    /** Ajoute un bloc après [afterId] (à la fin si null) : un refrain suit un couplet, sinon un couplet. */
    fun addAfter(afterId: String?) {
        val d = doc ?: return
        val i = d.blocks.indexOfFirst { it.id == afterId }.takeIf { it >= 0 } ?: d.blocks.lastIndex
        val prev = d.blocks.getOrNull(i)
        val block = newBlock(if (prev?.type == BlockType.COUPLET.name) BlockType.REFRAIN else BlockType.COUPLET)
        structural { it.copy(blocks = it.blocks.toMutableList().apply { add(i + 1, block) }) }
        focusBlock = block.id
    }

    /** Un glisser complet = un seul instantané. */
    fun beginDrag() {
        doc?.let { history.record(it, SystemClock.uptimeMillis(), true) }
    }

    fun move(fromId: Any, toId: Any) = update { d ->
        val from = d.blocks.indexOfFirst { it.id == fromId }
        val to = d.blocks.indexOfFirst { it.id == toId }
        if (from < 0 || to < 0) d else d.copy(blocks = d.blocks.toMutableList().apply { add(to, removeAt(from)) })
    }

    /** Revient à une version de l'historique (titre et blocs) ; l'état actuel est d'abord gardé comme version. Annulable. */
    fun restoreVersion(markdown: String) {
        val d = doc ?: return
        val (text, blocks) = MarkdownCodec.decode(markdown)
        AppGraph.scope.launch { AppGraph.backup.addVersion(id, MarkdownCodec.encode(d.text, d.blocks), System.currentTimeMillis()) }
        history.record(d, SystemClock.uptimeMillis(), true)
        restore(d.copy(text = d.text.copy(title = text.title), blocks = blocks.map { it.copy(textId = id) }))
    }

    fun undo() = restore(doc?.let(history::undo))
    fun redo() = restore(doc?.let(history::redo))

    private fun restore(d: Doc?) {
        d ?: return
        update { d.copy(text = d.text.copy(instruUri = it.text.instruUri, bpm = it.text.bpm)) } // l'instru et son tempo ne font pas partie de l'historique
        syncFields()
    }

    /** Réaligne les champs de saisie sur [doc]. */
    private fun syncFields() {
        val d = doc ?: return
        title.changeTo(d.text.title)
        d.blocks.forEach { b -> fields[b.id]?.changeTo(b.content) }
    }

    /** Version reçue de GitHub pendant que le texte est ouvert ; refusée s'il reste une frappe à écrire. Annulable. Sous writeLock. */
    private fun show(received: Doc): Boolean {
        val d = doc ?: return false
        if (d !== saved || discarded) return false
        history.record(d, SystemClock.uptimeMillis(), true)
        saved = received
        fullest = received
        doc = received
        savedAt = received.text.updatedAt
        touchedAt = savedAt
        canUndo = history.canUndo
        canRedo = history.canRedo
        syncFields()
        return true
    }

    private fun typed(f: (Doc) -> Doc) = record(false, f)
    private fun structural(f: (Doc) -> Doc) = record(true, f)

    private fun record(structural: Boolean, f: (Doc) -> Doc) {
        val d = doc ?: return
        history.record(d, SystemClock.uptimeMillis(), structural)
        update(f)
    }

    private fun update(f: (Doc) -> Doc) {
        doc = doc?.let(f)
        canUndo = history.canUndo
        canRedo = history.canRedo
        persist()
    }

    // Pas de debounce : chaque écriture enregistre l'état le plus récent, les doublons sont sautés.
    private fun persist() {
        AppGraph.scope.launch {
            while (!write()) delay(3_000)
        }
    }

    /** Écrit le dernier état ; faux si le téléphone refuse (mémoire pleine). */
    private suspend fun write(): Boolean {
        try {
            AppGraph.writeLock.withLock {
                val d = doc ?: return@withLock
                if (discarded || d === saved) return@withLock
                val now = System.currentTimeMillis()
                // Seule l'écriture compte comme modification (pas le repli d'un bloc ni l'instru).
                val touched = saved?.let { it.text.title != d.text.title || it.blocks.map(::writing) != d.blocks.map(::writing) } ?: true
                if (touched) touchedAt = now
                dao.save(d.text.copy(updatedAt = touchedAt), d.blocks)
                // Historique : l'état d'avant cette écriture, au plus une version toutes les 5 min d'édition.
                val before = saved
                if (before != null && !before.isEmpty && now - versionCheckedAt >= VERSION_GAP_MS) {
                    versionCheckedAt = now
                    AppGraph.backup.addVersion(id, MarkdownCodec.encode(before.text, before.blocks), now, VERSION_GAP_MS)
                }
                // Texte vidé : son état le plus rempli est gardé tout de suite, sans attendre les 5 min.
                if (d.isEmpty) fullest?.let { AppGraph.backup.addVersion(id, MarkdownCodec.encode(it.text, it.blocks), now) }
                else if (d.size >= (fullest?.size ?: 0)) fullest = d
                saved = d
                savedAt = now
            }
            saveFailed = false
            return true
        } catch (_: SQLException) {
            saveFailed = true
            return false
        }
    }

    // Texte quitté vide, sans mémo ni instru : à la corbeille avec son contenu d'avant, ou supprimé s'il n'a jamais rien contenu.
    override fun onCleared() {
        open.remove(id, this)
        AppGraph.scope.launch {
            AppGraph.writeLock.withLock {
                val d = doc ?: return@withLock
                if (!d.isEmpty || d.text.instruUri != null || !memoDir(id).list().isNullOrEmpty()) return@withLock
                discarded = true
                val full = fullest
                when {
                    full != null -> dao.save(full.text.copy(deletedAt = System.currentTimeMillis()), full.blocks)
                    !AppGraph.backup.hasVersions(id) -> dao.hardDelete(id)
                }
            }
        }
    }

    /** Attache (ou retire, si null) l'instru : content:// à lecture autorisée durablement, fichier copié dans l'appli ou lien YouTube. */
    fun setInstru(uri: String?) = update { it.copy(text = it.text.copy(instruUri = uri)) }

    fun setBpm(bpm: Int) {
        if (doc?.text?.bpm != bpm) update { it.copy(text = it.text.copy(bpm = bpm)) }
    }

    /** Un mémo n'est rattaché qu'à un texte écrit en base (sinon il serait supprimé comme orphelin). */
    fun ensureSaved() {
        AppGraph.scope.launch {
            AppGraph.writeLock.withLock {
                val d = doc ?: return@withLock
                if (discarded || dao.text(id) != null) return@withLock
                dao.save(d.text.copy(updatedAt = System.currentTimeMillis()), d.blocks)
                saved = d
            }
        }
    }

    /** Entrée dans le titre : on passe au premier bloc. */
    fun focusFirstBlock() {
        val first = doc?.blocks?.firstOrNull()
        if (first == null) addAfter(null) else focusBlock = first.id
    }

    companion object {
        private val open = ConcurrentHashMap<String, EditorViewModel>()

        fun isOpen(id: String) = open.containsKey(id)

        /** Texte reçu de GitHub : montré tout de suite s'il est ouvert ; faux s'il est en cours d'écriture. */
        suspend fun receive(id: String, text: TextEntity, blocks: List<BlockEntity>): Boolean {
            val vm = open[id] ?: return true
            return withContext(Dispatchers.Main) { vm.show(Doc(text, blocks)) }
        }
    }

    private fun writing(b: BlockEntity) = Triple(b.id, b.type, b.content)

    private fun newBlock(type: BlockType) = BlockEntity(UUID.randomUUID().toString(), id, type.name, 0)

    private fun Doc.mapBlock(blockId: String, f: BlockEntity.() -> BlockEntity) =
        copy(blocks = blocks.map { if (it.id == blockId) it.f() else it })
}
