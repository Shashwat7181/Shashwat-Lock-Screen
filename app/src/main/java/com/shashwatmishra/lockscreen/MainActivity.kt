// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen

import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shashwatmishra.lockscreen.data.WallpaperCache
import com.shashwatmishra.lockscreen.model.ClockStyle
import com.shashwatmishra.lockscreen.model.GlanceFeedState
import com.shashwatmishra.lockscreen.model.GlanceStory
import com.shashwatmishra.lockscreen.model.LockScreenConfig
import com.shashwatmishra.lockscreen.model.LockStatusSnapshot
import com.shashwatmishra.lockscreen.model.PermissionState
import com.shashwatmishra.lockscreen.model.QuickAction
import com.shashwatmishra.lockscreen.model.SlideshowState
import com.shashwatmishra.lockscreen.model.StoryCategory
import com.shashwatmishra.lockscreen.ui.components.AboutDeveloperCard
import com.shashwatmishra.lockscreen.ui.components.ClockStyleSelectorCard
import com.shashwatmishra.lockscreen.ui.components.CornerShortcutsCard
import com.shashwatmishra.lockscreen.ui.components.DashboardHeroHeader
import com.shashwatmishra.lockscreen.ui.components.GlanceStoriesStudioCard
import com.shashwatmishra.lockscreen.ui.components.InteractiveMiniPhonePreview
import com.shashwatmishra.lockscreen.ui.components.LockWidgetsConfigCard
import com.shashwatmishra.lockscreen.ui.components.MasterEnableCard
import com.shashwatmishra.lockscreen.ui.components.OemWakeHintCard
import com.shashwatmishra.lockscreen.ui.components.PermissionSetupCard
import com.shashwatmishra.lockscreen.ui.components.SectionHeader
import com.shashwatmishra.lockscreen.ui.components.WallpaperSlideshowStudioCard
import com.shashwatmishra.lockscreen.ui.theme.GlacierCyan
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBackground
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBorder
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurface
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurfaceHigh
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import com.shashwatmishra.lockscreen.ui.theme.ShashwatLockTheme
import com.shashwatmishra.lockscreen.ui.theme.SlateMist
import com.shashwatmishra.lockscreen.ui.viewmodel.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Main Dashboard Activity for Shashwat Lock Screen (v1.0 Pro).
 * Developed & Coded by Shashwat Mishra.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestHighestRefreshRate()
        enableEdgeToEdge()

        setContent {
            ShashwatLockTheme {
                val config by viewModel.config.collectAsStateWithLifecycle()
                val customWallpaper by viewModel.customWallpaper.collectAsStateWithLifecycle()
                val slideshowState by viewModel.slideshowState.collectAsStateWithLifecycle()
                val glanceFeedState by viewModel.glanceFeedState.collectAsStateWithLifecycle()
                val permissions by viewModel.permissions.collectAsStateWithLifecycle()
                val isServiceRunning by viewModel.isServiceRunning.collectAsStateWithLifecycle()
                val previewStatus by viewModel.previewStatus.collectAsStateWithLifecycle()
                val isSavingWallpaper by viewModel.isSavingWallpaper.collectAsStateWithLifecycle()

                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current
                val snackbarHostState = remember { SnackbarHostState() }

                var showCountdownDialog by remember { mutableStateOf(false) }
                var showNoteDialog by remember { mutableStateOf(false) }

                val accentColor = remember(config.autoAccentEnabled, slideshowState.extractedAccentArgb) {
                    if (config.autoAccentEnabled) {
                        Color(slideshowState.extractedAccentArgb)
                    } else {
                        GlacierCyan
                    }
                }

                val filteredStories by remember(config.glanceStoryCategory, glanceFeedState.stories) {
                    derivedStateOf {
                        if (config.glanceStoryCategory == StoryCategory.ALL) {
                            glanceFeedState.stories
                        } else {
                            glanceFeedState.stories.filter { it.category == config.glanceStoryCategory }
                        }
                    }
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.refreshSystemState()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                LaunchedEffect(Unit) {
                    viewModel.toastMessages.collect { message ->
                        snackbarHostState.showSnackbar(message)
                    }
                }

                // Zero-Permission Multi-Photo Picker (up to 10 photos)
                val multiPhotoPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickMultipleVisualMedia(WallpaperCache.MAX_WALLPAPERS)
                ) { uris: List<Uri> ->
                    if (uris.isNotEmpty()) {
                        viewModel.onWallpapersPicked(uris)
                    }
                }

                val notifPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    viewModel.setLockScreenEnabled(true)
                    if (!granted) {
                        viewModel.showMessage(context.getString(R.string.notif_denied_hint))
                    }
                }

                val handleMasterToggle: (Boolean) -> Unit = { enable ->
                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val hasNotifPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasNotifPerm) {
                            viewModel.setLockScreenEnabled(true)
                        } else {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    } else {
                        viewModel.setLockScreenEnabled(enable)
                    }
                }

                DashboardScreen(
                    config = config,
                    customWallpaper = customWallpaper,
                    slideshowState = slideshowState,
                    glanceFeedState = glanceFeedState,
                    filteredStories = filteredStories,
                    accentColor = accentColor,
                    permissions = permissions,
                    isServiceRunning = isServiceRunning,
                    previewStatus = previewStatus,
                    isSavingWallpaper = isSavingWallpaper,
                    snackbarHostState = snackbarHostState,
                    onMasterToggle = handleMasterToggle,
                    onPreviewClick = { LockScreenActivity.launchPreview(context) },
                    onRequestOverlay = { openOverlayPermissionSettings() },
                    onRequestBattery = { openBatteryUnrestrictedSettings() },
                    onOpenAppInfo = { openAppInfoSettings() },
                    onAddPhotos = {
                        multiPhotoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSelectWallpaperIndex = viewModel::selectWallpaperIndex,
                    onRemoveWallpaper = viewModel::removeWallpaper,
                    onNextWallpaper = viewModel::nextWallpaper,
                    onResetWallpaper = viewModel::resetDefaultWallpaper,
                    onToggleAutoRotate = viewModel::setAutoRotateSlideshow,
                    onToggleAutoAccent = viewModel::setAutoAccentEnabled,
                    onDimnessChange = viewModel::updateDimness,
                    onVignetteChange = viewModel::updateVignette,
                    onSelectClockStyle = viewModel::selectClockStyle,
                    onToggleBatteryWidget = viewModel::setShowBatteryWidget,
                    onToggleCountdownWidget = viewModel::setShowCountdownWidget,
                    onToggleSignatureWidget = viewModel::setShowSignatureWidget,
                    onEditCountdown = { showCountdownDialog = true },
                    onEditSignature = { showNoteDialog = true },
                    onSelectLeftAction = viewModel::setLeftQuickAction,
                    onSelectRightAction = viewModel::setRightQuickAction,
                    onToggleGlanceEnabled = viewModel::setGlanceStoriesEnabled,
                    onSelectGlanceCategory = viewModel::setGlanceStoryCategory,
                    onRefreshGlance = viewModel::refreshGlanceStories,
                    onOpenStory = { url -> openStoryUrl(url) }
                )

                if (showCountdownDialog) {
                    EditCountdownDialog(
                        initialTitle = config.countdownTitle,
                        initialEpochMillis = config.countdownEpochMillis,
                        accentColor = accentColor,
                        onDismiss = { showCountdownDialog = false },
                        onSave = { title, epoch ->
                            viewModel.updateCountdown(title, epoch)
                            showCountdownDialog = false
                        }
                    )
                }

                if (showNoteDialog) {
                    EditSignatureNoteDialog(
                        initialNote = config.signatureNote,
                        accentColor = accentColor,
                        onDismiss = { showNoteDialog = false },
                        onSave = { note ->
                            viewModel.updateSignatureNote(note)
                            showNoteDialog = false
                        }
                    )
                }
            }
        }
    }

    private fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        runCatching { startActivity(intent) }.onFailure {
            runCatching { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)) }
        }
    }

    @SuppressLint("BatteryLife")
    private fun openBatteryUnrestrictedSettings() {
        val directIntent = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:$packageName")
        )
        runCatching { startActivity(directIntent) }.onFailure {
            runCatching {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }
    }

    private fun openAppInfoSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$packageName")
        )
        runCatching { startActivity(intent) }
    }

    private fun openStoryUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { startActivity(intent) }.onFailure {
            viewModel.showMessage(getString(R.string.glance_open_error))
        }
    }

    private fun requestHighestRefreshRate() {
        runCatching {
            val dm = getSystemService(DisplayManager::class.java)
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: return
            val currentMode = display.mode
            val bestMode = display.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
            if (bestMode != null && bestMode.modeId != currentMode.modeId) {
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = bestMode.modeId
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    config: LockScreenConfig,
    customWallpaper: ImageBitmap?,
    slideshowState: SlideshowState,
    glanceFeedState: GlanceFeedState,
    filteredStories: List<GlanceStory>,
    accentColor: Color,
    permissions: PermissionState,
    isServiceRunning: Boolean,
    previewStatus: LockStatusSnapshot,
    isSavingWallpaper: Boolean,
    snackbarHostState: SnackbarHostState,
    onMasterToggle: (Boolean) -> Unit,
    onPreviewClick: () -> Unit,
    onRequestOverlay: () -> Unit,
    onRequestBattery: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onAddPhotos: () -> Unit,
    onSelectWallpaperIndex: (Int) -> Unit,
    onRemoveWallpaper: (String) -> Unit,
    onNextWallpaper: () -> Unit,
    onResetWallpaper: () -> Unit,
    onToggleAutoRotate: (Boolean) -> Unit,
    onToggleAutoAccent: (Boolean) -> Unit,
    onDimnessChange: (Float) -> Unit,
    onVignetteChange: (Float) -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onToggleBatteryWidget: (Boolean) -> Unit,
    onToggleCountdownWidget: (Boolean) -> Unit,
    onToggleSignatureWidget: (Boolean) -> Unit,
    onEditCountdown: () -> Unit,
    onEditSignature: () -> Unit,
    onSelectLeftAction: (QuickAction) -> Unit,
    onSelectRightAction: (QuickAction) -> Unit,
    onToggleGlanceEnabled: (Boolean) -> Unit,
    onSelectGlanceCategory: (StoryCategory) -> Unit,
    onRefreshGlance: () -> Unit,
    onOpenStory: (String) -> Unit
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.13f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, 0f),
                        radius = size.maxDimension * 0.58f
                    )
                )
            },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpanded = maxWidth >= 720.dp

            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DashboardHeroHeader(
                            accentColor = accentColor,
                            onPreviewClick = onPreviewClick
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        InteractiveMiniPhonePreview(
                            config = config,
                            customWallpaper = customWallpaper,
                            status = previewStatus,
                            accentColor = accentColor,
                            onOpenPreview = onPreviewClick
                        )
                    }
                    DashboardControlsList(
                        modifier = Modifier.weight(0.58f),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        includeHeaderAndPreview = false,
                        config = config,
                        customWallpaper = customWallpaper,
                        slideshowState = slideshowState,
                        glanceFeedState = glanceFeedState,
                        filteredStories = filteredStories,
                        accentColor = accentColor,
                        permissions = permissions,
                        isServiceRunning = isServiceRunning,
                        previewStatus = previewStatus,
                        isSavingWallpaper = isSavingWallpaper,
                        onMasterToggle = onMasterToggle,
                        onPreviewClick = onPreviewClick,
                        onRequestOverlay = onRequestOverlay,
                        onRequestBattery = onRequestBattery,
                        onOpenAppInfo = onOpenAppInfo,
                        onAddPhotos = onAddPhotos,
                        onSelectWallpaperIndex = onSelectWallpaperIndex,
                        onRemoveWallpaper = onRemoveWallpaper,
                        onNextWallpaper = onNextWallpaper,
                        onResetWallpaper = onResetWallpaper,
                        onToggleAutoRotate = onToggleAutoRotate,
                        onToggleAutoAccent = onToggleAutoAccent,
                        onDimnessChange = onDimnessChange,
                        onVignetteChange = onVignetteChange,
                        onSelectClockStyle = onSelectClockStyle,
                        onToggleBatteryWidget = onToggleBatteryWidget,
                        onToggleCountdownWidget = onToggleCountdownWidget,
                        onToggleSignatureWidget = onToggleSignatureWidget,
                        onEditCountdown = onEditCountdown,
                        onEditSignature = onEditSignature,
                        onSelectLeftAction = onSelectLeftAction,
                        onSelectRightAction = onSelectRightAction,
                        onToggleGlanceEnabled = onToggleGlanceEnabled,
                        onSelectGlanceCategory = onSelectGlanceCategory,
                        onRefreshGlance = onRefreshGlance,
                        onOpenStory = onOpenStory
                    )
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    DashboardControlsList(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        contentPadding = PaddingValues(
                            start = 18.dp,
                            end = 18.dp,
                            top = 14.dp,
                            bottom = 36.dp
                        ),
                        includeHeaderAndPreview = true,
                        config = config,
                        customWallpaper = customWallpaper,
                        slideshowState = slideshowState,
                        glanceFeedState = glanceFeedState,
                        filteredStories = filteredStories,
                        accentColor = accentColor,
                        permissions = permissions,
                        isServiceRunning = isServiceRunning,
                        previewStatus = previewStatus,
                        isSavingWallpaper = isSavingWallpaper,
                        onMasterToggle = onMasterToggle,
                        onPreviewClick = onPreviewClick,
                        onRequestOverlay = onRequestOverlay,
                        onRequestBattery = onRequestBattery,
                        onOpenAppInfo = onOpenAppInfo,
                        onAddPhotos = onAddPhotos,
                        onSelectWallpaperIndex = onSelectWallpaperIndex,
                        onRemoveWallpaper = onRemoveWallpaper,
                        onNextWallpaper = onNextWallpaper,
                        onResetWallpaper = onResetWallpaper,
                        onToggleAutoRotate = onToggleAutoRotate,
                        onToggleAutoAccent = onToggleAutoAccent,
                        onDimnessChange = onDimnessChange,
                        onVignetteChange = onVignetteChange,
                        onSelectClockStyle = onSelectClockStyle,
                        onToggleBatteryWidget = onToggleBatteryWidget,
                        onToggleCountdownWidget = onToggleCountdownWidget,
                        onToggleSignatureWidget = onToggleSignatureWidget,
                        onEditCountdown = onEditCountdown,
                        onEditSignature = onEditSignature,
                        onSelectLeftAction = onSelectLeftAction,
                        onSelectRightAction = onSelectRightAction,
                        onToggleGlanceEnabled = onToggleGlanceEnabled,
                        onSelectGlanceCategory = onSelectGlanceCategory,
                        onRefreshGlance = onRefreshGlance,
                        onOpenStory = onOpenStory
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardControlsList(
    modifier: Modifier,
    contentPadding: PaddingValues,
    includeHeaderAndPreview: Boolean,
    config: LockScreenConfig,
    customWallpaper: ImageBitmap?,
    slideshowState: SlideshowState,
    glanceFeedState: GlanceFeedState,
    filteredStories: List<GlanceStory>,
    accentColor: Color,
    permissions: PermissionState,
    isServiceRunning: Boolean,
    previewStatus: LockStatusSnapshot,
    isSavingWallpaper: Boolean,
    onMasterToggle: (Boolean) -> Unit,
    onPreviewClick: () -> Unit,
    onRequestOverlay: () -> Unit,
    onRequestBattery: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onAddPhotos: () -> Unit,
    onSelectWallpaperIndex: (Int) -> Unit,
    onRemoveWallpaper: (String) -> Unit,
    onNextWallpaper: () -> Unit,
    onResetWallpaper: () -> Unit,
    onToggleAutoRotate: (Boolean) -> Unit,
    onToggleAutoAccent: (Boolean) -> Unit,
    onDimnessChange: (Float) -> Unit,
    onVignetteChange: (Float) -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onToggleBatteryWidget: (Boolean) -> Unit,
    onToggleCountdownWidget: (Boolean) -> Unit,
    onToggleSignatureWidget: (Boolean) -> Unit,
    onEditCountdown: () -> Unit,
    onEditSignature: () -> Unit,
    onSelectLeftAction: (QuickAction) -> Unit,
    onSelectRightAction: (QuickAction) -> Unit,
    onToggleGlanceEnabled: (Boolean) -> Unit,
    onSelectGlanceCategory: (StoryCategory) -> Unit,
    onRefreshGlance: () -> Unit,
    onOpenStory: (String) -> Unit
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (includeHeaderAndPreview) {
            item {
                DashboardHeroHeader(
                    accentColor = accentColor,
                    onPreviewClick = onPreviewClick
                )
            }
        }
        item {
            MasterEnableCard(
                enabled = config.isEnabled,
                isServiceRunning = isServiceRunning,
                accentColor = accentColor,
                onToggle = onMasterToggle
            )
        }
        if (includeHeaderAndPreview) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_preview),
                    icon = Icons.Rounded.Smartphone,
                    accentColor = accentColor
                )
            }
            item {
                InteractiveMiniPhonePreview(
                    config = config,
                    customWallpaper = customWallpaper,
                    status = previewStatus,
                    accentColor = accentColor,
                    onOpenPreview = onPreviewClick
                )
            }
        }
        item {
            SectionHeader(
                title = stringResource(R.string.section_permissions),
                icon = Icons.Rounded.Security,
                accentColor = accentColor
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PermissionSetupCard(
                    icon = Icons.Rounded.Layers,
                    title = stringResource(R.string.perm_overlay_title),
                    description = stringResource(R.string.perm_overlay_desc),
                    granted = permissions.hasOverlayPermission,
                    accentColor = accentColor,
                    testTag = "permission_overlay_card",
                    onRequest = onRequestOverlay
                )
                PermissionSetupCard(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = stringResource(R.string.perm_battery_title),
                    description = stringResource(R.string.perm_battery_desc),
                    granted = permissions.isBatteryUnrestricted,
                    accentColor = accentColor,
                    testTag = "permission_battery_card",
                    onRequest = onRequestBattery
                )
                OemWakeHintCard(
                    accentColor = accentColor,
                    onOpenAppInfo = onOpenAppInfo
                )
            }
        }
        item {
            SectionHeader(
                title = stringResource(R.string.section_wallpaper),
                icon = Icons.Rounded.Palette,
                accentColor = accentColor
            )
        }
        item {
            WallpaperSlideshowStudioCard(
                config = config,
                slideshowState = slideshowState,
                accentColor = accentColor,
                isSaving = isSavingWallpaper,
                onAddPhotos = onAddPhotos,
                onSelectIndex = onSelectWallpaperIndex,
                onRemoveFile = onRemoveWallpaper,
                onNextWallpaper = onNextWallpaper,
                onResetDefault = onResetWallpaper,
                onToggleAutoRotate = onToggleAutoRotate,
                onToggleAutoAccent = onToggleAutoAccent,
                onDimnessChange = onDimnessChange,
                onVignetteChange = onVignetteChange
            )
        }
        item {
            SectionHeader(
                title = stringResource(R.string.section_clock_style),
                icon = Icons.Rounded.Schedule,
                accentColor = accentColor
            )
        }
        item {
            ClockStyleSelectorCard(
                selectedStyle = config.clockStyle,
                accentColor = accentColor,
                onSelectStyle = onSelectClockStyle
            )
        }
        item {
            SectionHeader(
                title = stringResource(R.string.section_widgets),
                icon = Icons.Rounded.Widgets,
                accentColor = accentColor
            )
        }
        item {
            LockWidgetsConfigCard(
                config = config,
                accentColor = accentColor,
                onToggleBattery = onToggleBatteryWidget,
                onToggleCountdown = onToggleCountdownWidget,
                onToggleSignature = onToggleSignatureWidget,
                onEditCountdown = onEditCountdown,
                onEditSignature = onEditSignature
            )
        }
        item {
            SectionHeader(
                title = stringResource(R.string.section_shortcuts),
                icon = Icons.Rounded.TouchApp,
                accentColor = accentColor
            )
        }
        item {
            CornerShortcutsCard(
                leftAction = config.leftQuickAction,
                rightAction = config.rightQuickAction,
                accentColor = accentColor,
                onSelectLeft = onSelectLeftAction,
                onSelectRight = onSelectRightAction
            )
        }
        item {
            SectionHeader(
                title = stringResource(R.string.section_glance),
                icon = Icons.Rounded.AutoAwesome,
                accentColor = accentColor
            )
        }
        item {
            GlanceStoriesStudioCard(
                enabled = config.glanceStoriesEnabled,
                selectedCategory = config.glanceStoryCategory,
                feedState = glanceFeedState,
                filteredStories = filteredStories,
                accentColor = accentColor,
                onToggleEnabled = onToggleGlanceEnabled,
                onSelectCategory = onSelectGlanceCategory,
                onRefreshNow = onRefreshGlance,
                onOpenStory = onOpenStory
            )
        }
        item {
            SectionHeader(
                title = stringResource(R.string.section_about),
                icon = Icons.Rounded.Person,
                accentColor = accentColor
            )
        }
        item {
            AboutDeveloperCard(accentColor = accentColor)
        }
    }
}

