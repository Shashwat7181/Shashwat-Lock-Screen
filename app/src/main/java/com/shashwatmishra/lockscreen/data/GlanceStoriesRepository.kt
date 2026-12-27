// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.data

import android.content.Context
import coil.imageLoader
import coil.request.ImageRequest
import com.shashwatmishra.lockscreen.model.GlanceFeedState
import com.shashwatmishra.lockscreen.model.GlanceStory
import com.shashwatmishra.lockscreen.model.StoryCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Fetches 100% real live Glance-style stories from public zero-key HTTPS feeds:
 * - BBC World News RSS (with high-res media thumbnails)
 * - Spaceflight News API v4 (Science & Space journalism)
 * - Wikipedia Official Featured Feed (World News, Trending & On This Day)
 *
 * Caches previously fetched real stories locally so LockScreenActivity wakes with
 * zero flash and pre-warms images in Coil's cache for silky 120Hz swiping.
 */
object GlanceStoriesRepository {

    private const val CACHE_FILE = "glance_stories_cache.json"
    private const val STALE_MS = 40L * 60L * 1000L // 40 minutes
    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 10_000
    private const val USER_AGENT = "ShashwatLockScreen/1.0 (Android; Contact: shashwatmishra)"
    private const val MAX_STORIES = 20

    private val _feedState = MutableStateFlow(GlanceFeedState())
    val feedState: StateFlow<GlanceFeedState> = _feedState.asStateFlow()

    @Volatile
    private var cacheLoaded = false

