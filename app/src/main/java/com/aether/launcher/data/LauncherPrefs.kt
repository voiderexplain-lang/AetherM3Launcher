package com.aether.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "aether_launcher_prefs")

enum class ThemePalette(val label: String) {
    LAVENDER("Lavender"), OCEAN("Ocean"), SAGE("Sage"), ROSE("Rose")
}

enum class SurfaceMode(val label: String) {
    LIGHT("Light"), DARK("Dark"), AMOLED("AMOLED")
}

enum class SwipeAnimation(val label: String) {
    SLIDE("Slide"), DEPTH("Depth"), ZOOM("Zoom"), CUBE("Cube"), FADE("Fade")
}

enum class AppOpenAnimation(val label: String) {
    CONTAINER_SCALE("Container Scale"), FADE_UP("Fade Up"), CIRCLE_REVEAL("Circle Reveal")
}

enum class IconShape(val label: String, val cornerPercent: Int) {
    CIRCLE("Circle", 50), SQUIRCLE("Squircle", 28), ROUNDED("Rounded", 18)
}

enum class ControlCenterAnim(val label: String) {
    SLIDE_DOWN("Slide Down"),
    SCALE_FADE("Scale Fade"),
    SPRING_BOUNCE("Spring Bounce"),
    BLUR_REVEAL("Blur Reveal")
}

data class ControlCenterConfig(
    val blurRadiusDp: Float = 42f,
    val tileAlpha: Float = 0.16f,
    val tintAlpha: Float = 0.24f,
    val tileSizeDp: Float = 56f,
    val cornerRadiusDp: Float = 28f,
    val sliderHeightDp: Float = 122f,
    val gridSpacingDp: Float = 12f,
    val columns: Int = 4,
    val showLabels: Boolean = false,
    val contourGlow: Boolean = true,
    val openAnim: ControlCenterAnim = ControlCenterAnim.SPRING_BOUNCE,
    val animDurationMs: Int = 340
)

data class LauncherSettings(
    val palette: ThemePalette = ThemePalette.LAVENDER,
    val surfaceMode: SurfaceMode = SurfaceMode.DARK,
    val useDynamicColors: Boolean = true,
    val swipeAnimation: SwipeAnimation = SwipeAnimation.DEPTH,
    val appOpenAnimation: AppOpenAnimation = AppOpenAnimation.CONTAINER_SCALE,
    val themedIcons: Boolean = true,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val iconSizeDp: Float = 54f,
    val showIconLabels: Boolean = true,
    val selectedIconPack: String = "",
    val wallpaperBlurDp: Float = 0f,
    val wallpaperDim: Float = 0.18f,
    val wallpaperParallax: Boolean = true,
    val hiddenPackages: Set<String> = emptySet(),
    val vaultPin: String = "1234",
    val shizukuScale: Float = 0.75f,
    val cc: ControlCenterConfig = ControlCenterConfig()
)

class LauncherPrefs(private val context: Context) {

    private object Keys {
        val PALETTE = stringPreferencesKey("palette")
        val SURFACE = stringPreferencesKey("surface")
        val DYNAMIC = booleanPreferencesKey("dynamic_colors")
        val SWIPE_ANIM = stringPreferencesKey("swipe_anim")
        val OPEN_ANIM = stringPreferencesKey("open_anim")
        val THEMED_ICONS = booleanPreferencesKey("themed_icons")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_SIZE = floatPreferencesKey("icon_size")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val ICON_PACK = stringPreferencesKey("icon_pack")
        val WALL_BLUR = floatPreferencesKey("wall_blur")
        val WALL_DIM = floatPreferencesKey("wall_dim")
        val WALL_PARALLAX = booleanPreferencesKey("wall_parallax")
        val HIDDEN_PKGS = stringSetPreferencesKey("hidden_pkgs")
        val VAULT_PIN = stringPreferencesKey("vault_pin")
        val SHIZUKU_SCALE = floatPreferencesKey("shizuku_scale")

