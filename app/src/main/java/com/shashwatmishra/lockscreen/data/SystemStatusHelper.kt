// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.data

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.text.format.DateFormat
import android.view.KeyEvent
import com.shashwatmishra.lockscreen.model.LockStatusSnapshot
import com.shashwatmishra.lockscreen.model.PermissionState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Reads live system telemetry (time, alarm, battery %, temperature °C, charging wattage,
 * media playback) and dispatches media keys with zero background polling.
 */
object SystemStatusHelper {

    fun readSnapshot(context: Context, batteryIntent: Intent? = null): LockStatusSnapshot {
        val now = Date()
        val is24Hour = DateFormat.is24HourFormat(context)
        val hourPattern = if (is24Hour) "HH" else "hh"
        val hourText = SimpleDateFormat(hourPattern, Locale.getDefault()).format(now)
        val minuteText = SimpleDateFormat("mm", Locale.getDefault()).format(now)
        val fullTimeText = "$hourText:$minuteText"
        val amPmText = if (is24Hour) "" else SimpleDateFormat("a", Locale.getDefault()).format(now)
        val dateText = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now)

        val nextAlarmText = readNextAlarm(context, is24Hour)
        val battery = readBatteryDetails(context, batteryIntent)
        val isMusicActive = runCatching {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioManager.isMusicActive
        }.getOrDefault(false)

        return LockStatusSnapshot(
            hourText = hourText,
            minuteText = minuteText,
            fullTimeText = fullTimeText,
            amPmText = amPmText,
            dateText = dateText,
            nextAlarmText = nextAlarmText,
            batteryPercent = battery.percent,
            batteryTempCelsius = battery.tempCelsius,
            chargingWattage = battery.wattageWatts,
            isCharging = battery.isCharging,
            isFastCharging = battery.isFastCharging,
            isMusicActive = isMusicActive
        )
    }

    fun formatCountdownLabel(title: String, targetEpochMillis: Long): String? {
        if (targetEpochMillis <= 0L) return null
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val target = Calendar.getInstance().apply {
            timeInMillis = targetEpochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffDays = ((target.timeInMillis - today.timeInMillis) / 86_400_000L).toInt()
        val label = title.trim().ifEmpty { "Event" }
        return when {
            diffDays > 1 -> "$label • ${diffDays}d"
            diffDays == 1 -> "$label • 1d"
            diffDays == 0 -> "$label • Today"
            else -> "$label • Done"
        }
    }

    private fun readNextAlarm(context: Context, is24Hour: Boolean): String? {
        return runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val next = alarmManager.nextAlarmClock ?: return null
            val pattern = if (is24Hour) "EEE HH:mm" else "EEE h:mm a"
            SimpleDateFormat(pattern, Locale.getDefault()).format(Date(next.triggerTime))
        }.getOrNull()
    }

    private data class BatteryDetails(
        val percent: Int,
        val tempCelsius: Float,
        val wattageWatts: Float?,
        val isCharging: Boolean,
        val isFastCharging: Boolean
    )

    private fun readBatteryDetails(
        context: Context,
        suppliedIntent: Intent?
    ): BatteryDetails {
        val intent = suppliedIntent ?: runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()

        if (intent == null) {
            return BatteryDetails(
                percent = 85,
                tempCelsius = 30.5f,
                wattageWatts = null,
                isCharging = false,
                isFastCharging = false
            )
        }

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) {
            ((level * 100f) / scale).toInt().coerceIn(0, 100)
        } else {
            85
        }

        val rawTemp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 305)
        val tempCelsius = (rawTemp / 10f).coerceIn(0f, 80f)

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val currentUa = runCatching {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            abs(bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW))
        }.getOrDefault(0)

        // Normalize microamperes vs milliamperes across OEM kernels
        val currentAmps = when {
            currentUa <= 0 -> 0f
            currentUa > 10_000 -> currentUa / 1_000_000f
            else -> currentUa / 1_000f
        }
        val voltageVolts = if (voltageMv > 100) voltageMv / 1000f else 4.2f
        val estimatedWatts = if (isCharging && currentAmps > 0.05f) {
            (currentAmps * voltageVolts).coerceIn(0.5f, 150f)
        } else {
            null
        }

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val isFastCharging = isCharging && (
            plugged == BatteryManager.BATTERY_PLUGGED_AC ||
                (estimatedWatts != null && estimatedWatts >= 12f)
            )

        return BatteryDetails(
            percent = percent,
            tempCelsius = tempCelsius,
            wattageWatts = estimatedWatts,
            isCharging = isCharging,
            isFastCharging = isFastCharging
        )
    }

    fun dispatchMediaKey(context: Context, keyCode: Int) {
        runCatching {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val eventTime = SystemClock.uptimeMillis()
            val downEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0)
            val upEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0)
            audioManager.dispatchMediaKeyEvent(downEvent)
            audioManager.dispatchMediaKeyEvent(upEvent)
        }
    }

    fun readPermissionState(context: Context): PermissionState {
        val overlayGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
        val batteryUnrestricted = runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(context.packageName)
        }.getOrDefault(false)

        return PermissionState(
            hasOverlayPermission = overlayGranted,
            isBatteryUnrestricted = batteryUnrestricted
        )
    }
}
