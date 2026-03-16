package com.example.jadwalin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.jadwalin.ui.viewmodel.KalenderItemType
import com.example.jadwalin.ui.viewmodel.KalenderItemUi
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun KalenderSection(
    monthLabel: String,
    monthGridDates: List<Long?>,
    selectedDate: Long,
    todayMillis: Long,
    agendaColorByDate: Map<Long, String>,
    itemsForDate: List<KalenderItemUi>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToday: () -> Unit,
    onDateSelected: (Long) -> Unit,
    onDeleteAgenda: (KalenderItemUi) -> Unit,
    modifier: Modifier = Modifier
) {
    val headerFmt = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID"))
    val weekdays = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = monthLabel.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilterChip(
                        selected = selectedDate == todayMillis,
                        onClick = onGoToday,
                        label = { Text("Hari ini") }
                    )
                }
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekdays.forEach { day ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                userScrollEnabled = false
            ) {
                items(monthGridDates) { date ->
                    val dayNumber = date?.let { Calendar.getInstance().apply { timeInMillis = it }.get(Calendar.DAY_OF_MONTH) }
                    val isSelected = date != null && date == selectedDate
                    val isToday = date != null && date == todayMillis
                    val markerColor = date?.let { agendaColorByDate[it] }?.let(::parseColor)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (date == null) MaterialTheme.colorScheme.surface.copy(alpha = 0.25f)
                                else if (isSelected) (markerColor ?: MaterialTheme.colorScheme.primaryContainer)
                                else if (isToday) (markerColor ?: MaterialTheme.colorScheme.primaryContainer).copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            )
                            .clickable(enabled = date != null) { onDateSelected(date!!) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dayNumber?.toString() ?: "",
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )

                        if (markerColor != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 4.dp)
                                    .size(6.dp)
                                    .background(markerColor, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = headerFmt.format(Date(selectedDate)).replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (itemsForDate.isEmpty()) {
            item {
                Text(
                    text = "Belum ada jadwal atau agenda di tanggal ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        } else {
            val rutinItems = itemsForDate.filter { it.tipe == KalenderItemType.JADWAL }
            val agendaItems = itemsForDate.filter { it.tipe == KalenderItemType.AGENDA }

            if (rutinItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Jadwal Rutin",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                items(rutinItems, key = { it.id }) { item ->
                    KalenderItemCard(item = item, onDeleteAgenda = onDeleteAgenda)
                }
            }

            if (agendaItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Agenda Custom",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                items(agendaItems, key = { it.id }) { item ->
                    KalenderItemCard(item = item, onDeleteAgenda = onDeleteAgenda)
                }
            }
        }
    }
}

@Composable
private fun KalenderItemCard(
    item: KalenderItemUi,
    onDeleteAgenda: (KalenderItemUi) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.judul, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    item.waktu,
                    style = MaterialTheme.typography.bodySmall,
                    color = item.colorHex?.let(::parseColor) ?: MaterialTheme.colorScheme.primary
                )
                if (item.detail.isNotBlank()) {
                    Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (item.tipe == KalenderItemType.AGENDA) {
                IconButton(onClick = { onDeleteAgenda(item) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus agenda", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

private fun parseColor(hex: String): Color =
    try { Color(android.graphics.Color.parseColor(hex)) }
    catch (_: IllegalArgumentException) { Color(0xFFB98068) }



