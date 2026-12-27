// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.shashwatmishra.lockscreen.R
import com.shashwatmishra.lockscreen.model.GlanceStory
import com.shashwatmishra.lockscreen.model.StoryCategory
import com.shashwatmishra.lockscreen.ui.theme.AmberTorch
import com.shashwatmishra.lockscreen.ui.theme.EmeraldGranted
import com.shashwatmishra.lockscreen.ui.theme.GlacierCyan
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBackground
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import kotlin.math.absoluteValue

/**
 * Full-bleed Samsung Glance editorial story page rendered inside HorizontalPager.
 * All parallax/scale motion executes strictly inside graphicsLayer for silky 120fps.
 */
@Composable
fun GlanceStoryFullPage(
    story: GlanceStory,
    storyIndex: Int,
    totalStories: Int,
    pagerState: PagerState,
    pageIndex: Int,
    compactTimeText: String,
    accentColor: Color,
    onReadFullStory: (String) -> Unit,
    onReturnToClock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categoryTint = categoryAccentColor(story.category, accentColor)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .graphicsLayer {
                val pageOffset = ((pagerState.currentPage - pageIndex) +
                    pagerState.currentPageOffsetFraction)
                val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                alpha = 1f - (absOffset * 0.22f)
            }
    ) {
        // Real photo with subtle GPU parallax shift & zoom
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(story.imageUrl)
                .memoryCacheKey(story.imageUrl)
                .diskCacheKey(story.imageUrl)
                .crossfade(240)
                .build(),
            contentDescription = story.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val pageOffset = ((pagerState.currentPage - pageIndex) +
                        pagerState.currentPageOffsetFraction)
                    translationX = -pageOffset * (size.width * 0.22f)
                    val zoom = 1.05f + (pageOffset.absoluteValue.coerceIn(0f, 1f) * 0.04f)
                    scaleX = zoom
                    scaleY = zoom
                }
        )

        // Editorial top & bottom scrims for crisp contrast over any photo
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.68f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.78f),
                            Color.Black.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        // Foreground editorial chrome
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Segmented Samsung/Instagram-style Glance progress bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val maxSegments = totalStories.coerceAtMost(10)
                val activeSegment = if (totalStories > maxSegments) {
                    ((storyIndex.toFloat() / totalStories) * maxSegments).toInt().coerceIn(0, maxSegments - 1)
                } else {
                    storyIndex
                }
                for (i in 0 until maxSegments) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                when {
                                    i < activeSegment -> PearlWhite.copy(alpha = 0.78f)
                                    i == activeSegment -> categoryTint
                                    else -> PearlWhite.copy(alpha = 0.25f)
                                }
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Top compact live clock chip (tap to jump back to Clock Home)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.42f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                        .clickable(onClick = onReturnToClock)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = PearlWhite.copy(alpha = 0.85f),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = compactTimeText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFeatureSettings = "tnum",
                            color = PearlWhite
                        )
                    )
                }

                // Publisher badge
                Text(
                    text = story.source,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PearlWhite,
                        letterSpacing = 0.4.sp
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Editorial text stack with gentle parallax lag
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val pageOffset = ((pagerState.currentPage - pageIndex) +
                            pagerState.currentPageOffsetFraction)
                        translationX = pageOffset * (size.width * 0.14f)
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(story.category.labelRes).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ObsidianBackground,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(categoryTint)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    if (story.publishedLabel.isNotBlank()) {
                        Text(
                            text = story.publishedLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PearlWhite.copy(alpha = 0.78f)
                            ),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = story.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = PearlWhite,
                        lineHeight = 31.sp
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                if (story.summary.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = story.summary,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = PearlWhite.copy(alpha = 0.82f),
                            lineHeight = 22.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { onReadFullStory(story.articleUrl) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PearlWhite.copy(alpha = 0.94f),
                        contentColor = ObsidianBackground
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("glance_read_story_button")
                ) {
                    Text(
                        text = stringResource(R.string.glance_read_story),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Subtle swipe-up unlock bar on story pages too
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = null,
                    tint = PearlWhite.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.lock_swipe_hint),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PearlWhite.copy(alpha = 0.72f)
                    )
                )
            }
        }
    }
}

/**
 * Compact frosted Glance teaser pill displayed on Clock Home (Page 0).
 * Tapping smoothly springs straight into the real live Glance Stories carousel!
 */
@Composable
fun GlanceStoryPeekPill(
    story: GlanceStory,
    accentColor: Color,
    onOpenStories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pillShape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("lock_glance_peek_pill")
            .clip(pillShape)
            .background(Color.Black.copy(alpha = 0.38f))
            .border(
                width = 0.9.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.16f)
                    )
                ),
                shape = pillShape
            )
            .clickable(onClick = onOpenStories)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(story.imageUrl)
                .memoryCacheKey(story.imageUrl)
                .diskCacheKey(story.imageUrl)
                .crossfade(180)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "${story.source} • ${stringResource(story.category.labelRes)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = accentColor
                    ),
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = story.title,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = PearlWhite,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = stringResource(R.string.glance_swipe_hint),
                tint = PearlWhite,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

fun categoryAccentColor(category: StoryCategory, defaultAccent: Color): Color =
    when (category) {
        StoryCategory.WORLD_NEWS -> GlacierCyan
        StoryCategory.SCIENCE -> EmeraldGranted
        StoryCategory.TRENDING -> AmberTorch
        StoryCategory.HISTORY -> Color(0xFFF9A8D4)
        StoryCategory.ALL -> defaultAccent
    }
