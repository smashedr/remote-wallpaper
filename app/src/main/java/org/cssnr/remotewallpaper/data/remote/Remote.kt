package org.cssnr.remotewallpaper.data.remote

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "remotes")
data class Remote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val lockScreen: Boolean = true,
    val homeScreen: Boolean = true,
    val enabled: Boolean = true,
)
