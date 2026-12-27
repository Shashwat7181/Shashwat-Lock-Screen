// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen

import com.shashwatmishra.lockscreen.data.SystemStatusHelper
import com.shashwatmishra.lockscreen.model.ClockStyle
import com.shashwatmishra.lockscreen.model.QuickAction
import com.shashwatmishra.lockscreen.model.StoryCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class LockScreenUnitTest {
    @Test
    fun clockStyleRoundTripsAndMigratesLegacyIds() {
        ClockStyle.entries.forEach { style ->
            assertEquals(style, ClockStyle.fromId(style.id))
        }
        assertEquals(ClockStyle.PIXEL_ULTRA_LIGHT_THIN, ClockStyle.fromId("pixel_editorial_thin"))
        assertEquals(ClockStyle.FROSTED_GLASS_CAPSULE, ClockStyle.fromId("minimal_glass_pill"))
        assertEquals(ClockStyle.IOS_BOLD_EDITORIAL, ClockStyle.fromId("unknown"))
    }

    @Test
    fun quickActionRoundTripsById() {
        QuickAction.entries.forEach { action ->
            assertEquals(action, QuickAction.fromId(action.id, QuickAction.NONE))
        }
        assertEquals(QuickAction.CAMERA, QuickAction.fromId("missing", QuickAction.CAMERA))
    }

    @Test
    fun storyCategoryRoundTripsById() {
        StoryCategory.entries.forEach { category ->
            assertEquals(category, StoryCategory.fromId(category.id))
        }
        assertEquals(StoryCategory.NEWS, StoryCategory.fromId("world_news"))
        assertEquals(StoryCategory.TECH, StoryCategory.fromId("tech"))
        assertEquals(StoryCategory.SPORTS, StoryCategory.fromId("sports"))
        assertEquals(StoryCategory.ENTERTAINMENT, StoryCategory.fromId("entertainment"))
        assertEquals(StoryCategory.ALL, StoryCategory.fromId("invalid"))
    }

    @Test
    fun countdownLabelFormatsUpcomingEvent() {
        val threeDaysFromNow = System.currentTimeMillis() + 3L * 86_400_000L
        val label = SystemStatusHelper.formatCountdownLabel("Exam", threeDaysFromNow)
        assertNotNull(label)
        assertEquals(true, label!!.startsWith("Exam • "))
    }
}
