// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shashwatmishra.lockscreen.R
import com.shashwatmishra.lockscreen.model.LockScreenConfig
import com.shashwatmishra.lockscreen.model.LockStatusSnapshot
import com.shashwatmishra.lockscreen.model.QuickAction
import com.shashwatmishra.lockscreen.ui.theme.EmeraldContainer
import com.shashwatmishra.lockscreen.ui.theme.EmeraldGranted
import com.shashwatmishra.lockscreen.ui.theme.GlacierCyan
import com.shashwatmishra.lockscreen.ui.theme.GlacierCyanContainer
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBackground
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBorder
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurface
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurfaceElevated
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurfaceHigh
import com.shashwatmishra.lockscreen.ui.theme.OutfitFontFamily
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import com.shashwatmishra.lockscreen.ui.theme.SlateMist

@Composable
fun DashboardHeroHeader(
    accentColor: Color,
    onPreviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accentColor.copy(alpha = 0.24f), ObsidianSurfaceHigh)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = accentColor.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = PearlWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Button(
            onClick = onPreviewClick,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor.copy(alpha = 0.18f),
                contentColor = accentColor
            ),
            modifier = Modifier
                .testTag("dashboard_preview_button")
                .height(48.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Visibility,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_preview_live),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MasterEnableCard(
    enabled: Boolean,
    isServiceRunning: Boolean,
    accentColor: Color,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeState = enabled || isServiceRunning
    val borderColor by animateColorAsState(
        targetValue = if (activeState) accentColor.copy(alpha = 0.55f) else ObsidianBorder,
        animationSpec = tween(220),
        label = "master_border"
    )
    val badgeBg = if (activeState) EmeraldContainer else ObsidianSurfaceHigh
    val badgeTint = if (activeState) EmeraldGranted else SlateMist

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable { onToggle(!enabled) },
        color = ObsidianSurface,
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = if (activeState) {
                            listOf(accentColor.copy(alpha = 0.16f), ObsidianSurface)
                        } else {
                            listOf(ObsidianSurface, ObsidianSurface)
                        }
                    )
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (activeState) accentColor.copy(alpha = 0.18f) else ObsidianSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = if (activeState) accentColor else SlateMist,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.master_toggle_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlWhite
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(badgeTint)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (activeState) {
                                stringResource(R.string.badge_active)
                            } else {
                                stringResource(R.string.badge_standby)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeTint
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (enabled) {
                        stringResource(R.string.master_toggle_on_desc)
                    } else {
                        stringResource(R.string.master_toggle_off_desc)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMist
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("master_enable_switch"),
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
}

@Composable
fun InteractiveMiniPhonePreview(
    config: LockScreenConfig,
    customWallpaper: ImageBitmap?,
    status: LockStatusSnapshot,
    accentColor: Color,
    onOpenPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewCd = stringResource(R.string.lock_cd_preview_phone)
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 236.dp)
                .fillMaxWidth(0.66f)
                .aspectRatio(9f / 19.2f)
                .testTag("mini_phone_preview_card")
                .semantics { contentDescription = previewCd }
                .clip(RoundedCornerShape(36.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF334155),
                            Color(0xFF1E293B),
                            Color(0xFF0F172A)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.14f),
                            accentColor.copy(alpha = 0.25f)
                        )
                    ),
                    shape = RoundedCornerShape(36.dp)
                )
                .clickable(onClick = onOpenPreview)
                .padding(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(31.dp))
                    .background(ObsidianBackground)
            ) {
                LockWallpaperBackdrop(
                    customWallpaper = customWallpaper,
                    dimness = config.dimness,
                    vignetteStrength = config.vignetteStrength,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.85f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = PearlWhite.copy(alpha = 0.8f),
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    FlagshipClockSection(
                        config = config,
                        status = status,
                        accentColor = accentColor,
                        scale = 0.54f,
                        chargingPulseFraction = 0.7f,
                        forceShowChargingPreview = status.isCharging
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (config.glanceStoriesEnabled) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(accentColor)
                            )
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .size(2.5.dp)
                                        .clip(CircleShape)
                                        .background(PearlWhite.copy(alpha = 0.45f))
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniCornerIcon(action = config.leftQuickAction)

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = PearlWhite.copy(alpha = 0.8f),
                                modifier = Modifier.size(12.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(PearlWhite.copy(alpha = 0.78f))
                            )
                        }

                        MiniCornerIcon(action = config.rightQuickAction)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.lock_tap_to_preview),
            style = MaterialTheme.typography.labelMedium,
            color = SlateMist
        )
    }
}

@Composable
private fun MiniCornerIcon(action: QuickAction) {
    if (action == QuickAction.NONE) {
        Spacer(modifier = Modifier.size(26.dp))
        return
    }
    val icon = when (action) {
        QuickAction.FLASHLIGHT -> Icons.Rounded.FlashlightOff
        QuickAction.CAMERA -> Icons.Rounded.CameraAlt
        QuickAction.CALCULATOR -> Icons.Rounded.Calculate
        QuickAction.QR_SCANNER -> Icons.Rounded.QrCodeScanner
        QuickAction.NONE -> return
    }
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.42f))
            .border(0.75.dp, Color.White.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PearlWhite.copy(alpha = 0.92f),
            modifier = Modifier.size(13.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    icon: ImageVector,
    accentColor: Color = GlacierCyan,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 0.6.sp),
            color = SlateMist
        )
    }
}

@Composable
fun PermissionSetupCard(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    accentColor: Color,
    testTag: String,
    onRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (granted) EmeraldGranted.copy(alpha = 0.4f) else ObsidianBorder
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = !granted, onClick = onRequest),
        color = ObsidianSurface,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (granted) EmeraldContainer else ObsidianSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (granted) EmeraldGranted else accentColor,
                    modifier = Modifier.size(22.dp)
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
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMist,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (granted) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(EmeraldContainer)
                        .border(0.75.dp, EmeraldGranted.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldGranted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.badge_granted),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGranted
                    )
                }
            } else {
                Button(
                    onClick = onRequest,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = ObsidianBackground
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_grant),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun OemWakeHintCard(
    accentColor: Color,
    onOpenAppInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(18.dp)),
        color = ObsidianSurfaceElevated,
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.perm_oem_wake_hint),
                style = MaterialTheme.typography.bodySmall,
                color = SlateMist,
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.TextButton(
                onClick = onOpenAppInfo,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_app_info_button")
            ) {
                Text(
                    text = stringResource(R.string.action_app_info),
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun AboutDeveloperCard(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("about_developer_card")
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.40f),
                        ObsidianBorder,
                        ObsidianBorder
                    )
                ),
                shape = RoundedCornerShape(22.dp)
            ),
        color = ObsidianSurface,
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(ObsidianSurfaceElevated, ObsidianSurface)
                    )
                )
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GlacierCyanContainer)
                    .border(1.dp, accentColor.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SM",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.developer_credit_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlWhite
                    )
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = SlateMist,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.developer_credit_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMist
                    )
                }
            }
        }
    }
}
