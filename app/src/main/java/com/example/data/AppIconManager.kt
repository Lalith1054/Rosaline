package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

enum class AppIconOption(
    val displayName: String,
    val aliasClassName: String
) {
    DEFAULT("Classic", "com.example.MainActivityDefault"),
    INVERTED("Inverted", "com.example.MainActivityInverted");

    companion object {
        fun fromName(name: String?): AppIconOption {
            return entries.firstOrNull { it.name == name } ?: DEFAULT
        }
    }
}

object AppIconManager {

    /**
     * Switches the active launcher activity-alias so the home screen icon updates between
     * Classic (white rose on crimson) and Inverted (crimson rose on white).
     */
    fun applyAppIcon(context: Context, option: AppIconOption) {
        val pm = context.packageManager
        val pkgName = context.packageName

        // Enable the newly selected alias first so the launcher always sees an active entry
        runCatching {
            val target = ComponentName(pkgName, option.aliasClassName)
            pm.setComponentEnabledSetting(
                target,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )

            AppIconOption.entries
                .filter { it != option }
                .forEach { other ->
                    val otherComponent = ComponentName(pkgName, other.aliasClassName)
                    pm.setComponentEnabledSetting(
                        otherComponent,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
        }.onFailure { err ->
            Log.w("AppIconManager", "Unable to toggle launcher alias: ${err.message}", err)
        }
    }
}
