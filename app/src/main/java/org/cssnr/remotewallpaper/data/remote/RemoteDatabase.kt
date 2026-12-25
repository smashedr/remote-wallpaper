package org.cssnr.remotewallpaper.data.remote

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

@Database(
    entities = [Remote::class],
    version = 1,
    exportSchema = false,
)
abstract class RemoteDatabase : RoomDatabase() {
    abstract fun remoteDao(): RemoteDao

    companion object {
        @Volatile
        private var INSTANCE: RemoteDatabase? = null

        fun getInstance(context: Context): RemoteDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RemoteDatabase::class.java,
                    "remote_wallpaper.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
