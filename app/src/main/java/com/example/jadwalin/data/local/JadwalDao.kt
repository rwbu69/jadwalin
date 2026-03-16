package com.example.jadwalin.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JadwalDao {
    @Query("SELECT * FROM jadwal ORDER BY id DESC")
    fun getAllJadwal(): Flow<List<JadwalEntity>>

    @Query("SELECT * FROM jadwal WHERE id = :id")
    fun getJadwalById(id: Int): Flow<JadwalEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJadwal(jadwal: JadwalEntity): Long  // kembalikan ID baru

    @Update
    suspend fun updateJadwal(jadwal: JadwalEntity)

    @Delete
    suspend fun deleteJadwal(jadwal: JadwalEntity)

    @Query("DELETE FROM jadwal WHERE id = :id")
    suspend fun deleteById(id: Int)

    /** Satu kali query (bukan Flow) untuk keperluan reschedule setelah reboot. */
    @Query("SELECT * FROM jadwal")
    suspend fun getAllJadwalOnce(): List<JadwalEntity>
}
