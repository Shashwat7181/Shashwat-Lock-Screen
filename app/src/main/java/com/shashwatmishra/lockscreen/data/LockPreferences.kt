// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.data

import android.content.Context
import android.content.SharedPreferences
import com.shashwatmishra.lockscreen.model.ClockStyle
import com.shashwatmishra.lockscreen.model.LockScreenConfig
import com.shashwatmishra.lockscreen.model.QuickAction
import com.shashwatmishra.lockscreen.model.StoryCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight synchronous SharedPreferences store so LockScreenActivity can read
 * exact settings on Frame 0 during wake with zero async flash.
 */
object LockPreferences {
    private const val PREFS_NAME = "shashwat_lock_prefs"
    private const val KEY_ENABLED = "lock_enabled"
    private const val KEY_CLOCK_STYLE = "clock_style"
    private const val KEY_DIMNESS = "wallpaper_dimness"
    private const val KEY_VIGNETTE = "wallpaper_vignette"
    private const val KEY_AUTO_ROTATE = "auto_rotate_slideshow"
    private const val KEY_AUTO_ACCENT = "auto_accent_enabled"
    private const val KEY_SHOW_BATTERY = "show_battery_widget"
    private const val KEY_SHOW_COUNTDOWN = "show_countdown_widget"
    private const val KEY_SHOW_SIGNATURE = "show_signature_widget"
    private const val KEY_COUNTDOWN_TITLE = "countdown_title"
    private const val KEY_COUNTDOWN_EPOCH = "countdown_epoch_millis"
    private const val KEY_SIGNATURE_NOTE = "signature_note"
    private const val KEY_LEFT_ACTION = "left_quick_action"
    private const val KEY_RIGHT_ACTION = "right_quick_action"
    private const val KEY_WALLPAPER_FILES = "wallpaper_file_list"
    private const val KEY_ACTIVE_WP_INDEX = "active_wallpaper_index"
    private const val KEY_GLANCE_ENABLED = "glance_stories_enabled"
    private const val KEY_GLANCE_CATEGORY = "glance_story_category"
    private const val KEY_LIKED_STORIES = "glance_liked_story_ids"

    const val MIN_FRACTION = 0f
    const val MAX_FRACTION = 0.70f
    const val DEFAULT_DIMNESS = 0.22f
    const val DEFAULT_VIGNETTE = 0.35f
    const val DEFAULT_SIGNATURE = "Shashwat Mishra • Stay Focused"
    const val DEFAULT_COUNTDOWN_TITLE = "Goal Day"
    private const val FILE_LIST_SEPARATOR = "|"

    private var initialized = false
    private lateinit var prefs: SharedPreferences

    private val _config = MutableStateFlow(LockScreenConfig())
    val config: StateFlow<LockScreenConfig> = _config.asStateFlow()