        // ColorOS 17 Control Center customization keys
        val CC_BLUR = floatPreferencesKey("cc_blur")
        val CC_TILE_ALPHA = floatPreferencesKey("cc_tile_alpha")
        val CC_TINT_ALPHA = floatPreferencesKey("cc_tint_alpha")
        val CC_TILE_SIZE = floatPreferencesKey("cc_tile_size")
        val CC_CORNER = floatPreferencesKey("cc_corner")
        val CC_SLIDER_H = floatPreferencesKey("cc_slider_h")
        val CC_SPACING = floatPreferencesKey("cc_spacing")
        val CC_COLS = intPreferencesKey("cc_cols")
        val CC_LABELS = booleanPreferencesKey("cc_labels")
        val CC_GLOW = booleanPreferencesKey("cc_glow")
        val CC_ANIM = stringPreferencesKey("cc_anim")
        val CC_ANIM_MS = intPreferencesKey("cc_anim_ms")
    }

    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { p ->
        LauncherSettings(
            palette = p[Keys.PALETTE]?.let { runCatching { ThemePalette.valueOf(it) }.getOrNull() } ?: ThemePalette.LAVENDER,
            surfaceMode = p[Keys.SURFACE]?.let { runCatching { SurfaceMode.valueOf(it) }.getOrNull() } ?: SurfaceMode.DARK,
            useDynamicColors = p[Keys.DYNAMIC] ?: true,
            swipeAnimation = p[Keys.SWIPE_ANIM]?.let { runCatching { SwipeAnimation.valueOf(it) }.getOrNull() } ?: SwipeAnimation.DEPTH,
            appOpenAnimation = p[Keys.OPEN_ANIM]?.let { runCatching { AppOpenAnimation.valueOf(it) }.getOrNull() } ?: AppOpenAnimation.CONTAINER_SCALE,
            themedIcons = p[Keys.THEMED_ICONS] ?: true,
            iconShape = p[Keys.ICON_SHAPE]?.let { runCatching { IconShape.valueOf(it) }.getOrNull() } ?: IconShape.SQUIRCLE,
            iconSizeDp = p[Keys.ICON_SIZE] ?: 54f,
            showIconLabels = p[Keys.SHOW_LABELS] ?: true,
            selectedIconPack = p[Keys.ICON_PACK] ?: "",
            wallpaperBlurDp = p[Keys.WALL_BLUR] ?: 0f,
            wallpaperDim = p[Keys.WALL_DIM] ?: 0.18f,
            wallpaperParallax = p[Keys.WALL_PARALLAX] ?: true,
            hiddenPackages = p[Keys.HIDDEN_PKGS] ?: emptySet(),
            vaultPin = p[Keys.VAULT_PIN] ?: "1234",
            shizukuScale = p[Keys.SHIZUKU_SCALE] ?: 0.75f,
            cc = ControlCenterConfig(
                blurRadiusDp = p[Keys.CC_BLUR] ?: 42f,
                tileAlpha = p[Keys.CC_TILE_ALPHA] ?: 0.16f,
                tintAlpha = p[Keys.CC_TINT_ALPHA] ?: 0.24f,
                tileSizeDp = p[Keys.CC_TILE_SIZE] ?: 56f,
                cornerRadiusDp = p[Keys.CC_CORNER] ?: 28f,
                sliderHeightDp = p[Keys.CC_SLIDER_H] ?: 122f,
                gridSpacingDp = p[Keys.CC_SPACING] ?: 12f,
                columns = p[Keys.CC_COLS] ?: 4,
                showLabels = p[Keys.CC_LABELS] ?: false,
                contourGlow = p[Keys.CC_GLOW] ?: true,
                openAnim = p[Keys.CC_ANIM]?.let { runCatching { ControlCenterAnim.valueOf(it) }.getOrNull() } ?: ControlCenterAnim.SPRING_BOUNCE,
                animDurationMs = p[Keys.CC_ANIM_MS] ?: 340
            )
        )
    }

    suspend fun update(block: (MutablePreferences) -> Unit) {
        context.dataStore.edit(block)
    }

    suspend fun setPalette(v: ThemePalette) = update { it[Keys.PALETTE] = v.name }
    suspend fun setSurface(v: SurfaceMode) = update { it[Keys.SURFACE] = v.name }
    suspend fun setDynamicColors(v: Boolean) = update { it[Keys.DYNAMIC] = v }
    suspend fun setSwipeAnim(v: SwipeAnimation) = update { it[Keys.SWIPE_ANIM] = v.name }
    suspend fun setOpenAnim(v: AppOpenAnimation) = update { it[Keys.OPEN_ANIM] = v.name }
    suspend fun setThemedIcons(v: Boolean) = update { it[Keys.THEMED_ICONS] = v }
    suspend fun setIconShape(v: IconShape) = update { it[Keys.ICON_SHAPE] = v.name }
    suspend fun setIconSize(v: Float) = update { it[Keys.ICON_SIZE] = v }
    suspend fun setShowLabels(v: Boolean) = update { it[Keys.SHOW_LABELS] = v }
    suspend fun setIconPack(pkg: String) = update { it[Keys.ICON_PACK] = pkg }
    suspend fun setWallBlur(v: Float) = update { it[Keys.WALL_BLUR] = v }
    suspend fun setWallDim(v: Float) = update { it[Keys.WALL_DIM] = v }
    suspend fun setWallParallax(v: Boolean) = update { it[Keys.WALL_PARALLAX] = v }
    suspend fun setShizukuScale(v: Float) = update { it[Keys.SHIZUKU_SCALE] = v }

    suspend fun toggleHiddenPackage(pkg: String) = update {
        val current = (it[Keys.HIDDEN_PKGS] ?: emptySet()).toMutableSet()
        if (!current.add(pkg)) current.remove(pkg)
        it[Keys.HIDDEN_PKGS] = current
    }