@Composable
private fun EditCountdownDialog(
    initialTitle: String,
    initialEpochMillis: Long,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initialTitle) }
    var targetMillis by remember {
        mutableLongStateOf(
            if (initialEpochMillis > 0L) initialEpochMillis
            else System.currentTimeMillis() + 14L * 86_400_000L
        )
    }
    val dateLabel = remember(targetMillis) {
        SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(targetMillis))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(
                text = stringResource(R.string.widget_countdown_dialog_title),
                color = PearlWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(28) },
                    label = { Text(stringResource(R.string.widget_countdown_label_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7, 14, 30, 90).forEach { days ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianSurfaceHigh)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    targetMillis = System.currentTimeMillis() + days.toLong() * 86_400_000L
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${days}d",
                                style = MaterialTheme.typography.labelMedium,
                                color = accentColor
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMist
                    )
                    TextButton(onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = targetMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = Calendar.getInstance().apply { set(y, m, d, 0, 0, 0) }
                                targetMillis = picked.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }) {
                        Text(
                            text = stringResource(R.string.action_pick_date),
                            color = accentColor
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, targetMillis) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = ObsidianBackground
                )
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = SlateMist)
            }
        }
    )
}

@Composable
private fun EditSignatureNoteDialog(
    initialNote: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var note by remember { mutableStateOf(initialNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(
                text = stringResource(R.string.widget_note_dialog_title),
                color = PearlWhite
            )
        },
        text = {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(60) },
                label = { Text(stringResource(R.string.widget_note_hint)) },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(note) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = ObsidianBackground
                )
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = SlateMist)
            }
        }
    )
}
