// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.shashwatmishra.lockscreen.data.LockPreferences
import com.shashwatmishra.lockscreen.data.WallpaperCache
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Dynamic BroadcastReceiver listening for ACTION_SCREEN_OFF and ACTION_USER_PRESENT.
 * Rotates slideshow wallpaper when enabled while the screen is off, pre-warms
 * LockScreenActivity for zero-flash wake, and signals instant dismiss on unlock.
 */
class ScreenStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            Intent.ACTION_SCREEN_OFF -> {
                if (LockPreferences.getCurrent(context).autoRotateSlideshow) {
                    WallpaperCache.advanceToNext(context)
                }
                val lockIntent = Intent(context, LockScreenActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    )
                    putExtra(LockScreenActivity.EXTRA_FROM_SCREEN_OFF, true)
                }
                runCatching {
                    context.startActivity(lockIntent)
                }
            }

            Intent.ACTION_USER_PRESENT -> {
                _dismissEvents.tryEmit(Unit)
            }
        }
    }

    companion object {
        private val _dismissEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val dismissEvents: SharedFlow<Unit> = _dismissEvents.asSharedFlow()
    }
}
