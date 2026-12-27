// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shashwatmishra.lockscreen.R
import com.shashwatmishra.lockscreen.data.SystemStatusHelper
import com.shashwatmishra.lockscreen.model.ClockStyle
import com.shashwatmishra.lockscreen.model.LockScreenConfig
import com.shashwatmishra.lockscreen.model.LockStatusSnapshot
import com.shashwatmishra.lockscreen.ui.theme.DotGothicFontFamily
import com.shashwatmishra.lockscreen.ui.theme.EmeraldGranted
import com.shashwatmishra.lockscreen.ui.theme.InterFontFamily
import com.shashwatmishra.lockscreen.ui.theme.OutfitFontFamily
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import java.util.Locale

/**
 * Full-bleed lock screen wallpaper with configurable Top/Bottom Vignette contrast
 * and configurable Dimness overlay (0% to 70%).
 */
@Composable
fun LockWallpaperBackdrop(
    customWallpaper: ImageBitmap?,
    dimness: Float,
    vignetteStrength: Float,
    modifier: Modifier = Modifier
) {
    val clampedDimness = dimness.coerceIn(0f, 0.70f)
    val clampedVignette = vignetteStrength.coerceIn(0f, 0.70f)

    Box(modifier = modifier.fillMaxSize()) {
        if (customWallpaper != null) {
            Image(
                bitmap = customWallpaper,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_default_wallpaper)
            } else {
                null
            }
            AsyncImage(
                model = R.drawable.img_default_wallpaper,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        if (clampedVignette > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = clampedVignette),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = clampedVignette)
                            )
                        )
                    )
            )
        }

        if (clampedDimness > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = clampedDimness))
            )
        }
    }
}

/**
 * Renders any of the 5 flagship clock styles, the iOS 18-inspired mini-widgets row,
 * custom signature note banner, and the futuristic charging pulse banner.
 */
@Composable
fun FlagshipClockSection(
    config: LockScreenConfig,
    status: LockStatusSnapshot,
    accentColor: Color,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    chargingPulseFraction: Float = 1f,
    forceShowChargingPreview: Boolean = false
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Date line above bold iOS/Matrix styles for crisp editorial balance
        if (config.clockStyle != ClockStyle.FROSTED_GLASS_CAPSULE) {
            val subtleShadow = Shadow(
                color = Color.Black.copy(alpha = 0.5f),
                offset = Offset(0f, 2f * scale),
                blurRadius = 8f * scale
            )
            Text(
                text = status.dateText,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = (16f * scale).sp,
                    letterSpacing = (0.3f * scale).sp,
                    color = PearlWhite.copy(alpha = 0.92f),
                    shadow = subtleShadow
                ),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height((4f * scale).dp))
        }

        when (config.clockStyle) {
            ClockStyle.IOS_BOLD_EDITORIAL -> IosBoldEditorialClock(
                status = status,
                scale = scale
            )

            ClockStyle.PIXEL_ULTRA_LIGHT_THIN -> PixelEditorialClock(
                status = status,
                scale = scale
            )

            ClockStyle.ONE_UI_MODERN_STACK -> OneUiStackedClock(
                status = status,
                accentColor = accentColor,
                scale = scale
            )

            ClockStyle.NOTHING_DOTTED_MATRIX -> NothingDottedMatrixClock(
                status = status,
                accentColor = accentColor,
                scale = scale
            )

            ClockStyle.FROSTED_GLASS_CAPSULE -> FrostedGlassCapsuleClock(
                status = status,
                accentColor = accentColor,
                scale = scale
            )
        }

        // iOS 18 Mini-Widgets Row (Battery Ring + Alarm/Countdown Pill)
        val hasTopWidgets = config.showBatteryWidget || config.showCountdownWidget
        if (hasTopWidgets) {
            Spacer(modifier = Modifier.height((14f * scale).dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy((10f * scale).dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = (12f * scale).dp)
            ) {
                if (config.showBatteryWidget) {
                    CircularBatteryTempWidget(
                        percent = status.batteryPercent,
                        tempCelsius = status.batteryTempCelsius,
                        isCharging = status.isCharging,
                        accentColor = accentColor,
                        scale = scale
                    )
                }
                if (config.showCountdownWidget) {
                    AlarmOrCountdownPillWidget(
                        nextAlarmText = status.nextAlarmText,
                        countdownTitle = config.countdownTitle,
                        countdownEpochMillis = config.countdownEpochMillis,
                        accentColor = accentColor,
                        scale = scale
                    )
                }
            }
        }

        // Custom Lock Screen Note / Signature Banner
        if (config.showSignatureWidget && config.signatureNote.isNotBlank()) {
            Spacer(modifier = Modifier.height((10f * scale).dp))
            SignatureNoteBanner(
                note = config.signatureNote,
                accentColor = accentColor,
                scale = scale
            )
        }

        // Futuristic Charging Pulse Banner
        val showCharging = status.isCharging || forceShowChargingPreview
        if (showCharging) {
            Spacer(modifier = Modifier.height((12f * scale).dp))
            ChargingPulseBanner(
                status = status,
                pulseFraction = chargingPulseFraction,
                scale = scale
            )
        }
    }
}

