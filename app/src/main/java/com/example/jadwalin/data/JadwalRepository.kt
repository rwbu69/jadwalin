package com.example.jadwalin.data

import com.example.jadwalin.data.local.JadwalDao
import com.example.jadwalin.data.local.JadwalEntity
import com.example.jadwalin.data.local.AgendaDao
import com.example.jadwalin.data.local.AgendaEntity
import kotlinx.coroutines.flow.Flow

class JadwalRepository(
    private val jadwalDao: JadwalDao,
    private val agendaDao: AgendaDao
) {

    fun getAllJadwalStream(): Flow<List<JadwalEntity>> = jadwalDao.getAllJadwal()

    fun getJadwalByIdStream(id: Int): Flow<JadwalEntity?> = jadwalDao.getJadwalById(id)

    suspend fun insertJadwal(jadwal: JadwalEntity): Long {
        return jadwalDao.insertJadwal(jadwal)
    }

    suspend fun deleteJadwal(jadwal: JadwalEntity) {
        jadwalDao.deleteJadwal(jadwal)
    }

    suspend fun updateJadwal(jadwal: JadwalEntity) {
        jadwalDao.updateJadwal(jadwal)
    }

    suspend fun getAllJadwalOnce(): List<JadwalEntity> = jadwalDao.getAllJadwalOnce()

    fun getAllAgendaStream(): Flow<List<AgendaEntity>> = agendaDao.getAllAgenda()


    fun getAgendaByTanggalStream(tanggal: String): Flow<List<AgendaEntity>> =
        agendaDao.getAgendaByTanggal(tanggal)

    suspend fun insertAgenda(agenda: AgendaEntity): Long = agendaDao.insertAgenda(agenda)

    suspend fun deleteAgenda(agenda: AgendaEntity) {
        agendaDao.deleteAgenda(agenda)
    }
}
