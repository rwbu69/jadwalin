package com.example.jadwalin.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.jadwalin.data.local.JadwalEntity
import java.util.Calendar

object ReminderScheduler {

    private val hariMap = mapOf(
        "Senin"  to Calendar.MONDAY,
        "Selasa" to Calendar.TUESDAY,
        "Rabu"   to Calendar.WEDNESDAY,
        "Kamis"  to Calendar.THURSDAY,
        "Jumat"  to Calendar.FRIDAY,
        "Sabtu"  to Calendar.SATURDAY,
        "Minggu" to Calendar.SUNDAY
    )

    fun schedule(context: Context, jadwal: JadwalEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val dayOfWeek = hariMap[jadwal.hari] ?: return
        val parts = jadwal.waktuMulai.split(":")
        if (parts.size < 2) return
        val hour   = parts[0].toIntOrNull() ?: return
        val minute = parts[1].toIntOrNull() ?: return

        val jadwalTimeMs = nextOccurrence(dayOfWeek, hour, minute)
        val now = System.currentTimeMillis()

        // H-1 jam (60 menit sebelum)
        val sixtyMinBefore = jadwalTimeMs - 60 * 60 * 1000L
        if (sixtyMinBefore > now) {
            val pi = buildPendingIntent(context, jadwal, minutesBefore = 60, offsetCode = 1)
            setExact(alarmManager, sixtyMinBefore, pi)
        }

        // H-30 menit sebelum
        val thirtyMinBefore = jadwalTimeMs - 30 * 60 * 1000L
        if (thirtyMinBefore > now) {
            val pi = buildPendingIntent(context, jadwal, minutesBefore = 30, offsetCode = 2)
            setExact(alarmManager, thirtyMinBefore, pi)
        }
    }

    /** Batalkan semua reminder untuk jadwal tertentu berdasarkan ID-nya. */
    fun cancel(context: Context, jadwalId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (offset in 1..2) {
            val intent = Intent(context, ReminderReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                jadwalId * 10 + offset,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pi?.let { alarmManager.cancel(it) }
        }
    }

    private fun buildPendingIntent(
        context: Context,
        jadwal: JadwalEntity,
        minutesBefore: Int,
        offsetCode: Int
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_JADWAL_ID,      jadwal.id)
            putExtra(ReminderReceiver.EXTRA_NAMA_MATKUL,    jadwal.namaMatkul)
            putExtra(ReminderReceiver.EXTRA_HARI,           jadwal.hari)
            putExtra(ReminderReceiver.EXTRA_WAKTU_MULAI,    jadwal.waktuMulai)
            putExtra(ReminderReceiver.EXTRA_RUANGAN,        jadwal.ruangan)
            putExtra(ReminderReceiver.EXTRA_MINUTES_BEFORE, minutesBefore)
        }
        return PendingIntent.getBroadcast(
            context,
            jadwal.id * 10 + offsetCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun setExact(alarmManager: AlarmManager, triggerMs: Long, pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
            } else {
                // Fallback: inexact (tetap akan muncul, hanya tidak 100% tepat waktu)
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
        }
    }

    /** Hitung timestamp kejadian berikutnya dari hari+jam tertentu (mingguan). */
    private fun nextOccurrence(dayOfWeek: Int, hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, dayOfWeek)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Kalau sudah lewat, geser ke minggu depan
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.WEEK_OF_YEAR, 1)
        }
        return target.timeInMillis
    }
}

