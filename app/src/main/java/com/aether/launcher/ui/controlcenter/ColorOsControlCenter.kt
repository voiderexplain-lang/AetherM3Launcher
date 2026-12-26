package com.aether.launcher.ui.controlcenter

import android.os.Build
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.launcher.data.ControlCenterAnim
import com.aether.launcher.data.ControlCenterConfig
import com.aether.launcher.data.SystemControlManager
import java.text.SimpleDateFormat
import java.util.*

private data class QuickTileItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val activeColor: Color,
    val initialActive: Boolean = false
)

@Composable
fun ColorOsControlCenter(
    visible: Boolean,
    config: ControlCenterConfig,
    systemControl: SystemControlManager,
    onDismiss: () -> Unit,
    onOpenCustomizer: () -> Unit
) {
    val enterTransition = when (config.openAnim) {
        ControlCenterAnim.SLIDE_DOWN -> slideInVertically(tween(config.animDurationMs)) { -it } + fadeIn(tween(config.animDurationMs))
        ControlCenterAnim.SCALE_FADE -> scaleIn(tween(config.animDurationMs), initialScale = 0.9f) + fadeIn(tween(config.animDurationMs))
        ControlCenterAnim.SPRING_BOUNCE -> slideInVertically(spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)) { -it / 2 } + fadeIn(tween(config.animDurationMs))
        ControlCenterAnim.BLUR_REVEAL -> fadeIn(tween(config.animDurationMs))
    }

    val exitTransition = slideOutVertically(tween((config.animDurationMs * 0.75f).toInt())) { -it } + fadeOut(tween(180))

    AnimatedVisibility(
        visible = visible,
        enter = enterTransition,
        exit = exitTransition
    ) {
        var brightness by remember { mutableFloatStateOf(systemControl.getBrightnessFraction()) }
        var volume by remember { mutableFloatStateOf(systemControl.getMediaVolumeFraction()) }
        var ringActive by remember { mutableStateOf(true) }
        var btActive by remember { mutableStateOf(true) }
        var homeActive by remember { mutableStateOf(true) }
        var torchActive by remember { mutableStateOf(false) }
        var dndActive by remember { mutableStateOf(false) }

        val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
        val activeToggleMap = remember { mutableStateMapOf("bt" to true, "home" to true) }

        val tiles = remember {
            listOf(
                QuickTileItem("bt", "Bluetooth", Icons.Rounded.Bluetooth, Color(0xFF2563EB), true),
                QuickTileItem("airplane", "Airplane", Icons.Rounded.AirplanemodeActive, Color(0xFFEA580C)),
                QuickTileItem("torch", "Torch", Icons.Rounded.FlashlightOn, Color(0xFFD97706)),
                QuickTileItem("loc", "Location", Icons.Rounded.LocationOn, Color(0xFF16A34A)),
                QuickTileItem("rotate", "Rotate", Icons.Rounded.ScreenRotation, Color(0xFF2563EB)),
                QuickTileItem("battery", "Saver", Icons.Rounded.BatterySaver, Color(0xFF16A34A)),
                QuickTileItem("dark", "Dark", Icons.Rounded.Contrast, Color(0xFF4F46E5)),
                QuickTileItem("sync", "Sync", Icons.Rounded.Sync, Color(0xFF0284C7)),
                QuickTileItem("dnd", "DND", Icons.Rounded.DarkMode, Color(0xFF7C3AED)),
                QuickTileItem("share", "Share", Icons.Rounded.Bolt, Color(0xFFD97706)),
                QuickTileItem("record", "Record", Icons.Rounded.Videocam, Color(0xFFDC2626)),
                QuickTileItem("hotspot", "Hotspot", Icons.Rounded.WifiTethering, Color(0xFF2563EB)),
                QuickTileItem("nfc", "NFC", Icons.Rounded.Nfc, Color(0xFF0D9488)),
                QuickTileItem("cast", "Cast", Icons.Rounded.Cast, Color(0xFF2563EB)),
                QuickTileItem("home", "Home", Icons.Rounded.Home, Color(0xFF2563EB), true),
                QuickTileItem("multi", "Connect", Icons.Rounded.Devices, Color(0xFF2563EB))
            )
        }

        val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && config.blurRadiusDp > 0f) {
            Modifier.blur(config.blurRadiusDp.dp)
        } else Modifier

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -28f) onDismiss()
                    }
                }
        ) {
            // Full-screen rich ColorOS 17 blur underlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurMod)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF1E1B4B).copy(alpha = (config.tintAlpha + 0.14f).coerceIn(0f, 0.85f)),
                                Color(0xFF2E1065).copy(alpha = config.tintAlpha.coerceIn(0f, 0.8f)),
                                Color(0xFF172554).copy(alpha = (config.tintAlpha + 0.10f).coerceIn(0f, 0.85f))
                            )
                        )
                    )
            )

            // Foreground Controls
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                // Top Action Row: Edit (left) + Settings (right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(
                        icon = Icons.Rounded.Edit,
                        size = 40.dp,
                        tileAlpha = config.tileAlpha,
                        contourGlow = config.contourGlow,
                        onClick = onOpenCustomizer
                    )
                    Text(
                        text = timeText,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.Settings,
                        size = 40.dp,
                        tileAlpha = config.tileAlpha,
                        contourGlow = config.contourGlow,
                        onClick = { systemControl.openSystemSettings() }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Asymmetric Hero Row (exact ColorOS 17 layout)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(config.gridSpacingDp.dp)
                ) {
                    // LEFT COLUMN: Tall Media Card + Wi-Fi Pill + Ring Active Pill
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(config.gridSpacingDp.dp)
                    ) {
                        GlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(config.sliderHeightDp.dp + 18.dp),
                            corner = RoundedCornerShape(config.cornerRadiusDp.dp),
                            tileAlpha = config.tileAlpha,
                            contourGlow = config.contourGlow
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.MusicNote, null, tint = Color.White.copy(0.75f))
                                    }
                                    Icon(Icons.Rounded.Headphones, null, tint = Color.White.copy(0.9f), modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    "Not playing",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(0.6f))
                                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(0.6f))
                                }
                            }
                        }

                        // Wi-Fi Pill
                        GlassPillTile(
                            label = "Wi-Fi",
                            icon = Icons.Rounded.Wifi,
                            active = false,
                            badgeBg = Color.White.copy(0.18f),
                            badgeTint = Color.White,
                            tileAlpha = config.tileAlpha,
                            contourGlow = config.contourGlow,
                            onClick = { systemControl.openWifiPanel() }
                        )

                        // Active White Pill (Ring / Sound)
                        GlassPillTile(
                            label = if (ringActive) "Ring On" else "Muted",
                            icon = if (ringActive) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            active = ringActive,
                            badgeBg = if (ringActive) Color(0xFF2563EB).copy(0.12f) else Color.White.copy(0.18f),
                            badgeTint = if (ringActive) Color(0xFF2563EB) else Color.White,
                            tileAlpha = config.tileAlpha,
                            contourGlow = config.contourGlow,
                            onClick = { ringActive = !ringActive }
                        )
                    }

                    // RIGHT COLUMN: Mobile Data Pill + Dual White-Fill Vertical Sliders + 2 Circle Buttons
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(config.gridSpacingDp.dp)
                    ) {
                        GlassPillTile(
                            label = "Mobile Data",
                            icon = Icons.Rounded.SwapVert,
                            active = false,
                            badgeBg = Color.White,
                            badgeTint = Color(0xFF16A34A),
                            tileAlpha = config.tileAlpha,
                            contourGlow = config.contourGlow,
                            onClick = { systemControl.openMobileDataPanel() }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(config.gridSpacingDp.dp)
                        ) {
                            VerticalCapsuleSlider(
                                modifier = Modifier.weight(1f),
                                height = config.sliderHeightDp.dp,
                                value = brightness,
                                icon = Icons.Rounded.WbSunny,
                                activeIconColor = Color(0xFFD97706),
                                tileAlpha = config.tileAlpha,
                                contourGlow = config.contourGlow,
                                onValueChange = {
                                    brightness = it
                                    systemControl.setBrightnessFraction(it)
                                }
                            )
                            VerticalCapsuleSlider(
                                modifier = Modifier.weight(1f),
                                height = config.sliderHeightDp.dp,
                                value = volume,
                                icon = Icons.Rounded.Headphones,
                                activeIconColor = Color(0xFF2563EB),
                                tileAlpha = config.tileAlpha,
                                contourGlow = config.contourGlow,
                                onValueChange = {
                                    volume = it
                                    systemControl.setMediaVolumeFraction(it)
                                }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(config.gridSpacingDp.dp)
                        ) {
                            GlassSurface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clickable { systemControl.openBluetoothSettings() },
                                corner = CircleShape,
                                tileAlpha = config.tileAlpha,
                                contourGlow = config.contourGlow
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Headphones, null, tint = Color.White)
                                }
                            }
                            GlassSurface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clickable { onOpenCustomizer() },
                                corner = CircleShape,
                                tileAlpha = config.tileAlpha,
                                contourGlow = config.contourGlow
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Tune, null, tint = Color.White)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Customizable Circular Toggle Grid (4 cols default, 3-5 customizable)
                val rows = tiles.chunked(config.columns.coerceIn(3, 5))
                Column(verticalArrangement = Arrangement.spacedBy(config.gridSpacingDp.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowItems.forEach { item ->
                                val isActive = activeToggleMap[item.id] ?: item.initialActive
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width((config.tileSizeDp + 14f).dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(config.tileSizeDp.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isActive) Color.White else Color.White.copy(alpha = config.tileAlpha)
                                            )
                                            .then(
                                                if (config.contourGlow) Modifier.border(
                                                    1.dp,
                                                    Color.White.copy(alpha = if (isActive) 0.85f else 0.22f),
                                                    CircleShape
                                                ) else Modifier
                                            )
                                            .clickable {
                                                val next = !isActive
                                                activeToggleMap[item.id] = next
                                                when (item.id) {
                                                    "torch" -> {
                                                        torchActive = next
                                                        systemControl.setFlashlight(next)
                                                    }
                                                    "dnd" -> {
                                                        dndActive = next
                                                        systemControl.toggleDnd(next)
                                                    }
                                                    "bt" -> {
                                                        btActive = next
                                                        systemControl.openBluetoothSettings()
                                                    }
                                                    "loc" -> systemControl.openLocationSettings()
                                                    "home" -> homeActive = next
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = if (isActive) item.activeColor else Color.White,
                                            modifier = Modifier.size((config.tileSizeDp * 0.42f).dp)
                                        )
                                    }
                                    if (config.showLabels) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.label,
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // Bottom Close Handle + Dots
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDismiss() }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White.copy(0.4f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassSurface(
    modifier: Modifier,
    corner: RoundedCornerShape,
    tileAlpha: Float,
    contourGlow: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(corner)
            .background(Color.White.copy(alpha = tileAlpha))
            .then(
                if (contourGlow) Modifier.border(1.dp, Color.White.copy(alpha = 0.22f), corner)
                else Modifier
            ),
        content = content
    )
}

@Composable
private fun GlassCircleButton(
    icon: ImageVector,
    size: Dp,
    tileAlpha: Float,
    contourGlow: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = tileAlpha))
            .then(
                if (contourGlow) Modifier.border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun GlassPillTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    badgeBg: Color,
    badgeTint: Color,
    tileAlpha: Float,
    contourGlow: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(if (active) Color.White else Color.White.copy(alpha = tileAlpha))
            .then(
                if (contourGlow) Modifier.border(1.dp, Color.White.copy(alpha = if (active) 0.9f else 0.2f), CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = badgeTint, modifier = Modifier.size(18.dp))
        }
        Text(
            text = label,
            color = if (active) Color(0xFF14161D) else Color.White,
            fontSize = 13.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VerticalCapsuleSlider(
    modifier: Modifier,
    height: Dp,
    value: Float,
    icon: ImageVector,
    activeIconColor: Color,
    tileAlpha: Float,
    contourGlow: Boolean,
    onValueChange: (Float) -> Unit
) {
    val clamped = value.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(height)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = tileAlpha))
            .then(
                if (contourGlow) Modifier.border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                else Modifier
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val fraction = (1f - (change.position.y / size.height.toFloat())).coerceIn(0f, 1f)
                    onValueChange(fraction)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(clamped)
                .align(Alignment.BottomCenter)
                .background(Color.White)
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (clamped >= 0.2f) activeIconColor else Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .size(20.dp)
        )
    }
}
