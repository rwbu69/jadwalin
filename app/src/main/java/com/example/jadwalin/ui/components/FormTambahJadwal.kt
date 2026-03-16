package com.example.jadwalin.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jadwalin.data.local.JadwalEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormJadwal(
    jadwal: JadwalEntity? = null,
    onSimpanClick: (String, String, String, String, String, String) -> Unit,
    onBatalClick: () -> Unit
) {
    var namaMatkul by remember { mutableStateOf(jadwal?.namaMatkul ?: "") }
    var hari by remember { mutableStateOf(jadwal?.hari ?: "") }
    var waktuMulai by remember { mutableStateOf(jadwal?.waktuMulai ?: "") }
    var waktuSelesai by remember { mutableStateOf(jadwal?.waktuSelesai ?: "") }
    var ruangan by remember { mutableStateOf(jadwal?.ruangan ?: "") }
    var namaDosen by remember { mutableStateOf(jadwal?.namaDosen ?: "") }

    var expandedHari by remember { mutableStateOf(false) }
    val daftarHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

    var activeTimePicker by remember { mutableStateOf<String?>(null) }
    val timePickerState = rememberTimePickerState(
        initialHour = if (waktuMulai.contains(":")) waktuMulai.split(":")[0].toInt() else 8,
        initialMinute = if (waktuMulai.contains(":")) waktuMulai.split(":")[1].toInt() else 0,
        is24Hour = true
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = if (jadwal == null) "Tambah Jadwal Baru" else "Edit Jadwal",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = namaMatkul,
                onValueChange = { namaMatkul = it },
                label = { Text("Nama Mata Kuliah") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            ExposedDropdownMenuBox(
                expanded = expandedHari,
                onExpandedChange = { expandedHari = !expandedHari },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                OutlinedTextField(
                    value = hari,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Hari") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedHari) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedHari,
                    onDismissRequest = { expandedHari = false }
                ) {
                    daftarHari.forEach { itemHari ->
                        DropdownMenuItem(
                            text = { Text(itemHari) },
                            onClick = {
                                hari = itemHari
                                expandedHari = false
                            }
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Box(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                    OutlinedTextField(
                        value = waktuMulai,
                        onValueChange = { },
                        label = { Text("Mulai") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { activeTimePicker = "mulai" }
                    )
                }

                Box(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                    OutlinedTextField(
                        value = waktuSelesai,
                        onValueChange = { },
                        label = { Text("Selesai") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { activeTimePicker = "selesai" }
                    )
                }
            }

            OutlinedTextField(
                value = ruangan,
                onValueChange = { ruangan = it },
                label = { Text("Ruangan") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = namaDosen,
                onValueChange = { namaDosen = it },
                label = { Text("Nama Dosen (opsional)") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onBatalClick,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("Batal")
                }
                Button(
                    onClick = { onSimpanClick(namaMatkul, hari, waktuMulai, waktuSelesai, ruangan, namaDosen) },
                    enabled = namaMatkul.isNotBlank() && hari.isNotBlank() &&
                            waktuMulai.isNotBlank() && waktuSelesai.isNotBlank() &&
                            ruangan.isNotBlank()
                ) {
                    Text("Simpan")
                }
            }
        }
    }

    if (activeTimePicker != null) {
        AlertDialog(
            onDismissRequest = { activeTimePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val jamStr = timePickerState.hour.toString().padStart(2, '0')
                        val menitStr = timePickerState.minute.toString().padStart(2, '0')
                        val formattedTime = "$jamStr:$menitStr"

                        if (activeTimePicker == "mulai") {
                            waktuMulai = formattedTime
                        } else if (activeTimePicker == "selesai") {
                            waktuSelesai = formattedTime
                        }

                        activeTimePicker = null
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { activeTimePicker = null }) { Text("Batal") }
            },
            title = {
                Text(if (activeTimePicker == "mulai") "Atur Jam Mulai" else "Atur Jam Selesai")
            },
            text = { TimeInput(state = timePickerState) }
        )
    }
}
