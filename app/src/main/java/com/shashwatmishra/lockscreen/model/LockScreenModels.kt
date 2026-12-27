// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.shashwatmishra.lockscreen.R

enum class ClockStyle(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int
) {
    IOS_BOLD_EDITORIAL(
        id = "ios_bold_editorial",
        titleRes = R.string.clock_ios_title,
        descriptionRes = R.string.clock_ios_desc
    ),
    PIXEL_ULTRA_LIGHT_THIN(
        id = "pixel_ultra_light_thin",
        titleRes = R.string.clock_pixel_title,
        descriptionRes = R.string.clock_pixel_desc
    ),
    ONE_UI_MODERN_STACK(
        id = "one_ui_modern_stack",
        titleRes = R.string.clock_oneui_title,
        descriptionRes = R.string.clock_oneui_desc
    ),
    NOTHING_DOTTED_MATRIX(
        id = "nothing_dotted_matrix",
        titleRes = R.string.clock_nothing_title,
        descriptionRes = R.string.clock_nothing_desc
    ),
    FROSTED_GLASS_CAPSULE(
        id = "frosted_glass_capsule",
        titleRes = R.string.clock_glass_title,
        descriptionRes = R.string.clock_glass_desc
    );

    companion object {
        fun fromId(raw: String?): ClockStyle = when (raw) {
            "pixel_editorial_thin" -> PIXEL_ULTRA_LIGHT_THIN
            "minimal_glass_pill" -> FROSTED_GLASS_CAPSULE
            else -> entries.firstOrNull { it.id == raw } ?: IOS_BOLD_EDITORIAL
        }
    }
}

enum class QuickAction(
    val id: String,
    @StringRes val labelRes: Int
) {
    FLASHLIGHT("flashlight", R.string.shortcut_flashlight),
    CAMERA("camera", R.string.shortcut_camera),
    CALCULATOR("calculator", R.string.shortcut_calculator),
    QR_SCANNER("qr_scanner", R.string.shortcut_qr),
    NONE("none", R.string.shortcut_none);

    companion object {
        fun fromId(raw: String?, fallback: QuickAction): QuickAction =
            entries.firstOrNull { it.id == raw } ?: fallback
    }
}

enum class StoryCategory(
    val id: String,
    @StringRes val labelRes: Int
) {
    ALL("all", R.string.glance_category_all),
    TECH("tech", R.string.glance_category_tech),
    NEWS("news", R.string.glance_category_news),
    SPORTS("sports", R.string.glance_category_sports),
    ENTERTAINMENT("entertainment", R.string.glance_category_entertainment),
    SCIENCE("science", R.string.glance_category_science),
    TRENDING("trending", R.string.glance_category_trending),
    HISTORY("history", R.string.glance_category_history);

    companion object {
        fun fromId(raw: String?): StoryCategory = when (raw) {
            "world_news" -> NEWS
            else -> entries.firstOrNull { it.id == raw } ?: ALL
        }
    }
}

@Immutable
data class GlanceStory(
    val id: String,
    val title: String,
    val summary: String,
    val imageUrl: String,
    val articleUrl: String,
    val source: String,
    val category: StoryCategory,
    val publishedLabel: String = ""
)

@Immutable
data class GlanceFeedState(
    val stories: List<GlanceStory> = emptyList(),
    val isLoading: Boolean = false,
    val lastUpdatedMillis: Long = 0L,
    val editionDateLabel: String = "",
    val errorMessage: String? = null
)

@Immutable
data class LockScreenConfig(
    val isEnabled: Boolean = false,
    val clockStyle: ClockStyle = ClockStyle.IOS_BOLD_EDITORIAL,
    val dimness: Float = 0.22f,
    val vignetteStrength: Float = 0.35f,
    val autoRotateSlideshow: Boolean = true,
    val autoAccentEnabled: Boolean = true,
    val showBatteryWidget: Boolean = true,
    val showCountdownWidget: Boolean = true,
    val showSignatureWidget: Boolean = true,
    val countdownTitle: String = "Goal Day",
    val countdownEpochMillis: Long = 0L,
    val signatureNote: String = "Shashwat Mishra • Stay Focused",
    val leftQuickAction: QuickAction = QuickAction.FLASHLIGHT,
    val rightQuickAction: QuickAction = QuickAction.CAMERA,
    val activeWallpaperIndex: Int = 0,
    val glanceStoriesEnabled: Boolean = true,
    val glanceStoryCategory: StoryCategory = StoryCategory.ALL,
    val likedStoryIds: Set<String> = emptySet()
)

@Immutable
data class LockStatusSnapshot(
    val hourText: String = "09",
    val minuteText: String = "41",
    val fullTimeText: String = "09:41",
    val amPmText: String = "",
    val dateText: String = "Sun, 27 Dec",
    val nextAlarmText: String? = null,
    val batteryPercent: Int = 85,
    val batteryTempCelsius: Float = 31.4f,
    val chargingWattage: Float? = null,
    val isCharging: Boolean = false,
    val isFastCharging: Boolean = false,
    val isMusicActive: Boolean = false
)

@Immutable
data class PermissionState(
    val hasOverlayPermission: Boolean = false,
    val isBatteryUnrestricted: Boolean = false
)

@Immutable
data class SlideshowState(
    val fileNames: List<String> = emptyList(),
    val activeIndex: Int = 0,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val memoryKb: Int = 0,
    val extractedAccentArgb: Long = 0xFF7CD4FD
)
