// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.components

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.shashwatmishra.lockscreen.R
import com.shashwatmishra.lockscreen.model.GlanceFeedState
import com.shashwatmishra.lockscreen.model.GlanceStory
import com.shashwatmishra.lockscreen.model.StoryCategory
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBackground
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBorder
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurface
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurfaceHigh
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import com.shashwatmishra.lockscreen.ui.theme.SlateMist

@Composable
fun GlanceStoriesStudioCard(
    enabled: Boolean,
    selectedCategory: StoryCategory,
    feedState: GlanceFeedState,
    filteredStories: List<GlanceStory>,
    accentColor: Color,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectCategory: (StoryCategory) -> Unit,
    onRefreshNow: () -> Unit,
    onOpenStory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp)),
        color = ObsidianSurface,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Toggle header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleEnabled(!enabled) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (enabled) accentColor.copy(alpha = 0.16f) else ObsidianSurfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (enabled) accentColor else SlateMist,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.glance_toggle_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlWhite
                    )
                    Text(
                        text = stringResource(R.string.glance_toggle_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMist
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("glance_stories_switch"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBackground,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = SlateMist,
                        uncheckedTrackColor = ObsidianSurfaceHigh,
                        uncheckedBorderColor = ObsidianBorder
                    )
                )
            }

            if (enabled) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.55f))
                Spacer(modifier = Modifier.height(12.dp))

                // Category filter header & icon-rich chips (Tech, News, Sports, Entertainment, etc.)
                Text(
                    text = stringResource(R.string.glance_filter_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = PearlWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.glance_filter_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMist
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StoryCategory.entries.forEach { category ->
                        val isSelected = category == selectedCategory
                        val tint = categoryAccentColor(category, accentColor)
                        val label = stringResource(category.labelRes)
                        val icon = when (category) {
                            StoryCategory.ALL -> Icons.Rounded.AutoAwesome
                            StoryCategory.TECH -> Icons.Rounded.Memory
                            StoryCategory.NEWS -> Icons.Rounded.Public
                            StoryCategory.SPORTS -> Icons.Rounded.SportsSoccer
                            StoryCategory.ENTERTAINMENT -> Icons.Rounded.Movie
                            StoryCategory.SCIENCE -> Icons.Rounded.Science
                            StoryCategory.TRENDING -> Icons.Rounded.TrendingUp
                            StoryCategory.HISTORY -> Icons.Rounded.HistoryEdu
                        }
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("glance_category_${category.id}")
                                .semantics { contentDescription = label }
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) tint.copy(alpha = 0.22f) else ObsidianSurfaceHigh)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) tint else ObsidianBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectCategory(category) }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) tint else SlateMist,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) PearlWhite else SlateMist,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Status & refresh row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusText = when {
                        feedState.isLoading && feedState.stories.isEmpty() ->
                            stringResource(R.string.glance_loading)
                        filteredStories.isNotEmpty() && feedState.editionDateLabel.isNotBlank() ->
                            "${feedState.editionDateLabel} • Auto-updates daily"
                        filteredStories.isNotEmpty() ->
                            "${filteredStories.size} live stories • Daily Edition"
                        else ->
                            stringResource(R.string.glance_empty_offline)
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onRefreshNow,
                        enabled = !feedState.isLoading,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("glance_refresh_button")
                    ) {
                        if (feedState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = accentColor
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.glance_refresh),
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live Story Carousel Preview
                if (filteredStories.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(
                            items = filteredStories,
                            key = { it.id }
                        ) { story ->
                            val chipTint = categoryAccentColor(story.category, accentColor)
                            Box(
                                modifier = Modifier
                                    .size(width = 164.dp, height = 210.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                                    .clickable { onOpenStory(story.articleUrl) }
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(story.imageUrl)
                                        .memoryCacheKey(story.imageUrl)
                                        .diskCacheKey(story.imageUrl)
                                        .crossfade(200)
                                        .build(),
                                    contentDescription = story.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.20f),
                                                    Color.Black.copy(alpha = 0.35f),
                                                    Color.Black.copy(alpha = 0.90f)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(11.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = story.source,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = PearlWhite,
                                            fontSize = 10.sp
                                        ),
                                        maxLines = 1,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.Black.copy(alpha = 0.55f))
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                    Column {
                                        Text(
                                            text = stringResource(story.category.labelRes).uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = chipTint,
                                                fontSize = 9.5.sp,
                                                letterSpacing = 0.6.sp
                                            ),
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = story.title,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = PearlWhite,
                                                fontWeight = FontWeight.SemiBold,
                                                lineHeight = 16.sp,
                                                fontSize = 12.5.sp
                                            ),
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (!feedState.isLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianSurfaceHigh)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = SlateMist,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.glance_empty_offline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMist,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onRefreshNow) {
                            Text(
                                text = stringResource(R.string.glance_retry),
                                color = accentColor
                            )
                        }
                    }
                }
            }
        }
    }
}
