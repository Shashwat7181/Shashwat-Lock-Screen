// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shashwatmishra.lockscreen.LockGuardianService
import com.shashwatmishra.lockscreen.R
import com.shashwatmishra.lockscreen.data.GlanceStoriesRepository
import com.shashwatmishra.lockscreen.data.LockPreferences
import com.shashwatmishra.lockscreen.data.SystemStatusHelper
import com.shashwatmishra.lockscreen.data.WallpaperCache
import com.shashwatmishra.lockscreen.model.ClockStyle
import com.shashwatmishra.lockscreen.model.GlanceFeedState
import com.shashwatmishra.lockscreen.model.LockScreenConfig
import com.shashwatmishra.lockscreen.model.LockStatusSnapshot
import com.shashwatmishra.lockscreen.model.PermissionState
import com.shashwatmishra.lockscreen.model.QuickAction
import com.shashwatmishra.lockscreen.model.SlideshowState
import com.shashwatmishra.lockscreen.model.StoryCategory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * MVVM ViewModel coordinating Shashwat Lock Screen dashboard state,
 * 10-photo slideshow management, auto-accent extraction, widgets, and shortcuts.
 */
class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    val config: StateFlow<LockScreenConfig> = LockPreferences.config
    val customWallpaper = WallpaperCache.imageBitmap
    val slideshowState: StateFlow<SlideshowState> = WallpaperCache.slideshowState
    val glanceFeedState: StateFlow<GlanceFeedState> = GlanceStoriesRepository.feedState
    val isServiceRunning: StateFlow<Boolean> = LockGuardianService.isRunning

    private val _permissions = MutableStateFlow(PermissionState())
    val permissions: StateFlow<PermissionState> = _permissions.asStateFlow()

    private val _previewStatus = MutableStateFlow(LockStatusSnapshot())
    val previewStatus: StateFlow<LockStatusSnapshot> = _previewStatus.asStateFlow()

    private val _isSavingWallpaper = MutableStateFlow(false)
    val isSavingWallpaper: StateFlow<Boolean> = _isSavingWallpaper.asStateFlow()

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 2)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    init {
        val ctx = getApplication<Application>()
        LockPreferences.ensureInitialized(ctx)
        WallpaperCache.warmUp(ctx)
        GlanceStoriesRepository.loadCacheSync(ctx)
        refreshSystemState()
        viewModelScope.launch {
            if (LockPreferences.getCurrent(ctx).glanceStoriesEnabled) {
                com.shashwatmishra.lockscreen.GlanceDailySyncJobService.schedule(ctx)
                GlanceStoriesRepository.refreshIfNeeded(ctx)
            }
        }
    }

    fun refreshSystemState() {
        val ctx = getApplication<Application>()
        _permissions.value = SystemStatusHelper.readPermissionState(ctx)
        _previewStatus.value = SystemStatusHelper.readSnapshot(ctx)
        if (LockPreferences.getCurrent(ctx).isEnabled && !LockGuardianService.isRunning.value) {
            LockGuardianService.start(ctx)
        }
    }

    fun setLockScreenEnabled(enabled: Boolean) {
        val ctx = getApplication<Application>()
        LockPreferences.setEnabled(ctx, enabled)
        if (enabled) {
            LockGuardianService.start(ctx)
        } else {
            LockGuardianService.stop(ctx)
        }
    }

    fun selectClockStyle(style: ClockStyle) {
        LockPreferences.setClockStyle(getApplication(), style)
    }

    fun updateDimness(dimness: Float) {
        LockPreferences.setDimness(getApplication(), dimness)
    }

    fun updateVignette(vignette: Float) {
        LockPreferences.setVignette(getApplication(), vignette)
    }

    fun setAutoRotateSlideshow(enabled: Boolean) {
        LockPreferences.setAutoRotateSlideshow(getApplication(), enabled)
    }

    fun setAutoAccentEnabled(enabled: Boolean) {
        LockPreferences.setAutoAccentEnabled(getApplication(), enabled)
    }

    fun setShowBatteryWidget(show: Boolean) {
        LockPreferences.setShowBatteryWidget(getApplication(), show)
    }

    fun setShowCountdownWidget(show: Boolean) {
        LockPreferences.setShowCountdownWidget(getApplication(), show)
    }

    fun setShowSignatureWidget(show: Boolean) {
        LockPreferences.setShowSignatureWidget(getApplication(), show)
    }

    fun updateCountdown(title: String, epochMillis: Long) {
        LockPreferences.setCountdown(getApplication(), title, epochMillis)
    }

    fun updateSignatureNote(note: String) {
        LockPreferences.setSignatureNote(getApplication(), note)
    }

    fun setLeftQuickAction(action: QuickAction) {
        LockPreferences.setLeftQuickAction(getApplication(), action)
    }

    fun setRightQuickAction(action: QuickAction) {
        LockPreferences.setRightQuickAction(getApplication(), action)
    }

    fun setGlanceStoriesEnabled(enabled: Boolean) {
        val ctx = getApplication<Application>()
        LockPreferences.setGlanceStoriesEnabled(ctx, enabled)
        if (enabled) {
            com.shashwatmishra.lockscreen.GlanceDailySyncJobService.schedule(ctx)
            viewModelScope.launch {
                GlanceStoriesRepository.refreshIfNeeded(ctx)
            }
        } else {
            com.shashwatmishra.lockscreen.GlanceDailySyncJobService.cancel(ctx)
        }
    }

    fun setGlanceStoryCategory(category: StoryCategory) {
        val ctx = getApplication<Application>()
        LockPreferences.setGlanceStoryCategory(ctx, category)
        val hasMatches = category == StoryCategory.ALL ||
            GlanceStoriesRepository.feedState.value.stories.any { it.category == category }
        if (!hasMatches) {
            viewModelScope.launch {
                GlanceStoriesRepository.refreshNow(ctx)
            }
        }
    }

    fun refreshGlanceStories() {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            GlanceStoriesRepository.refreshNow(ctx)
        }
    }

    fun onWallpapersPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            _isSavingWallpaper.value = true
            val result = WallpaperCache.addFromUris(ctx, uris)
            _isSavingWallpaper.value = false
            result.onSuccess { added ->
                when {
                    added == 0 -> _toastMessages.tryEmit(ctx.getString(R.string.wallpaper_limit_msg))
                    added == 1 -> _toastMessages.tryEmit(ctx.getString(R.string.wallpaper_saved_single))
                    else -> _toastMessages.tryEmit(ctx.getString(R.string.wallpaper_saved_plural, added))
                }
            }.onFailure {
                _toastMessages.tryEmit(ctx.getString(R.string.wallpaper_error_msg))
            }
        }
    }

    fun selectWallpaperIndex(index: Int) {
        WallpaperCache.selectIndex(getApplication(), index)
    }

    fun nextWallpaper() {
        WallpaperCache.advanceToNext(getApplication())
    }

    fun removeWallpaper(fileName: String) {
        WallpaperCache.removeWallpaper(getApplication(), fileName)
    }

    fun resetDefaultWallpaper() {
        val ctx = getApplication<Application>()
        WallpaperCache.clearAll(ctx)
        _toastMessages.tryEmit(ctx.getString(R.string.wallpaper_reset_msg))
    }

    fun showMessage(message: String) {
        _toastMessages.tryEmit(message)
    }
}
