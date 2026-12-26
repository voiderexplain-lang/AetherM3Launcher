package com.aether.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

data class IconPackInfo(val label: String, val packageName: String)

/** Detects installed Nova / Apex / ADW / Lawnchair compatible third-party icon packs */
class IconPackLoader(private val context: Context) {
    private val actions = listOf(
        "org.adw.launcher.THEMES",
        "com.novalauncher.THEME",
        "com.anddoes.launcher.THEME",
        "com.teslacoilsw.launcher.THEME"
    )

    fun discoverInstalledPacks(): List<IconPackInfo> {
        val pm = context.packageManager
        val found = mutableMapOf<String, IconPackInfo>()
        actions.forEach { action ->
            val intent = Intent(action)
            pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).forEach { ri ->
                val pkg = ri.activityInfo.packageName
                if (!found.containsKey(pkg)) {
                    found[pkg] = IconPackInfo(ri.loadLabel(pm).toString(), pkg)
                }
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }
}
