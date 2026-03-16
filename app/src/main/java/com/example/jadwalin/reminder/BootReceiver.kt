package com.example.jadwalin.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.jadwalin.JadwalApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Dijalan setelah device reboot agar semua alarm dijadwalkan ulang,
 * karena AlarmManager kehilangan semua alarm saat perangkat mati.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val app = context.applicationContext as JadwalApplication
            CoroutineScope(Dispatchers.IO).launch {
                val semuaJadwal = app.repository.getAllJadwalOnce()
                semuaJadwal.forEach { jadwal ->
                    ReminderScheduler.schedule(context, jadwal)
                }
            }
        }
    }
}

