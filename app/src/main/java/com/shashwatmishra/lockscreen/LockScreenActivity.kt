// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen

import android.app.KeyguardManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.Display
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.shashwatmishra.lockscreen.data.GlanceStoriesRepository
import com.shashwatmishra.lockscreen.data.LockPreferences
import com.shashwatmishra.lockscreen.data.SystemStatusHelper
import com.shashwatmishra.lockscreen.data.WallpaperCache
import com.shashwatmishra.lockscreen.model.GlanceStory
import com.shashwatmishra.lockscreen.model.LockScreenConfig
import com.shashwatmishra.lockscreen.model.LockStatusSnapshot
import com.shashwatmishra.lockscreen.model.QuickAction
import com.shashwatmishra.lockscreen.model.StoryCategory
import com.shashwatmishra.lockscreen.ui.components.FlagshipClockSection
import com.shashwatmishra.lockscreen.ui.components.GlanceEdgeRibbonHandle
import com.shashwatmishra.lockscreen.ui.components.GlanceStoryFullPage
import com.shashwatmishra.lockscreen.ui.components.GlanceWidgetStoryCarousel
import com.shashwatmishra.lockscreen.ui.components.LockWallpaperBackdrop
import com.shashwatmishra.lockscreen.ui.theme.AmberTorch
import com.shashwatmishra.lockscreen.ui.theme.GlacierCyan
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBackground
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import com.shashwatmishra.lockscreen.ui.theme.ShashwatLockTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Ultra-smooth 60/120fps flagship Lock Screen Activity with Samsung Glance-style real stories.
 * - Requests highest supported display refresh rate (90Hz / 120Hz) matching current resolution.
 * - Pre-warmed on ACTION_SCREEN_OFF for zero-flash wake.
 * - HorizontalPager with GPU parallax depth & offscreen page pre-rendering.
 * - Conflict-free vertical swipe-up tracked strictly via Animatable + Modifier.graphicsLayer.
 * - Idle chevron & charging pulse animations pause cleanly on Lifecycle.Event.ON_STOP.
 */
class LockScreenActivity : ComponentActivity() {

