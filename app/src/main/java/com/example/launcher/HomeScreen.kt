package com.example.launcher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.permissions.PermissionManager
import com.example.ui.theme.IosAppIconTile
import com.example.ui.theme.frostedGlass

private sealed interface GridEntry {
    val key: String
    data class AppEntry(val app: InstalledApp) : GridEntry {
        override val key: String = "app_${app.packageName}"
    }
    data class FolderEntry(val folder: AppFolder, val apps: List<InstalledApp>) : GridEntry {
        override val key: String = "folder_${folder.id}"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: LauncherUiState,
    onLaunchApp: (InstalledApp, Float, Float) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenNotificationCenter: () -> Unit,
    onOpenSpotlight: () -> Unit,
    onSetJiggleMode: (Boolean) -> Unit,
    onRenameApp: (String, String) -> Unit,
    onChangeAppIcon: (String, String?, String?) -> Unit,
    onCreateOrAddToFolder: (String, String) -> Unit,
    onOpenFolder: (AppFolder) -> Unit,
    onCycleDockApp: (String) -> Unit,
    onToggleWidgetSize: (String) -> Unit,
    onAddWidget: (WidgetType) -> Unit,
    onRemoveWidget: (String) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings = state.settings
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val dockApps = remember(state.apps, settings.dockPackages) {
        settings.dockPackages
            .mapNotNull { pkg -> state.apps.firstOrNull { it.packageName == pkg } }
            .ifEmpty { state.apps.take(4) }
    }
    val dockPkgSet = remember(dockApps) { dockApps.map { it.packageName }.toSet() }
    val folderPkgSet = remember(settings.folders) {
        settings.folders.flatMap { it.packageNames }.toSet()
    }

    val gridEntries = remember(state.apps, settings.folders, dockPkgSet, folderPkgSet) {
        val folderItems = settings.folders.mapNotNull { folder ->
            val members = folder.packageNames.mapNotNull { pkg -> state.apps.firstOrNull { it.packageName == pkg } }
            if (members.isNotEmpty()) GridEntry.FolderEntry(folder, members) else null
        }
        val looseApps = state.apps
            .filter { it.packageName !in dockPkgSet && it.packageName !in folderPkgSet }
            .map { GridEntry.AppEntry(it) }
        folderItems + looseApps
    }

    val cols = settings.gridColumns.coerceIn(4, 5)
    val page0Capacity = if (settings.widgets.isNotEmpty()) cols * 2 else cols * 5
    val otherPageCapacity = cols * 5

    val appPages = remember(gridEntries, page0Capacity, otherPageCapacity) {
        if (gridEntries.isEmpty()) listOf(emptyList())
        else {
            val result = mutableListOf<List<GridEntry>>()
            result.add(gridEntries.take(page0Capacity))
            var idx = page0Capacity
            while (idx < gridEntries.size) {
                result.add(gridEntries.subList(idx, (idx + otherPageCapacity).coerceAtMost(gridEntries.size)))
                idx += otherPageCapacity
            }
            result
        }
    }

    val totalPages = appPages.size + 1 // +1 for App Library
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

