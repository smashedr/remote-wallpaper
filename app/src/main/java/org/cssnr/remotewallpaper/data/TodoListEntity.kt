package org.cssnr.remotewallpaper.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "todo_lists")
data class RemoteWallpaperEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val hideCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)