package org.cssnr.remotewallpaper.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@Database(
    entities = [_root_ide_package_.org.cssnr.remotewallpaper.data.RemoteWallpaperEntity::class, _root_ide_package_.org.cssnr.remotewallpaper.data.TodoItemEntity::class],
    version = 4,
    exportSchema = false,
)
abstract class RemoteWallpaperDatabase : RoomDatabase() {
    abstract fun todoListDao(): org.cssnr.remotewallpaper.data.RemoteWallpaperDao

    companion object {

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE todo_items ADD COLUMN category TEXT")
            }
        }

        @Volatile
        private var instance: RemoteWallpaperDatabase? = null

        fun get(context: Context): RemoteWallpaperDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RemoteWallpaperDatabase::class.java,
                    "todolist.db",
                ).addMigrations(MIGRATION_3_4).build().also { instance = it }
            }
    }
}