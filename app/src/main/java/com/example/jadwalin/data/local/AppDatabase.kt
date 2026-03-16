package com.example.jadwalin.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [JadwalEntity::class, AgendaEntity::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun jadwalDao(): JadwalDao
    abstract fun agendaDao(): AgendaDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        // Migrasi dari versi 1 ke 2: tambah kolom namaDosen
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE jadwal ADD COLUMN namaDosen TEXT NOT NULL DEFAULT ''")
            }
        }

        // Migrasi dari versi 2 ke 3: tambah tabel agenda custom per tanggal
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS agenda (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        tanggal TEXT NOT NULL,
                        judul TEXT NOT NULL,
                        waktu TEXT NOT NULL DEFAULT '',
                        catatan TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
            }
        }

        // Migrasi dari versi 3 ke 4: tambah warna agenda agar tanggal kalender bisa ditandai warna.
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE agenda ADD COLUMN colorHex TEXT NOT NULL DEFAULT '#B98068'")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "jadwal_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addMigrations(MIGRATION_2_3)
                    .addMigrations(MIGRATION_3_4)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}