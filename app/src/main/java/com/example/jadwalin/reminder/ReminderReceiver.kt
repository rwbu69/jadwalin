package com.example.jadwalin.reminder

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.jadwalin.MainActivity
import com.example.jadwalin.R

// Izin VIBRATE & POST_NOTIFICATIONS sudah dideklarasikan di AndroidManifest.xml
@SuppressLint("MissingPermission")
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val jadwalId     = intent.getIntExtra(EXTRA_JADWAL_ID, 0)
        val namaMatkul   = intent.getStringExtra(EXTRA_NAMA_MATKUL) ?: "Jadwal"
        val hari         = intent.getStringExtra(EXTRA_HARI) ?: ""
        val waktuMulai   = intent.getStringExtra(EXTRA_WAKTU_MULAI) ?: ""
        val ruangan      = intent.getStringExtra(EXTRA_RUANGAN) ?: ""
        val minutesBefore = intent.getIntExtra(EXTRA_MINUTES_BEFORE, 60)

        val timeText = if (minutesBefore >= 60) "1 jam lagi" else "$minutesBefore menit lagi"

        vibrate(context)
        showNotification(context, jadwalId, namaMatkul, hari, waktuMulai, ruangan, timeText, minutesBefore)
    }

    // ─── Vibration ─────────────────────────────────────────────────────────────

    private fun vibrate(context: Context) {
        val pattern = longArrayOf(0, 800, 400, 800, 400, 800)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    }

    // ─── Notification ──────────────────────────────────────────────────────────

    private fun showNotification(
        context: Context,
        jadwalId: Int,
        namaMatkul: String,
        hari: String,
        waktuMulai: String,
        ruangan: String,
        timeText: String,
        minutesBefore: Int
    ) {
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingTap = PendingIntent.getActivity(
            context, jadwalId, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Suara alarm (untuk Android < 8; Android 8+ menggunakan setting channel)
        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⏰ $namaMatkul dimulai $timeText!")
            .setContentText("$hari, $waktuMulai | Ruang: $ruangan")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "Mata kuliah $namaMatkul akan dimulai $timeText.\n" +
                    "Hari: $hari  •  Pukul: $waktuMulai\n" +
                    "Ruangan: $ruangan"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setSound(alarmSound)                             // Android < 8
            .setVibrate(longArrayOf(0, 800, 400, 800, 400, 800)) // Android < 8
            .setContentIntent(pendingTap)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notifId = jadwalId * 10 + if (minutesBefore >= 60) 1 else 2
        nm.notify(notifId, notification)
    }

    companion object {
        const val CHANNEL_ID            = "jadwal_reminder_channel"
        const val EXTRA_JADWAL_ID       = "extra_jadwal_id"
        const val EXTRA_NAMA_MATKUL     = "extra_nama_matkul"
        const val EXTRA_HARI            = "extra_hari"
        const val EXTRA_WAKTU_MULAI     = "extra_waktu_mulai"
        const val EXTRA_RUANGAN         = "extra_ruangan"
        const val EXTRA_MINUTES_BEFORE  = "extra_minutes_before"
    }
}


