// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shashwatmishra.lockscreen.R
import com.shashwatmishra.lockscreen.data.LockPreferences
import com.shashwatmishra.lockscreen.data.SystemStatusHelper
import com.shashwatmishra.lockscreen.data.WallpaperCache
import com.shashwatmishra.lockscreen.model.ClockStyle
import com.shashwatmishra.lockscreen.model.LockScreenConfig
import com.shashwatmishra.lockscreen.model.QuickAction
import com.shashwatmishra.lockscreen.model.SlideshowState
import com.shashwatmishra.lockscreen.ui.theme.DotGothicFontFamily
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBackground
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBorder
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurface
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurfaceHigh
import com.shashwatmishra.lockscreen.ui.theme.OutfitFontFamily
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import com.shashwatmishra.lockscreen.ui.theme.SlateMist
import kotlin.math.roundToInt

@Composable
fun WallpaperSlideshowStudioCard(
    config: LockScreenConfig,
    slideshowState: SlideshowState,
    accentColor: Color,
    isSaving: Boolean,
    onAddPhotos: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onRemoveFile: (String) -> Unit,
    onNextWallpaper: () -> Unit,
    onResetDefault: () -> Unit,
    onToggleAutoRotate: (Boolean) -> Unit,
    onToggleAutoAccent: (Boolean) -> Unit,
    onDimnessChange: (Float) -> Unit,
    onVignetteChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasSlideshow = slideshowState.fileNames.isNotEmpty()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp)),
        color = ObsidianSurface,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Summary header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hasSlideshow) {
                            "${slideshowState.fileNames.size}/${WallpaperCache.MAX_WALLPAPERS} Photos Ready"
                        } else {
                            stringResource(R.string.wallpaper_default_label)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlWhite
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Memory,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        val meta = if (hasSlideshow && slideshowState.widthPx > 0) {
                            "${slideshowState.widthPx}×${slideshowState.heightPx} • ${slideshowState.memoryKb} KB RAM"
                        } else {
                            "Zero-Permission Multi-Photo Picker"
                        }
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (hasSlideshow) {
                    TextButton(
                        onClick = onResetDefault,
                        modifier = Modifier.testTag("reset_wallpaper_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = SlateMist,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_clear_wallpapers),
                            color = SlateMist,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Slideshow Thumbnail Strip
            if (hasSlideshow) {
                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(
                        items = slideshowState.fileNames,
                        key = { _, name -> name }
                    ) { index, fileName ->
                        val isActive = index == slideshowState.activeIndex
                        val file = WallpaperCache.getWallpaperFile(context, fileName)
                        Box(
                            modifier = Modifier
                                .size(width = 62.dp, height = 88.dp)
                        ) {
                            AsyncImage(
                                model = file,
                                contentDescription = "Wallpaper ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (isActive) 2.dp else 1.dp,
                                        color = if (isActive) accentColor else ObsidianBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelectIndex(index) }
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .minimumInteractiveComponentSize()
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .clickable { onRemoveFile(fileName) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove photo",
                                    tint = PearlWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddPhotos,
                    enabled = !isSaving && slideshowState.fileNames.size < WallpaperCache.MAX_WALLPAPERS,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = ObsidianBackground
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("choose_wallpaper_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ObsidianBackground
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_add_wallpapers),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }

                if (slideshowState.fileNames.size >= 2) {
                    OutlinedButton(
                        onClick = onNextWallpaper,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("next_wallpaper_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = null,
                            tint = PearlWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_next_wallpaper),
                            color = PearlWhite,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))

            // Auto-Rotate Slideshow toggle
            StudioToggleRow(
                title = stringResource(R.string.wallpaper_slideshow_auto),
                subtitle = stringResource(R.string.wallpaper_slideshow_auto_desc),
                checked = config.autoRotateSlideshow,
                accentColor = accentColor,
                onCheckedChange = onToggleAutoRotate
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Auto Accent Color Extraction toggle + live swatch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleAutoAccent(!config.autoAccentEnabled) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(slideshowState.extractedAccentArgb))
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.wallpaper_auto_accent),
                        style = MaterialTheme.typography.bodyLarge,
                        color = PearlWhite
                    )
                    Text(
                        text = stringResource(R.string.wallpaper_auto_accent_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMist
                    )
                }
                Switch(
                    checked = config.autoAccentEnabled,
                    onCheckedChange = onToggleAutoAccent,
                    modifier = Modifier.testTag("auto_accent_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBackground,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = SlateMist,
                        uncheckedTrackColor = ObsidianSurfaceHigh,
                        uncheckedBorderColor = ObsidianBorder
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(14.dp))

            // Dimness Slider (0% - 70%)
            StudioSliderControl(
                icon = Icons.Rounded.Tune,
                label = stringResource(R.string.dimness_label),
                value = config.dimness,
                accentColor = accentColor,
                testTag = "dimness_slider",
                onValueChange = onDimnessChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Vignette Contrast Slider (0% - 70%)
            StudioSliderControl(
                icon = Icons.Rounded.Gradient,
                label = stringResource(R.string.vignette_label),
                value = config.vignetteStrength,
                accentColor = accentColor,
                testTag = "vignette_slider",
                onValueChange = onVignetteChange
            )
        }
    }
}

@Composable
private fun StudioSliderControl(
    icon: ImageVector,
    label: String,
    value: Float,
    accentColor: Color,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SlateMist,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = PearlWhite
            )
        }
        Text(
            text = "${(value * 100f).roundToInt()}%",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFeatureSettings = "tnum",
                color = accentColor
            )
        )
    }
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = LockPreferences.MIN_FRACTION..LockPreferences.MAX_FRACTION,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        colors = SliderDefaults.colors(
            thumbColor = accentColor,
            activeTrackColor = accentColor,
            inactiveTrackColor = ObsidianSurfaceHigh
        )
    )
}

