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
import java.util.concurrent.CopyOnWriteArrayList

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

    private fun rssFixture(title: String, link: String, thumb: String, pubDate: String): String = """
        <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
          <channel>
            <item>
              <title><![CDATA[$title]]></title>
              <description><![CDATA[<p>Summary for <b>$title</b>.</p>]]></description>
              <link>$link</link>
              <pubDate>$pubDate</pubDate>
              <media:thumbnail url="$thumb"/>
            </item>
          </channel>
        </rss>
    """.trimIndent()

    @Test
    fun fetchDailyStoriesFetchesAllCategoriesViaOkHttp() = runTest {
        val now = Date(1_766_859_600_000L)
        val requestedUrls = CopyOnWriteArrayList<String>()
        val pubDate = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(now.time - 2L * 3_600_000L))

        val newsXml = rssFixture(
            title = "Global Climate Summit Opens &amp; Sets Targets",
            link = "https://www.bbc.com/news/world-1",
            thumb = "https://ichef.bbci.co.uk/news/standard/240/world.jpg",
            pubDate = pubDate
        )
        val techXml = rssFixture(
            title = "Next-Gen Chip Architecture Unveiled",
            link = "https://www.bbc.com/news/technology-1",
            thumb = "https://ichef.bbci.co.uk/news/standard/240/tech.jpg",
            pubDate = pubDate
        )
        val sportsXml = rssFixture(
            title = "Championship Final Ends in Dramatic Win",
            link = "https://www.bbc.com/sport/1",
            thumb = "https://ichef.bbci.co.uk/news/standard/240/sport.jpg",
            pubDate = pubDate
        )
        val entXml = rssFixture(
            title = "Acclaimed Film Sweeps Awards Night",
            link = "https://www.bbc.com/news/entertainment-1",
            thumb = "https://ichef.bbci.co.uk/news/standard/240/ent.jpg",
            pubDate = pubDate
        )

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
                url.contains("/news/technology/") -> 200 to techXml
                url.contains("/news/world/") -> 200 to newsXml
                url.contains("/sport/") -> 200 to sportsXml
                url.contains("/entertainment_and_arts/") -> 200 to entXml
                url.contains("spaceflightnewsapi.net") -> 200 to spaceJson
                url.contains("wikipedia.org") -> 200 to wikiJson
                else -> 404 to "{}"
            }
        }
        val service = GlanceFeedFetcherService(clientProvider = { client })

        val stories = service.fetchDailyStories(now)

        assertEquals(6, requestedUrls.size)
        assertEquals(7, stories.size)
        assertEquals(StoryCategory.NEWS, stories[0].category)
        assertEquals("https://ichef.bbci.co.uk/news/standard/800/world.jpg", stories[0].imageUrl)
        assertEquals("2h ago", stories[0].publishedLabel)
        assertEquals(StoryCategory.TECH, stories[1].category)
        assertEquals(StoryCategory.SPORTS, stories[2].category)
        assertEquals(StoryCategory.ENTERTAINMENT, stories[3].category)
        assertEquals(StoryCategory.SCIENCE, stories[4].category)
        assertEquals(StoryCategory.TRENDING, stories[5].category)
        assertEquals(StoryCategory.HISTORY, stories[6].category)
    }

    @Test
    fun executeGetRejectsInsecureHttpAndHandlesServerErrors() = runTest {
        val service = GlanceFeedFetcherService(
            clientProvider = { stubClient { 500 to "Internal Error" } }
        )

        assertNull(service.executeGet("http://example.org/feed.xml", "application/xml"))
        assertNull(service.executeGet("https://example.org/fail.json", "application/json"))
        assertTrue(service.fetchDailyStories().isEmpty())
    }
}
