package com.example.jadwalin.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AgendaDao {

    @Query("SELECT * FROM agenda")
    fun getAllAgenda(): Flow<List<AgendaEntity>>

    @Query("SELECT * FROM agenda WHERE tanggal = :tanggal ORDER BY waktu ASC, id ASC")
    fun getAgendaByTanggal(tanggal: String): Flow<List<AgendaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgenda(agenda: AgendaEntity): Long

    @Delete
    suspend fun deleteAgenda(agenda: AgendaEntity)
}

