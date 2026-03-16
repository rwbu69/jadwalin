package com.example.jadwalin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AgendaInputMode { SINGLE_DATE, MULTI_DATE }

@Composable
fun AgendaDialog(
    selectedDateMillis: Long,
    onDismiss: () -> Unit,
    onSimpan: (
        mode: AgendaInputMode,
        startDateText: String,
        endDateText: String,
        judul: String,
        waktu: String,
        catatan: String,
        colorHex: String
    ) -> Unit
) {
    val ymd = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val colorOptions = remember {
        listOf(
            AgendaColorOption("#B98068", "Mocha"),
            AgendaColorOption("#8F6B52", "Cocoa"),
            AgendaColorOption("#A9745B", "Terra"),
            AgendaColorOption("#7A5A4A", "Espresso")
        )
    }

    var judul by remember { mutableStateOf("") }
    var waktu by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(AgendaInputMode.SINGLE_DATE) }
    var startDateText by remember(selectedDateMillis) { mutableStateOf(ymd.format(Date(selectedDateMillis))) }
    var endDateText by remember(selectedDateMillis) { mutableStateOf(ymd.format(Date(selectedDateMillis))) }
    var selectedColorHex by remember { mutableStateOf("#B98068") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Agenda") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Pilih mode input tanggal")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mode == AgendaInputMode.SINGLE_DATE,
                        onClick = { mode = AgendaInputMode.SINGLE_DATE },
                        label = { Text("1 tanggal") }
                    )
                    FilterChip(
                        selected = mode == AgendaInputMode.MULTI_DATE,
                        onClick = { mode = AgendaInputMode.MULTI_DATE },
                        label = { Text("Multi tanggal") }
                    )
                }

                OutlinedTextField(
                    value = startDateText,
                    onValueChange = { startDateText = it },
                    label = { Text(if (mode == AgendaInputMode.SINGLE_DATE) "Tanggal (yyyy-MM-dd)" else "Tanggal mulai (yyyy-MM-dd)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (mode == AgendaInputMode.MULTI_DATE) {
                    OutlinedTextField(
                        value = endDateText,
                        onValueChange = { endDateText = it },
                        label = { Text("Tanggal selesai (yyyy-MM-dd)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul agenda") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = waktu,
                    onValueChange = { waktu = it },
                    label = { Text("Waktu (opsional, contoh 09:00)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Warna penanda kalender",
                    style = MaterialTheme.typography.bodySmall
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(colorOptions, key = { it.hex }) { option ->
                        FilterChip(
                            selected = selectedColorHex == option.hex,
                            onClick = { selectedColorHex = option.hex },
                            label = { Text(option.label) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(parseColor(option.hex))
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = parseColor(option.hex).copy(alpha = 0.18f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            val isDateValid = try {
                ymd.isLenient = false
                ymd.parse(startDateText)
                if (mode == AgendaInputMode.MULTI_DATE) ymd.parse(endDateText)
                true
            } catch (_: Exception) {
                false
            }

            Button(
                onClick = {
                    onSimpan(
                        mode,
                        startDateText.trim(),
                        if (mode == AgendaInputMode.MULTI_DATE) endDateText.trim() else startDateText.trim(),
                        judul.trim(),
                        waktu.trim(),
                        catatan.trim(),
                        selectedColorHex
                    )
                },
                enabled = judul.isNotBlank() && isDateValid
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
        modifier = Modifier.padding(4.dp)
    )
}

private data class AgendaColorOption(val hex: String, val label: String)

private fun parseColor(hex: String): Color =
    try { Color(android.graphics.Color.parseColor(hex)) }
    catch (_: IllegalArgumentException) { Color(0xFFB98068) }