    fun ensureInitialized(context: Context): SharedPreferences {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    prefs = context.applicationContext.getSharedPreferences(
                        PREFS_NAME,
                        Context.MODE_PRIVATE
                    )
                    _config.value = readConfig(prefs)
                    initialized = true
                }
            }
        }
        return prefs
    }

    fun getCurrent(context: Context): LockScreenConfig {
        ensureInitialized(context)
        return _config.value
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        update(context) { sp, c ->
            sp.edit().putBoolean(KEY_ENABLED, enabled).apply()
            c.copy(isEnabled = enabled)
        }
    }

    fun setClockStyle(context: Context, style: ClockStyle) {
        update(context) { sp, c ->
            sp.edit().putString(KEY_CLOCK_STYLE, style.id).apply()
            c.copy(clockStyle = style)
        }
    }

    fun setDimness(context: Context, dimness: Float) {
        val clamped = dimness.coerceIn(MIN_FRACTION, MAX_FRACTION)
        update(context) { sp, c ->
            sp.edit().putFloat(KEY_DIMNESS, clamped).apply()
            c.copy(dimness = clamped)
        }
    }

    fun setVignette(context: Context, vignette: Float) {
        val clamped = vignette.coerceIn(MIN_FRACTION, MAX_FRACTION)
        update(context) { sp, c ->
            sp.edit().putFloat(KEY_VIGNETTE, clamped).apply()
            c.copy(vignetteStrength = clamped)
        }
    }

    fun setAutoRotateSlideshow(context: Context, enabled: Boolean) {
        update(context) { sp, c ->
            sp.edit().putBoolean(KEY_AUTO_ROTATE, enabled).apply()
            c.copy(autoRotateSlideshow = enabled)
        }
    }

    fun setAutoAccentEnabled(context: Context, enabled: Boolean) {
        update(context) { sp, c ->
            sp.edit().putBoolean(KEY_AUTO_ACCENT, enabled).apply()
            c.copy(autoAccentEnabled = enabled)
        }
    }

    fun setShowBatteryWidget(context: Context, show: Boolean) {
        update(context) { sp, c ->
            sp.edit().putBoolean(KEY_SHOW_BATTERY, show).apply()
            c.copy(showBatteryWidget = show)
        }
    }

    fun setShowCountdownWidget(context: Context, show: Boolean) {
        update(context) { sp, c ->
            sp.edit().putBoolean(KEY_SHOW_COUNTDOWN, show).apply()
            c.copy(showCountdownWidget = show)
        }
    }

    fun setShowSignatureWidget(context: Context, show: Boolean) {
        update(context) { sp, c ->
            sp.edit().putBoolean(KEY_SHOW_SIGNATURE, show).apply()
            c.copy(showSignatureWidget = show)
        }
    }

    fun setCountdown(context: Context, title: String, epochMillis: Long) {
        val sanitizedTitle = title.trim().ifEmpty { DEFAULT_COUNTDOWN_TITLE }.take(28)
        update(context) { sp, c ->
            sp.edit()
                .putString(KEY_COUNTDOWN_TITLE, sanitizedTitle)
                .putLong(KEY_COUNTDOWN_EPOCH, epochMillis)
                .apply()
            c.copy(countdownTitle = sanitizedTitle, countdownEpochMillis = epochMillis)
        }
    }

    fun setSignatureNote(context: Context, note: String) {
        val sanitized = note.trim().take(60)
        update(context) { sp, c ->
            sp.edit().putString(KEY_SIGNATURE_NOTE, sanitized).apply()
            c.copy(signatureNote = sanitized)
        }
    }

    fun setLeftQuickAction(context: Context, action: QuickAction) {
        update(context) { sp, c ->
            sp.edit().putString(KEY_LEFT_ACTION, action.id).apply()
            c.copy(leftQuickAction = action)
        }
    }

    fun setRightQuickAction(context: Context, action: QuickAction) {
        update(context) { sp, c ->
            sp.edit().putString(KEY_RIGHT_ACTION, action.id).apply()
            c.copy(rightQuickAction = action)
        }
    }

    fun getWallpaperFileNames(context: Context): List<String> {
        val raw = ensureInitialized(context).getString(KEY_WALLPAPER_FILES, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(FILE_LIST_SEPARATOR).filter { it.isNotBlank() }
    }

    fun saveWallpaperFiles(context: Context, files: List<String>, activeIndex: Int) {
        val safeIdx = if (files.isEmpty()) 0 else activeIndex.coerceIn(0, files.lastIndex)
        update(context) { sp, c ->
            sp.edit()
                .putString(KEY_WALLPAPER_FILES, files.joinToString(FILE_LIST_SEPARATOR))
                .putInt(KEY_ACTIVE_WP_INDEX, safeIdx)
                .apply()
            c.copy(activeWallpaperIndex = safeIdx)
        }
    }

    fun setActiveWallpaperIndex(context: Context, index: Int) {
        update(context) { sp, c ->
            sp.edit().putInt(KEY_ACTIVE_WP_INDEX, index.coerceAtLeast(0)).apply()
            c.copy(activeWallpaperIndex = index.coerceAtLeast(0))
        }
    }

    fun setGlanceStoriesEnabled(context: Context, enabled: Boolean) {
        update(context) { sp, c ->
            sp.edit().putBoolean(KEY_GLANCE_ENABLED, enabled).apply()
            c.copy(glanceStoriesEnabled = enabled)
        }
    }

    fun setGlanceStoryCategory(context: Context, category: StoryCategory) {
        update(context) { sp, c ->
            sp.edit().putString(KEY_GLANCE_CATEGORY, category.id).apply()
            c.copy(glanceStoryCategory = category)
        }
    }

    fun toggleLikedStory(context: Context, storyId: String): Boolean {
        var isNowLiked = false
        update(context) { sp, c ->
            val next = c.likedStoryIds.toMutableSet()
            isNowLiked = if (storyId in next) {
                next.remove(storyId)
                false
            } else {
                next.add(storyId)
                true
            }
            sp.edit().putStringSet(KEY_LIKED_STORIES, next).apply()
            c.copy(likedStoryIds = next)
        }
        return isNowLiked
    }

    private inline fun update(
        context: Context,
        transform: (SharedPreferences, LockScreenConfig) -> LockScreenConfig
    ) {
        val sp = ensureInitialized(context)
        _config.value = transform(sp, _config.value)
    }

    private fun readConfig(sp: SharedPreferences): LockScreenConfig {
        return LockScreenConfig(
            isEnabled = sp.getBoolean(KEY_ENABLED, false),
            clockStyle = ClockStyle.fromId(
                sp.getString(KEY_CLOCK_STYLE, ClockStyle.IOS_BOLD_EDITORIAL.id)
            ),
            dimness = sp.getFloat(KEY_DIMNESS, DEFAULT_DIMNESS).coerceIn(MIN_FRACTION, MAX_FRACTION),
            vignetteStrength = sp.getFloat(KEY_VIGNETTE, DEFAULT_VIGNETTE).coerceIn(MIN_FRACTION, MAX_FRACTION),
            autoRotateSlideshow = sp.getBoolean(KEY_AUTO_ROTATE, true),
            autoAccentEnabled = sp.getBoolean(KEY_AUTO_ACCENT, true),
            showBatteryWidget = sp.getBoolean(KEY_SHOW_BATTERY, true),
            showCountdownWidget = sp.getBoolean(KEY_SHOW_COUNTDOWN, true),
            showSignatureWidget = sp.getBoolean(KEY_SHOW_SIGNATURE, true),
            countdownTitle = sp.getString(KEY_COUNTDOWN_TITLE, DEFAULT_COUNTDOWN_TITLE)
                ?: DEFAULT_COUNTDOWN_TITLE,
            countdownEpochMillis = sp.getLong(KEY_COUNTDOWN_EPOCH, 0L),
            signatureNote = sp.getString(KEY_SIGNATURE_NOTE, DEFAULT_SIGNATURE)
                ?: DEFAULT_SIGNATURE,
            leftQuickAction = QuickAction.fromId(
                sp.getString(KEY_LEFT_ACTION, QuickAction.FLASHLIGHT.id),
                QuickAction.FLASHLIGHT
            ),
            rightQuickAction = QuickAction.fromId(
                sp.getString(KEY_RIGHT_ACTION, QuickAction.CAMERA.id),
                QuickAction.CAMERA
            ),
            activeWallpaperIndex = sp.getInt(KEY_ACTIVE_WP_INDEX, 0).coerceAtLeast(0),
            glanceStoriesEnabled = sp.getBoolean(KEY_GLANCE_ENABLED, true),
            glanceStoryCategory = StoryCategory.fromId(
                sp.getString(KEY_GLANCE_CATEGORY, StoryCategory.ALL.id)
            ),
            likedStoryIds = sp.getStringSet(KEY_LIKED_STORIES, emptySet())?.toSet() ?: emptySet()
        )
    }
}
