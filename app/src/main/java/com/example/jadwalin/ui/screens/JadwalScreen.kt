package com.example.jadwalin.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jadwalin.JadwalApplication
import com.example.jadwalin.data.local.AgendaEntity
import com.example.jadwalin.data.local.JadwalEntity
import com.example.jadwalin.ui.components.AgendaDialog
import com.example.jadwalin.ui.components.AgendaInputMode
import com.example.jadwalin.ui.components.BottomTab
import com.example.jadwalin.ui.components.BottomNavbar
import com.example.jadwalin.ui.components.EmptyJadwalView
import com.example.jadwalin.ui.components.FilterHariRow
import com.example.jadwalin.ui.components.ItemJadwalCard
import com.example.jadwalin.ui.components.JadwalDialog
import com.example.jadwalin.ui.components.KalenderSection
import com.example.jadwalin.ui.viewmodel.JadwalViewModel
import com.example.jadwalin.ui.viewmodel.JadwalViewModelFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as JadwalApplication
    val viewModel: JadwalViewModel = viewModel(
        factory = JadwalViewModelFactory(app, app.repository)
    )

    // ── Minta izin POST_NOTIFICATIONS (Android 13+) ───────────────────────────
    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* hasil izin diabaikan, notifikasi tetap berjalan jika sudah diizinkan */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // ── Periksa izin SCHEDULE_EXACT_ALARM (Android 12) ───────────────────────
    var showExactAlarmBanner by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            showExactAlarmBanner = !alarmManager.canScheduleExactAlarms()
        }
    }

    val daftarJadwal by viewModel.daftarJadwal.collectAsState()
    val filterHari by viewModel.filterHari.collectAsState()
    val hariIni = remember { viewModel.hariIni() }
    val selectedDate by viewModel.selectedDate.collectAsState()
    val todayMillis = remember { viewModel.todayMillis }
    val displayedMonthLabel by viewModel.displayedMonthLabel.collectAsState()
    val monthGridDates by viewModel.monthGridDates.collectAsState()
    val agendaColorByDate by viewModel.agendaColorByDate.collectAsState()
    val kalenderItems by viewModel.kalenderItems.collectAsState()
    val agendaHariIni by viewModel.agendaHariIni.collectAsState()

    // Format tanggal hari ini: "Senin, 17 Maret 2026"
    val todayFormatted = remember {
        val cal   = Calendar.getInstance()
        val bulan = listOf("Januari","Februari","Maret","April","Mei","Juni",
                           "Juli","Agustus","September","Oktober","November","Desember")
        "$hariIni, ${cal.get(Calendar.DAY_OF_MONTH)} ${bulan[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"
    }
    val ymdParser = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    }

    var showDialog by remember { mutableStateOf(false) }
    var showAgendaDialog by remember { mutableStateOf(false) }
    var selectedJadwal by remember { mutableStateOf<JadwalEntity?>(null) }
    var agendaToDelete by remember { mutableStateOf<AgendaEntity?>(null) }
    var jadwalToDelete by remember { mutableStateOf<JadwalEntity?>(null) }
    var selectedTab by remember { mutableStateOf(BottomTab.JADWAL) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavbar(
                selectedTab = selectedTab,
                onJadwalClick = { selectedTab = BottomTab.JADWAL },
                onKalenderClick = { selectedTab = BottomTab.KALENDER },
                onAddClick = {
                    if (selectedTab == BottomTab.JADWAL) {
                        selectedJadwal = null
                        showDialog = true
                    } else {
                        showAgendaDialog = true
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {

            // Header alternatif pengganti TopBar agar terasa lebih nyaman saat dipakai.
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                border = BorderStroke(
                    0.5.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Text(
                        text = "Jadwalin",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = todayFormatted,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (selectedTab == BottomTab.JADWAL)
                            "Pilih hari di chip filter untuk lihat jadwal lebih cepat"
                        else
                            "Pilih warna saat buat agenda untuk menandai tanggal penting",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Banner jika izin exact alarm belum diberikan (Android 12+)
            if (showExactAlarmBanner) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Aktifkan alarm tepat waktu agar reminder bekerja akurat.",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        TextButton(onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val intent = Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    "package:${context.packageName}".toUri()
                                )
                                context.startActivity(intent)
                            }
                        }) {
                            Text("Izinkan")
                        }
                    }
                }
            }

            if (selectedTab == BottomTab.JADWAL) {
                // Modular Filter Component
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
                FilterHariRow(
                    selectedHari = filterHari,
                    hariIni = hariIni,
                    onHariSelected = { hari -> viewModel.setFilterHari(hari) }
                )

                // List Jadwal
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    if (agendaHariIni.isNotEmpty() && (filterHari == null || filterHari == hariIni)) {
                        item {
                            Text(
                                text = "Agenda Hari Ini",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                        items(agendaHariIni, key = { "today-agenda-${it.id}" }) { agenda ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 10.dp, top = 4.dp)
                                            .size(10.dp)
                                            .background(
                                                color = parseColor(agenda.colorHex),
                                                shape = RoundedCornerShape(50)
                                            )
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(agenda.judul, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                        if (agenda.waktu.isNotBlank()) {
                                            Text(agenda.waktu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        if (agenda.catatan.isNotBlank()) {
                                            Text(agenda.catatan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { agendaToDelete = agenda }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus agenda")
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }

                    items(daftarJadwal) { jadwal ->
                        ItemJadwalCard(
                            jadwal = jadwal,
                            isHariIni = jadwal.hari == hariIni,
                            onEditClick = {
                                selectedJadwal = jadwal
                                showDialog = true
                            },
                            onDeleteClick = {
                                jadwalToDelete = jadwal
                            }
                        )
                    }
                    if (daftarJadwal.isEmpty()) {
                        item {
                            EmptyJadwalView(
                                filterHari = filterHari,
                                modifier = Modifier.fillParentMaxSize()
                            )
                        }
                    }
                }
            } else {
                KalenderSection(
                    monthLabel = displayedMonthLabel,
                    monthGridDates = monthGridDates,
                    selectedDate = selectedDate,
                    todayMillis = todayMillis,
                    agendaColorByDate = agendaColorByDate,
                    itemsForDate = kalenderItems,
                    onPreviousMonth = { viewModel.previousMonth() },
                    onNextMonth = { viewModel.nextMonth() },
                    onGoToday = { viewModel.goToToday() },
                    onDateSelected = { viewModel.setSelectedDate(it) },
                    onDeleteAgenda = { item -> item.agenda?.let { agendaToDelete = it } },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (showDialog) {
            JadwalDialog(
                selectedJadwal = selectedJadwal,
                onDismiss = { showDialog = false },
                onSimpan = { nama, hari, mulai, selesai, ruang, dosen ->
                    if (selectedJadwal == null) {
                        viewModel.tambahJadwal(nama, hari, mulai, selesai, ruang, dosen)
                    } else {
                        viewModel.updateJadwal(selectedJadwal!!.id, nama, hari, mulai, selesai, ruang, dosen)
                    }
                    showDialog = false
                }
            )
        }

        if (showAgendaDialog) {
            AgendaDialog(
                selectedDateMillis = selectedDate,
                onDismiss = { showAgendaDialog = false },
                onSimpan = { mode, startDateText, endDateText, judul, waktu, catatan, colorHex ->
                    val startMillis = ymdParser.parse(startDateText)?.time ?: selectedDate
                    val endMillis = ymdParser.parse(endDateText)?.time ?: startMillis

                    if (mode == AgendaInputMode.MULTI_DATE) {
                        viewModel.tambahAgendaRentang(startMillis, endMillis, judul, waktu, catatan, colorHex)
                    } else {
                        viewModel.tambahAgendaCustom(startMillis, judul, waktu, catatan, colorHex)
                    }
                    showAgendaDialog = false
                }
            )
        }

        // Dialog konfirmasi hapus jadwal
        jadwalToDelete?.let { jadwal ->
            AlertDialog(
                onDismissRequest = { jadwalToDelete = null },
                title = { Text("Hapus Jadwal?") },
                text = {
                    Text("Yakin ingin menghapus \"${jadwal.namaMatkul}\" (${jadwal.hari}, ${jadwal.waktuMulai})?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.hapusJadwal(jadwal)
                            jadwalToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { jadwalToDelete = null }) {
                        Text("Batal")
                    }
                }
            )
        }

        agendaToDelete?.let { agenda ->
            AlertDialog(
                onDismissRequest = { agendaToDelete = null },
                title = { Text("Hapus Agenda?") },
                text = { Text("Yakin ingin menghapus agenda \"${agenda.judul}\"?") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.hapusAgenda(agenda)
                            agendaToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { agendaToDelete = null }) { Text("Batal") }
                }
            )
        }
    }
}

private fun parseColor(hex: String): androidx.compose.ui.graphics.Color =
    try { androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(hex)) }
    catch (_: IllegalArgumentException) { androidx.compose.ui.graphics.Color(0xFFB98068) }

