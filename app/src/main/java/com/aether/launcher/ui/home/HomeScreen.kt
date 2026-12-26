package com.aether.launcher.ui.home

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.launcher.data.InstalledApp
import com.aether.launcher.data.LauncherSettings
import com.aether.launcher.data.SwipeAnimation
import com.aether.launcher.ui.drawer.AppGridIcon
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    apps: List<InstalledApp>,
    settings: LauncherSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val pages = remember(apps) {
        val visible = apps.take(16)
        if (visible.isEmpty()) listOf(emptyList()) else visible.chunked(8)
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()) }

    val wallOverlayMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.wallpaperBlurDp > 0f) {
        Modifier.blur(settings.wallpaperBlurDp.dp)
    } else Modifier

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(wallOverlayMod)
            .background(Color.Black.copy(alpha = settings.wallpaperDim))
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -32f) onOpenDrawer()
                    else if (dragAmount > 32f) onOpenControlCenter()
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            // Top At-a-Glance M3 Pill + Settings Shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f)
                ) {
                    Text(
                        text = dateText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                FilledTonalIconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Launcher Settings")
                }
            }

            // Expressive Clock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeText,
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Swipeable Home Pages with Custom Transition Animations
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            when (settings.swipeAnimation) {
                                SwipeAnimation.SLIDE -> {}
                                SwipeAnimation.DEPTH -> {
                                    scaleX = 1f - (0.16f * absOffset)
                                    scaleY = 1f - (0.16f * absOffset)
                                    alpha = 1f - (0.45f * absOffset)
                                }
                                SwipeAnimation.ZOOM -> {
                                    scaleX = 1f - (0.24f * absOffset)
                                    scaleY = 1f - (0.24f * absOffset)
                                    alpha = 1f - (0.6f * absOffset)
                                }
                                SwipeAnimation.CUBE -> {
                                    cameraDistance = 14f * density
                                    rotationY = pageOffset * 45f
                                    alpha = 1f - (0.35f * absOffset)
                                }
                                SwipeAnimation.FADE -> {
                                    alpha = 1f - absOffset
                                }
                            }
                        },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val pageApps = pages.getOrElse(page) { emptyList() }
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        pageApps.chunked(4).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                row.forEach { app ->
                                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        AppGridIcon(
                                            app = app,
                                            shapePercent = settings.iconShape.cornerPercent,
                                            iconSizeDp = settings.iconSizeDp,
                                            showLabel = settings.showIconLabels,
                                            onClick = { onLaunchApp(app) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Page Indicator Dots
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (selected) 1f else 0.45f))
                    )
                }
            }

            // Material 3 Persistent Search Pill
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clickable { onOpenDrawer() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.84f)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Search apps or swipe up...", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.Mic, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Quick Pull Pill hint for ColorOS 17 Control Center
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(onClick = onOpenControlCenter) {
                    Text("Swipe down for Control Center", color = Color.White.copy(0.85f), fontSize = 12.sp)
                }
            }
        }
    }
}
