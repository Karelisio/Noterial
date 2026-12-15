package io.karelisio.noterial.rhyme

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

/** Base Lexique 3.83 réduite (assets/lexique.db), copiée au premier usage puis ouverte en lecture seule. */
class Lexique(context: Context) {
    private val assets = context.assets
    private val file = File(context.noBackupFilesDir, "lexique.db")
    private val installedAt = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
    private val db by lazy { open() }
    val phonetizer = Phonetizer(::lookup)

    private fun lookup(word: String): String? =
        db.rawQuery("SELECT phon FROM words WHERE word = ?", arrayOf(word)).use { if (it.moveToFirst()) it.getString(0) else null }

    /** Rimes de [word] classées (riches, suffisantes, assonances ; puis fréquence). [syll] : 1, 2, 3, 4 (= 4 et plus) ou null. */
    fun rhymes(word: String, syll: Int?): List<Rhyme> {
        val w = word.lowercase()
        val phon = phonetizer.phon(w)
        val filter = when (syll) {
            null -> ""
            4 -> " AND syll >= 4"
            else -> " AND syll = $syll"
        }
        val found = ArrayList<Rhyme>()
        RhymeEngine.prefixes(phon).forEachIndexed { i, prefix ->
            // Intervalle [prefix, prefix+1) : la recherche par préfixe passe par l'index words_rev.
            val upper = prefix.dropLast(1) + (prefix.last() + 1)
            val limit = if (i < 2) 150 else 30
            db.rawQuery("SELECT word, phon, syll, freq FROM words WHERE rev >= ? AND rev < ?$filter ORDER BY freq DESC LIMIT $limit", arrayOf(prefix, upper)).use {
                while (it.moveToNext()) found += Rhyme(it.getString(0), it.getString(1), it.getInt(2), it.getDouble(3))
            }
        }
        return RhymeEngine.rank(w, phon, found)
    }

    private fun open(): SQLiteDatabase {
        // Recopie après chaque mise à jour de l'appli (la base embarquée a pu changer).
        if (!file.exists() || file.lastModified() < installedAt) {
            val tmp = File(file.path + ".tmp")
            assets.open("lexique.db").use { input -> tmp.outputStream().use { input.copyTo(it) } }
            tmp.renameTo(file)
        }
        return SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS)
    }
}