    private var statusState = mutableStateOf(LockStatusSnapshot())
    private var isTorchOn = mutableStateOf(false)
    private var isPreviewMode = false
    private var backCameraId: String? = null
    private var cameraManager: CameraManager? = null
    private var isTorchCallbackRegistered = false

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == backCameraId) {
                isTorchOn.value = enabled
            }
        }
    }

    private val systemTickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_TIME_TICK,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED,
                Intent.ACTION_DATE_CHANGED,
                Intent.ACTION_POWER_CONNECTED,
                Intent.ACTION_POWER_DISCONNECTED -> {
                    statusState.value = SystemStatusHelper.readSnapshot(context)
                }

                Intent.ACTION_BATTERY_CHANGED -> {
                    statusState.value = SystemStatusHelper.readSnapshot(context, intent)
                }

                Intent.ACTION_USER_PRESENT -> {
                    if (!isPreviewMode) {
                        finishWithoutAnimation()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isPreviewMode = intent?.getBooleanExtra(EXTRA_PREVIEW_MODE, false) == true

        configureLockWindowFlags()
        requestHighestRefreshRate()
        enableEdgeToEdge()
        hideSystemBars()

        LockPreferences.ensureInitialized(applicationContext)
        WallpaperCache.warmUp(applicationContext)
        GlanceStoriesRepository.loadCacheSync(applicationContext)
        statusState.value = SystemStatusHelper.readSnapshot(this)

        initCameraTorch()

        // Silently refresh live stories in background if stale
        lifecycleScope.launch {
            if (LockPreferences.getCurrent(applicationContext).glanceStoriesEnabled) {
                GlanceStoriesRepository.refreshIfNeeded(applicationContext)
            }
        }

        lifecycleScope.launch {
            ScreenStateReceiver.dismissEvents.collect {
                if (!isPreviewMode) {
                    finishWithoutAnimation()
                }
            }
        }

        setContent {
            ShashwatLockTheme {
                val config by LockPreferences.config.collectAsStateWithLifecycle()
                val customWallpaper by WallpaperCache.imageBitmap.collectAsStateWithLifecycle()
                val slideshowState by WallpaperCache.slideshowState.collectAsStateWithLifecycle()
                val feedState by GlanceStoriesRepository.feedState.collectAsStateWithLifecycle()
                val status by statusState
                val torchActive by isTorchOn

                val accentColor = remember(config.autoAccentEnabled, slideshowState.extractedAccentArgb) {
                    if (config.autoAccentEnabled) {
                        Color(slideshowState.extractedAccentArgb)
                    } else {
                        GlacierCyan
                    }
                }

                val filteredStories by remember(config.glanceStoriesEnabled, config.glanceStoryCategory, feedState.stories) {
                    derivedStateOf {
                        if (!config.glanceStoriesEnabled) {
                            emptyList()
                        } else if (config.glanceStoryCategory == StoryCategory.ALL) {
                            feedState.stories
                        } else {
                            val matching = feedState.stories.filter { it.category == config.glanceStoryCategory }
                            matching.ifEmpty { feedState.stories }
                        }
                    }
                }

                BackHandler(enabled = true) {
                    if (isPreviewMode) {
                        finishWithoutAnimation()
                    }
                }

                LockScreenSurface(
                    config = config,
                    customWallpaper = customWallpaper,
                    status = status,
                    accentColor = accentColor,
                    stories = filteredStories,
                    isLoadingStories = feedState.isLoading,
                    editionLabel = feedState.editionDateLabel,
                    isTorchOn = torchActive,
                    isPreviewMode = isPreviewMode,
                    onQuickAction = ::executeQuickAction,
                    onOpenArticle = ::openArticleAfterUnlock,
                    onToggleLike = { storyId ->
                        val liked = LockPreferences.toggleLikedStory(this, storyId)
                        if (liked) {
                            Toast.makeText(this, getString(R.string.glance_liked_saved), Toast.LENGTH_SHORT).show()
                        }
                    },
                    onShareStory = ::shareStoryAfterUnlock,
                    onRefreshStories = {
                        lifecycleScope.launch {
                            GlanceStoriesRepository.refreshNow(applicationContext)
                        }
                    },
                    onMediaKey = { keyCode ->
                        SystemStatusHelper.dispatchMediaKey(this, keyCode)
                        lifecycleScope.launch {
                            delay(180)
                            statusState.value = SystemStatusHelper.readSnapshot(this@LockScreenActivity)
                        }
                    },
                    onRequestUnlock = ::unlockToSystemKeyguard
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        isPreviewMode = intent.getBooleanExtra(EXTRA_PREVIEW_MODE, false)
        statusState.value = SystemStatusHelper.readSnapshot(this)
    }

    override fun onStart() {
        super.onStart()
        statusState.value = SystemStatusHelper.readSnapshot(this)
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this,
            systemTickReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        runCatching { unregisterReceiver(systemTickReceiver) }
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onDestroy() {
        if (isTorchCallbackRegistered) {
            runCatching { cameraManager?.unregisterTorchCallback(torchCallback) }
            isTorchCallbackRegistered = false
        }
        super.onDestroy()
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

    @Suppress("DEPRECATION")
    private fun configureLockWindowFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    }

    private fun initCameraTorch() {
        runCatching {
            val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            cameraManager = cm
            backCameraId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (backCameraId != null) {
                cm.registerTorchCallback(torchCallback, null)
                isTorchCallbackRegistered = true
            }
        }
    }

    private fun executeQuickAction(action: QuickAction) {
        when (action) {
            QuickAction.FLASHLIGHT -> toggleTorch()
            QuickAction.CAMERA -> launchCamera()
            QuickAction.CALCULATOR -> launchCalculator()
            QuickAction.QR_SCANNER -> launchQrScanner()
            QuickAction.NONE -> Unit
        }
    }

    private fun toggleTorch() {
        val cm = cameraManager
        val camId = backCameraId
        if (cm == null || camId == null) {
            Toast.makeText(this, getString(R.string.lock_flash_unavailable), Toast.LENGTH_SHORT).show()
            return
        }
        val target = !isTorchOn.value
        runCatching {
            cm.setTorchMode(camId, target)
            isTorchOn.value = target
        }.onFailure {
            Toast.makeText(this, getString(R.string.lock_flash_unavailable), Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchCamera() {
        val cameraIntent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        launchSafely(cameraIntent, R.string.lock_camera_unavailable)
    }

    private fun launchCalculator() {
        val calcIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_CALCULATOR)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        launchSafely(calcIntent, R.string.lock_calculator_unavailable)
    }

    private fun launchQrScanner() {
        val candidates = listOf(
            Intent("com.google.zxing.client.android.SCAN").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(Intent.ACTION_VIEW, Uri.parse("googleapp://lens")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        for (intent in candidates) {
            val resolved = intent.resolveActivity(packageManager)
            if (resolved != null) {
                try {
                    startActivity(intent)
                    if (isPreviewMode) finishWithoutAnimation()
                    return
                } catch (_: Exception) {
                    // Try next fallback
                }
            }
        }
        Toast.makeText(this, getString(R.string.lock_qr_unavailable), Toast.LENGTH_SHORT).show()
    }

    private fun openArticleAfterUnlock(url: String) {
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (isPreviewMode) {
            launchSafely(browserIntent, R.string.glance_open_error)
            return
        }
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && keyguardManager != null && keyguardManager.isKeyguardLocked) {
            keyguardManager.requestDismissKeyguard(
                this,
                object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() {
                        launchSafely(browserIntent, R.string.glance_open_error)
                        finishWithoutAnimation()
                    }

                    override fun onDismissCancelled() = Unit
                    override fun onDismissError() = Unit
                }
            )
        } else {
            launchSafely(browserIntent, R.string.glance_open_error)
            finishWithoutAnimation()
        }
    }

    private fun shareStoryAfterUnlock(story: GlanceStory) {
        val shareIntent = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, story.title)
                putExtra(Intent.EXTRA_TEXT, "${story.title}\n${story.articleUrl}")
            },
            getString(R.string.glance_cd_share)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (isPreviewMode) {
            launchSafely(shareIntent, R.string.glance_open_error)
            return
        }
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && keyguardManager != null && keyguardManager.isKeyguardLocked) {
            keyguardManager.requestDismissKeyguard(
                this,
                object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() {
                        launchSafely(shareIntent, R.string.glance_open_error)
                        finishWithoutAnimation()
                    }

                    override fun onDismissCancelled() = Unit
                    override fun onDismissError() = Unit
                }
            )
        } else {
            launchSafely(shareIntent, R.string.glance_open_error)
        }
    }

    private fun launchSafely(intent: Intent, errorRes: Int) {
        try {
            startActivity(intent)
            if (isPreviewMode) finishWithoutAnimation()
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, getString(errorRes), Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(this, getString(errorRes), Toast.LENGTH_SHORT).show()
        }
    }

    private fun unlockToSystemKeyguard() {
        if (isPreviewMode) {
            finishWithoutAnimation()
            return
        }
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && keyguardManager != null) {
            keyguardManager.requestDismissKeyguard(
                this,
                object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() = finishWithoutAnimation()
                    override fun onDismissCancelled() = finishWithoutAnimation()
                    override fun onDismissError() = finishWithoutAnimation()
                }
            )
        } else {
            finishWithoutAnimation()
        }
    }

    @Suppress("DEPRECATION")
    private fun finishWithoutAnimation() {
        if (!isFinishing) {
            finish()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
            } else {
                overridePendingTransition(0, 0)
            }
        }
    }

    companion object {
        const val EXTRA_FROM_SCREEN_OFF = "extra_from_screen_off"
        const val EXTRA_PREVIEW_MODE = "extra_preview_mode"

        fun launchPreview(context: Context) {
            val intent = Intent(context, LockScreenActivity::class.java).apply {
                putExtra(EXTRA_PREVIEW_MODE, true)
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            context.startActivity(intent)
        }
    }
}

