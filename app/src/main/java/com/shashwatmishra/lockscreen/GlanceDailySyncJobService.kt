// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.shashwatmishra.lockscreen.data.GlanceStoriesRepository
import com.shashwatmishra.lockscreen.data.LockPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Ultra-lightweight native Android JobScheduler service that invokes the OkHttp-backed
 * GlanceFeedFetcherService (via GlanceStoriesRepository) twice per day and across reboots
 * so real Samsung Glance-style daily stories stay fresh with near-zero battery drain.
 */
class GlanceDailySyncJobService : JobService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var runningJob: Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        if (!LockPreferences.getCurrent(applicationContext).glanceStoriesEnabled) {
            return false
        }
        runningJob = scope.launch {
            runCatching {
                GlanceStoriesRepository.refreshIfNeeded(applicationContext, force = false)
            }
            jobFinished(params, false)
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        runningJob?.cancel()
        runningJob = null
        return true
    }

    companion object {
        private const val JOB_ID = 4188
        private const val PERIODIC_INTERVAL_MS = 12L * 60L * 60L * 1000L // Twice daily

        fun schedule(context: Context) {
            val appCtx = context.applicationContext
            val scheduler = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
                ?: return
            val existing = scheduler.allPendingJobs.any { it.id == JOB_ID }
            if (existing) return

            val component = ComponentName(appCtx, GlanceDailySyncJobService::class.java)
            val jobInfo = JobInfo.Builder(JOB_ID, component)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .setPeriodic(PERIODIC_INTERVAL_MS)
                .build()
            runCatching { scheduler.schedule(jobInfo) }
        }

        fun cancel(context: Context) {
            val scheduler = context.applicationContext
                .getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
                ?: return
            runCatching { scheduler.cancel(JOB_ID) }
        }
    }
}
