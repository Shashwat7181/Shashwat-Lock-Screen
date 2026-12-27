// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.data

import android.content.Context
import com.shashwatmishra.lockscreen.model.GlanceStory
import com.shashwatmishra.lockscreen.model.StoryCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Cache
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.IOException
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * Dedicated OkHttp-powered RSS & JSON fetcher service that pulls fresh daily
 * Samsung Glance-style stories and headlines from real public HTTPS feeds:
 * - BBC World News RSS (XML with high-resolution media thumbnails)
 * - Spaceflight News API v4 (JSON science & space journalism)
 * - Wikipedia Official Featured Feed (JSON featured, world news, trending, history)
 *
 * Uses a shared OkHttp connection pool, 4 MB disk cache for ETag/Cache-Control
 * efficiency, strict HTTPS validation, and cancellable coroutine execution.
 */
class GlanceFeedFetcherService(
    private val clientProvider: () -> OkHttpClient = { sharedClient },
    private val maxStories: Int = DEFAULT_MAX_STORIES
) {

    /**
     * Fetches, parses, deduplicates, and interleaves today's live Glance stories
     * from all configured RSS & JSON feeds in parallel.
     */
    suspend fun fetchDailyStories(now: Date = Date()): List<GlanceStory> =
        withContext(Dispatchers.IO) {
            coroutineScope {
                val techDeferred = async { fetchSafely { fetchBbcTechRss(now.time) } }
                val newsDeferred = async { fetchSafely { fetchBbcWorldRss(now.time) } }
                val sportsDeferred = async { fetchSafely { fetchBbcSportsRss(now.time) } }
                val entertainmentDeferred = async { fetchSafely { fetchBbcEntertainmentRss(now.time) } }
                val spaceDeferred = async { fetchSafely { fetchSpaceflightNews() } }
                val wikiDeferred = async { fetchSafely { fetchWikipediaFeatured(now) } }

                val tech = techDeferred.await()
                val news = newsDeferred.await()
                val sports = sportsDeferred.await()
                val entertainment = entertainmentDeferred.await()
                val space = spaceDeferred.await()
                val wiki = wikiDeferred.await()

                interleaveAndDeduplicate(
                    buckets = listOf(news, tech, sports, entertainment, space, wiki),
                    limit = maxStories
                )
            }
        }

    suspend fun fetchBbcWorldRss(nowMillis: Long = System.currentTimeMillis()): List<GlanceStory> {
        val xml = executeGet(url = BBC_WORLD_RSS_URL, accept = ACCEPT_RSS) ?: return emptyList()
        return parseRssXml(
            xml = xml,
            source = "BBC News",
            category = StoryCategory.NEWS,
            defaultLabel = "News",
            nowMillis = nowMillis,
            maxItems = MAX_ITEMS_PER_RSS_FEED
        )
    }

    suspend fun fetchBbcTechRss(nowMillis: Long = System.currentTimeMillis()): List<GlanceStory> {
        val xml = executeGet(url = BBC_TECH_RSS_URL, accept = ACCEPT_RSS) ?: return emptyList()
        return parseRssXml(
            xml = xml,
            source = "BBC Tech",
            category = StoryCategory.TECH,
            defaultLabel = "Tech",
            nowMillis = nowMillis,
            maxItems = MAX_ITEMS_PER_RSS_FEED
        )
    }

    suspend fun fetchBbcSportsRss(nowMillis: Long = System.currentTimeMillis()): List<GlanceStory> {
        val xml = executeGet(url = BBC_SPORTS_RSS_URL, accept = ACCEPT_RSS) ?: return emptyList()
        return parseRssXml(
            xml = xml,
            source = "BBC Sport",
            category = StoryCategory.SPORTS,
            defaultLabel = "Sports",
            nowMillis = nowMillis,
            maxItems = MAX_ITEMS_PER_RSS_FEED
        )
    }

    suspend fun fetchBbcEntertainmentRss(nowMillis: Long = System.currentTimeMillis()): List<GlanceStory> {
        val xml = executeGet(url = BBC_ENTERTAINMENT_RSS_URL, accept = ACCEPT_RSS) ?: return emptyList()
        return parseRssXml(
            xml = xml,
            source = "BBC Culture",
            category = StoryCategory.ENTERTAINMENT,
            defaultLabel = "Culture",
            nowMillis = nowMillis,
            maxItems = MAX_ITEMS_PER_RSS_FEED
        )
    }

    suspend fun fetchSpaceflightNews(): List<GlanceStory> {
        val json = executeGet(
            url = SPACEFLIGHT_NEWS_API_URL,
            accept = ACCEPT_JSON
        ) ?: return emptyList()
        return parseSpaceflightJson(json)
    }

    suspend fun fetchWikipediaFeatured(date: Date = Date()): List<GlanceStory> {
        val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val url = "$WIKIPEDIA_FEATURED_BASE_URL/${dateFormat.format(date)}"
        val json = executeGet(
            url = url,
            accept = ACCEPT_JSON
        ) ?: return emptyList()
        return parseWikipediaFeaturedJson(json)
    }

    /**
     * Executes a non-blocking, cancellable HTTPS GET request using OkHttp.
     * Canceling the caller coroutine immediately cancels the underlying OkHttp Call.
     */
    internal suspend fun executeGet(url: String, accept: String): String? {
        if (!url.startsWith("https://")) return null
        val request = Request.Builder()
            .url(url)
            .header("Accept", accept)
            .get()
            .build()

        val call = clientProvider().newCall(request)
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation {
                call.cancel()
            }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    val bodyText = try {
                        response.use { res ->
                            if (!res.isSuccessful) {
                                null
                            } else {
                                res.body?.let { body ->
                                    if (body.contentLength() > MAX_RESPONSE_BYTES) {
                                        null
                                    } else {
                                        readBoundedUtf8(body.byteStream(), MAX_RESPONSE_BYTES)
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {
                        null
                    }
                    if (continuation.isActive) {
                        continuation.resume(bodyText)
                    }
                }
            })
        }
    }

    internal fun parseRssXml(
        xml: String,
        source: String,
        category: StoryCategory,
        defaultLabel: String,
        nowMillis: Long = System.currentTimeMillis(),
        maxItems: Int = 8
    ): List<GlanceStory> {
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        val out = ArrayList<GlanceStory>()
        var insideItem = false
        var title = ""
        var description = ""
        var link = ""
        var imageUrl = ""
        var pubDateRaw = ""
        var eventType = parser.eventType

        while (eventType != XmlPullParser.END_DOCUMENT && out.size < maxItems) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.lowercase(Locale.US)) {
                        "item" -> {
                            insideItem = true
                            title = ""
                            description = ""
                            link = ""
                            imageUrl = ""
                            pubDateRaw = ""
                        }

                        "title" -> if (insideItem) title = parser.nextTextSafe()
                        "description" -> if (insideItem) description = parser.nextTextSafe()
                        "link" -> if (insideItem) link = parser.nextTextSafe()
                        "pubdate" -> if (insideItem) pubDateRaw = parser.nextTextSafe()
                        "media:thumbnail", "thumbnail", "media:content", "enclosure" -> {
                            if (insideItem && imageUrl.isBlank()) {
                                val tag = parser.name.lowercase(Locale.US)
                                val mimeType = parser.getAttributeValue(null, "type").orEmpty()
                                val isImageEnclosure = tag != "enclosure" ||
                                    mimeType.isBlank() ||
                                    mimeType.startsWith("image/", ignoreCase = true)
                                if (isImageEnclosure) {
                                    val candidate = parser.getAttributeValue(null, "url").orEmpty().trim()
                                    if (isSafeImageUrl(candidate)) {
                                        imageUrl = upgradeEditorialImageUrl(candidate)
                                    }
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
                            isSafeImageUrl(imageUrl) &&
                            cleanLink.startsWith("https://")
                        ) {
                            out.add(
                                GlanceStory(
                                    id = "rss_${cleanLink.hashCode()}",
                                    title = cleanTitle,
                                    summary = description.stripHtmlTags().cleanWhitespace().take(190),
                                    imageUrl = imageUrl,
                                    articleUrl = cleanLink,
                                    source = source,
                                    category = category,
                                    publishedLabel = formatRssFreshnessLabel(pubDateRaw, nowMillis, defaultLabel)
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

    internal fun parseSpaceflightJson(json: String): List<GlanceStory> {
        val results = JSONObject(json).optJSONArray("results") ?: return emptyList()
        return buildList {
            for (i in 0 until results.length()) {
                val obj = results.optJSONObject(i) ?: continue
                val title = obj.optString("title").cleanWhitespace()
                val image = obj.optString("image_url").trim()
                val url = obj.optString("url").trim()
                if (title.isBlank() || !isSafeImageUrl(image) || !url.startsWith("https://")) continue
                val summary = obj.optString("summary").stripHtmlTags().cleanWhitespace().take(200)
                val site = obj.optString("news_site").cleanWhitespace().ifBlank { "Space News" }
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

    internal fun parseWikipediaFeaturedJson(json: String): List<GlanceStory> {
        val root = JSONObject(json)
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
                        category = StoryCategory.NEWS,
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
                val parsed = parseWikiArticle(
                    obj = most.optJSONObject(i) ?: continue,
                    category = StoryCategory.TRENDING,
                    label = "Trending"
                )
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
                val text = item.optString("text").stripHtmlTags().cleanWhitespace()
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

    internal fun interleaveAndDeduplicate(
        buckets: List<List<GlanceStory>>,
        limit: Int = maxStories
    ): List<GlanceStory> {
        val activeBuckets = buckets.filter { it.isNotEmpty() }
        val result = ArrayList<GlanceStory>(limit)
        val seenTitles = HashSet<String>()
        var round = 0
        while (result.size < limit) {
            var addedAny = false
            for (bucket in activeBuckets) {
                if (round < bucket.size) {
                    val item = bucket[round]
                    val key = item.title.lowercase(Locale.US).trim()
                    if (key !in seenTitles && isSafeImageUrl(item.imageUrl) && item.articleUrl.startsWith("https://")) {
                        seenTitles.add(key)
                        result.add(item)
                        if (result.size >= limit) break
                    }
                    addedAny = true
                }
            }
            if (!addedAny) break
            round++
        }
        return result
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
        val title = rawTitle.replace('_', ' ').cleanWhitespace()
        if (title.isBlank() || title.equals("Main Page", ignoreCase = true)) return null

        val imageUrl = obj.optJSONObject("originalimage")?.optString("source")
            ?.trim()
            ?.takeIf { isSafeImageUrl(it) }
            ?: obj.optJSONObject("thumbnail")?.optString("source")
                ?.trim()
                ?.takeIf { isSafeImageUrl(it) }
            ?: return null

        val url = obj.optJSONObject("content_urls")
            ?.optJSONObject("mobile")
            ?.optString("page")
            ?.trim()
            ?.takeIf { it.startsWith("https://") }
            ?: obj.optJSONObject("content_urls")
                ?.optJSONObject("desktop")
                ?.optString("page")
                ?.trim()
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

    private suspend fun fetchSafely(block: suspend () -> List<GlanceStory>): List<GlanceStory> =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }

    private fun XmlPullParser.nextTextSafe(): String =
        runCatching { nextText() }.getOrDefault("")

    private fun isSafeImageUrl(url: String): Boolean =
        url.startsWith("https://") && !url.endsWith(".svg", ignoreCase = true)

    private fun upgradeEditorialImageUrl(url: String): String =
        url.replace("/standard/240/", "/standard/800/")
            .replace("/news/240/", "/news/800/")

    private fun formatRssFreshnessLabel(
        rawPubDate: String,
        nowMillis: Long,
        fallback: String
    ): String {
        val trimmed = rawPubDate.trim()
        if (trimmed.isEmpty()) return fallback
        val parsed = runCatching {
            SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.US).parse(trimmed)
                ?: SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US).parse(trimmed)
        }.getOrNull() ?: return fallback
        val ageMinutes = ((nowMillis - parsed.time) / 60_000L).coerceAtLeast(0L)
        return when {
            ageMinutes < 60L -> "${ageMinutes.coerceAtLeast(1L)}m ago"
            ageMinutes < 1440L -> "${ageMinutes / 60L}h ago"
            else -> fallback
        }
    }

    private fun readBoundedUtf8(input: java.io.InputStream, maxBytes: Long): String? {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) return null
            output.write(buffer, 0, read)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    private fun String.stripHtmlTags(): String =
        replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")

    private fun String.cleanWhitespace(): String =
        replace(Regex("\\s+"), " ").trim()

    companion object {
        const val BBC_WORLD_RSS_URL = "https://feeds.bbci.co.uk/news/world/rss.xml"
        const val BBC_TECH_RSS_URL = "https://feeds.bbci.co.uk/news/technology/rss.xml"
        const val BBC_SPORTS_RSS_URL = "https://feeds.bbci.co.uk/sport/rss.xml"
        const val BBC_ENTERTAINMENT_RSS_URL = "https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml"
        const val SPACEFLIGHT_NEWS_API_URL = "https://api.spaceflightnewsapi.net/v4/articles/?limit=6"
        const val WIKIPEDIA_FEATURED_BASE_URL = "https://en.wikipedia.org/api/rest_v1/feed/featured"

        private const val ACCEPT_RSS = "application/rss+xml, application/xml, text/xml"
        private const val ACCEPT_JSON = "application/json"
        private const val USER_AGENT = "ShashwatLockScreen/1.0 (Android; Contact: shashwatmishra)"
        private const val HTTP_CACHE_DIR = "glance_http_cache"
        private const val HTTP_CACHE_MAX_BYTES = 4L * 1024L * 1024L // 4 MB
        private const val MAX_RESPONSE_BYTES = 2L * 1024L * 1024L // 2 MB cap per feed
        private const val MAX_ITEMS_PER_RSS_FEED = 5
        const val DEFAULT_MAX_STORIES = 28

        private val userAgentInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", USER_AGENT)
                .build()
            chain.proceed(request)
        }

        private val baseClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .callTimeout(15, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .retryOnConnectionFailure(true)
                .addInterceptor(userAgentInterceptor)
                .build()
        }

        @Volatile
        private var sharedClient: OkHttpClient = baseClient

        @Volatile
        private var cacheConfigured = false

        /**
         * Attaches a 4 MB OkHttp disk cache so repeated daily refreshes respect HTTP
         * ETag / Cache-Control headers and minimize mobile data & battery usage.
         */
        fun configureCache(context: Context) {
            if (cacheConfigured) return
            synchronized(this) {
                if (cacheConfigured) return
                val cacheDir = File(context.applicationContext.cacheDir, HTTP_CACHE_DIR)
                sharedClient = baseClient.newBuilder()
                    .cache(Cache(cacheDir, HTTP_CACHE_MAX_BYTES))
                    .build()
                cacheConfigured = true
            }
        }

        /** Default singleton service backed by the shared cached OkHttpClient. */
        val instance: GlanceFeedFetcherService by lazy { GlanceFeedFetcherService() }
    }
}
