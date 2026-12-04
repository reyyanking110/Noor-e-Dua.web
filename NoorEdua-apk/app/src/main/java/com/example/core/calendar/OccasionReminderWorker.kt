package com.example.core.calendar

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.R
import com.example.data.preferences.UserPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

@HiltWorker
class OccasionReminderWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val preferencesRepository: UserPreferencesRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = preferencesRepository.userPreferences.first()
        dispatchMatchingReminders(appContext, prefs.reminderOccasionKeys, prefs.hijriAdjustmentDays)
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "noor_occasions"
        const val PERIODIC_WORK_NAME = "occasion_reminders_periodic"
        const val IMMEDIATE_WORK_NAME = "occasion_reminders_check"

        internal fun dispatchMatchingReminders(
            appContext: Context,
            reminderOccasionKeys: Set<String>,
            hijriAdjustmentDays: Int,
            todayOverride: HijriDate? = null
        ): Int {
            if (reminderOccasionKeys.isEmpty()) return 0

            val today = todayOverride ?: HijriCalendarEngine.todayHijri(hijriAdjustmentDays)
            val matchingOccasions = HijriCalendarEngine.SHIA_OCCASIONS.filter { occ ->
                val targetDay = occ.day.coerceAtMost(HijriCalendarEngine.hijriMonthLength(today.year, occ.month))
                occ.key in reminderOccasionKeys && occ.month == today.month && targetDay == today.day
            }
            if (matchingOccasions.isEmpty() || !hasNotificationPermission(appContext)) return 0

            ensureNotificationChannel(appContext)
            var posted = 0
            matchingOccasions.forEach { occ ->
                val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_art)
                    .setContentTitle("${occ.titleEn} • ${today.formattedEn()}")
                    .setContentText(occ.amaalSuggestion.ifBlank { occ.descriptionEn })
                    .setStyle(
                        NotificationCompat.BigTextStyle()
                            .bigText("${occ.descriptionEn}\n\nRecommended Amaal: ${occ.amaalSuggestion}")
                    )
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .build()

                try {
                    NotificationManagerCompat.from(appContext).notify(occ.key.hashCode(), notification)
                    posted++
                } catch (_: SecurityException) {
                    // Permission revoked at OS level
                }
            }
            return posted
        }

        private fun hasNotificationPermission(appContext: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    appContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        private fun ensureNotificationChannel(appContext: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = appContext.getSystemService(NotificationManager::class.java)
                if (manager != null && manager.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "Islamic Occasion Reminders",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Hijri Wiladat, Shahadat, Eid, and commemoration reminders"
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }
}

object OccasionReminderScheduler {
    fun syncSchedule(context: Context, reminderKeys: Set<String>) {
        val workManager = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
        if (reminderKeys.isEmpty()) {
            workManager.cancelUniqueWork(OccasionReminderWorker.PERIODIC_WORK_NAME)
            workManager.cancelUniqueWork(OccasionReminderWorker.IMMEDIATE_WORK_NAME)
        } else {
            val periodicRequest = PeriodicWorkRequestBuilder<OccasionReminderWorker>(12, TimeUnit.HOURS)
                .build()
            workManager.enqueueUniquePeriodicWork(
                OccasionReminderWorker.PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                periodicRequest
            )
            val immediateRequest = OneTimeWorkRequestBuilder<OccasionReminderWorker>().build()
            workManager.enqueueUniqueWork(
                OccasionReminderWorker.IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                immediateRequest
            )
        }
    }
}
