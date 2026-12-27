// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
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
import com.shashwatmishra.lockscreen.ui.theme.CoralWarn
import com.shashwatmishra.lockscreen.ui.theme.ObsidianBackground
import com.shashwatmishra.lockscreen.ui.theme.ObsidianSurfaceElevated
import com.shashwatmishra.lockscreen.ui.theme.OutfitFontFamily
import com.shashwatmishra.lockscreen.ui.theme.PearlWhite
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private const val CAROUSEL_AUTO_ADVANCE_MS = 6_500

/**
 * Gorgeous Samsung One UI 7 Glance-style interactive story card carousel rendered
 * directly on the lock screen widget row below the clock and mini-widgets.
 *
 * Powered by live OkHttp RSS/JSON stories from [com.shashwatmishra.lockscreen.data.GlanceFeedFetcherService]:
 * - Edge-peeking HorizontalPager with GPU depth scale & photo parallax
 * - Subtle auto-advance progress bar along the active card (pauses while dragging / ON_STOP)
 * - Direct interactive controls: Tap card to view full-screen Glance, Like (spring pop),
 *   Share, Open full article, and live OkHttp Refresh
 */
@Composable
fun GlanceWidgetStoryCarousel(
    stories: List<GlanceStory>,
    editionLabel: String,
    isLoading: Boolean,
    likedStoryIds: Set<String>,
    accentColor: Color,
    isLifecycleActive: Boolean,
    onOpenStoryAtIndex: (Int) -> Unit,
    onOpenArticle: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onShareStory: (GlanceStory) -> Unit,
    onRefreshStories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val refreshRotation = remember { Animatable(0f) }

    LaunchedEffect(isLoading, isLifecycleActive) {
        if (isLoading && isLifecycleActive) {
            refreshRotation.animateTo(
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            refreshRotation.snapTo(0f)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("glance_widget_carousel")
    ) {
        // Restrained frosted header bar with Daily Edition badge, counter & OkHttp Refresh
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.36f))
                    .border(
                        width = 0.75.dp,
                        color = accentColor.copy(alpha = 0.34f),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = stringResource(R.string.glance_carousel_title),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                        color = PearlWhite
                    ),
                    maxLines = 1
                )
                val badgeText = when {
                    isLoading && stories.isEmpty() -> stringResource(R.string.glance_loading)
                    editionLabel.isNotBlank() -> editionLabel
                    else -> stringResource(R.string.glance_daily_badge)
                }
                Text(
                    text = "• $badgeText",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PearlWhite.copy(alpha = 0.76f),
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onRefreshStories,
                enabled = !isLoading,
                modifier = Modifier.testTag("glance_carousel_refresh_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.38f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.glance_cd_refresh),
                        tint = if (isLoading) accentColor else PearlWhite.copy(alpha = 0.9f),
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer { rotationZ = refreshRotation.value }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when {
            stories.isEmpty() && isLoading -> {
                CarouselShimmerCard(
                    accentColor = accentColor,
                    isLifecycleActive = isLifecycleActive,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            stories.isEmpty() -> {
                CarouselOfflineCard(
                    accentColor = accentColor,
                    onRetry = onRefreshStories,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            else -> {
                val carouselState = rememberPagerState(initialPage = 0, pageCount = { stories.size })
                val autoProgress = remember { Animatable(0f) }

                LaunchedEffect(
                    carouselState.currentPage,
                    carouselState.isScrollInProgress,
                    isLifecycleActive,
                    isLoading,
                    stories.size
                ) {
                    if (isLifecycleActive && !carouselState.isScrollInProgress && !isLoading && stories.size > 1) {
                        autoProgress.snapTo(0f)
                        autoProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = CAROUSEL_AUTO_ADVANCE_MS,
                                easing = LinearEasing
                            )
                        )
                        if (autoProgress.value >= 0.999f) {
                            val nextPage = (carouselState.currentPage + 1) % stories.size
                            carouselState.animateScrollToPage(
                                page = nextPage,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    } else {
                        autoProgress.snapTo(0f)
                    }
                }

                HorizontalPager(
                    state = carouselState,
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    pageSpacing = 12.dp,
                    beyondViewportPageCount = 1,
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = carouselState,
                        snapAnimationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) { index ->
                    val story = stories[index]
                    val isCurrent = carouselState.currentPage == index
                    GlanceCarouselCard(
                        story = story,
                        isLiked = story.id in likedStoryIds,
                        accentColor = accentColor,
                        isCurrent = isCurrent,
                        autoProgress = if (isCurrent) autoProgress.value else 0f,
                        pageOffsetProvider = {
                            (carouselState.currentPage - index) + carouselState.currentPageOffsetFraction
                        },
                        cardTestTag = "glance_carousel_card_$index",
                        onClickCard = { onOpenStoryAtIndex(index) },
                        onOpenArticle = { onOpenArticle(story.articleUrl) },
                        onToggleLike = { onToggleLike(story.id) },
                        onShareStory = { onShareStory(story) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Compact animated pill indicators + live card counter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val maxDots = stories.size.coerceAtMost(7)
                    val activeDot = if (stories.size > maxDots) {
                        ((carouselState.currentPage.toFloat() / stories.size) * maxDots)
                            .toInt()
                            .coerceIn(0, maxDots - 1)
                    } else {
                        carouselState.currentPage
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until maxDots) {
                            val selected = i == activeDot
                            val dotWidth by animateDpAsState(
                                targetValue = if (selected) 18.dp else 5.dp,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "carousel_dot_width"
                            )
                            Box(
                                modifier = Modifier
                                    .width(dotWidth)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (selected) accentColor else PearlWhite.copy(alpha = 0.34f)
                                    )
                            )
                        }
                    }

                    Text(
                        text = "${carouselState.currentPage + 1} / ${stories.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PearlWhite.copy(alpha = 0.72f),
                            fontFeatureSettings = "tnum",
                            letterSpacing = 0.4.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun GlanceCarouselCard(
    story: GlanceStory,
    isLiked: Boolean,
    accentColor: Color,
    isCurrent: Boolean,
    autoProgress: Float,
    pageOffsetProvider: () -> Float,
    cardTestTag: String,
    onClickCard: () -> Unit,
    onOpenArticle: () -> Unit,
    onToggleLike: () -> Unit,
    onShareStory: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val categoryTint = categoryAccentColor(story.category, accentColor)
    val cardShape = RoundedCornerShape(26.dp)
    val heartScale = remember { Animatable(1f) }
    val headlineShadow = remember {
        Shadow(
            color = Color.Black.copy(alpha = 0.65f),
            offset = Offset(0f, 2f),
            blurRadius = 8f
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp)
            .testTag(cardTestTag)
            .graphicsLayer {
                val absOffset = pageOffsetProvider().absoluteValue.coerceIn(0f, 1f)
                val cardScale = 1f - (absOffset * 0.06f)
                scaleX = cardScale
                scaleY = cardScale
                alpha = 1f - (absOffset * 0.28f)
            }
            .clip(cardShape)
            .background(ObsidianSurfaceElevated)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        categoryTint.copy(alpha = 0.62f),
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = cardShape
            )
            .clickable(onClick = onClickCard)
    ) {
        // Parallax story image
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
                    val offset = pageOffsetProvider().coerceIn(-1f, 1f)
                    translationX = -offset * (size.width * 0.14f)
                    scaleX = 1.12f
                    scaleY = 1.12f
                }
        )

        // Top editorial scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.58f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Deep bottom editorial scrim for effortless headline contrast
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.72f),
                            Color.Black.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        // Card content layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top badges: category + source on left, freshness label on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.48f))
                        .border(0.75.dp, categoryTint.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(categoryTint)
                    )
                    Text(
                        text = "${stringResource(story.category.labelRes).uppercase()} • ${story.source}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PearlWhite,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.4.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (story.publishedLabel.isNotBlank()) {
                    Text(
                        text = story.publishedLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PearlWhite.copy(alpha = 0.9f),
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.44f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        maxLines = 1
                    )
                }
            }

            // Bottom headline + summary + interactive actions
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        color = PearlWhite,
                        shadow = headlineShadow
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp)
                )

                if (story.summary.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = story.summary,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = PearlWhite.copy(alpha = 0.78f),
                            lineHeight = 16.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Read full-screen story pill with 48.dp touch target
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onClickCard)
                            .background(PearlWhite.copy(alpha = 0.16f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.glance_carousel_read),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = PearlWhite,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = categoryTint,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    IconButton(
                        onClick = onOpenArticle,
                        modifier = Modifier.testTag("glance_carousel_open_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.glance_cd_open_article),
                            tint = PearlWhite.copy(alpha = 0.88f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            onToggleLike()
                            scope.launch {
                                heartScale.snapTo(0.78f)
                                heartScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                        },
                        modifier = Modifier.testTag("glance_carousel_like_button")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.glance_cd_like),
                            tint = if (isLiked) CoralWarn else PearlWhite.copy(alpha = 0.88f),
                            modifier = Modifier
                                .size(19.dp)
                                .graphicsLayer {
                                    scaleX = heartScale.value
                                    scaleY = heartScale.value
                                }
                        )
                    }

                    IconButton(
                        onClick = onShareStory,
                        modifier = Modifier.testTag("glance_carousel_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.glance_cd_share),
                            tint = PearlWhite.copy(alpha = 0.88f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Hairline auto-advance progress bar along bottom edge of active card
        if (isCurrent && autoProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .align(Alignment.BottomStart)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(autoProgress)
                        .background(categoryTint)
                )
            }
        }
    }
}

@Composable
private fun CarouselShimmerCard(
    accentColor: Color,
    isLifecycleActive: Boolean,
    modifier: Modifier = Modifier
) {
    val pulse = remember { Animatable(0.2f) }
    LaunchedEffect(isLifecycleActive) {
        if (isLifecycleActive) {
            pulse.animateTo(
                targetValue = 0.55f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(192.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        ObsidianSurfaceElevated.copy(alpha = 0.88f),
                        accentColor.copy(alpha = pulse.value * 0.28f),
                        ObsidianSurfaceElevated.copy(alpha = 0.88f)
                    )
                )
            )
            .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(26.dp))
            .padding(18.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PearlWhite.copy(alpha = pulse.value * 0.25f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(PearlWhite.copy(alpha = pulse.value * 0.35f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.62f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(PearlWhite.copy(alpha = pulse.value * 0.22f))
            )
            Text(
                text = stringResource(R.string.glance_loading),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = PearlWhite.copy(alpha = 0.72f)
                )
            )
        }
    }
}

@Composable
private fun CarouselOfflineCard(
    accentColor: Color,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val retryCd = stringResource(R.string.glance_retry)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.glance_carousel_empty_title),
                style = MaterialTheme.typography.labelLarge.copy(color = PearlWhite),
                maxLines = 1
            )
            Text(
                text = stringResource(R.string.glance_carousel_empty_desc),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = PearlWhite.copy(alpha = 0.72f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = ObsidianBackground
            ),
            modifier = Modifier
                .height(48.dp)
                .testTag("glance_carousel_retry_button")
                .semantics { contentDescription = retryCd }
        ) {
            Text(
                text = stringResource(R.string.glance_retry),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/**
 * Compact miniature Glance carousel card shown inside the dashboard's live phone preview.
 */
@Composable
fun MiniGlanceWidgetCard(
    story: GlanceStory?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    val categoryTint = story?.let { categoryAccentColor(it.category, accentColor) } ?: accentColor
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.44f))
            .border(0.75.dp, categoryTint.copy(alpha = 0.48f), shape)
    ) {
        if (story != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(story.imageUrl)
                    .memoryCacheKey(story.imageUrl)
                    .diskCacheKey(story.imageUrl)
                    .crossfade(160)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = categoryTint,
                        modifier = Modifier.size(8.dp)
                    )
                    Text(
                        text = story.source,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.sp,
                            lineHeight = 8.sp,
                            color = categoryTint,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        lineHeight = 10.sp,
                        color = PearlWhite,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.glance_carousel_title),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.sp,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(PearlWhite.copy(alpha = 0.28f))
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(PearlWhite.copy(alpha = 0.16f))
                )
            }
        }
    }
}
