package com.example.jadwalin.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jadwal")
data class JadwalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Biar Room yang ngatur ID-nya secara otomatis
    val namaMatkul: String,
    val hari: String,
    val waktuMulai: String,
    val waktuSelesai: String,
    val ruangan: String,
    @ColumnInfo(name = "namaDosen", defaultValue = "")
    val namaDosen: String = ""
)