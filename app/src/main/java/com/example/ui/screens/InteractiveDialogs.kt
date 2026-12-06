package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ComplaintViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BillingSimulationDialog(onDismiss: () -> Unit) {
    var usageText by remember { mutableStateOf("15") }
    val usage = usageText.toDoubleOrNull() ?: 0.0

    val block1 = (usage.coerceAtMost(10.0)) * 2500
    val block2 = ((usage - 10.0).coerceIn(0.0, 10.0)) * 3500
    val block3 = ((usage - 20.0).coerceAtLeast(0.0)) * 5000
    val adminFee = 5000.0
    val meterFee = 7500.0
    val total = block1 + block2 + block3 + adminFee + meterFee

    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Simulasi Tagihan Air", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Hitung perkiraan tagihan air bulanan berdasarkan pemakaian meter kubik (m³):",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = usageText,
                    onValueChange = { usageText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Pemakaian Air (m³)") },
                    trailingIcon = { Text("m³", modifier = Modifier.padding(end = 12.dp), fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Rincian Tarif:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Blok 1 (0 - 10 m³)", fontSize = 12.sp)
                            Text(rupiahFormat.format(block1), fontSize = 12.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Blok 2 (11 - 20 m³)", fontSize = 12.sp)
                            Text(rupiahFormat.format(block2), fontSize = 12.sp)
                        }
                        if (block3 > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Blok 3 (> 20 m³)", fontSize = 12.sp)
                                Text(rupiahFormat.format(block3), fontSize = 12.sp)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Biaya Pemeliharaan Meter", fontSize = 12.sp)
                            Text(rupiahFormat.format(meterFee), fontSize = 12.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Biaya Administrasi", fontSize = 12.sp)
                            Text(rupiahFormat.format(adminFee), fontSize = 12.sp)
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Estimasi:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(rupiahFormat.format(total), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
fun WaterScheduleDialog(viewModel: ComplaintViewModel, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.WaterDamage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Jadwal & Status Distribusi Air", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Status tekanan dan aliran air pipa dinas BLUD SPAM Nagekeo hari ini:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                viewModel.areaWaterStatuses.forEach { area ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = area.areaName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Surface(
                                    color = when {
                                        area.status.contains("Normal") -> Color(0xFFD1FAE5)
                                        area.status.contains("Tekanan") -> Color(0xFFFEF3C7)
                                        else -> Color(0xFFFEE2E2)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = area.status,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            area.status.contains("Normal") -> Color(0xFF065F46)
                                            area.status.contains("Tekanan") -> Color(0xFF92400E)
                                            else -> Color(0xFF991B1B)
                                        }
                                    )
                                }
                            }
                            Text("Tekanan: ${area.pressure}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("Keterangan: ${area.scheduleNote}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
fun EmergencyCallDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color(0xFFE11D48))
                Text("Call Center & Siaga 24 Jam", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Hubungi petugas teknik lapangan jika terjadi pipa bocor darurat atau air mati total:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Hotline Kantor BLUD SPAM", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("(0386) 21190 / 0812-3456-7890", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF10B981))
                            Column {
                                Text("WhatsApp Pengaduan Cepat", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("+62 821-4455-6677 (Online 24 Jam)", fontSize = 12.sp, color = Color(0xFF047857))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
fun TopUpQuotaDialog(viewModel: ComplaintViewModel, onDismiss: () -> Unit) {
    var message by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AddCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Ajukan Tambah Kuota", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Setiap user memiliki kuota pengaduan masing-masing. Jika kuota pengaduan Anda telah habis, tekan tombol di bawah untuk mengajukan penambahan kuota kepada Admin BLUD SPAM.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (message != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = message!!,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isLoading = true
                    viewModel.requestQuotaTopUp { res ->
                        isLoading = false
                        res.onSuccess { msg ->
                            message = msg
                        }.onFailure { err ->
                            message = err.message
                        }
                    }
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                } else {
                    Text("Kirim Permohonan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