@Composable
fun ClockStyleSelectorCard(
    selectedStyle: ClockStyle,
    accentColor: Color,
    onSelectStyle: (ClockStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ClockStyle.entries.forEach { style ->
            val isSelected = style == selectedStyle
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) accentColor else ObsidianBorder,
                animationSpec = tween(180),
                label = "clock_border_${style.id}"
            )
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) accentColor.copy(alpha = 0.14f) else ObsidianSurface,
                animationSpec = tween(180),
                label = "clock_bg_${style.id}"
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clock_style_${style.id}")
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelectStyle(style) },
                color = bgColor,
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClockStyleGlyphBadge(
                        style = style,
                        accentColor = accentColor,
                        isSelected = isSelected
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(style.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = PearlWhite
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(style.descriptionRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMist
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .border(1.5.dp, ObsidianBorder, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockStyleGlyphBadge(
    style: ClockStyle,
    accentColor: Color,
    isSelected: Boolean
) {
    val bg = if (isSelected) ObsidianBackground.copy(alpha = 0.78f) else ObsidianSurfaceHigh
    Box(
        modifier = Modifier
            .size(width = 66.dp, height = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(
                width = 0.75.dp,
                color = if (isSelected) accentColor.copy(alpha = 0.45f) else ObsidianBorder,
                shape = RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        when (style) {
            ClockStyle.IOS_BOLD_EDITORIAL -> {
                Text(
                    text = "09:41",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PearlWhite,
                    letterSpacing = (-1).sp
                )
            }

            ClockStyle.PIXEL_ULTRA_LIGHT_THIN -> {
                Text(
                    text = "09:41",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraLight,
                    fontSize = 16.sp,
                    color = PearlWhite,
                    letterSpacing = (-0.5).sp
                )
            }

            ClockStyle.ONE_UI_MODERN_STACK -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "09",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 15.sp,
                        color = PearlWhite
                    )
                    Text(
                        text = "41",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 15.sp,
                        color = accentColor
                    )
                }
            }

            ClockStyle.NOTHING_DOTTED_MATRIX -> {
                Text(
                    text = "09:41",
                    fontFamily = DotGothicFontFamily,
                    fontSize = 14.sp,
                    color = PearlWhite,
                    letterSpacing = 0.5.sp
                )
            }

            ClockStyle.FROSTED_GLASS_CAPSULE -> {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "9:41",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = PearlWhite
                    )
                    Canvas(modifier = Modifier.size(11.dp)) {
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 290f,
                            useCenter = false,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LockWidgetsConfigCard(
    config: LockScreenConfig,
    accentColor: Color,
    onToggleBattery: (Boolean) -> Unit,
    onToggleCountdown: (Boolean) -> Unit,
    onToggleSignature: (Boolean) -> Unit,
    onEditCountdown: () -> Unit,
    onEditSignature: () -> Unit,
    modifier: Modifier = Modifier
) {
    val countdownSummary = SystemStatusHelper.formatCountdownLabel(
        config.countdownTitle,
        config.countdownEpochMillis
    ) ?: stringResource(R.string.widget_countdown_desc)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp)),
        color = ObsidianSurface,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            WidgetConfigRow(
                icon = Icons.Rounded.BatteryChargingFull,
                title = stringResource(R.string.widget_battery_title),
                subtitle = stringResource(R.string.widget_battery_desc),
                checked = config.showBatteryWidget,
                accentColor = accentColor,
                testTag = "widget_battery_switch",
                onCheckedChange = onToggleBattery
            )
            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.55f), modifier = Modifier.padding(vertical = 8.dp))
            WidgetConfigRow(
                icon = Icons.Rounded.Event,
                title = stringResource(R.string.widget_countdown_title),
                subtitle = countdownSummary,
                checked = config.showCountdownWidget,
                accentColor = accentColor,
                testTag = "widget_countdown_switch",
                onCheckedChange = onToggleCountdown,
                onEditClick = onEditCountdown
            )
            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.55f), modifier = Modifier.padding(vertical = 8.dp))
            WidgetConfigRow(
                icon = Icons.Rounded.FormatQuote,
                title = stringResource(R.string.widget_signature_title),
                subtitle = config.signatureNote.ifBlank { stringResource(R.string.widget_signature_desc) },
                checked = config.showSignatureWidget,
                accentColor = accentColor,
                testTag = "widget_signature_switch",
                onCheckedChange = onToggleSignature,
                onEditClick = onEditSignature
            )
        }
    }
}

