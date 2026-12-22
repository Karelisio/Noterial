package io.karelisio.noterial.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

@Database(entities = [TextEntity::class, BlockEntity::class, TextFts::class, SyncEntity::class, VersionEntity::class, MemoSyncEntity::class], version = 4)
abstract class NoterialDb : RoomDatabase() {
    abstract fun texts(): TextDao
    abstract fun backup(): BackupDao
}

/** 1.2.0 : archives. */
val MIGRATION_1_2 = Migration(1, 2) { it.execSQL("ALTER TABLE texts ADD COLUMN archivedAt INTEGER") }

/** 1.4.0 : tempo tapé, repères de section. */
val MIGRATION_2_3 = Migration(2, 3) {
    it.execSQL("ALTER TABLE texts ADD COLUMN bpm INTEGER")
    it.execSQL("ALTER TABLE blocks ADD COLUMN cueMs INTEGER")
}

/** 1.6.0 : synchro des mémos. */
val MIGRATION_3_4 = Migration(3, 4) {
    it.execSQL("CREATE TABLE IF NOT EXISTS `memo_sync` (`textId` TEXT NOT NULL, `name` TEXT NOT NULL, PRIMARY KEY(`textId`, `name`))")
}

val MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
