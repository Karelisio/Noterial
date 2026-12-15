package io.karelisio.noterial.data

import androidx.room.Database
import androidx.room.RoomDatabase

// Pas de migrations avant la 1.0.0 : aucune base publiée.
@Database(entities = [TextEntity::class, BlockEntity::class, TextFts::class, SyncEntity::class, VersionEntity::class], version = 1, exportSchema = false)
abstract class NoterialDb : RoomDatabase() {
    abstract fun texts(): TextDao
    abstract fun backup(): BackupDao
}
