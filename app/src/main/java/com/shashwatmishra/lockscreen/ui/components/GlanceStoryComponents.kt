// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.shashwatmishra.lockscreen.ui.theme.CoralWarn
import com.shashwatmishra.lockscreen.ui.theme.EmeraldGranted
import com.shashwatmishra.lockscreen.ui.theme.GlacierCyan
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBackground
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private const val STORY_AUTO_ADVANCE_MS = 7_500

/**
 * Authentic Samsung One UI 7 Glance editorial story card inside HorizontalPager:
 * - Auto-advancing segmented story progress bar (paused on ON_STOP or drag)
 * - Tap left/right invisible zones to step prev/next like Samsung Glance
 * - GPU parallax photo & subtle text depth strictly inside graphicsLayer
 * - Interactive Like/Bookmark (with spring pop), Share, and Read Full Story controls
 */
@Composable
fun GlanceStoryFullPage(
    story: GlanceStory,
    storyIndex: Int,
    totalStories: Int,
    pagerState: PagerState,
    pageIndex: Int,
    compactTimeText: String,
    compactDateText: String,
    editionLabel: String,
    accentColor: Color,
    isLiked: Boolean,
    isLifecycleActive: Boolean,
    onReadFullStory: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onShareStory: (GlanceStory) -> Unit,
    onStepPrev: () -> Unit,
    onStepNext: () -> Unit,
    onReturnToClock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val categoryTint = categoryAccentColor(story.category, accentColor)
    val isCurrentPage = pagerState.currentPage == pageIndex

    val progressAnim = remember(story.id) { Animatable(0f) }
    val heartScale = remember { Animatable(1f) }

    LaunchedEffect(isCurrentPage, isLifecycleActive, pagerState.isScrollInProgress, story.id) {
        if (isCurrentPage && isLifecycleActive && !pagerState.isScrollInProgress) {
            val remaining = ((1f - progressAnim.value) * STORY_AUTO_ADVANCE_MS).toInt().coerceAtLeast(300)
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = remaining, easing = LinearEasing)
            )
            if (progressAnim.value >= 0.999f) {
                onStepNext()
            }
        } else if (!isCurrentPage) {
            progressAnim.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .graphicsLayer {
                val pageOffset = ((pagerState.currentPage - pageIndex) +
                    pagerState.currentPageOffsetFraction)
                val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                alpha = 1f - (absOffset * 0.20f)
            }
    ) {
        // Real high-res story photo with GPU parallax & zoom
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(story.imageUrl)
                .memoryCacheKey(story.imageUrl)
                .diskCacheKey(story.imageUrl)
                .crossfade(220)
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

        // Invisible left/right tap zones for instant story stepping (Samsung Glance style)
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(0.28f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onStepPrev
                    )
            )
            Spacer(modifier = Modifier.weight(0.44f))
            Box(
                modifier = Modifier
                    .weight(0.28f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onStepNext
                    )
            )
        }

        // Luxury Samsung Glance top & bottom scrims
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.72f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.68f),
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

            // Animated segmented progress bars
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
                            .background(PearlWhite.copy(alpha = 0.26f))
                    ) {
                        val fillFraction = when {
                            i < activeSegment -> 1f
                            i == activeSegment -> progressAnim.value
                            else -> 0f
                        }
                        if (fillFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fillFraction)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (i == activeSegment) categoryTint else PearlWhite.copy(alpha = 0.85f)
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Top Samsung-style compact clock + date chip & publisher badge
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
                        .background(Color.Black.copy(alpha = 0.44f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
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
                        text = "$compactTimeText • $compactDateText",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum",
                            color = PearlWhite
                        ),
                        maxLines = 1
                    )
                }

                Text(
                    text = story.source,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PearlWhite,
                        letterSpacing = 0.4.sp
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.48f))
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
                    val subtitle = if (editionLabel.isNotBlank()) editionLabel else story.publishedLabel
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PearlWhite.copy(alpha = 0.80f)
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
                            color = PearlWhite.copy(alpha = 0.84f),
                            lineHeight = 22.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Samsung Glance Signature Action Row: Read Full Story + Like + Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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

                    Spacer(modifier = Modifier.weight(1f))

                    // Heart / Like button with spring pop
                    val likeCd = stringResource(R.string.glance_cd_like)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("glance_like_button")
                            .graphicsLayer {
                                scaleX = heartScale.value
                                scaleY = heartScale.value
                            }
                            .clip(CircleShape)
                            .background(
                                if (isLiked) CoralWarn.copy(alpha = 0.24f)
                                else Color.Black.copy(alpha = 0.42f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isLiked) CoralWarn.copy(alpha = 0.85f)
                                else Color.White.copy(alpha = 0.26f),
                                shape = CircleShape
                            )
                            .clickable {
                                onToggleLike(story.id)
                                scope.launch {
                                    heartScale.snapTo(0.82f)
                                    heartScale.animateTo(
                                        targetValue = 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            }
                            .semantics { contentDescription = likeCd },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isLiked) CoralWarn else PearlWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Share button
                    val shareCd = stringResource(R.string.glance_cd_share)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("glance_share_button")
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.42f))
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.26f),
                                shape = CircleShape
                            )
                            .clickable { onShareStory(story) }
                            .semantics { contentDescription = shareCd },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = PearlWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer hint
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
                    text = "${stringResource(R.string.lock_swipe_hint)} • ${stringResource(R.string.glance_next_hint)}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PearlWhite.copy(alpha = 0.72f)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Samsung Glance right-edge floating frosted handle on Clock Home (Page 0).
 */
@Composable
fun GlanceEdgeRibbonHandle(
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
    Row(
        modifier = modifier
            .testTag("lock_glance_edge_handle")
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.42f))
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.18f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.ChevronLeft,
            contentDescription = stringResource(R.string.glance_explore_tab),
            tint = accentColor,
            modifier = Modifier.size(16.dp)
        )
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = PearlWhite,
            modifier = Modifier.size(14.dp)
        )
    }
}

/**
 * Compact frosted Glance teaser pill displayed on Clock Home (Page 0).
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
                    style = MaterialTheme.typography.labelSmall.copy(color = accentColor),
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
        StoryCategory.TECH -> Color(0xFF38BDF8)
        StoryCategory.NEWS -> GlacierCyan
        StoryCategory.SPORTS -> Color(0xFFFB923C)
        StoryCategory.ENTERTAINMENT -> Color(0xFFE879F9)
        StoryCategory.SCIENCE -> EmeraldGranted
        StoryCategory.TRENDING -> AmberTorch
        StoryCategory.HISTORY -> Color(0xFFF9A8D4)
        StoryCategory.ALL -> defaultAccent
    }
