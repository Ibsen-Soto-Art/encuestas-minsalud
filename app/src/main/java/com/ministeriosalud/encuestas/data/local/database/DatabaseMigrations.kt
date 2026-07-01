package com.ministeriosalud.encuestas.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migraciones explícitas de Room. No usar fallbackToDestructiveMigration
 * en producción: los datos de campo no se pueden perder.
 */
object DatabaseMigrations {

    /** v2: PIN local por encuestador (pin_hash/pin_salt), ver util/PinUtils.kt. */
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE usuarios ADD COLUMN pin_hash TEXT DEFAULT NULL")
            db.execSQL("ALTER TABLE usuarios ADD COLUMN pin_salt TEXT DEFAULT NULL")
        }
    }

    /** v3: bitácora de acciones administrativas sobre encuestadores. */
    val MIGRATION_2_3: Migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `log_acciones_admin` (
                    `id_log` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `id_admin` INTEGER NOT NULL,
                    `id_usuario_afectado` INTEGER NOT NULL,
                    `accion` TEXT NOT NULL,
                    `detalle` TEXT,
                    `fecha` INTEGER NOT NULL,
                    FOREIGN KEY(`id_admin`) REFERENCES `usuarios`(`id_usuario`) ON UPDATE NO ACTION ON DELETE NO ACTION,
                    FOREIGN KEY(`id_usuario_afectado`) REFERENCES `usuarios`(`id_usuario`) ON UPDATE NO ACTION ON DELETE NO ACTION
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_log_acciones_admin_id_admin` ON `log_acciones_admin` (`id_admin`)")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_log_acciones_admin_id_usuario_afectado` " +
                    "ON `log_acciones_admin` (`id_usuario_afectado`)"
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
