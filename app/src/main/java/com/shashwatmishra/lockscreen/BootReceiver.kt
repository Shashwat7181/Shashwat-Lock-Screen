// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.shashwatmishra.lockscreen.data.LockPreferences

/**
 * Restarts LockGuardianService after device reboot or app update if the user enabled it.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val config = LockPreferences.getCurrent(context)
            if (config.isEnabled) {
                LockGuardianService.start(context)
            }
            if (config.glanceStoriesEnabled) {
                GlanceDailySyncJobService.schedule(context)
            }
        }
    }
}
