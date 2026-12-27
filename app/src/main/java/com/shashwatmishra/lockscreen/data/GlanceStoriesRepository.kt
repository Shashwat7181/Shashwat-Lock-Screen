// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.data

import android.content.Context
import coil.imageLoader
import coil.request.ImageRequest
import com.shashwatmishra.lockscreen.model.GlanceFeedState
import com.shashwatmishra.lockscreen.model.GlanceStory
import com.shashwatmishra.lockscreen.model.StoryCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Coordinates local caching, daily calendar rollover, and image pre-warming for
 * Samsung Glance-style stories fetched by [GlanceFeedFetcherService] (OkHttp RSS/JSON).
 *
 * Pre-warms story images in Coil's cache so LockScreenActivity wakes with zero flash
 * and swipes smoothly at 60/120Hz.
 */
object GlanceStoriesRepository {

    private const val CACHE_FILE = "glance_stories_cache.json"
    private const val STALE_MS = 40L * 60L * 1000L // 40 minutes

    private val _feedState = MutableStateFlow(GlanceFeedState())
    val feedState: StateFlow<GlanceFeedState> = _feedState.asStateFlow()

    @Volatile
    private var cacheLoaded = false

    @Volatile
    private var fetcherService: GlanceFeedFetcherService = GlanceFeedFetcherService.instance

    fun loadCacheSync(context: Context) {
        val appCtx = context.applicationContext
        GlanceFeedFetcherService.configureCache(appCtx)
        if (cacheLoaded) return
        synchronized(this) {
            if (cacheLoaded) return
            val file = File(appCtx.filesDir, CACHE_FILE)
            if (file.exists()) {
                runCatching {
                    val root = JSONObject(file.readText())
                    val updatedAt = root.optLong("updatedAt", 0L)
                    val arr = root.optJSONArray("stories") ?: JSONArray()
                    val parsed = buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val title = obj.optString("title")
                            val img = obj.optString("imageUrl")
                            val url = obj.optString("articleUrl")
                            if (title.isBlank() || img.isBlank() || url.isBlank()) continue
                            add(
                                GlanceStory(
                                    id = obj.optString("id", "story_$i"),
                                    title = title,
                                    summary = obj.optString("summary"),
                                    imageUrl = img,
                                    articleUrl = url,
                                    source = obj.optString("source", "Glance"),
                                    category = StoryCategory.fromId(obj.optString("category")),
                                    publishedLabel = obj.optString("publishedLabel")
                                )
                            )
                        }
                    }
                    if (parsed.isNotEmpty()) {
                        _feedState.value = GlanceFeedState(
                            stories = parsed,
                            isLoading = false,
                            lastUpdatedMillis = updatedAt,
                            editionDateLabel = formatEditionLabel(updatedAt)
                        )
                        prewarmImages(appCtx, parsed)
                    }
                }
            }
            cacheLoaded = true
        }
    }

    suspend fun refreshIfNeeded(context: Context, force: Boolean = false) {
        loadCacheSync(context)
        val current = _feedState.value
        if (current.isLoading) return
        val now = System.currentTimeMillis()
        val ageMs = now - current.lastUpdatedMillis
        val isNewDay = current.lastUpdatedMillis == 0L ||
            dayKey(now) != dayKey(current.lastUpdatedMillis)
        if (!force && !isNewDay && current.stories.isNotEmpty() && ageMs in 0..STALE_MS) return
        refreshNow(context)
    }

    private fun dayKey(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    fun formatEditionLabel(millis: Long): String {
        if (millis <= 0L) return ""
        val timeText = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
        val prefix = if (dayKey(millis) == dayKey(System.currentTimeMillis())) "Today" else
            SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(millis))
        return "$prefix, $timeText"
    }

    suspend fun refreshNow(context: Context) {
        val appCtx = context.applicationContext
        loadCacheSync(appCtx)
        if (_feedState.value.isLoading) return

        _feedState.value = _feedState.value.copy(isLoading = true, errorMessage = null)

        val fetched = try {
            fetcherService.fetchDailyStories(Date())
        } catch (e: CancellationException) {
            _feedState.value = _feedState.value.copy(isLoading = false)
            throw e
        } catch (_: Exception) {
            emptyList()
        }

        if (fetched.isNotEmpty()) {
            val now = System.currentTimeMillis()
            saveCache(appCtx, fetched, now)
            _feedState.value = GlanceFeedState(
                stories = fetched,
                isLoading = false,
                lastUpdatedMillis = now,
                editionDateLabel = formatEditionLabel(now),
                errorMessage = null
            )
            prewarmImages(appCtx, fetched)
        } else {
            _feedState.value = _feedState.value.copy(
                isLoading = false,
                errorMessage = if (_feedState.value.stories.isEmpty()) "offline" else null
            )
        }
    }

    private fun saveCache(context: Context, stories: List<GlanceStory>, updatedAt: Long) {
        runCatching {
            val arr = JSONArray()
            stories.forEach { story ->
                arr.put(
                    JSONObject()
                        .put("id", story.id)
                        .put("title", story.title)
                        .put("summary", story.summary)
                        .put("imageUrl", story.imageUrl)
                        .put("articleUrl", story.articleUrl)
                        .put("source", story.source)
                        .put("category", story.category.id)
                        .put("publishedLabel", story.publishedLabel)
                )
            }
            val root = JSONObject()
                .put("updatedAt", updatedAt)
                .put("stories", arr)
            File(context.filesDir, CACHE_FILE).writeText(root.toString())
        }
    }

    private fun prewarmImages(context: Context, stories: List<GlanceStory>) {
        val loader = context.imageLoader
        stories.take(6).forEach { story ->
            val request = ImageRequest.Builder(context)
                .data(story.imageUrl)
                .memoryCacheKey(story.imageUrl)
                .diskCacheKey(story.imageUrl)
                .build()
            loader.enqueue(request)
        }
    }
}
