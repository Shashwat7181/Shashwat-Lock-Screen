// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.shashwatmishra.lockscreen.data.GlanceStoriesRepository
import com.shashwatmishra.lockscreen.data.LockPreferences
import com.shashwatmishra.lockscreen.data.WallpaperCache
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * High-priority dynamic BroadcastReceiver listening for ACTION_SCREEN_OFF,
 * ACTION_SCREEN_ON, and ACTION_USER_PRESENT.
 *
 * - ACTION_SCREEN_OFF: Holds a brief 1.5s partial wake lock so the CPU finishes
 *   pre-rendering frame 1 of LockScreenActivity (wallpaper + clock + Glance) while
 *   the screen is dark, avoiding OEM lock screen flashes.
 * - ACTION_SCREEN_ON: Double-guard fallback — if an OEM ROM paused or deferred the
 *   pre-warmed window while asleep, immediately reorders LockScreenActivity to front.
 * - ACTION_USER_PRESENT: Immediately emits dismiss signal for direct fingerprint unlock.
 */
class ScreenStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appCtx = context.applicationContext

        when (action) {
            Intent.ACTION_SCREEN_OFF -> {
                if (!LockPreferences.getCurrent(appCtx).isEnabled) return
                acquireBriefWakeLock(appCtx)
                WallpaperCache.warmUp(appCtx)
                GlanceStoriesRepository.loadCacheSync(appCtx)
                if (LockPreferences.getCurrent(appCtx).autoRotateSlideshow) {
                    WallpaperCache.advanceToNext(appCtx)
                }
                launchLockScreenZeroFlash(appCtx)
            }

            Intent.ACTION_SCREEN_ON -> {
                if (!LockPreferences.getCurrent(appCtx).isEnabled) return
                val keyguard = appCtx.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                val locked = keyguard?.isKeyguardLocked ?: true
                if (locked && !LockScreenActivity.isVisible) {
                    WallpaperCache.warmUp(appCtx)
                    GlanceStoriesRepository.loadCacheSync(appCtx)
                    launchLockScreenZeroFlash(appCtx)
                }
            }

            Intent.ACTION_USER_PRESENT -> {
                _dismissEvents.tryEmit(Unit)
            }
        }
    }

    private fun launchLockScreenZeroFlash(context: Context) {
        val lockIntent = Intent(context, LockScreenActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
            putExtra(LockScreenActivity.EXTRA_FROM_SCREEN_OFF, true)
        }
        runCatching {
            context.startActivity(lockIntent)
        }
    }

    private fun acquireBriefWakeLock(context: Context) {
        runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            @Suppress("DEPRECATION")
            val wakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "ShashwatLockScreen::PreWarmLock"
            )
            wakeLock.setReferenceCounted(false)
            wakeLock.acquire(PREWARM_WAKELOCK_MS)
        }
    }

    companion object {
        private const val PREWARM_WAKELOCK_MS = 1_500L
        private val _dismissEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val dismissEvents: SharedFlow<Unit> = _dismissEvents.asSharedFlow()
    }
}
