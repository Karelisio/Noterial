package io.karelisio.noterial.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "texts")
data class TextEntity(
    @PrimaryKey val id: String,
    val title: String = "",
    val folder: String = "", // "" = sans dossier
    val color: Int = 0, // 0 = aucune, 1..8 = index de la palette
    val pinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
    val archivedAt: Long? = null,
    val instruUri: String? = null,
    val colorNoteKey: String? = null,
    val bpm: Int? = null, // tempo tapé
)

@Entity(
    tableName = "blocks",
    foreignKeys = [ForeignKey(TextEntity::class, ["id"], ["textId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("textId")],
)
data class BlockEntity(
    @PrimaryKey val id: String,
    val textId: String,
    val type: String, // nom d'un BlockType
    val position: Int,
    val content: String = "",
    val collapsed: Boolean = false,
    val cueMs: Long? = null, // repère de section dans l'instru
)

enum class BlockType(val label: String) { INTRO("Intro"), COUPLET("Couplet"), REFRAIN("Refrain"), PONT("Pont"), OUTRO("Outro"), VRAC("Vrac") }

fun blockLabel(type: String) = BlockType.entries.firstOrNull { it.name == type }?.label ?: type

/** Index plein texte : une ligne par texte, réécrite à chaque enregistrement. */
@Fts4(tokenizer = FtsOptions.TOKENIZER_UNICODE61, tokenizerArgs = ["remove_diacritics=2"], notIndexed = ["textId"])
@Entity(tableName = "text_fts")
data class TextFts(val textId: String, val title: String, val body: String)

/** Un texte et le contenu de ses blocs mis bout à bout (pour l'extrait des cartes). */
data class LibraryItem(@Embedded val text: TextEntity, val body: String)

/** Instru utilisée par un autre texte (menu « Instrus récentes »). */
data class RecentInstru(val uri: String, val title: String)

data class TitledBlock(val title: String, val content: String)

/**
 * État de sauvegarde d'un texte : chemin et sha du blob au dernier échange avec GitHub, puis écrits dans la copie locale.
 * Pas de clé étrangère : la ligne survit à la suppression définitive du texte pour que son fichier soit retiré.
 */
@Entity(tableName = "sync")
data class SyncEntity(
    @PrimaryKey val textId: String,
    val remotePath: String? = null,
    val remoteSha: String? = null,
    val copyPath: String? = null,
    val copySha: String? = null,
)

/** Mémo présent des deux côtés au dernier échange avec GitHub : dit si un mémo absent d'un côté y est nouveau ou effacé. */
@Entity(tableName = "memo_sync", primaryKeys = ["textId", "name"])
data class MemoSyncEntity(val textId: String, val name: String)

/** Version d'un texte pour l'historique : Markdown complet. */
@Entity(
    tableName = "versions",
    foreignKeys = [ForeignKey(TextEntity::class, ["id"], ["textId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("textId")],
)
data class VersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val textId: String,
    val markdown: String,
    val createdAt: Long,
)
