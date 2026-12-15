package io.karelisio.noterial.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class BackupDao {
    /** Tous les textes, corbeille comprise (un texte à la corbeille voit son fichier retiré). */
    @Query("SELECT * FROM texts")
    abstract suspend fun texts(): List<TextEntity>

    @Query("SELECT * FROM sync")
    abstract suspend fun syncRows(): List<SyncEntity>

    @Query("INSERT OR IGNORE INTO sync(textId) VALUES (:id)")
    protected abstract suspend fun ensure(id: String)

    @Query("UPDATE sync SET remotePath = :path, remoteSha = :sha WHERE textId = :id")
    protected abstract suspend fun updateRemote(id: String, path: String?, sha: String?)

    @Query("UPDATE sync SET copyPath = :path, copySha = :sha WHERE textId = :id")
    protected abstract suspend fun updateCopy(id: String, path: String?, sha: String?)

    @Transaction
    open suspend fun setRemote(id: String, path: String?, sha: String?) {
        ensure(id)
        updateRemote(id, path, sha)
    }

    @Transaction
    open suspend fun setCopy(id: String, path: String?, sha: String?) {
        ensure(id)
        updateCopy(id, path, sha)
    }

    /** Oublie les lignes des textes supprimés dont plus aucun fichier n'existe. */
    @Query("DELETE FROM sync WHERE remotePath IS NULL AND copyPath IS NULL AND textId NOT IN (SELECT id FROM texts)")
    abstract suspend fun cleanup()

    /** Nouveau dépôt : tout est à envoyer. Les lignes des textes supprimés n'y ont rien à retirer. */
    @Query("UPDATE sync SET remotePath = NULL, remoteSha = NULL")
    abstract suspend fun resetRemote()

    @Query("UPDATE sync SET copyPath = NULL, copySha = NULL")
    abstract suspend fun resetCopy()

    @Query("SELECT COUNT(*) FROM texts WHERE deletedAt IS NULL")
    abstract suspend fun liveCount(): Int

    @Query("SELECT * FROM versions WHERE textId = :textId ORDER BY createdAt DESC, id DESC")
    abstract fun observeVersions(textId: String): Flow<List<VersionEntity>>

    @Query("SELECT * FROM versions WHERE textId = :textId ORDER BY createdAt DESC, id DESC LIMIT 1")
    protected abstract suspend fun lastVersion(textId: String): VersionEntity?

    @Insert
    protected abstract suspend fun insertVersion(v: VersionEntity)

    @Query("DELETE FROM versions WHERE textId = :textId AND id NOT IN (SELECT id FROM versions WHERE textId = :textId ORDER BY createdAt DESC, id DESC LIMIT :keep)")
    protected abstract suspend fun trimVersions(textId: String, keep: Int)

    /** Ajoute une version, sauf si elle est identique à la dernière ou si la dernière a moins de [minGapMs]. */
    @Transaction
    open suspend fun addVersion(textId: String, markdown: String, at: Long, minGapMs: Long = 0) {
        val last = lastVersion(textId)
        if (last != null && (last.markdown == markdown || at - last.createdAt < minGapMs)) return
        insertVersion(VersionEntity(textId = textId, markdown = markdown, createdAt = at))
        trimVersions(textId, 200)
    }
}
