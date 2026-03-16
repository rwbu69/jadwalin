package com.example.jadwalin.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jadwalin.data.JadwalRepository
import com.example.jadwalin.data.local.AgendaEntity
import com.example.jadwalin.data.local.JadwalEntity
import com.example.jadwalin.reminder.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class JadwalViewModel(
    application: Application,
    private val repository: JadwalRepository
) : AndroidViewModel(application) {

    private val _filterHari = MutableStateFlow<String?>(null)
    val filterHari: StateFlow<String?> = _filterHari

    private val _selectedDate = MutableStateFlow(startOfDayMillis(System.currentTimeMillis()))
    val selectedDate: StateFlow<Long> = _selectedDate
    val todayMillis: Long = startOfDayMillis(System.currentTimeMillis())

    private val _displayedMonth = MutableStateFlow(startOfMonthMillis(System.currentTimeMillis()))
    private val monthLabelFormatter = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))

    val displayedMonthLabel: StateFlow<String> = _displayedMonth
        .map { monthLabelFormatter.format(Date(it)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    // Grid 6x7 untuk kalender bulanan, null = sel kosong sebelum/akhir bulan.
    val monthGridDates: StateFlow<List<Long?>> = _displayedMonth
        .map { monthStart -> buildMonthGrid(monthStart) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Warna agenda per tanggal untuk marker di grid kalender.
    val agendaColorByDate: StateFlow<Map<Long, String>> =
        combine(monthGridDates, repository.getAllAgendaStream()) { grid, agendas ->
            val monthDates = grid.filterNotNull().toSet()
            val map = mutableMapOf<Long, String>()

            agendas.forEach { agenda ->
                val millis = parseYmdToMillis(agenda.tanggal) ?: return@forEach
                if (millis in monthDates) {
                    map[millis] = agenda.colorHex
                }
            }
            map
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    // Urutan hari Senin–Minggu untuk sorting
    private val urutanHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

    val daftarJadwal: StateFlow<List<JadwalEntity>> = repository.getAllJadwalStream()
        .combine(_filterHari) { jadwalList, hari ->
            val filtered = if (hari == null) jadwalList
                           else jadwalList.filter { it.hari == hari }
            // Urutkan: hari dalam seminggu → waktu mulai
            filtered.sortedWith(
                compareBy(
                    { urutanHari.indexOf(it.hari).takeIf { i -> i >= 0 } ?: 99 },
                    { it.waktuMulai }
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val jadwalTanggalTerpilih: StateFlow<List<JadwalEntity>> =
        combine(repository.getAllJadwalStream(), _selectedDate) { jadwalList, tanggal ->
            val namaHari = toNamaHari(tanggal)
            jadwalList
                .filter { it.hari == namaHari }
                .sortedBy { it.waktuMulai }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val agendaTanggalTerpilih: StateFlow<List<AgendaEntity>> =
        _selectedDate
            .flatMapLatest { repository.getAgendaByTanggalStream(dateFormatter.format(Date(it))) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val agendaHariIni: StateFlow<List<AgendaEntity>> =
        repository.getAgendaByTanggalStream(dateFormatter.format(Date(todayMillis)))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val kalenderItems: StateFlow<List<KalenderItemUi>> =
        combine(jadwalTanggalTerpilih, agendaTanggalTerpilih) { jadwalList, agendaList ->
            val dariJadwal = jadwalList.map {
                KalenderItemUi(
                    id = "jadwal-${it.id}",
                    judul = it.namaMatkul,
                    waktu = "${it.waktuMulai} - ${it.waktuSelesai}",
                    detail = listOfNotNull(it.ruangan.takeIf { r -> r.isNotBlank() }, it.namaDosen.takeIf { d -> d.isNotBlank() })
                        .joinToString(" • "),
                    tipe = KalenderItemType.JADWAL,
                    agenda = null
                )
            }

            val dariAgenda = agendaList.map {
                KalenderItemUi(
                    id = "agenda-${it.id}",
                    judul = it.judul,
                    waktu = it.waktu.ifBlank { "Agenda" },
                    detail = it.catatan,
                    tipe = KalenderItemType.AGENDA,
                    agenda = it,
                    colorHex = it.colorHex
                )
            }

            (dariJadwal + dariAgenda).sortedBy { it.waktu }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** Nama hari Indonesia untuk hari ini (misal "Senin"). */
    fun hariIni(): String {
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return when (dayOfWeek) {
            Calendar.MONDAY    -> "Senin"
            Calendar.TUESDAY   -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY  -> "Kamis"
            Calendar.FRIDAY    -> "Jumat"
            Calendar.SATURDAY  -> "Sabtu"
            else               -> "Minggu"
        }
    }

    fun setFilterHari(hari: String?) {
        _filterHari.value = hari
    }

    fun setSelectedDate(tanggalMillis: Long) {
        _selectedDate.value = startOfDayMillis(tanggalMillis)
    }

    fun nextMonth() {
        _displayedMonth.value = shiftMonth(_displayedMonth.value, 1)
    }

    fun previousMonth() {
        _displayedMonth.value = shiftMonth(_displayedMonth.value, -1)
    }

    fun goToToday() {
        val today = startOfDayMillis(System.currentTimeMillis())
        _selectedDate.value = today
        _displayedMonth.value = startOfMonthMillis(today)
    }

    fun tambahAgendaCustom(tanggalMillis: Long, judul: String, waktu: String, catatan: String, colorHex: String) {
        viewModelScope.launch {
            repository.insertAgenda(
                AgendaEntity(
                    tanggal = dateFormatter.format(Date(tanggalMillis)),
                    judul = judul,
                    waktu = waktu,
                    catatan = catatan,
                    colorHex = colorHex
                )
            )
        }
    }

    fun tambahAgendaRentang(
        mulaiMillis: Long,
        selesaiMillis: Long,
        judul: String,
        waktu: String,
        catatan: String,
        colorHex: String
    ) {
        viewModelScope.launch {
            val start = startOfDayMillis(minOf(mulaiMillis, selesaiMillis))
            val end = startOfDayMillis(maxOf(mulaiMillis, selesaiMillis))

            var cursor = start
            while (cursor <= end) {
                repository.insertAgenda(
                    AgendaEntity(
                        tanggal = dateFormatter.format(Date(cursor)),
                        judul = judul,
                        waktu = waktu,
                        catatan = catatan,
                        colorHex = colorHex
                    )
                )
                cursor += TimeUnit.DAYS.toMillis(1)
            }
        }
    }

    fun hapusAgenda(agenda: AgendaEntity) {
        viewModelScope.launch {
            repository.deleteAgenda(agenda)
        }
    }

    fun tambahJadwal(nama: String, hari: String, mulai: String, selesai: String, ruang: String, dosen: String) {
        viewModelScope.launch {
            val jadwalBaru = JadwalEntity(
                namaMatkul  = nama,
                hari        = hari,
                waktuMulai  = mulai,
                waktuSelesai = selesai,
                ruangan     = ruang,
                namaDosen   = dosen
            )
            val newId = repository.insertJadwal(jadwalBaru).toInt()
            ReminderScheduler.schedule(getApplication(), jadwalBaru.copy(id = newId))
        }
    }

    fun updateJadwal(id: Int, nama: String, hari: String, mulai: String, selesai: String, ruang: String, dosen: String) {
        viewModelScope.launch {
            ReminderScheduler.cancel(getApplication(), id)
            val jadwalUpdate = JadwalEntity(
                id           = id,
                namaMatkul   = nama,
                hari         = hari,
                waktuMulai   = mulai,
                waktuSelesai = selesai,
                ruangan      = ruang,
                namaDosen    = dosen
            )
            repository.updateJadwal(jadwalUpdate)
            ReminderScheduler.schedule(getApplication(), jadwalUpdate)
        }
    }

    fun hapusJadwal(jadwal: JadwalEntity) {
        viewModelScope.launch {
            ReminderScheduler.cancel(getApplication(), jadwal.id)
            repository.deleteJadwal(jadwal)
        }
    }

    private fun toNamaHari(timeMillis: Long): String {
        val dayOfWeek = Calendar.getInstance().apply { timeInMillis = timeMillis }.get(Calendar.DAY_OF_WEEK)
        return when (dayOfWeek) {
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            else -> "Minggu"
        }
    }

    private fun startOfDayMillis(timeMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun startOfMonthMillis(timeMillis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun shiftMonth(monthStartMillis: Long, offset: Int): Long {
        return Calendar.getInstance().apply {
            timeInMillis = monthStartMillis
            add(Calendar.MONTH, offset)
            set(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis
    }

    private fun buildMonthGrid(monthStartMillis: Long): List<Long?> {
        val cal = Calendar.getInstance().apply { timeInMillis = monthStartMillis }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Senin=1..Minggu=7 untuk kebutuhan tampilan Indonesia.
        val firstDayShift = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }

        val grid = MutableList<Long?>(42) { null }
        for (day in 1..daysInMonth) {
            val date = Calendar.getInstance().apply {
                timeInMillis = monthStartMillis
                set(Calendar.DAY_OF_MONTH, day)
            }.timeInMillis
            grid[firstDayShift + day - 1] = startOfDayMillis(date)
        }
        return grid
    }

    private fun parseYmdToMillis(ymd: String): Long? {
        return try {
            dateFormatter.parse(ymd)?.let { startOfDayMillis(it.time) }
        } catch (_: Exception) {
            null
        }
    }

}

enum class KalenderItemType { JADWAL, AGENDA }

data class KalenderItemUi(
    val id: String,
    val judul: String,
    val waktu: String,
    val detail: String,
    val tipe: KalenderItemType,
    val agenda: AgendaEntity?,
    val colorHex: String? = null
)

