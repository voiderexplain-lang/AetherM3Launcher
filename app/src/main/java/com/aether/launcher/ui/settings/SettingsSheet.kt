package com.aether.launcher.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.launcher.data.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: LauncherSettings,
    iconPacks: List<IconPackInfo>,
    onDismiss: () -> Unit,
    onUpdatePalette: (ThemePalette) -> Unit,
    onUpdateSurface: (SurfaceMode) -> Unit,
    onUpdateSwipeAnim: (SwipeAnimation) -> Unit,
    onUpdateOpenAnim: (AppOpenAnimation) -> Unit,
    onUpdateIconShape: (IconShape) -> Unit,
    onUpdateThemedIcons: (Boolean) -> Unit,
    onUpdateShowLabels: (Boolean) -> Unit,
    onUpdateIconPack: (String) -> Unit,
    onUpdateWallBlur: (Float) -> Unit,
    onUpdateWallDim: (Float) -> Unit,
    onUpdateWallParallax: (Boolean) -> Unit,
    onUpdateControlCenter: (ControlCenterConfig) -> Unit,
    onExportTheme: () -> String,
    onImportTheme: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var themeJsonText by remember { mutableStateOf("") }
    var showJsonDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Aether Customization Studio", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, null) }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Theme") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Control Center") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Animations") })
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    // TAB 0: Themes, Icon Packs & Third-Party Import/Export
                    0 -> {
                        SectionTitle("Surface Mode")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SurfaceMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.surfaceMode == mode,
                                    onClick = { onUpdateSurface(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }

                        SectionTitle("Material You Palette")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemePalette.entries.forEach { pal ->
                                FilterChip(
                                    selected = settings.palette == pal,
                                    onClick = { onUpdatePalette(pal) },
                                    label = { Text(pal.label) }
                                )
                            }
                        }

                        SectionTitle("Icon Shape & Style")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconShape.entries.forEach { shape ->
                                FilterChip(
                                    selected = settings.iconShape == shape,
                                    onClick = { onUpdateIconShape(shape) },
                                    label = { Text(shape.label) }
                                )
                            }
                        }
                        SwitchRow("Themed M3 Icons", settings.themedIcons, onUpdateThemedIcons)
                        SwitchRow("Show App Labels", settings.showIconLabels, onUpdateShowLabels)

                        SectionTitle("Third-Party Icon Packs")
                        if (iconPacks.isEmpty()) {
                            Text("No external icon packs installed yet (Nova/Apex/ADW compatible packs auto-appear here).", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = settings.selectedIconPack.isBlank(),
                                    onClick = { onUpdateIconPack("") },
                                    label = { Text("System Default") }
                                )
                                iconPacks.forEach { pack ->
                                    FilterChip(
                                        selected = settings.selectedIconPack == pack.packageName,
                                        onClick = { onUpdateIconPack(pack.packageName) },
                                        label = { Text(pack.label) }
                                    )
                                }
                            }
                        }

                        SectionTitle("Wallpaper Overlay")
                        SliderRow("Blur", settings.wallpaperBlurDp, 0f..28f, "${settings.wallpaperBlurDp.toInt()}dp", onUpdateWallBlur)
                        SliderRow("Dim", settings.wallpaperDim, 0f..0.6f, "${(settings.wallpaperDim * 100).toInt()}%", onUpdateWallDim)
                        SwitchRow("Wallpaper Parallax Scroll", settings.wallpaperParallax, onUpdateWallParallax)

                        SectionTitle("Third-Party Theme (.aether / JSON)")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                themeJsonText = onExportTheme()
                                showJsonDialog = true
                            }) { Text("Export Theme") }
                            OutlinedButton(onClick = {
                                themeJsonText = ""
                                showJsonDialog = true
                            }) { Text("Import JSON") }
                        }
                    }

                    // TAB 1: FULL ColorOS 17 Control Center Customizer
                    1 -> {
                        val cc = settings.cc
                        SectionTitle("Size & Layout")
                        SliderRow("Circle Tile Size", cc.tileSizeDp, 44f..68f, "${cc.tileSizeDp.toInt()}dp") {
                            onUpdateControlCenter(cc.copy(tileSizeDp = it))
                        }
                        SliderRow("Card Corner Radius", cc.cornerRadiusDp, 14f..34f, "${cc.cornerRadiusDp.toInt()}dp") {
                            onUpdateControlCenter(cc.copy(cornerRadiusDp = it))
                        }
                        SliderRow("Slider Capsule Height", cc.sliderHeightDp, 96f..156f, "${cc.sliderHeightDp.toInt()}dp") {
                            onUpdateControlCenter(cc.copy(sliderHeightDp = it))
                        }
                        SliderRow("Grid Spacing", cc.gridSpacingDp, 6f..20f, "${cc.gridSpacingDp.toInt()}dp") {
                            onUpdateControlCenter(cc.copy(gridSpacingDp = it))
                        }

                        SectionTitle("Toggle Columns")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 4, 5).forEach { cols ->
                                FilterChip(
                                    selected = cc.columns == cols,
                                    onClick = { onUpdateControlCenter(cc.copy(columns = cols)) },
                                    label = { Text("$cols Columns") }
                                )
                            }
                        }

                        SectionTitle("Full Blur & Glass Look")
                        SliderRow("Gaussian Blur Strength", cc.blurRadiusDp, 0f..80f, "${cc.blurRadiusDp.toInt()}dp") {
                            onUpdateControlCenter(cc.copy(blurRadiusDp = it))
                        }
                        SliderRow("Tile Glass Opacity", cc.tileAlpha, 0.08f..0.40f, "${(cc.tileAlpha * 100).toInt()}%") {
                            onUpdateControlCenter(cc.copy(tileAlpha = it))
                        }
                        SliderRow("Backdrop Tint Darkness", cc.tintAlpha, 0f..0.60f, "${(cc.tintAlpha * 100).toInt()}%") {
                            onUpdateControlCenter(cc.copy(tintAlpha = it))
                        }
                        SwitchRow("Show Toggle Labels", cc.showLabels) {
                            onUpdateControlCenter(cc.copy(showLabels = it))
                        }
                        SwitchRow("Contour Glow Borders", cc.contourGlow) {
                            onUpdateControlCenter(cc.copy(contourGlow = it))
                        }

                        SectionTitle("Control Center Open Animation")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ControlCenterAnim.entries.forEach { anim ->
                                FilterChip(
                                    selected = cc.openAnim == anim,
                                    onClick = { onUpdateControlCenter(cc.copy(openAnim = anim)) },
                                    label = { Text(anim.label) }
                                )
                            }
                        }
                        SliderRow(
                            "Animation Speed",
                            cc.animDurationMs.toFloat(),
                            180f..600f,
                            "${cc.animDurationMs}ms"
                        ) {
                            onUpdateControlCenter(cc.copy(animDurationMs = it.toInt()))
                        }
                    }

                    // TAB 2: Home & App Launch Animations
                    2 -> {
                        SectionTitle("Home Screen Swipe Animation")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SwipeAnimation.entries.forEach { anim ->
                                FilterChip(
                                    selected = settings.swipeAnimation == anim,
                                    onClick = { onUpdateSwipeAnim(anim) },
                                    label = { Text(anim.label) }
                                )
                            }
                        }

                        SectionTitle("App Opening Animation")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppOpenAnimation.entries.forEach { anim ->
                                FilterChip(
                                    selected = settings.appOpenAnimation == anim,
                                    onClick = { onUpdateOpenAnim(anim) },
                                    label = { Text(anim.label) }
                                )
                            }
                        }

                        Text(
                            "Note: Closing animation uses your phone's smooth default system transition so no root is required.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showJsonDialog) {
        AlertDialog(
            onDismissRequest = { showJsonDialog = false },
            title = { Text("Theme JSON (.aether)") },
            text = {
                OutlinedTextField(
                    value = themeJsonText,
                    onValueChange = { themeJsonText = it },
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    placeholder = { Text("Paste exported theme JSON here...") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (themeJsonText.isNotBlank()) onImportTheme(themeJsonText)
                    showJsonDialog = false
                }) { Text("Apply / Close") }
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, valueText: String, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 13.sp)
            Text(valueText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
