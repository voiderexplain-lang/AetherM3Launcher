package com.aether.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import com.aether.launcher.data.*
import com.aether.launcher.ui.controlcenter.ColorOsControlCenter
import com.aether.launcher.ui.drawer.AppDrawerSheet
import com.aether.launcher.ui.home.HomeScreen
import com.aether.launcher.ui.settings.SettingsSheet
import com.aether.launcher.ui.theme.AetherTheme
import com.aether.launcher.ui.vault.HiddenVaultSheet
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = LauncherPrefs(this)
        val appRepo = AppRepository(this)
        val controlManager = SystemControlManager(this)
        val iconPackLoader = IconPackLoader(this)

        setContent {
            val scope = rememberCoroutineScope()
            val settings by prefs.settingsFlow.collectAsState(initial = LauncherSettings())
            val view = LocalView.current

            var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
            var iconPacks by remember { mutableStateOf<List<IconPackInfo>>(emptyList()) }

            var showDrawer by remember { mutableStateOf(false) }
            var showControlCenter by remember { mutableStateOf(false) }
            var showSettings by remember { mutableStateOf(false) }
            var showVault by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                installedApps = appRepo.loadApps()
                iconPacks = iconPackLoader.discoverInstalledPacks()
            }

            val visibleApps = remember(installedApps, settings.hiddenPackages) {
                installedApps.filterNot { settings.hiddenPackages.contains(it.packageName) }
            }

            BackHandler(enabled = showControlCenter || showDrawer || showSettings || showVault) {
                when {
                    showVault -> showVault = false
                    showSettings -> showSettings = false
                    showControlCenter -> showControlCenter = false
                    showDrawer -> showDrawer = false
                }
            }

            AetherTheme(
                palette = settings.palette,
                surfaceMode = settings.surfaceMode,
                useDynamicColors = settings.useDynamicColors
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        apps = visibleApps,
                        settings = settings,
                        onLaunchApp = { appRepo.launchApp(it.packageName, settings.appOpenAnimation, view) },
                        onOpenDrawer = { showDrawer = true },
                        onOpenControlCenter = { showControlCenter = true },
                        onOpenSettings = { showSettings = true }
                    )

                    ColorOsControlCenter(
                        visible = showControlCenter,
                        config = settings.cc,
                        systemControl = controlManager,
                        onDismiss = { showControlCenter = false },
                        onOpenCustomizer = { showSettings = true }
                    )

                    if (showDrawer) {
                        AppDrawerSheet(
                            apps = visibleApps,
                            iconShape = settings.iconShape,
                            iconSizeDp = settings.iconSizeDp,
                            showLabels = settings.showIconLabels,
                            onDismiss = { showDrawer = false },
                            onLaunchApp = {
                                showDrawer = false
                                appRepo.launchApp(it.packageName, settings.appOpenAnimation, view)
                            },
                            onOpenVault = { showVault = true }
                        )
                    }

                    if (showVault) {
                        HiddenVaultSheet(
                            allApps = installedApps,
                            hiddenPackages = settings.hiddenPackages,
                            requiredPin = settings.vaultPin,
                            onToggleHide = { pkg -> scope.launch { prefs.toggleHiddenPackage(pkg) } },
                            onDismiss = { showVault = false }
                        )
                    }

                    if (showSettings) {
                        SettingsSheet(
                            settings = settings,
                            iconPacks = iconPacks,
                            onDismiss = { showSettings = false },
                            onUpdatePalette = { scope.launch { prefs.setPalette(it) } },
                            onUpdateSurface = { scope.launch { prefs.setSurface(it) } },
                            onUpdateSwipeAnim = { scope.launch { prefs.setSwipeAnim(it) } },
                            onUpdateOpenAnim = { scope.launch { prefs.setOpenAnim(it) } },
                            onUpdateIconShape = { scope.launch { prefs.setIconShape(it) } },
                            onUpdateThemedIcons = { scope.launch { prefs.setThemedIcons(it) } },
                            onUpdateShowLabels = { scope.launch { prefs.setShowLabels(it) } },
                            onUpdateIconPack = { scope.launch { prefs.setIconPack(it) } },
                            onUpdateWallBlur = { scope.launch { prefs.setWallBlur(it) } },
                            onUpdateWallDim = { scope.launch { prefs.setWallDim(it) } },
                            onUpdateWallParallax = { scope.launch { prefs.setWallParallax(it) } },
                            onUpdateControlCenter = { scope.launch { prefs.updateControlCenter(it) } },
                            onExportTheme = { prefs.exportThemeJson(settings) },
                            onImportTheme = { json -> scope.launch { prefs.importThemeJson(json) } }
                        )
                    }
                }
            }
        }
    }
}