    // Unlock fly-in animation
    val flyInProgress = remember { Animatable(1f) }
    LaunchedEffect(state.unlockFlyInToken) {
        if (state.unlockFlyInToken > 0) {
            flyInProgress.snapTo(0f)
            flyInProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow * settings.animationSpeed.stiffnessMultiplier
                )
            )
        }
    }

    // Jiggle tilt animation
    val infiniteTransition = rememberInfiniteTransition(label = "jiggle")
    val jiggleAngle by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(130, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggle_angle"
    )

    var renameTarget by remember { mutableStateOf<InstalledApp?>(null) }
    var iconTarget by remember { mutableStateOf<InstalledApp?>(null) }
    var showAddWidget by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDrag = 0f
                var startX = 0f
                var fired = false
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        totalDrag = 0f
                        startX = offset.x
                        fired = false
                    },
                    onVerticalDrag = { _, dragAmount ->
                        totalDrag += dragAmount
                        val threshold = 70f / settings.controlCenterSensitivity.coerceIn(0.3f, 1.0f)
                        if (!fired && totalDrag > threshold) {
                            fired = true
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            when {
                                startX > w * 0.68f -> onOpenControlCenter()
                                startX < w * 0.32f -> onOpenNotificationCenter()
                                else -> onOpenSpotlight()
                            }
                        }
                    }
                )
            }
    ) {
        val screenW = maxWidth
        val screenH = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusTop + 34.dp)
        ) {
            // Jiggle mode top bar + Liquid Glass Customize strip
            var showCustomizeBar by remember { mutableStateOf(false) }
            val isLiquid = settings.surfaceMaterial == SurfaceMaterialMode.LIQUID_GLASS
            val effectiveIconSize = if (settings.largeIcons) (settings.iconSizeDp + 6).coerceAtMost(72).dp else settings.iconSizeDp.dp
            val effectiveShowLabels = settings.showLabels && !settings.largeIcons

            AnimatedVisibility(visible = state.jiggleMode) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.24f))
                                    .clickable { showAddWidget = true }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, "Add Widget", tint = Color.White, modifier = Modifier.size(16.dp))
                                    Text("Widget", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (showCustomizeBar) Color.White else Color.White.copy(alpha = 0.24f))
                                    .clickable { showCustomizeBar = !showCustomizeBar }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                    .testTag("jiggle_customize_button")
                            ) {
                                Text(
                                    text = "Customize",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (showCustomizeBar) Color.Black else Color.White
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.88f))
                                .clickable {
                                    showCustomizeBar = false
                                    onSetJiggleMode(false)
                                }
                                .padding(horizontal = 18.dp, vertical = 7.dp)
                                .testTag("jiggle_done_button")
                        ) {
                            Text("Done", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = Color.Black)
                        }
                    }

                    AnimatedVisibility(visible = showCustomizeBar) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .frostedGlass(cornerRadius = 22.dp, tintAlpha = 0.56f, borderAlpha = 0.28f, isLiquidGlass = isLiquid)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconAppearanceStyle.entries.forEach { style ->
                                    val selected = settings.iconAppearance == style
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.14f))
                                            .clickable { onUpdateSettings { it.copy(iconAppearance = style) } }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = style.label.split(" ").first(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (selected) Color.Black else Color.White,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (settings.iconAppearance == IconAppearanceStyle.TINTED) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    IconTintPreset.entries.forEach { preset ->
                                        val selected = settings.iconTint == preset
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.hex))
                                                .clickable { onUpdateSettings { it.copy(iconTint = preset) } }
                                        ) {
                                            if (selected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .align(Alignment.Center)
                                                        .clip(CircleShape)
                                                        .background(Color.White)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (settings.largeIcons) Color.White else Color.White.copy(alpha = 0.14f))
                                        .clickable { onUpdateSettings { it.copy(largeIcons = !it.largeIcons) } }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (settings.largeIcons) "Large Icons: ON" else "Large Icons",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (settings.largeIcons) Color.Black else Color.White
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isLiquid) Color.White else Color.White.copy(alpha = 0.14f))
                                        .clickable {
                                            onUpdateSettings {
                                                it.copy(
                                                    surfaceMaterial = if (isLiquid) SurfaceMaterialMode.SOLID else SurfaceMaterialMode.LIQUID_GLASS
                                                )
                                            }
                                        }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isLiquid) "Liquid Glass" else "Solid Frost",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isLiquid) Color.Black else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Paged Home Screen + App Library (pre-render adjacent page for zero-lag swiping)
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                key = { page -> "home_page_$page" },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = 0.92f + 0.08f * flyInProgress.value
                        scaleX = s
                        scaleY = s
                        alpha = flyInProgress.value
                    }
            ) { page ->
                if (page == totalPages - 1) {
                    AppLibraryPage(
                        apps = state.apps,
                        onLaunchApp = { app -> onLaunchApp(app, 0.5f, 0.5f) }
                    )
                } else {
                    val entries = appPages[page]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (page == 0 && settings.widgets.isNotEmpty()) {
                            WidgetGridSection(
                                widgets = settings.widgets,
                                telemetry = state.telemetry,
                                jiggleMode = state.jiggleMode,
                                onToggleSize = onToggleWidgetSize,
                                onRemove = onRemoveWidget
                            )
                        }

                        val rows = remember(entries, cols) { entries.chunked(cols) }
                        rows.forEachIndexed { rowIdx, rowEntries ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                rowEntries.forEachIndexed { colIdx, entry ->
                                    val tilt = if (state.jiggleMode) {
                                        if ((rowIdx + colIdx) % 2 == 0) jiggleAngle else -jiggleAngle
                                    } else 0f

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer { rotationZ = tilt },
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        when (entry) {
                                            is GridEntry.AppEntry -> {
                                                HomeAppIconCell(
                                                    app = entry.app,
                                                    allApps = state.apps,
                                                    iconSize = effectiveIconSize,
                                                    showLabel = effectiveShowLabels,
                                                    appearance = settings.iconAppearance,
                                                    tintPreset = settings.iconTint,
                                                    isInDock = entry.app.packageName in dockPkgSet,
                                                    onLaunch = { ox, oy ->
                                                        val nx = (ox / (screenW.value * context.resources.displayMetrics.density)).coerceIn(0.05f, 0.95f)
                                                        val ny = (oy / (screenH.value * context.resources.displayMetrics.density)).coerceIn(0.05f, 0.95f)
                                                        onLaunchApp(entry.app, nx, ny)
                                                    },
                                                    onEditHomeScreen = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        onSetJiggleMode(true)
                                                    },
                                                    onRename = { renameTarget = entry.app },
                                                    onChangeIcon = { iconTarget = entry.app },
                                                    onAddToFolder = {
                                                        val target = entries
                                                            .filterIsInstance<GridEntry.AppEntry>()
                                                            .firstOrNull { it.app.packageName != entry.app.packageName }
                                                        if (target != null) {
                                                            onCreateOrAddToFolder(entry.app.packageName, target.app.packageName)
                                                        }
                                                    },
                                                    onToggleDock = { onCycleDockApp(entry.app.packageName) },
                                                    onAppInfo = { PermissionManager.openAppInfo(context, entry.app.packageName) },
                                                    onUninstall = { PermissionManager.requestUninstall(context, entry.app.packageName) }
                                                )
                                            }
                                            is GridEntry.FolderEntry -> {
                                                FolderIconCell(
                                                    folder = entry.folder,
                                                    memberApps = entry.apps,
                                                    iconSize = effectiveIconSize,
                                                    showLabel = effectiveShowLabels,
                                                    appearance = settings.iconAppearance,
                                                    tintPreset = settings.iconTint,
                                                    isLiquidGlass = isLiquid,
                                                    onClick = { onOpenFolder(entry.folder) }
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(cols - rowEntries.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Search pill & Page Indicator Dots
            if (pagerState.currentPage < totalPages - 1) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                            .clickable(onClick = onOpenSpotlight)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("home_search_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Search",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(totalPages) { i ->
                            Box(
                                modifier = Modifier
                                    .size(if (i == pagerState.currentPage) 7.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (i == pagerState.currentPage) Color.White
                                        else Color.White.copy(alpha = 0.35f)
                                    )
                            )
                        }
                    }
                }
            }

            // Lush Translucent iPhone Glass Dock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(
                                Color(0xFF282C38).copy(alpha = if (isLiquid) 0.56f else 0.82f),
                                Color(0xFF171922).copy(alpha = if (isLiquid) 0.62f else 0.88f)
                            )
                        )
                    )
                    .frostedGlass(
                        cornerRadius = 34.dp,
                        tintAlpha = 0.14f,
                        borderAlpha = 0.24f,
                        isLiquidGlass = isLiquid
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        var posX by remember { mutableFloatStateOf(0f) }
                        var posY by remember { mutableFloatStateOf(0f) }
                        Box(
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    val p = coords.positionInRoot()
                                    posX = p.x
                                    posY = p.y
                                }
                                .clickable {
                                    val nx = (posX / (screenW.value * context.resources.displayMetrics.density)).coerceIn(0.05f, 0.95f)
                                    val ny = (posY / (screenH.value * context.resources.displayMetrics.density)).coerceIn(0.05f, 0.95f)
                                    onLaunchApp(app, nx, ny)
                                }
                                .testTag("dock_app_${app.iosIconId}")
                        ) {
                            IosAppIconTile(
                                iconId = app.iosIconId,
                                customImageUri = app.customImageUri,
                                originalIcon = app.originalIcon,
                                iconBitmap = app.iconBitmap,
                                size = effectiveIconSize,
                                appearance = settings.iconAppearance,
                                tintPreset = settings.iconTint
                            )
                        }
                    }
                }
            }
        }

        // App Open Zoom Animation Overlay
        val launching = state.launchingApp
        if (launching != null) {
            val anim = remember(launching.packageName) { Animatable(0f) }
            LaunchedEffect(launching.packageName) {
                anim.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessHigh * settings.animationSpeed.stiffnessMultiplier
                    )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = 0.14f + 0.86f * anim.value
                        scaleX = s
                        scaleY = s
                        alpha = (anim.value * 1.4f).coerceAtMost(1f)
                    }
                    .background(Color(0xFF0E0E12)),
                contentAlignment = Alignment.Center
            ) {
                IosAppIconTile(
                    iconId = launching.iosIconId,
                    customImageUri = launching.customImageUri,
                    originalIcon = launching.originalIcon,
                    size = 96.dp
                )
            }
        }
    }

    renameTarget?.let { app ->
        RenameAppDialog(
            app = app,
            onConfirm = { newName ->
                onRenameApp(app.packageName, newName)
                renameTarget = null
            },
            onDismiss = { renameTarget = null }
        )
    }

    iconTarget?.let { app ->
        ChangeIconDialog(
            app = app,
            onSelectBuiltIn = { packId -> onChangeAppIcon(app.packageName, packId, null) },
            onSelectCustomUri = { uri -> onChangeAppIcon(app.packageName, null, uri) },
            onDismiss = { iconTarget = null }
        )
    }

    if (showAddWidget) {
        AddWidgetDialog(
            activeTypes = settings.widgets.map { it.type }.toSet(),
            onAdd = onAddWidget,
            onDismiss = { showAddWidget = false }
        )
    }
}

