package com.aether.launcher.data

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.view.View
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AppCategory(val label: String) {
    ALL("All"), SOCIAL("Social"), MEDIA("Media"), TOOLS("Tools"), GAMES("Games")
}

data class InstalledApp(
    val label: String,
    val packageName: String,
    val icon: Drawable,
    val category: AppCategory
)

class AppRepository(private val context: Context) {

    suspend fun loadApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val label = info.loadLabel(pm)?.toString().orEmpty()
                val icon = info.loadIcon(pm)
                InstalledApp(
                    label = label,
                    packageName = pkg,
                    icon = icon,
                    category = categorize(pkg, label)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun launchApp(packageName: String, anim: AppOpenAnimation, sourceView: View? = null) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val options = when (anim) {
            AppOpenAnimation.CONTAINER_SCALE -> sourceView?.let {
                ActivityOptions.makeScaleUpAnimation(it, 0, 0, it.width, it.height)
            }
            AppOpenAnimation.CIRCLE_REVEAL -> sourceView?.let {
                ActivityOptions.makeClipRevealAnimation(it, it.width / 2, it.height / 2, it.width, it.height)
            }
            AppOpenAnimation.FADE_UP -> ActivityOptions.makeCustomAnimation(
                context, android.R.anim.fade_in, android.R.anim.fade_out
            )
        }
        context.startActivity(launchIntent, options?.toBundle())
    }

    private fun categorize(pkg: String, label: String): AppCategory {
        val key = "$pkg $label".lowercase()
        return when {
            listOf("whatsapp", "telegram", "instagram", "facebook", "snap", "twitter", "discord", "message", "mail").any { key.contains(it) } -> AppCategory.SOCIAL
            listOf("youtube", "spotify", "music", "video", "netflix", "photo", "gallery", "camera", "mxplayer", "vlc").any { key.contains(it) } -> AppCategory.MEDIA
            listOf("game", "bgmi", "pubg", "freefire", "roblox", "minecraft", "chess", "ludo").any { key.contains(it) } -> AppCategory.GAMES
            else -> AppCategory.TOOLS
        }
    }
}
