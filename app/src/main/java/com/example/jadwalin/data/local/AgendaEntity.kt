package com.example.jadwalin.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agenda")
data class AgendaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val tanggal: String, // Format: yyyy-MM-dd
    val judul: String,
    val waktu: String = "",
    val catatan: String = "",
    val colorHex: String = "#B98068"
)

