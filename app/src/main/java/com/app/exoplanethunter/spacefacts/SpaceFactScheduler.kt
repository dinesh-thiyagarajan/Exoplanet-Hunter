package com.app.exoplanethunter.spacefacts

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

/** Schedules (and reschedules) the periodic [SpaceFactWorker]. */
object SpaceFactScheduler {

    private const val WORK_NAME = "space_fact_notification"

    private val HOUR_MILLIS = TimeUnit.HOURS.toMillis(1)

    /**
     * Ensure the periodic worker is scheduled at the user's configured interval. Safe to call
     * on every app start: [ExistingPeriodicWorkPolicy.UPDATE] keeps the existing schedule but
     * picks up any interval change without resetting the timer unnecessarily.
     *
     * The initial delay only matters when the schedule starts from scratch (fresh install,
     * notifications turned back on). See [initialDelayMillis].
     */
    fun schedule(context: Context) {
        enqueue(context, ExistingPeriodicWorkPolicy.UPDATE)
    }

    /** Reschedule from scratch — use after the interval changes. */
    fun reschedule(context: Context) {
        enqueue(context, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE)
    }

    private fun enqueue(context: Context, policy: ExistingPeriodicWorkPolicy) {
        val prefs = SpaceFactPreferences(context)
        if (!prefs.notificationsEnabled) {
            cancel(context)
            return
        }

        val delay = initialDelayMillis(
            nowMillis = System.currentTimeMillis(),
            lastShownAtMillis = prefs.lastShownAtMillis,
            intervalHours = prefs.intervalHours
        )
        val request = PeriodicWorkRequestBuilder<SpaceFactWorker>(
            prefs.intervalHours, TimeUnit.HOURS
        )
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    /**
     * Fire one fact notification immediately via a one-time worker. Intended for debug/testing
     * so the periodic schedule doesn't have to be waited out; bypasses the too-soon check.
     */
    fun triggerNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<SpaceFactWorker>()
            .setInputData(workDataOf(SpaceFactWorker.KEY_FORCE to true))
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    /**
     * Delay before the first run of a new schedule. Never shown a fact: a short
     * [SpaceFactPreferences.FIRST_RUN_DELAY_HOURS] so a new user sees one soon. Otherwise:
     * whatever is left of the interval since the last fact, but at least that short delay, so
     * turning notifications off and on neither restarts the clock nor fires straight away.
     */
    internal fun initialDelayMillis(nowMillis: Long, lastShownAtMillis: Long, intervalHours: Long): Long {
        val minDelay = SpaceFactPreferences.FIRST_RUN_DELAY_HOURS * HOUR_MILLIS
        if (lastShownAtMillis <= 0L) return minDelay
        val remaining = lastShownAtMillis + intervalHours * HOUR_MILLIS - nowMillis
        return remaining.coerceAtLeast(minDelay)
    }

    /**
     * True when a run comes too early after the last fact to post another: less than the
     * interval minus [SpaceFactPreferences.EARLY_RUN_SLACK_HOURS] (24h → 20h).
     * A last-shown time in the future (clock changed) never blocks.
     */
    internal fun isTooSoon(nowMillis: Long, lastShownAtMillis: Long, intervalHours: Long): Boolean {
        if (lastShownAtMillis <= 0L) return false
        val elapsed = nowMillis - lastShownAtMillis
        if (elapsed < 0) return false
        val minGap = (intervalHours - SpaceFactPreferences.EARLY_RUN_SLACK_HOURS)
            .coerceAtLeast(1L) * HOUR_MILLIS
        return elapsed < minGap
    }
}
