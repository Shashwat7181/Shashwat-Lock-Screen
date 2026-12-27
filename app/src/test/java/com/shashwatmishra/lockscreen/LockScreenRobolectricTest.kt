// Developed by Shashwat Mishra
package com.shashwatmishra.lockscreen

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LockScreenRobolectricTest {

    @Test
    fun verifyAppIdentityStrings() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Shashwat Lock Screen", context.getString(R.string.app_name))
        assertEquals("Shashwat Mishra", context.getString(R.string.developer_name))
    }
}