@Composable
private fun IosBoldEditorialClock(
    status: LockStatusSnapshot,
    scale: Float
) {
    val shadow = Shadow(
        color = Color.Black.copy(alpha = 0.48f),
        offset = Offset(0f, 6f * scale),
        blurRadius = 22f * scale
    )
    Text(
        text = status.fullTimeText,
        style = TextStyle(
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (82f * scale).sp,
            lineHeight = (82f * scale).sp,
            letterSpacing = (-3f * scale).sp,
            fontFeatureSettings = "tnum",
            color = PearlWhite,
            shadow = shadow
        ),
        maxLines = 1,
        softWrap = false
    )
}

@Composable
private fun PixelEditorialClock(
    status: LockStatusSnapshot,
    scale: Float
) {
    val dropShadow = Shadow(
        color = Color.Black.copy(alpha = 0.45f),
        offset = Offset(0f, 4f * scale),
        blurRadius = 18f * scale
    )
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = status.fullTimeText,
            style = TextStyle(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraLight,
                fontSize = (78f * scale).sp,
                lineHeight = (82f * scale).sp,
                letterSpacing = (-2f * scale).sp,
                fontFeatureSettings = "tnum",
                color = PearlWhite,
                shadow = dropShadow
            ),
            maxLines = 1,
            softWrap = false
        )
        if (status.amPmText.isNotEmpty() && scale >= 0.7f) {
            Spacer(modifier = Modifier.width((6f * scale).dp))
            Text(
                text = status.amPmText.uppercase(Locale.getDefault()),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = (15f * scale).sp,
                    letterSpacing = (1.2f * scale).sp,
                    color = PearlWhite.copy(alpha = 0.8f),
                    shadow = dropShadow
                ),
                modifier = Modifier.padding(bottom = (14f * scale).dp)
            )
        }
    }
}

