package io.karelisio.noterial

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import io.karelisio.noterial.audio.deleteOrphanMemos
import io.karelisio.noterial.backup.Backup
import io.karelisio.noterial.data.BackupDao
import io.karelisio.noterial.data.MIGRATIONS
import io.karelisio.noterial.data.NoterialDb
import io.karelisio.noterial.data.TextDao
import io.karelisio.noterial.rhyme.Lexique
import io.karelisio.noterial.widget.IdeaWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import java.io.File

class NoterialApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}

/** Dépendances de l'appli, sans framework d'injection. */
object AppGraph {
    lateinit var dao: TextDao
        private set
    lateinit var prefs: SharedPreferences
        private set
    lateinit var lexique: Lexique
        private set
    lateinit var backup: BackupDao
        private set
    /** Mémos vocaux : `memos/<textId>/<blockId>_<epochMs>.m4a`. */
    lateinit var memosRoot: File
        private set

    /** Survit aux écrans : une écriture lancée en quittant l'éditeur va jusqu'au bout. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Sérialise lectures et écritures de l'éditeur (une réouverture rapide lit la dernière frappe). */
    val writeLock = Mutex()

    fun init(context: Context) {
        val db = Room.databaseBuilder(context, NoterialDb::class.java, "noterial.db").addMigrations(*MIGRATIONS).build()
        dao = db.texts()
        backup = db.backup()
        prefs = context.getSharedPreferences("noterial", Context.MODE_PRIVATE)
        lexique = Lexique(context)
        memosRoot = File(context.filesDir, "memos")
        Backup.init(context, db)
        IdeaWidget.observe(context)
        scope.launch {
            dao.purge(System.currentTimeMillis() - 30L * 24 * 3600 * 1000)
            deleteOrphanMemos()
            // Prises coupées par la mort de l'appli : illisibles (fichier jamais terminé).
            context.cacheDir.listFiles { f -> f.name.startsWith("prise_") }?.forEach { it.delete() }
        }
    }
}
