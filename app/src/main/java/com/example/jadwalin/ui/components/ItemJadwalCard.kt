package com.example.jadwalin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jadwalin.data.local.JadwalEntity
import com.example.jadwalin.ui.theme.JadwalinTheme

@Composable
fun ItemJadwalCard(
    jadwal: JadwalEntity,
    isHariIni: Boolean = false,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isHariIni) 3.dp else 1.dp
        ),
        border = if (isHariIni)
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        else
            BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 6.dp)
        ) {
            // ── Baris atas: badge "Hari Ini" + tombol aksi ─────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isHariIni) {
                    Text(
                        text = "HARI INI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Spacer(modifier = Modifier)
                }

                Row {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.75f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // ── Baris tengah: info kiri + waktu kanan ──────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Kiri: nama matkul, dosen, ruangan
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = jadwal.namaMatkul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (jadwal.namaDosen.isNotBlank()) {
                        InfoRow(
                            icon = { Icon(Icons.Default.Person, null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)) },
                            text = jadwal.namaDosen
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                    }

                    InfoRow(
                        icon = { Icon(Icons.Default.LocationOn, null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)) },
                        text = jadwal.ruangan
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    InfoRow(
                        icon = { Icon(Icons.Default.DateRange, null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)) },
                        text = jadwal.hari
                    )
                }

                // Kanan: blok waktu
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(start = 16.dp, end = 4.dp)
                ) {
                    Text(
                        text = jadwal.waktuMulai,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.sp
                    )
                    // Garis pemisah waktu
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(1.5.dp)
                            .background(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(1.dp)
                            )
                    )
                    Text(
                        text = jadwal.waktuSelesai,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: @Composable () -> Unit,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon()
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF8F0)
@Composable
private fun PreviewCard() {
    JadwalinTheme {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            ItemJadwalCard(
                jadwal = JadwalEntity(
                    namaMatkul   = "Pemrograman Web Lanjut",
                    hari         = "Senin",
                    waktuMulai   = "08:00",
                    waktuSelesai = "10:30",
                    ruangan      = "Lab Komputer A",
                    namaDosen    = "Dr. Budi Santoso, M.Kom"
                ),
                isHariIni = true,
                onEditClick = {},
                onDeleteClick = {}
            )
            ItemJadwalCard(
                jadwal = JadwalEntity(
                    namaMatkul   = "Basis Data",
                    hari         = "Rabu",
                    waktuMulai   = "13:00",
                    waktuSelesai = "15:30",
                    ruangan      = "Ruang 301"
                ),
                onEditClick = {},
                onDeleteClick = {}
            )
        }
    }
}
