// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen

import com.shashwatmishra.lockscreen.data.GlanceFeedFetcherService
import com.shashwatmishra.lockscreen.model.StoryCategory
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlanceFeedFetcherServiceTest {

    private fun stubClient(responder: (String) -> Pair<Int, String>): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                val (code, body) = responder(url)
                val mediaType = (if (body.trimStart().startsWith("<")) "application/xml" else "application/json")
                    .toMediaType()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message(if (code in 200..299) "OK" else "Error")
                    .body(body.toResponseBody(mediaType))
                    .build()
            }
            .build()

    @Test
    fun fetchDailyStoriesFetchesParsesAndInterleavesViaOkHttp() = runTest {
        val now = Date(1_766_859_600_000L) // Fixed timestamp for deterministic freshness check
        val requestedUrls = java.util.concurrent.CopyOnWriteArrayList<String>()
        val pubDate = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(now.time - 2L * 3_600_000L))

        val bbcXml = """
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
              <channel>
                <item>
                  <title><![CDATA[Global Climate Summit Opens &amp; Sets Targets]]></title>
                  <description><![CDATA[<p>Leaders gather for <b>annual</b> talks.</p>]]></description>
                  <link>https://www.bbc.com/news/world-1</link>
                  <pubDate>$pubDate</pubDate>
                  <media:thumbnail url="https://ichef.bbci.co.uk/news/standard/240/sample.jpg"/>
                </item>
                <item>
                  <title>Insecure Item Ignored</title>
                  <description>Should be filtered</description>
                  <link>http://www.bbc.com/news/insecure</link>
                  <media:thumbnail url="http://ichef.bbci.co.uk/news/standard/240/bad.jpg"/>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val spaceJson = """
            {
              "results": [
                {
                  "id": 101,
                  "title": "Lunar Rover Completes Night Test",
                  "summary": "<b>Thermal</b> shielding kept instruments warm.",
                  "image_url": "https://cdn.example.org/rover.jpg",
                  "url": "https://space.example.org/rover",
                  "news_site": "SpaceNews"
                },
                {
                  "id": 102,
                  "title": "Duplicate Title",
                  "summary": "Ignored SVG",
                  "image_url": "https://cdn.example.org/icon.svg",
                  "url": "https://space.example.org/svg"
                }
              ]
            }
        """.trimIndent()

        val wikiJson = """
            {
              "tfa": {
                "pageid": 500,
                "titles": { "normalized": "Solar Eclipse" },
                "extract": "A total solar eclipse occurs when the Moon passes between Earth and the Sun.",
                "originalimage": { "source": "https://upload.wikimedia.org/eclipse.jpg" },
                "content_urls": { "mobile": { "page": "https://en.m.wikipedia.org/wiki/Solar_Eclipse" } }
              },
              "mostread": {
                "articles": [
                  {
                    "pageid": 1,
                    "title": "Main Page",
                    "thumbnail": { "source": "https://upload.wikimedia.org/main.jpg" },
                    "content_urls": { "desktop": { "page": "https://en.wikipedia.org/wiki/Main_Page" } }
                  },
                  {
                    "pageid": 501,
                    "titles": { "normalized": "Global Climate Summit Opens & Sets Targets" },
                    "extract": "Duplicate headline across feeds.",
                    "thumbnail": { "source": "https://upload.wikimedia.org/dup.jpg" },
                    "content_urls": { "mobile": { "page": "https://en.m.wikipedia.org/wiki/Dup" } }
                  }
                ]
              },
              "onthisday": [
                {
                  "year": 1968,
                  "text": "Apollo 8 orbited the Moon.",
                  "pages": [
                    {
                      "pageid": 600,
                      "titles": { "normalized": "Apollo 8" },
                      "thumbnail": { "source": "https://upload.wikimedia.org/apollo8.jpg" },
                      "content_urls": { "mobile": { "page": "https://en.m.wikipedia.org/wiki/Apollo_8" } }
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val client = stubClient { url ->
            requestedUrls.add(url)
            when {
                url.contains("bbci.co.uk") -> 200 to bbcXml
                url.contains("spaceflightnewsapi.net") -> 200 to spaceJson
                url.contains("wikipedia.org") -> 200 to wikiJson
                else -> 404 to "{}"
            }
        }
        val service = GlanceFeedFetcherService(clientProvider = { client })

        val stories = service.fetchDailyStories(now)

        assertEquals(3, requestedUrls.size)
        // Expected interleaved order: BBC, Spaceflight, Wiki TFA, Wiki OnThisDay (dup & Main Page filtered)
        assertEquals(4, stories.size)

        val bbcStory = stories[0]
        assertEquals("Global Climate Summit Opens & Sets Targets", bbcStory.title)
        assertEquals("https://ichef.bbci.co.uk/news/standard/800/sample.jpg", bbcStory.imageUrl)
        assertEquals("2h ago", bbcStory.publishedLabel)
        assertEquals("BBC News", bbcStory.source)
        assertEquals(StoryCategory.WORLD_NEWS, bbcStory.category)

        val spaceStory = stories[1]
        assertEquals("Lunar Rover Completes Night Test", spaceStory.title)
        assertEquals("Thermal shielding kept instruments warm.", spaceStory.summary)
        assertEquals("SpaceNews", spaceStory.source)
        assertEquals(StoryCategory.SCIENCE, spaceStory.category)

        val wikiTfa = stories[2]
        assertEquals("Solar Eclipse", wikiTfa.title)
        assertEquals("Featured", wikiTfa.publishedLabel)

        val wikiHistory = stories[3]
        assertEquals("Apollo 8", wikiHistory.title)
        assertEquals("1968 • History", wikiHistory.publishedLabel)
        assertEquals(StoryCategory.HISTORY, wikiHistory.category)
    }

    @Test
    fun executeGetRejectsInsecureHttpAndHandlesServerErrors() = runTest {
        val service = GlanceFeedFetcherService(
            clientProvider = {
                stubClient { 500 to "Internal Error" }
            }
        )

        assertNull(service.executeGet("http://example.org/feed.xml", "application/xml"))
        assertNull(service.executeGet("https://example.org/fail.json", "application/json"))
        assertTrue(service.fetchDailyStories().isEmpty())
    }
}
