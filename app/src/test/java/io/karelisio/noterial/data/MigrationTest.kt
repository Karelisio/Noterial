package io.karelisio.noterial.data

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Base de la 1.0 ouverte par la version actuelle : Room vérifie le schéma obtenu, et les textes sont là. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class MigrationTest {
    private val v1 = listOf(
        """CREATE TABLE IF NOT EXISTS `texts` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `folder` TEXT NOT NULL, `color` INTEGER NOT NULL, `pinned` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `deletedAt` INTEGER, `instruUri` TEXT, `colorNoteKey` TEXT, PRIMARY KEY(`id`))""",
        """CREATE TABLE IF NOT EXISTS `blocks` (`id` TEXT NOT NULL, `textId` TEXT NOT NULL, `type` TEXT NOT NULL, `position` INTEGER NOT NULL, `content` TEXT NOT NULL, `collapsed` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`textId`) REFERENCES `texts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )""",
        """CREATE INDEX IF NOT EXISTS `index_blocks_textId` ON `blocks` (`textId`)""",
        """CREATE VIRTUAL TABLE IF NOT EXISTS `text_fts` USING FTS4(`textId` TEXT NOT NULL, `title` TEXT NOT NULL, `body` TEXT NOT NULL, tokenize=unicode61 `remove_diacritics=2`, notindexed=`textId`)""",
        """CREATE TABLE IF NOT EXISTS `sync` (`textId` TEXT NOT NULL, `remotePath` TEXT, `remoteSha` TEXT, `copyPath` TEXT, `copySha` TEXT, PRIMARY KEY(`textId`))""",
        """CREATE TABLE IF NOT EXISTS `versions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `textId` TEXT NOT NULL, `markdown` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`textId`) REFERENCES `texts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )""",
        """CREATE INDEX IF NOT EXISTS `index_versions_textId` ON `versions` (`textId`)""",
    )

    @Test
    fun oldestDatabaseKeepsItsTexts() = runBlocking {
        val context: Context = RuntimeEnvironment.getApplication()
        val file = context.getDatabasePath("vieille.db").apply { parentFile!!.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            v1.forEach(db::execSQL)
            db.execSQL("INSERT INTO texts(id, title, folder, color, pinned, createdAt, updatedAt) VALUES('t1', 'Néons', 'Vrac', 3, 1, 10, 20)")
            db.execSQL("INSERT INTO blocks(id, textId, type, position, content, collapsed) VALUES('b1', 't1', 'COUPLET', 0, 'La ville dort encore', 0)")
            db.execSQL("INSERT INTO text_fts(textId, title, body) VALUES('t1', 'Néons', 'La ville dort encore')")
            db.execSQL("INSERT INTO sync(textId, remotePath, remoteSha) VALUES('t1', 'neons-t1.md', 'abc')")
            db.execSQL("INSERT INTO versions(textId, markdown, createdAt) VALUES('t1', 'avant', 5)")
            db.version = 1
        }
        val db = Room.databaseBuilder(context, NoterialDb::class.java, "vieille.db").addMigrations(*MIGRATIONS).build()
        val text = db.texts().text("t1")!!
        assertEquals("Néons", text.title)
        assertNull(text.archivedAt)
        assertEquals("La ville dort encore", db.texts().blocks("t1").single().content)
        assertEquals("neons-t1.md", db.backup().syncRows().single().remotePath)
        assertEquals(true, db.backup().hasVersions("t1"))
        db.backup().setMemos("t1", listOf("b1_1.m4a"))
        assertEquals("b1_1.m4a", db.backup().memoRows().single().name)
        db.close()
    }
}
