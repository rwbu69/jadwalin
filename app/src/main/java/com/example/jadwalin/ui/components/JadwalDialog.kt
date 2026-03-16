package com.example.jadwalin.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.example.jadwalin.data.local.JadwalEntity

@Composable
fun JadwalDialog(
    selectedJadwal: JadwalEntity?,
    onDismiss: () -> Unit,
    onSimpan: (String, String, String, String, String, String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        FormJadwal(
            jadwal = selectedJadwal,
            onSimpanClick = onSimpan,
            onBatalClick = onDismiss
        )
    }
}