    fun loadCacheSync(context: Context) {
        if (cacheLoaded) return
        synchronized(this) {
            if (cacheLoaded) return
            val appCtx = context.applicationContext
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

        val fetched = withContext(Dispatchers.IO) {
            coroutineScope {
                val spaceDeferred = async { runCatching { fetchSpaceflightNews() }.getOrDefault(emptyList()) }
                val wikiDeferred = async { runCatching { fetchWikipediaFeatured() }.getOrDefault(emptyList()) }
                val bbcDeferred = async { runCatching { fetchBbcWorldRss() }.getOrDefault(emptyList()) }

                val bbc = bbcDeferred.await()
                val space = spaceDeferred.await()
                val wiki = wikiDeferred.await()

                interleaveStories(bbc, space, wiki)
            }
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

    private fun interleaveStories(
        bbc: List<GlanceStory>,
        space: List<GlanceStory>,
        wiki: List<GlanceStory>
    ): List<GlanceStory> {
        val buckets = listOf(bbc, space, wiki).filter { it.isNotEmpty() }
        val result = ArrayList<GlanceStory>(MAX_STORIES)
        val seenTitles = HashSet<String>()
        var round = 0
        while (result.size < MAX_STORIES) {
            var addedAny = false
            for (bucket in buckets) {
                if (round < bucket.size) {
                    val item = bucket[round]
                    val key = item.title.lowercase(Locale.US).trim()
                    if (key !in seenTitles && item.imageUrl.startsWith("https://")) {
                        seenTitles.add(key)
                        result.add(item)
                        if (result.size >= MAX_STORIES) break
                    }
                    addedAny = true
                }
            }
            if (!addedAny) break
            round++
        }
        return result
    }

    private fun fetchSpaceflightNews(): List<GlanceStory> {
        val body = httpGet("https://api.spaceflightnewsapi.net/v4/articles/?limit=8") ?: return emptyList()
        val results = JSONObject(body).optJSONArray("results") ?: return emptyList()
        return buildList {
            for (i in 0 until results.length()) {
                val obj = results.optJSONObject(i) ?: continue
                val title = obj.optString("title").trim()
                val image = obj.optString("image_url").trim()
                val url = obj.optString("url").trim()
                if (title.isBlank() || !image.startsWith("https://") || !url.startsWith("https://")) continue
                val summary = obj.optString("summary").cleanWhitespace().take(200)
                val site = obj.optString("news_site").ifBlank { "Space News" }
                add(
                    GlanceStory(
                        id = "sf_${obj.optLong("id", i.toLong())}",
                        title = title,
                        summary = summary,
                        imageUrl = image,
                        articleUrl = url,
                        source = site,
                        category = StoryCategory.SCIENCE,
                        publishedLabel = "Live Science"
                    )
                )
            }
        }
    }

    private fun fetchWikipediaFeatured(): List<GlanceStory> {
        val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val datePath = dateFormat.format(Date())
        val body = httpGet("https://en.wikipedia.org/api/rest_v1/feed/featured/$datePath")
            ?: return emptyList()
        val root = JSONObject(body)
        val out = ArrayList<GlanceStory>()

        // 1. Today's Featured Article
        root.optJSONObject("tfa")?.let { tfa ->
            parseWikiArticle(tfa, StoryCategory.TRENDING, "Featured")?.let { out.add(it) }
        }

        // 2. Current World News
        root.optJSONArray("news")?.let { newsArr ->
            for (i in 0 until newsArr.length().coerceAtMost(6)) {
                val item = newsArr.optJSONObject(i) ?: continue
                val links = item.optJSONArray("links") ?: continue
                val storyText = item.optString("story").stripHtmlTags().cleanWhitespace()
                for (j in 0 until links.length()) {
                    val article = links.optJSONObject(j) ?: continue
                    val parsed = parseWikiArticle(
                        obj = article,
                        category = StoryCategory.WORLD_NEWS,
                        label = "In The News",
                        overrideSummary = storyText.takeIf { it.isNotBlank() }
                    )
                    if (parsed != null) {
                        out.add(parsed)
                        break
                    }
                }
            }
        }

        // 3. Most-read trending articles
        root.optJSONObject("mostread")?.optJSONArray("articles")?.let { most ->
            var added = 0
            for (i in 0 until most.length()) {
                if (added >= 4) break
                val parsed = parseWikiArticle(most.optJSONObject(i) ?: continue, StoryCategory.TRENDING, "Trending")
                if (parsed != null) {
                    out.add(parsed)
                    added++
                }
            }
        }

        // 4. On This Day in History
        root.optJSONArray("onthisday")?.let { otd ->
            var added = 0
            for (i in 0 until otd.length()) {
                if (added >= 4) break
                val item = otd.optJSONObject(i) ?: continue
                val year = item.optInt("year", 0)
                val text = item.optString("text").cleanWhitespace()
                val pages = item.optJSONArray("pages") ?: continue
                for (j in 0 until pages.length()) {
                    val page = pages.optJSONObject(j) ?: continue
                    val label = if (year > 0) "$year • History" else "On This Day"
                    val parsed = parseWikiArticle(
                        obj = page,
                        category = StoryCategory.HISTORY,
                        label = label,
                        overrideSummary = text.takeIf { it.isNotBlank() }
                    )
                    if (parsed != null) {
                        out.add(parsed)
                        added++
                        break
                    }
                }
            }
        }

        return out
    }

    private fun parseWikiArticle(
        obj: JSONObject,
        category: StoryCategory,
        label: String,
        overrideSummary: String? = null
    ): GlanceStory? {
        val rawTitle = obj.optJSONObject("titles")?.optString("normalized")
            ?: obj.optString("normalizedtitle")
            ?: obj.optString("title")
        val title = rawTitle.replace('_', ' ').trim()
        if (title.isBlank() || title.equals("Main Page", ignoreCase = true)) return null

        val imageUrl = obj.optJSONObject("originalimage")?.optString("source")
            ?.takeIf { it.startsWith("https://") && !it.endsWith(".svg", true) }
            ?: obj.optJSONObject("thumbnail")?.optString("source")
                ?.takeIf { it.startsWith("https://") && !it.endsWith(".svg", true) }
            ?: return null

        val url = obj.optJSONObject("content_urls")
            ?.optJSONObject("mobile")
            ?.optString("page")
            ?.takeIf { it.startsWith("https://") }
            ?: obj.optJSONObject("content_urls")
                ?.optJSONObject("desktop")
                ?.optString("page")
                ?.takeIf { it.startsWith("https://") }
            ?: return null

        val summary = (overrideSummary ?: obj.optString("extract"))
            .stripHtmlTags()
            .cleanWhitespace()
            .take(190)

        return GlanceStory(
            id = "wiki_${obj.optLong("pageid", title.hashCode().toLong())}",
            title = title,
            summary = summary,
            imageUrl = imageUrl,
            articleUrl = url,
            source = "Wikipedia",
            category = category,
            publishedLabel = label
        )
    }

    private fun fetchBbcWorldRss(): List<GlanceStory> {
        val xml = httpGet("https://feeds.bbci.co.uk/news/world/rss.xml") ?: return emptyList()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        val out = ArrayList<GlanceStory>()
        var insideItem = false
        var title = ""
        var description = ""
        var link = ""
        var imageUrl = ""
        var eventType = parser.eventType

        while (eventType != XmlPullParser.END_DOCUMENT && out.size < 8) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.lowercase(Locale.US)) {
                        "item" -> {
                            insideItem = true
                            title = ""
                            description = ""
                            link = ""
                            imageUrl = ""
                        }

                        "title" -> if (insideItem) title = parser.nextTextSafe()
                        "description" -> if (insideItem) description = parser.nextTextSafe()
                        "link" -> if (insideItem) link = parser.nextTextSafe()
                        "media:thumbnail", "thumbnail", "enclosure" -> {
                            if (insideItem) {
                                val candidate = parser.getAttributeValue(null, "url").orEmpty()
                                if (candidate.startsWith("https://")) {
                                    // Upgrade small BBC thumbnails to crisp 800px editorial resolution
                                    imageUrl = candidate.replace("/standard/240/", "/standard/800/")
                                }
                            }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    if (insideItem && parser.name.equals("item", ignoreCase = true)) {
                        insideItem = false
                        val cleanTitle = title.stripHtmlTags().cleanWhitespace()
                        val cleanLink = link.trim()
                        if (cleanTitle.isNotBlank() &&
                            imageUrl.startsWith("https://") &&
                            cleanLink.startsWith("https://")
                        ) {
                            out.add(
                                GlanceStory(
                                    id = "bbc_${cleanLink.hashCode()}",
                                    title = cleanTitle,
                                    summary = description.stripHtmlTags().cleanWhitespace().take(190),
                                    imageUrl = imageUrl,
                                    articleUrl = cleanLink,
                                    source = "BBC News",
                                    category = StoryCategory.WORLD_NEWS,
                                    publishedLabel = "World"
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return out
    }

    private fun XmlPullParser.nextTextSafe(): String =
        runCatching { nextText() }.getOrDefault("")

    private fun httpGet(urlString: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/json, application/xml, text/xml")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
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

    private fun String.stripHtmlTags(): String =
        replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")

    private fun String.cleanWhitespace(): String =
        replace(Regex("\\s+"), " ").trim()
}
