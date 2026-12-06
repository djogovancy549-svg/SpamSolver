package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ComplaintViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(viewModel: ComplaintViewModel) {
    BackHandler { viewModel.navigateTo("home") }

    var searchId by remember { mutableStateOf("") }
    var searched by remember { mutableStateOf(false) }
    val result = viewModel.trackingResult

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lacak Status Pengaduan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo("home") }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = { AppBottomBar(viewModel) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ScreenHeroHeader(
                    eyebrow = "Transparansi Layanan Publik",
                    title = "Lacak Pengaduan & SR",
                    subtitle = "Pantau tindak lanjut laporan Anda secara real-time.",
                    icon = Icons.Default.TrackChanges,
                    gradientColors = listOf(Color(0xFF4338CA), Color(0xFF6366F1), Color(0xFF38BDF8))
                )

                // Search Bar with Properly Aligned Action Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchId,
                        onValueChange = { searchId = it },
                        label = { Text("Nomor Tracking") },
                        placeholder = { Text("Contoh: SPAM-2026-001") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF4338CA)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_search_tracking"),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Button(
                        onClick = {
                            if (searchId.isNotBlank()) {
                                searched = true
                                viewModel.trackComplaintByNumber(searchId.trim())
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4338CA)),
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .height(54.dp)
                            .testTag("btn_search_tracking")
                    ) {
                        Text("Cari", fontWeight = FontWeight.Bold)
                    }
                }

                // Result Display with Aligned Status Progress Timeline
                if (searched) {
                    if (result != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("NOMOR TRACKING", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(result.trackingId, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color(0xFF4338CA))
                                    }
                                    Surface(
                                        color = when (result.status) {
                                            "Selesai" -> Color(0xFFD1FAE5)
                                            "Diproses" -> Color(0xFFDBEAFE)
                                            else -> Color(0xFFFEF3C7)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = result.status,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (result.status) {
                                                "Selesai" -> Color(0xFF065F46)
                                                "Diproses" -> Color(0xFF1E40AF)
                                                else -> Color(0xFF92400E)
                                            }
                                        )
                                    }
                                }

                                StatusTimeline(status = result.status)

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                InfoRow(label = "Kategori Masalah", value = result.category, icon = Icons.Default.Category, iconColor = Color(0xFFE11D48))
                                InfoRow(label = "Nama Pelapor", value = result.citizenName, icon = Icons.Default.Person, iconColor = Color(0xFF2563EB))
                                InfoRow(label = "Lokasi Kejadian", value = result.location, icon = Icons.Default.LocationOn, iconColor = Color(0xFF10B981))
                                InfoRow(label = "Detail Uraian", value = result.description, icon = Icons.Default.Description, iconColor = Color(0xFFD97706))

                                if (result.adminNote.isNotBlank()) {
                                    Surface(
                                        color = Color(0xFFEFF6FF),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color(0xFF2563EB))
                                            Column {
                                                Text("Catatan Tindak Lanjut Petugas:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1E40AF))
                                                Text(result.adminNote, fontSize = 13.sp, color = Color(0xFF1E3A8A))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE4E6)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFE11D48))
                                Text(
                                    text = "Pengaduan dengan nomor '$searchId' tidak ditemukan di database.",
                                    color = Color(0xFF9F1239),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Quick List of Recent Complaints
                Text(
                    "Pengaduan Terbaru di Nagekeo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                val demoList = listOf(
                    Triple("SPAM-2026-001", "Kebocoran Pipa - Jl. Soekarno-Hatta", "Diproses"),
                    Triple("SPAM-2026-002", "Air Keruh - Kelurahan Danga", "Selesai"),
                    Triple("SPAM-2026-003", "Air Macet - Desa Aeramo", "Menunggu")
                )
                demoList.forEach { (tid, cat, st) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                searchId = tid
                                viewModel.trackComplaintByNumber(tid)
                                searched = true
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (st) {
                                                "Selesai" -> Color(0xFFD1FAE5)
                                                "Diproses" -> Color(0xFFDBEAFE)
                                                else -> Color(0xFFFEF3C7)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        when (st) {
                                            "Selesai" -> Icons.Default.Check
                                            "Diproses" -> Icons.Default.Sync
                                            else -> Icons.Default.HourglassEmpty
                                        },
                                        contentDescription = null,
                                        tint = when (st) {
                                            "Selesai" -> Color(0xFF065F46)
                                            "Diproses" -> Color(0xFF1E40AF)
                                            else -> Color(0xFF92400E)
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(tid, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(cat, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Surface(
                                color = when (st) {
                                    "Selesai" -> Color(0xFFD1FAE5)
                                    "Diproses" -> Color(0xFFDBEAFE)
                                    else -> Color(0xFFFEF3C7)
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = st,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (st) {
                                        "Selesai" -> Color(0xFF065F46)
                                        "Diproses" -> Color(0xFF1E40AF)
                                        else -> Color(0xFF92400E)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusTimeline(status: String) {
    val currentStep = when (status) {
        "Selesai" -> 3
        "Diproses" -> 2
        else -> 1
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Row 1: Circles and centered connector lines
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimelineCircle(step = 1, isCompleted = currentStep >= 1, color = Color(0xFFD97706))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .background(if (currentStep >= 2) Color(0xFF2563EB) else Color.LightGray.copy(alpha = 0.5f))
            )
            TimelineCircle(step = 2, isCompleted = currentStep >= 2, color = Color(0xFF2563EB))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .background(if (currentStep >= 3) Color(0xFF10B981) else Color.LightGray.copy(alpha = 0.5f))
            )
            TimelineCircle(step = 3, isCompleted = currentStep >= 3, color = Color(0xFF10B981))
        }

        // Row 2: Step labels aligned cleanly underneath
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Diterima",
                fontSize = 11.sp,
                fontWeight = if (currentStep >= 1) FontWeight.Bold else FontWeight.Medium,
                color = if (currentStep >= 1) Color(0xFFD97706) else Color.Gray,
                textAlign = TextAlign.Start,
                modifier = Modifier.width(64.dp)
            )
            Text(
                text = "Diproses",
                fontSize = 11.sp,
                fontWeight = if (currentStep >= 2) FontWeight.Bold else FontWeight.Medium,
                color = if (currentStep >= 2) Color(0xFF2563EB) else Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp)
            )
            Text(
                text = "Selesai",
                fontSize = 11.sp,
                fontWeight = if (currentStep >= 3) FontWeight.Bold else FontWeight.Medium,
                color = if (currentStep >= 3) Color(0xFF10B981) else Color.Gray,
                textAlign = TextAlign.End,
                modifier = Modifier.width(64.dp)
            )
        }
    }
}

@Composable
private fun TimelineCircle(step: Int, isCompleted: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(if (isCompleted) color else Color.LightGray.copy(alpha = 0.4f)),
        contentAlignment = Alignment.Center
    ) {
        if (isCompleted) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        } else {
            Text("$step", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(iconColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
        }
        Column {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
