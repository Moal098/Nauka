package pl.molda.linguadrive.voice

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import pl.molda.linguadrive.MainActivity
import pl.molda.linguadrive.Prefs
import pl.molda.linguadrive.R

/**
 * Android pozwala aplikacji w tle używać mikrofonu tylko wtedy, gdy działa
 * usługa pierwszoplanowa typu "mikrofon". Ta usługa niczego nie nagrywa sama –
 * jedynie daje zgodę, by rozpoznawanie mowy działało w trakcie jazdy.
 * Uruchamiana z ekranu aplikacji (system wymaga, by aplikacja była wtedy widoczna).
 */
class MicService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            Prefs.setVoiceEnabled(this, false)
            stopSelf()
            return START_NOT_STICKY
        }

        val nm = getSystemService(NotificationManager::class.java)
        nm?.createNotificationChannel(
            NotificationChannel(CHANNEL, "Odpowiedzi głosowe", NotificationManager.IMPORTANCE_LOW),
        )
        val flagsPi = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), flagsPi)
        val stop = PendingIntent.getService(
            this, 1, Intent(this, MicService::class.java).setAction(ACTION_STOP), flagsPi,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_mic)
            .setContentTitle("Odpowiedzi głosowe włączone")
            .setContentText("Mikrofon słucha tylko w chwili odpowiedzi na słówko.")
            .setOngoing(true)
            .setContentIntent(open)
            .addAction(0, "Wyłącz", stop)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        try {
            val type = if (Build.VERSION.SDK_INT >= 30) ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
            running = true
        } catch (e: Exception) {
            running = false
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        running = false
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "voice"
        private const val NOTIFICATION_ID = 42
        private const val ACTION_STOP = "pl.molda.linguadrive.STOP_VOICE"

        @Volatile var running = false
            private set

        fun start(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, MicService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, MicService::class.java))
        }
    }
}