    suspend fun updateControlCenter(cc: ControlCenterConfig) = update {
        it[Keys.CC_BLUR] = cc.blurRadiusDp
        it[Keys.CC_TILE_ALPHA] = cc.tileAlpha
        it[Keys.CC_TINT_ALPHA] = cc.tintAlpha
        it[Keys.CC_TILE_SIZE] = cc.tileSizeDp
        it[Keys.CC_CORNER] = cc.cornerRadiusDp
        it[Keys.CC_SLIDER_H] = cc.sliderHeightDp
        it[Keys.CC_SPACING] = cc.gridSpacingDp
        it[Keys.CC_COLS] = cc.columns
        it[Keys.CC_LABELS] = cc.showLabels
        it[Keys.CC_GLOW] = cc.contourGlow
        it[Keys.CC_ANIM] = cc.openAnim.name
        it[Keys.CC_ANIM_MS] = cc.animDurationMs
    }

    /** Export current launcher + control center theme to shareable JSON (.aether theme format) */
    fun exportThemeJson(s: LauncherSettings): String = JSONObject().apply {
        put("format", "aether_theme_v1")
        put("palette", s.palette.name)
        put("surface", s.surfaceMode.name)
        put("swipeAnim", s.swipeAnimation.name)
        put("openAnim", s.appOpenAnimation.name)
        put("iconShape", s.iconShape.name)
        put("iconSizeDp", s.iconSizeDp.toDouble())
        put("themedIcons", s.themedIcons)
        put("wallBlurDp", s.wallpaperBlurDp.toDouble())
        put("wallDim", s.wallpaperDim.toDouble())
        put("cc", JSONObject().apply {
            put("blurRadiusDp", s.cc.blurRadiusDp.toDouble())
            put("tileAlpha", s.cc.tileAlpha.toDouble())
            put("tintAlpha", s.cc.tintAlpha.toDouble())
            put("tileSizeDp", s.cc.tileSizeDp.toDouble())
            put("cornerRadiusDp", s.cc.cornerRadiusDp.toDouble())
            put("sliderHeightDp", s.cc.sliderHeightDp.toDouble())
            put("gridSpacingDp", s.cc.gridSpacingDp.toDouble())
            put("columns", s.cc.columns)
            put("showLabels", s.cc.showLabels)
            put("contourGlow", s.cc.contourGlow)
            put("openAnim", s.cc.openAnim.name)
            put("animDurationMs", s.cc.animDurationMs)
        })
    }.toString(2)

    /** Import a third-party .aether / JSON theme string */
    suspend fun importThemeJson(json: String): Result<Unit> = runCatching {
        val o = JSONObject(json)
        update { p ->
            o.optString("palette").takeIf { it.isNotBlank() }?.let { p[Keys.PALETTE] = it }
            o.optString("surface").takeIf { it.isNotBlank() }?.let { p[Keys.SURFACE] = it }
            o.optString("swipeAnim").takeIf { it.isNotBlank() }?.let { p[Keys.SWIPE_ANIM] = it }
            o.optString("openAnim").takeIf { it.isNotBlank() }?.let { p[Keys.OPEN_ANIM] = it }
            o.optString("iconShape").takeIf { it.isNotBlank() }?.let { p[Keys.ICON_SHAPE] = it }
            if (o.has("iconSizeDp")) p[Keys.ICON_SIZE] = o.getDouble("iconSizeDp").toFloat()
            if (o.has("themedIcons")) p[Keys.THEMED_ICONS] = o.getBoolean("themedIcons")
            if (o.has("wallBlurDp")) p[Keys.WALL_BLUR] = o.getDouble("wallBlurDp").toFloat()
            if (o.has("wallDim")) p[Keys.WALL_DIM] = o.getDouble("wallDim").toFloat()
            o.optJSONObject("cc")?.let { cc ->
                if (cc.has("blurRadiusDp")) p[Keys.CC_BLUR] = cc.getDouble("blurRadiusDp").toFloat()
                if (cc.has("tileAlpha")) p[Keys.CC_TILE_ALPHA] = cc.getDouble("tileAlpha").toFloat()
                if (cc.has("tintAlpha")) p[Keys.CC_TINT_ALPHA] = cc.getDouble("tintAlpha").toFloat()
                if (cc.has("tileSizeDp")) p[Keys.CC_TILE_SIZE] = cc.getDouble("tileSizeDp").toFloat()
                if (cc.has("cornerRadiusDp")) p[Keys.CC_CORNER] = cc.getDouble("cornerRadiusDp").toFloat()
                if (cc.has("sliderHeightDp")) p[Keys.CC_SLIDER_H] = cc.getDouble("sliderHeightDp").toFloat()
                if (cc.has("gridSpacingDp")) p[Keys.CC_SPACING] = cc.getDouble("gridSpacingDp").toFloat()
                if (cc.has("columns")) p[Keys.CC_COLS] = cc.getInt("columns").coerceIn(3, 5)
                if (cc.has("showLabels")) p[Keys.CC_LABELS] = cc.getBoolean("showLabels")
                if (cc.has("contourGlow")) p[Keys.CC_GLOW] = cc.getBoolean("contourGlow")
                cc.optString("openAnim").takeIf { it.isNotBlank() }?.let { p[Keys.CC_ANIM] = it }
                if (cc.has("animDurationMs")) p[Keys.CC_ANIM_MS] = cc.getInt("animDurationMs")
            }
        }
    }
}