@Composable
private fun WidgetConfigRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
    onEditClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (checked) accentColor.copy(alpha = 0.16f) else ObsidianSurfaceHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) accentColor else SlateMist,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PearlWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateMist,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onEditClick != null) {
            TextButton(
                onClick = onEditClick,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBackground,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = SlateMist,
                uncheckedTrackColor = ObsidianSurfaceHigh,
                uncheckedBorderColor = ObsidianBorder
            )
        )
    }
}

@Composable
fun CornerShortcutsCard(
    leftAction: QuickAction,
    rightAction: QuickAction,
    accentColor: Color,
    onSelectLeft: (QuickAction) -> Unit,
    onSelectRight: (QuickAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp)),
        color = ObsidianSurface,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ShortcutChipGroup(
                label = stringResource(R.string.shortcut_left_label),
                selected = leftAction,
                accentColor = accentColor,
                testTagPrefix = "left_shortcut_",
                onSelect = onSelectLeft
            )
            HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.55f))
            ShortcutChipGroup(
                label = stringResource(R.string.shortcut_right_label),
                selected = rightAction,
                accentColor = accentColor,
                testTagPrefix = "right_shortcut_",
                onSelect = onSelectRight
            )
        }
    }
}

@Composable
private fun ShortcutChipGroup(
    label: String,
    selected: QuickAction,
    accentColor: Color,
    testTagPrefix: String,
    onSelect: (QuickAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = PearlWhite
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickAction.entries.forEach { action ->
                val isSelected = action == selected
                val icon = when (action) {
                    QuickAction.FLASHLIGHT -> Icons.Rounded.FlashlightOn
                    QuickAction.CAMERA -> Icons.Rounded.CameraAlt
                    QuickAction.CALCULATOR -> Icons.Rounded.Calculate
                    QuickAction.QR_SCANNER -> Icons.Rounded.QrCodeScanner
                    QuickAction.NONE -> Icons.Rounded.DoNotDisturbOn
                }
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("$testTagPrefix${action.id}")
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) accentColor.copy(alpha = 0.2f) else ObsidianSurfaceHigh)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) accentColor else ObsidianBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(action) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) accentColor else SlateMist,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(action.labelRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) PearlWhite else SlateMist,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = PearlWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateMist
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBackground,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = SlateMist,
                uncheckedTrackColor = ObsidianSurfaceHigh,
                uncheckedBorderColor = ObsidianBorder
            )
        )
    }
}
