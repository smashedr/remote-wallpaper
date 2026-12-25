package org.cssnr.remotewallpaper.data.remote

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Which screen(s) a remote should update.
 *
 * [SYSTEM] means "follow the system/default behavior" and is the default for new remotes so the
 * app can pick a sensible behavior without forcing a choice.
 */
enum class ScreenTarget {
    SYSTEM,
    HOME,
    LOCK,
    BOTH;

    companion object {
        fun fromName(name: String?): ScreenTarget =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

@Entity(tableName = "remotes")
data class Remote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val screenTargetName: String = ScreenTarget.SYSTEM.name,
    val enabled: Boolean = true,
) {
    val screenTarget: ScreenTarget
        get() = ScreenTarget.fromName(screenTargetName)
}

fun Remote.withScreenTarget(target: ScreenTarget): Remote = copy(screenTargetName = target.name)