@Composable
private fun OneUiStackedClock(
    status: LockStatusSnapshot,
    accentColor: Color,
    scale: Float
) {
    val dropShadow = Shadow(
        color = Color.Black.copy(alpha = 0.45f),
        offset = Offset(0f, 4f * scale),
        blurRadius = 16f * scale
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = status.hourText,
            style = TextStyle(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (76f * scale).sp,
                lineHeight = (68f * scale).sp,
                letterSpacing = (-2.5f * scale).sp,
                fontFeatureSettings = "tnum",
                color = PearlWhite,
                shadow = dropShadow
            ),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            text = status.minuteText,
            style = TextStyle(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (76f * scale).sp,
                lineHeight = (66f * scale).sp,
                letterSpacing = (-2.5f * scale).sp,
                fontFeatureSettings = "tnum",
                color = accentColor,
                shadow = dropShadow
            ),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun NothingDottedMatrixClock(
    status: LockStatusSnapshot,
    accentColor: Color,
    scale: Float
) {
    val matrixShadow = Shadow(
        color = accentColor.copy(alpha = 0.35f),
        offset = Offset.Zero,
        blurRadius = 18f * scale
    )
    Text(
        text = status.fullTimeText,
        style = TextStyle(
            fontFamily = DotGothicFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (74f * scale).sp,
            lineHeight = (78f * scale).sp,
            letterSpacing = (2f * scale).sp,
            fontFeatureSettings = "tnum",
            color = PearlWhite,
            shadow = matrixShadow
        ),
        maxLines = 1,
        softWrap = false
    )
}

@Composable
private fun FrostedGlassCapsuleClock(
    status: LockStatusSnapshot,
    accentColor: Color,
    scale: Float
) {
    val shape = RoundedCornerShape((32f * scale).dp)
    val glassBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.44f),
            Color.White.copy(alpha = 0.08f),
            accentColor.copy(alpha = 0.38f)
        )
    )
    val ringColor = if (status.isCharging) EmeraldGranted else accentColor
    Row(
        modifier = Modifier
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.36f))
            .border(width = 1.dp, brush = glassBorder, shape = shape)
            .padding(
                horizontal = (24f * scale).dp,
                vertical = (16f * scale).dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((18f * scale).dp)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = status.fullTimeText,
                style = TextStyle(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (50f * scale).sp,
                    lineHeight = (52f * scale).sp,
                    letterSpacing = (-1.5f * scale).sp,
                    fontFeatureSettings = "tnum",
                    color = PearlWhite
                ),
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = status.dateText,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = (13f * scale).sp,
                    color = PearlWhite.copy(alpha = 0.85f)
                ),
                maxLines = 1
            )
        }
        // Embedded Circular Battery Ring inside Capsule
        Box(
            modifier = Modifier.size((52f * scale).dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = (4.5f * scale).dp.toPx()
                drawArc(
                    color = Color.White.copy(alpha = 0.16f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = (status.batteryPercent / 100f) * 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "${status.batteryPercent}",
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (13f * scale).sp,
                    fontFeatureSettings = "tnum",
                    color = PearlWhite
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CircularBatteryTempWidget(
    percent: Int,
    tempCelsius: Float,
    isCharging: Boolean,
    accentColor: Color,
    scale: Float
) {
    val ringTint = if (isCharging) EmeraldGranted else accentColor
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.34f))
            .border(
                width = 0.85.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50)
            )
            .padding(
                start = (6f * scale).dp,
                end = (12f * scale).dp,
                top = (5f * scale).dp,
                bottom = (5f * scale).dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((7f * scale).dp)
    ) {
        Box(
            modifier = Modifier.size((30f * scale).dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = (2.8f * scale).dp.toPx()
                drawArc(
                    color = Color.White.copy(alpha = 0.18f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringTint,
                    startAngle = -90f,
                    sweepAngle = (percent / 100f) * 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "$percent",
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (9.5f * scale).sp,
                    fontFeatureSettings = "tnum",
                    color = PearlWhite
                ),
                maxLines = 1
            )
        }
        Text(
            text = String.format(Locale.US, "%.0f°C", tempCelsius),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (12f * scale).sp,
                fontFeatureSettings = "tnum",
                color = PearlWhite.copy(alpha = 0.92f)
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun AlarmOrCountdownPillWidget(
    nextAlarmText: String?,
    countdownTitle: String,
    countdownEpochMillis: Long,
    accentColor: Color,
    scale: Float
) {
    val countdownText = SystemStatusHelper.formatCountdownLabel(countdownTitle, countdownEpochMillis)
    val displayText = nextAlarmText ?: countdownText ?: countdownTitle.ifBlank { "No Alarm" }
    val isAlarm = nextAlarmText != null

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.34f))
            .border(
                width = 0.85.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50)
            )
            .padding(
                horizontal = (12f * scale).dp,
                vertical = (9f * scale).dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((6f * scale).dp)
    ) {
        Icon(
            imageVector = if (isAlarm) Icons.Rounded.Alarm else Icons.Rounded.Event,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size((14f * scale).dp)
        )
        Text(
            text = displayText,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (12f * scale).sp,
                fontFeatureSettings = "tnum",
                color = PearlWhite.copy(alpha = 0.94f)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SignatureNoteBanner(
    note: String,
    accentColor: Color,
    scale: Float
) {
    Row(
        modifier = Modifier
            .widthIn(max = (320f * scale).dp)
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.30f))
            .border(
                width = 0.75.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = RoundedCornerShape(50)
            )
            .padding(
                horizontal = (13f * scale).dp,
                vertical = (6f * scale).dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((5f * scale).dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.FormatQuote,
            contentDescription = null,
            tint = accentColor.copy(alpha = 0.9f),
            modifier = Modifier.size((13f * scale).dp)
        )
        Text(
            text = note,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = (11.5f * scale).sp,
                color = PearlWhite.copy(alpha = 0.9f)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChargingPulseBanner(
    status: LockStatusSnapshot,
    pulseFraction: Float,
    scale: Float
) {
    val label = if (status.isFastCharging) {
        stringResource(R.string.lock_fast_charging)
    } else {
        stringResource(R.string.lock_charging)
    }
    val wattsSuffix = status.chargingWattage?.let { w ->
        String.format(Locale.US, " • %.0fW", w)
    } ?: ""

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(EmeraldGranted.copy(alpha = 0.16f + (0.10f * pulseFraction)))
            .border(
                width = 1.dp,
                color = EmeraldGranted.copy(alpha = 0.45f + (0.40f * pulseFraction)),
                shape = RoundedCornerShape(50)
            )
            .padding(
                horizontal = (14f * scale).dp,
                vertical = (7f * scale).dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((6f * scale).dp)
    ) {
        Box(
            modifier = Modifier
                .size((20f * scale).dp)
                .graphicsLayer {
                    val s = 0.92f + (0.16f * pulseFraction)
                    scaleX = s
                    scaleY = s
                }
                .clip(CircleShape)
                .background(EmeraldGranted.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = EmeraldGranted,
                modifier = Modifier.size((14f * scale).dp)
            )
        }
        Text(
            text = "$label • ${status.batteryPercent}%$wattsSuffix",
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (12f * scale).sp,
                fontFeatureSettings = "tnum",
                color = PearlWhite
            ),
            maxLines = 1
        )
    }
}
