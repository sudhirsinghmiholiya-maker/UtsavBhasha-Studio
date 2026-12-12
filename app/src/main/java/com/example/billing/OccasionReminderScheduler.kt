package com.example.billing

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R

data class OccasionReminderCopy(
    val id: Int,
    val title: String,
    val body: String,
    val templateId: String,
    val isTwoDayAdvance: Boolean = false
)

object OccasionReminderScheduler {
    const val CHANNEL_ID = "utsavbhasha_occasion_reminders"
    const val EXTRA_TEMPLATE_ID = "extra_template_id"
    private const val CHANNEL_NAME = "Card & Invitation Reminders"
    private const val JOB_ID = 7401
    private const val PERIODIC_INTERVAL_MS = 12L * 60L * 60L * 1000L

    private val curatedReminders = listOf(
        OccasionReminderCopy(
            id = 6101,
            title = "⏰ 2 दिन बाद त्योहार है — रेडीमेड पोस्टर तैयार!",
            body = "आने वाले पावन पर्व के लिए आपकी फोटो व दुकान के नाम का पोस्टर तैयार है। 1-टैप में खोलें व स्टेटस लगाएं 📲",
            templateId = "maha_shivratri",
            isTwoDayAdvance = true
        ),
        OccasionReminderCopy(
            id = 6102,
            title = "🏷️ 2 दिन पहले वीकेंड ऑफर अलर्ट!",
            body = "₹499 → ₹299 (40% छूट) वाला रेडीमेड ऑफर कार्ड तैयार है। आज ही ग्राहकों को WhatsApp भेजें!",
            templateId = "flash_sale_offer",
            isTwoDayAdvance = true
        ),
        OccasionReminderCopy(
            id = 6103,
            title = "🪔 आने वाले त्योहार का पोस्टर बनाएं",
            body = "अपनी दुकान या परिवार के नाम के साथ त्योहार शुभकामना पोस्टर अभी सजाएं।",
            templateId = "diwali",
            isTwoDayAdvance = true
        ),
        OccasionReminderCopy(
            id = 6104,
            title = "💌 दोस्तों को आमंत्रण भेजें",
            body = "सगाई, शादी, गृह प्रवेश या पार्टी का सुंदर कार्ड 1 मिनट में बनाकर दोस्तों को WhatsApp करें!",
            templateId = "shubh_vivah_invite"
        ),
        OccasionReminderCopy(
            id = 6105,
            title = "🎂 जन्मदिन और सालगिरह का ध्यान रखें!",
            body = "किसी अपने का खास दिन न चूकें — फ़ोटो व नाम के साथ बधाई कार्ड अभी तैयार करें।",
            templateId = "birthday_party_invite"
        ),
        OccasionReminderCopy(
            id = 6106,
            title = "🪪 आपका डिजिटल QR विजिटिंग कार्ड",
            body = "नया संपर्क, नया व्यापार — अपनी दुकान का डिजिटल UPI विजिटिंग कार्ड 1 मिनट में शेयर करें!",
            templateId = "digital_visiting_card"
        )
    )

    fun pickReminderMessage(index: Int): OccasionReminderCopy {
        val safeIdx = Math.floorMod(index, curatedReminders.size)
        return curatedReminders[safeIdx]
    }

    fun showTwoDayAdvanceSample(context: Context) {
        postReminderNotification(
            context,
            OccasionReminderCopy(
                id = 6199,
                title = "⏰ 2 दिन पहले त्योहार अलर्ट • रेडीमेड पोस्टर",
                body = "आने वाले पर्व की हार्दिक बधाई! आपकी फोटो व नाम के साथ पोस्टर तैयार है — 1 टैप में WhatsApp स्टेटस लगाएं 📲",
                templateId = "maha_shivratri",
                isTwoDayAdvance = true
            )
        )
    }

    fun schedulePeriodicReminders(context: Context) {
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
            ?: return
        val component = ComponentName(context, OccasionReminderJobService::class.java)
        val jobInfo = JobInfo.Builder(JOB_ID, component)
            .setPeriodic(PERIODIC_INTERVAL_MS)
            .setPersisted(false)
            .build()
        scheduler.schedule(jobInfo)
    }

    fun cancelReminders(context: Context) {
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
            ?: return
        scheduler.cancel(JOB_ID)
    }

    fun showSampleReminderNow(context: Context, index: Int = 0) {
        postReminderNotification(context, pickReminderMessage(index))
    }

    internal fun postReminderNotification(context: Context, copy: OccasionReminderCopy) {
        if (!PlanNotificationHelper.canPostSystemNotifications(context)) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "दोस्त आमंत्रण, जन्मदिन, सालगिरह और त्योहार कार्ड बनाने की समय पर सूचना"
            }
            manager.createNotificationChannel(channel)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TEMPLATE_ID, copy.templateId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            copy.id,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_utsav_notification)
            .setContentTitle(copy.title)
            .setContentText(copy.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(copy.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(copy.id, notification)
        } catch (_: SecurityException) {
            // Gracefully ignored if POST_NOTIFICATIONS is revoked
        }
    }
}

class OccasionReminderJobService : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        val prefs = getSharedPreferences("utsav_reminder_cycle", MODE_PRIVATE)
        val nextIndex = prefs.getInt("reminder_idx", 0)
        prefs.edit().putInt("reminder_idx", (nextIndex + 1) % 6).apply()

        val copy = OccasionReminderScheduler.pickReminderMessage(nextIndex)
        OccasionReminderScheduler.postReminderNotification(applicationContext, copy)
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean = false
}
