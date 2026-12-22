package io.karelisio.noterial.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
abstract class TextDao {
    // Jointure sur l'index plein texte : il contient déjà le corps concaténé dans l'ordre des blocs.
    @Query("SELECT t.*, f.body AS body FROM text_fts f JOIN texts t ON t.id = f.textId WHERE t.deletedAt IS NULL AND t.archivedAt IS NULL")
    abstract fun observeLibrary(): Flow<List<LibraryItem>>

    @Query("SELECT t.*, f.body AS body FROM text_fts f JOIN texts t ON t.id = f.textId WHERE t.deletedAt IS NOT NULL ORDER BY t.deletedAt DESC")
    abstract fun observeTrash(): Flow<List<LibraryItem>>

    @Query("SELECT t.*, f.body AS body FROM text_fts f JOIN texts t ON t.id = f.textId WHERE t.deletedAt IS NULL AND t.archivedAt IS NOT NULL ORDER BY t.archivedAt DESC")
    abstract fun observeArchive(): Flow<List<LibraryItem>>

    /** Derniers textes modifiés (widget). */
    @Query("SELECT t.*, f.body AS body FROM text_fts f JOIN texts t ON t.id = f.textId WHERE t.deletedAt IS NULL AND t.archivedAt IS NULL ORDER BY t.updatedAt DESC LIMIT :limit")
    abstract fun observeRecent(limit: Int): Flow<List<LibraryItem>>

    @Query("SELECT DISTINCT folder FROM texts WHERE deletedAt IS NULL AND archivedAt IS NULL AND folder != '' ORDER BY folder COLLATE NOCASE")
    abstract fun observeFolders(): Flow<List<String>>

    /** [match] : requête FTS déjà préparée (voir [ftsQuery]). */
    @Query("SELECT textId FROM text_fts WHERE text_fts MATCH :match")
    abstract fun search(match: String): Flow<List<String>>

    @Query("SELECT * FROM texts WHERE id = :id")
    abstract suspend fun text(id: String): TextEntity?

    @Query("SELECT * FROM blocks WHERE textId = :id ORDER BY position")
    abstract suspend fun blocks(id: String): List<BlockEntity>

    /** Blocs des autres textes (hors corbeille) avec leur titre : rimes déjà utilisées ailleurs. */
    @Query("SELECT t.title AS title, b.content AS content FROM blocks b JOIN texts t ON t.id = b.textId WHERE t.deletedAt IS NULL AND t.id != :id")
    abstract suspend fun otherBlocks(id: String): List<TitledBlock>

    /** Dernières instrus des autres textes (hors corbeille), la plus récemment modifiée d'abord. */
    @Query("SELECT instruUri AS uri, title, MAX(updatedAt) AS lastUsed FROM texts WHERE id != :id AND deletedAt IS NULL AND instruUri IS NOT NULL GROUP BY instruUri ORDER BY lastUsed DESC LIMIT :limit")
    abstract suspend fun recentInstrus(id: String, limit: Int): List<RecentInstru>

    /** Uuid ColorNote des textes déjà importés, hors corbeille : un texte supprimé peut être réimporté. */
    @Query("SELECT colorNoteKey FROM texts WHERE colorNoteKey IS NOT NULL AND deletedAt IS NULL")
    abstract suspend fun colorNoteKeys(): List<String>

    @Update
    abstract suspend fun update(text: TextEntity)

    @Upsert
    protected abstract suspend fun upsert(text: TextEntity)

    @Insert
    protected abstract suspend fun insertBlocks(blocks: List<BlockEntity>)

    @Insert
    protected abstract suspend fun insertFts(row: TextFts)

    @Query("DELETE FROM blocks WHERE textId = :id")
    protected abstract suspend fun deleteBlocks(id: String)

    @Query("DELETE FROM text_fts WHERE textId = :id")
    protected abstract suspend fun deleteFts(id: String)

    @Query("DELETE FROM texts WHERE id = :id")
    protected abstract suspend fun deleteText(id: String)

    @Query("DELETE FROM text_fts WHERE textId IN (SELECT id FROM texts WHERE deletedAt < :before)")
    protected abstract suspend fun purgeFts(before: Long)

    @Query("DELETE FROM texts WHERE deletedAt < :before")
    protected abstract suspend fun purgeTexts(before: Long)

    /** Réécrit le texte, ses blocs (dans l'ordre de la liste) et sa ligne d'index. */
    @Transaction
    open suspend fun save(text: TextEntity, blocks: List<BlockEntity>) {
        upsert(text) // pas de REPLACE : il supprimerait les blocs en cascade
        deleteBlocks(text.id)
        insertBlocks(blocks.mapIndexed { i, b -> b.copy(textId = text.id, position = i) })
        deleteFts(text.id)
        insertFts(TextFts(text.id, text.title, blocks.joinToString("\n") { it.content }))
    }

    @Query("SELECT id FROM blocks WHERE id IN (:ids) AND textId != :textId")
    protected abstract suspend fun takenBlocks(ids: List<String>, textId: String): List<String>

    /** Blocs lus dans un fichier, prêts pour [save] : un id répété ou déjà pris par un autre texte est remplacé. */
    suspend fun withFreeIds(textId: String, blocks: List<BlockEntity>): List<BlockEntity> {
        val taken = takenBlocks(blocks.map { it.id }, textId).toHashSet()
        return blocks.map { if (taken.add(it.id)) it else it.copy(id = UUID.randomUUID().toString()) }
    }

    @Transaction
    open suspend fun hardDelete(id: String) {
        deleteFts(id)
        deleteText(id) // blocs supprimés en cascade
    }

    /** Supprime définitivement les textes mis à la corbeille avant [before]. */
    @Transaction
    open suspend fun purge(before: Long) {
        purgeFts(before)
        purgeTexts(before)
    }
}

/** Transforme la saisie en requête préfixe FTS (`mot*` pour chaque mot), ou null si rien à chercher. */
fun ftsQuery(input: String): String? =
    input.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
        .takeIf { it.isNotEmpty() }
        ?.joinToString(" ") { "$it*" }
