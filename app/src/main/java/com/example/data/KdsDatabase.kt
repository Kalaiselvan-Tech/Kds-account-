package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [PackageEntity::class, CustomerEntity::class, ReceiptEntity::class, AccountEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class KdsDatabase : RoomDatabase() {
  abstract fun kdsDao(): KdsDao

  companion object {
    @Volatile
    private var INSTANCE: KdsDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS `account_profile` (
            `id` INTEGER NOT NULL,
            `businessName` TEXT NOT NULL,
            `ownerName` TEXT NOT NULL,
            `description` TEXT NOT NULL,
            `phone` TEXT NOT NULL,
            `email` TEXT NOT NULL,
            `updatedAt` INTEGER NOT NULL,
            PRIMARY KEY(`id`)
          )
          """.trimIndent()
        )
      }
    }

    fun getInstance(context: Context): KdsDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          KdsDatabase::class.java,
          "kds_account_v2.db",
        )
          .addMigrations(MIGRATION_1_2)
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