@Composable
private fun LockScreenSurface(
    config: LockScreenConfig,
    customWallpaper: ImageBitmap?,
    status: LockStatusSnapshot,
    accentColor: Color,
    stories: List<GlanceStory>,
    isLoadingStories: Boolean,
    editionLabel: String,
    isTorchOn: Boolean,
    isPreviewMode: Boolean,
    onQuickAction: (QuickAction) -> Unit,
    onOpenArticle: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onShareStory: (GlanceStory) -> Unit,
    onRefreshStories: () -> Unit,
    onMediaKey: (Int) -> Unit,
    onRequestUnlock: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val lifecycleOwner = LocalLifecycleOwner.current

    // Page 0 = Clock Home, Pages 1..N = Real Samsung Glance Stories
    val totalPages = 1 + stories.size
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

    // Pure Animatable drag offset -> zero recompositions during 120fps swipe-up unlock
    val dragOffsetY = remember { Animatable(0f) }
    val chevronOffsetPx = remember { Animatable(0f) }
    val chargingPulse = remember { Animatable(0f) }
    var isStarted by remember { mutableStateOf(true) }
    var unlockTriggered by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> isStarted = true
                Lifecycle.Event.ON_STOP, Lifecycle.Event.ON_PAUSE -> isStarted = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isStarted) {
        if (isStarted) {
            chevronOffsetPx.animateTo(
                targetValue = -16f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            chevronOffsetPx.snapTo(0f)
        }
    }

    LaunchedEffect(isStarted, status.isCharging) {
        if (isStarted && status.isCharging) {
            chargingPulse.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            chargingPulse.snapTo(0f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val containerHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val unlockThresholdPx = containerHeightPx * 0.25f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val currentY = dragOffsetY.value
                        translationY = currentY
                        val progress = (-currentY / (containerHeightPx * 0.55f)).coerceIn(0f, 1f)
                        alpha = 1f - (progress * 0.70f)
                    }
                    // Directional axis-locked gesture: vertical up unlocks cleanly,
                    // horizontal passes straight through to 120Hz HorizontalPager!
                    .pointerInput(containerHeightPx, touchSlop) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            var totalDx = 0f
                            var totalDy = 0f
                            var gestureLockedVertical = false
                            var gestureLockedHorizontal = false
                            var crossedThreshold = false

                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (gestureLockedVertical && !unlockTriggered) {
                                        if (-dragOffsetY.value >= unlockThresholdPx) {
                                            unlockTriggered = true
                                            if (!crossedThreshold) {
                                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                            }
                                            scope.launch {
                                                dragOffsetY.animateTo(
                                                    targetValue = -containerHeightPx,
                                                    animationSpec = tween(
                                                        durationMillis = 200,
                                                        easing = FastOutSlowInEasing
                                                    )
                                                )
                                                onRequestUnlock()
                                            }
                                        } else {
                                            scope.launch {
                                                dragOffsetY.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                                        stiffness = Spring.StiffnessMediumLow
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    break
                                }

                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y

                                if (!gestureLockedVertical && !gestureLockedHorizontal) {
                                    if (abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy)) {
                                        gestureLockedHorizontal = true
                                    } else if (abs(totalDy) > touchSlop && totalDy < 0f && abs(totalDy) > abs(totalDx)) {
                                        gestureLockedVertical = true
                                    }
                                }

                                if (gestureLockedVertical && !unlockTriggered) {
                                    change.consume()
                                    val next = (dragOffsetY.value + delta.y).coerceAtMost(0f)
                                    scope.launch { dragOffsetY.snapTo(next) }
                                    if (!crossedThreshold && -next >= unlockThresholdPx) {
                                        crossedThreshold = true
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    }
                                }
                            }
                        }
                    }
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = pagerState,
                        snapAnimationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    if (page == 0) {
                        ClockHomePage(
                            config = config,
                            customWallpaper = customWallpaper,
                            status = status,
                            accentColor = accentColor,
                            stories = stories,
                            isLoadingStories = isLoadingStories,
                            editionLabel = editionLabel,
                            isTorchOn = isTorchOn,
                            isPreviewMode = isPreviewMode,
                            isLifecycleActive = isStarted,
                            chevronOffsetPx = chevronOffsetPx,
                            chargingPulse = chargingPulse,
                            pagerState = pagerState,
                            onQuickAction = onQuickAction,
                            onMediaKey = onMediaKey,
                            onOpenArticle = onOpenArticle,
                            onToggleLike = onToggleLike,
                            onShareStory = onShareStory,
                            onRefreshStories = onRefreshStories,
                            onOpenStoryAtIndex = { storyIdx ->
                                val targetPage = (storyIdx + 1).coerceIn(1, (totalPages - 1).coerceAtLeast(1))
                                if (stories.isNotEmpty()) {
                                    scope.launch {
                                        pagerState.animateScrollToPage(
                                            page = targetPage,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                }
                            },
                            onTapUnlock = {
                                if (!unlockTriggered) {
                                    unlockTriggered = true
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    scope.launch {
                                        dragOffsetY.animateTo(
                                            targetValue = -containerHeightPx,
                                            animationSpec = tween(
                                                durationMillis = 220,
                                                easing = FastOutSlowInEasing
                                            )
                                        )
                                        onRequestUnlock()
                                    }
                                }
                            }
                        )
                    } else {
                        val storyIdx = (page - 1).coerceIn(0, stories.lastIndex)
                        val story = stories[storyIdx]
                        GlanceStoryFullPage(
                            story = story,
                            storyIndex = storyIdx,
                            totalStories = stories.size,
                            pagerState = pagerState,
                            pageIndex = page,
                            compactTimeText = status.fullTimeText,
                            compactDateText = status.dateText,
                            editionLabel = editionLabel,
                            accentColor = accentColor,
                            isLiked = story.id in config.likedStoryIds,
                            isLifecycleActive = isStarted,
                            onReadFullStory = onOpenArticle,
                            onToggleLike = onToggleLike,
                            onShareStory = onShareStory,
                            onStepPrev = {
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = (page - 1).coerceAtLeast(0),
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onStepNext = {
                                val next = if (page + 1 < totalPages) page + 1 else 0
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = next,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onReturnToClock = {
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = 0,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockHomePage(
    config: LockScreenConfig,
    customWallpaper: ImageBitmap?,
    status: LockStatusSnapshot,
    accentColor: Color,
    stories: List<GlanceStory>,
    isLoadingStories: Boolean,
    editionLabel: String,
    isTorchOn: Boolean,
    isPreviewMode: Boolean,
    isLifecycleActive: Boolean,
    chevronOffsetPx: Animatable<Float, *>,
    chargingPulse: Animatable<Float, *>,
    pagerState: androidx.compose.foundation.pager.PagerState,
    onQuickAction: (QuickAction) -> Unit,
    onMediaKey: (Int) -> Unit,
    onOpenArticle: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onShareStory: (GlanceStory) -> Unit,
    onRefreshStories: () -> Unit,
    onOpenStoryAtIndex: (Int) -> Unit,
    onTapUnlock: () -> Unit
) {
    val view = LocalView.current

    Box(modifier = Modifier.fillMaxSize()) {
        LockWallpaperBackdrop(
            customWallpaper = customWallpaper,
            dimness = config.dimness,
            vignetteStrength = config.vignetteStrength,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val offset = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                        .coerceIn(0f, 1f)
                    val zoom = 1f + (offset * 0.05f)
                    scaleX = zoom
                    scaleY = zoom
                    translationX = -offset * (size.width * 0.16f)
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .graphicsLayer {
                    val offset = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                        .coerceIn(0f, 1f)
                    alpha = 1f - (offset * 0.65f)
                    translationY = -offset * 28f
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = PearlWhite.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                    if (isPreviewMode) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PREVIEW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.6.sp,
                                color = accentColor
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .border(
                                    0.75.dp,
                                    accentColor.copy(alpha = 0.55f),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                FlagshipClockSection(
                    config = config,
                    status = status,
                    accentColor = accentColor,
                    scale = 1f,
                    chargingPulseFraction = chargingPulse.value
                )
            }

            // Gorgeous Samsung Glance interactive story card carousel on the widget row
            if (config.glanceStoriesEnabled) {
                Spacer(modifier = Modifier.height(18.dp))
                GlanceWidgetStoryCarousel(
                    stories = stories,
                    editionLabel = editionLabel,
                    isLoading = isLoadingStories,
                    likedStoryIds = config.likedStoryIds,
                    accentColor = accentColor,
                    isLifecycleActive = isLifecycleActive,
                    onOpenStoryAtIndex = onOpenStoryAtIndex,
                    onOpenArticle = onOpenArticle,
                    onToggleLike = onToggleLike,
                    onShareStory = onShareStory,
                    onRefreshStories = onRefreshStories
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live Now-Playing Media Pill
                AnimatedVisibility(
                    visible = status.isMusicActive,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(160))
                ) {
                    NowPlayingGlassPill(
                        accentColor = accentColor,
                        onPlayPause = { onMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                        onNextTrack = { onMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                }

                // Customizable Bottom Corner Quick Buttons + Swipe Hint
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CornerQuickActionSlot(
                        action = config.leftQuickAction,
                        isTorchOn = isTorchOn,
                        accentColor = accentColor,
                        testTag = "lock_left_quick_button",
                        onClick = { action ->
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            onQuickAction(action)
                        }
                    )

                    val unlockDesc = stringResource(R.string.lock_swipe_hint)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .testTag("lock_swipe_unlock_hint")
                            .semantics { contentDescription = unlockDesc }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onTapUnlock
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = null,
                            tint = PearlWhite.copy(alpha = 0.88f),
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    translationY = chevronOffsetPx.value
                                }
                        )
                        Text(
                            text = stringResource(R.string.lock_swipe_hint),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PearlWhite.copy(alpha = 0.85f),
                                letterSpacing = 0.3.sp
                            )
                        )
                    }

                    CornerQuickActionSlot(
                        action = config.rightQuickAction,
                        isTorchOn = isTorchOn,
                        accentColor = accentColor,
                        testTag = "lock_right_quick_button",
                        onClick = { action ->
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            onQuickAction(action)
                        }
                    )
                }
            }
        }

        // Signature Samsung Glance right-edge frosted handle positioned clear of the carousel
        if (stories.isNotEmpty()) {
            GlanceEdgeRibbonHandle(
                accentColor = accentColor,
                onClick = { onOpenStoryAtIndex(0) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 112.dp)
            )
        }
    }
}

@Composable
private fun CornerQuickActionSlot(
    action: QuickAction,
    isTorchOn: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: (QuickAction) -> Unit
) {
    if (action == QuickAction.NONE) {
        Spacer(modifier = Modifier.size(54.dp))
        return
    }
    val icon: ImageVector
    val cdRes: Int
    val highlighted: Boolean
    val highlightTint: Color

    when (action) {
        QuickAction.FLASHLIGHT -> {
            icon = if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff
            cdRes = R.string.lock_cd_flashlight
            highlighted = isTorchOn
            highlightTint = AmberTorch
        }

        QuickAction.CAMERA -> {
            icon = Icons.Rounded.CameraAlt
            cdRes = R.string.lock_cd_camera
            highlighted = false
            highlightTint = accentColor
        }

        QuickAction.CALCULATOR -> {
            icon = Icons.Rounded.Calculate
            cdRes = R.string.lock_cd_calculator
            highlighted = false
            highlightTint = accentColor
        }

        QuickAction.QR_SCANNER -> {
            icon = Icons.Rounded.QrCodeScanner
            cdRes = R.string.lock_cd_qr
            highlighted = false
            highlightTint = accentColor
        }

        QuickAction.NONE -> return
    }

    FrostedCornerButton(
        icon = icon,
        contentDescription = stringResource(cdRes),
        isHighlighted = highlighted,
        highlightColor = highlightTint,
        testTag = testTag,
        onClick = { onClick(action) }
    )
}

@Composable
private fun NowPlayingGlassPill(
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(28.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(pillShape)
            .background(Color.Black.copy(alpha = 0.42f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = pillShape
            )
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.lock_now_playing),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = PearlWhite,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )
            Text(
                text = "Media Controls",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = PearlWhite.copy(alpha = 0.65f)
                ),
                maxLines = 1
            )
        }
        IconButton(
            onClick = onPlayPause,
            modifier = Modifier.testTag("lock_media_play_pause")
        ) {
            Icon(
                imageVector = Icons.Rounded.Pause,
                contentDescription = stringResource(R.string.lock_cd_play_pause),
                tint = PearlWhite,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onNextTrack,
            modifier = Modifier.testTag("lock_media_next")
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = stringResource(R.string.lock_cd_next_track),
                tint = PearlWhite,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun FrostedCornerButton(
    icon: ImageVector,
    contentDescription: String,
    isHighlighted: Boolean,
    highlightColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val bgColor = if (isHighlighted) {
        highlightColor.copy(alpha = 0.28f)
    } else {
        Color.Black.copy(alpha = 0.36f)
    }
    val borderColor = if (isHighlighted) {
        highlightColor.copy(alpha = 0.85f)
    } else {
        Color.White.copy(alpha = 0.28f)
    }
    val iconTint = if (isHighlighted) highlightColor else PearlWhite

    Box(
        modifier = Modifier
            .size(54.dp)
            .testTag(testTag)
            .clip(CircleShape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
    }
}
