package com.example.billing

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.ActiveSubscriptionState
import com.example.model.SubscriptionCatalog
import com.example.model.SubscriptionPlanTier

object PlanNotificationHelper {
    private const val CHANNEL_ID = "utsavbhasha_plan_alerts"
    private const val CHANNEL_NAME = "Plan Activation Alerts"
    private const val NOTIFICATION_ID = 4901

    fun canPostSystemNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun showPlanActivationNotification(
        context: Context,
        subscription: ActiveSubscriptionState
    ) {
        if (subscription.activeTier == SubscriptionPlanTier.FREE) return
        if (!canPostSystemNotifications(context)) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "प्लान सक्रियण और नियम की महत्वपूर्ण सूचना"
            }
            manager.createNotificationChannel(channel)
        }

        val endStr = SubscriptionCatalog.formatDate(subscription.currentPeriodEndMillis)
        val title = "${subscription.activeTier.title} सक्रिय हो गया ✓"
        val body =
            "आपका प्लान $endStr तक सक्रिय है। सभी प्रीमियम त्योहार पोस्टर, HD एक्सपोर्ट और स्टूडियो फीचर्स अनलॉक हो गए हैं!"

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_utsav_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Ignored gracefully if notification permission was revoked
        }
    }
}