@Composable
private fun WidgetGridSection(
    widgets: List<HomeWidgetConfig>,
    telemetry: SystemTelemetryState,
    jiggleMode: Boolean,
    onToggleSize: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    val smalls = widgets.filter { it.size == WidgetSize.SMALL }
    val mediums = widgets.filter { it.size == WidgetSize.MEDIUM }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        smalls.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { w ->
                    HomeWidgetCard(
                        widget = w,
                        telemetry = telemetry,
                        jiggleMode = jiggleMode,
                        onToggleSize = { onToggleSize(w.id) },
                        onRemove = { onRemove(w.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        mediums.take(1).forEach { w ->
            HomeWidgetCard(
                widget = w,
                telemetry = telemetry,
                jiggleMode = jiggleMode,
                onToggleSize = { onToggleSize(w.id) },
                onRemove = { onRemove(w.id) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeAppIconCell(
    app: InstalledApp,
    @Suppress("UNUSED_PARAMETER") allApps: List<InstalledApp>,
    iconSize: Dp,
    showLabel: Boolean,
    appearance: IconAppearanceStyle,
    tintPreset: IconTintPreset,
    isInDock: Boolean,
    onLaunch: (Float, Float) -> Unit,
    onEditHomeScreen: () -> Unit,
    onRename: () -> Unit,
    onChangeIcon: () -> Unit,
    onAddToFolder: () -> Unit,
    onToggleDock: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var posX by remember { mutableFloatStateOf(0f) }
    var posY by remember { mutableFloatStateOf(0f) }

    Box(contentAlignment = Alignment.TopCenter) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(78.dp)
                .onGloballyPositioned { coords ->
                    val p = coords.positionInRoot()
                    posX = p.x
                    posY = p.y
                }
                .combinedClickable(
                    onClick = { onLaunch(posX, posY) },
                    onLongClick = { menuExpanded = true }
                )
                .padding(vertical = 4.dp)
        ) {
            IosAppIconTile(
                iconId = app.iosIconId,
                customImageUri = app.customImageUri,
                originalIcon = app.originalIcon,
                iconBitmap = app.iconBitmap,
                size = iconSize,
                appearance = appearance,
                tintPreset = tintPreset
            )
            if (showLabel) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = app.displayLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Edit Home Screen") },
                leadingIcon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                onClick = { menuExpanded = false; onEditHomeScreen() }
            )
            DropdownMenuItem(
                text = { Text("Rename App") },
                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                onClick = { menuExpanded = false; onRename() }
            )
            DropdownMenuItem(
                text = { Text("Change Icon") },
                leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                onClick = { menuExpanded = false; onChangeIcon() }
            )
            DropdownMenuItem(
                text = { Text("Add to Folder") },
                leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null) },
                onClick = { menuExpanded = false; onAddToFolder() }
            )
            DropdownMenuItem(
                text = { Text(if (isInDock) "Remove from Dock" else "Pin to Dock") },
                leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) },
                onClick = { menuExpanded = false; onToggleDock() }
            )
            if (!app.isInternal) {
                DropdownMenuItem(
                    text = { Text("App Info") },
                    leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                    onClick = { menuExpanded = false; onAppInfo() }
                )
                DropdownMenuItem(
                    text = { Text("Uninstall", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    },
                    onClick = { menuExpanded = false; onUninstall() }
                )
            }
        }
    }
}

@Composable
private fun FolderIconCell(
    folder: AppFolder,
    memberApps: List<InstalledApp>,
    iconSize: Dp,
    showLabel: Boolean,
    appearance: IconAppearanceStyle,
    tintPreset: IconTintPreset,
    isLiquidGlass: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(78.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .frostedGlass(
                    cornerRadius = iconSize * 0.24f,
                    tintAlpha = 0.36f,
                    borderAlpha = 0.28f,
                    isLiquidGlass = isLiquidGlass
                )
                .padding(6.dp)
        ) {
            val preview = memberApps.take(4)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    preview.getOrNull(0)?.let { IosAppIconTile(it.iosIconId, it.customImageUri, it.originalIcon, it.iconBitmap, iconSize * 0.35f, appearance, tintPreset) }
                    preview.getOrNull(1)?.let { IosAppIconTile(it.iosIconId, it.customImageUri, it.originalIcon, it.iconBitmap, iconSize * 0.35f, appearance, tintPreset) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    preview.getOrNull(2)?.let { IosAppIconTile(it.iosIconId, it.customImageUri, it.originalIcon, it.iconBitmap, iconSize * 0.35f, appearance, tintPreset) }
                    preview.getOrNull(3)?.let { IosAppIconTile(it.iosIconId, it.customImageUri, it.originalIcon, it.iconBitmap, iconSize * 0.35f, appearance, tintPreset) }
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Medium),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
