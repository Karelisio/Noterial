package io.karelisio.noterial.ui.library

import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.data.LibraryItem
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.data.ftsQuery
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale

enum class Sort(val label: String, val comparator: Comparator<LibraryItem>) {
    UPDATED("Modifiés récemment", compareByDescending { it.text.updatedAt }),
    CREATED("Créés récemment", compareByDescending { it.text.createdAt }),
    TITLE("Titre (A → Z)", compareBy(Collator.getInstance(Locale.FRENCH)) { it.text.title.ifBlank { "￿" } }),
    COLOR("Couleur", compareBy<LibraryItem> { it.text.color.takeIf { c -> c > 0 } ?: 9 }.thenByDescending { it.text.updatedAt }), // sans couleur à la fin
}

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModel : ViewModel() {
    private val dao = AppGraph.dao
    private val stay = SharingStarted.WhileSubscribed(5_000)

    val folder = MutableStateFlow<String?>(null)
    val colorFilter = MutableStateFlow<Int?>(null) // appliqué à l'écran : les pastilles montrent les couleurs du dossier
    val query = MutableStateFlow("")
    val sort = MutableStateFlow(Sort.entries.firstOrNull { it.name == AppGraph.prefs.getString("sort", null) } ?: Sort.UPDATED)

    val folders = dao.observeFolders().stateIn(viewModelScope, stay, emptyList())

    /** null tant que la base n'a pas répondu (évite un état vide qui clignote). */
    val texts = combine(dao.observeLibrary(), folder, sort) { list, f, s ->
        list.filter { f == null || it.text.folder == f }.sortedWith(s.comparator)
    }.stateIn(viewModelScope, stay, null)

    val results = query.flatMapLatest { q ->
        val match = ftsQuery(q) ?: return@flatMapLatest flowOf(emptyList())
        combine(dao.search(match), dao.observeLibrary()) { ids, list ->
            val hits = ids.toSet()
            list.filter { it.text.id in hits }.sortedWith(Sort.UPDATED.comparator)
        }
    }.stateIn(viewModelScope, stay, emptyList())

    fun setSort(s: Sort) {
        sort.value = s
        AppGraph.prefs.edit { putString("sort", s.name) }
    }

    /** Ranger (dossier, couleur, épingle, archives) ne compte pas comme une modification : updatedAt inchangé. */
    fun update(texts: List<TextEntity>) {
        AppGraph.scope.launch { texts.forEach { dao.update(it) } }
    }

    /** Corbeille après [delayMs] (le temps de la rature), même si l'écran est quitté entre-temps. */
    fun trash(texts: List<TextEntity>, delayMs: Long) = AppGraph.scope.launch {
        delay(delayMs)
        val now = System.currentTimeMillis()
        texts.forEach { dao.update(it.copy(deletedAt = now)) }
    }
}
