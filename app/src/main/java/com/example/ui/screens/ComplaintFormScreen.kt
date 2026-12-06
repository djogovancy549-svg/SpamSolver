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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ComplaintViewModel

data class CategoryOption(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val containerColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintFormScreen(viewModel: ComplaintViewModel) {
    BackHandler { viewModel.navigateTo("home") }

    val categoryOptions = listOf(
        CategoryOption("Kebocoran Pipa", Icons.Default.WaterDamage, Color(0xFFE11D48), Color(0xFFFFE4E6)),
        CategoryOption("Air Macet / Mati", Icons.Default.Block, Color(0xFFEA580C), Color(0xFFFFEDD5)),
        CategoryOption("Air Keruh / Kotor", Icons.Default.Opacity, Color(0xFFD97706), Color(0xFFFEF3C7)),
        CategoryOption("Meteran Rusak", Icons.Default.Speed, Color(0xFF7C3AED), Color(0xFFEDE9FE)),
        CategoryOption("Tagihan / Pelayanan", Icons.Default.ReceiptLong, Color(0xFF2563EB), Color(0xFFDBEAFE))
    )

    var selectedCategory by remember { mutableStateOf(categoryOptions[0].name) }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(viewModel.userProfile.phone) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successTrackingId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Formulir Pengaduan Warga", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo("home") }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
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
                if (successTrackingId != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                            }
                            Text("Pengaduan Berhasil Terkirim!", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = Color(0xFF065F46))
                            Text(
                                "Laporan telah tersimpan di Sheet Admin BLUD SPAM. Tim teknis segera menindaklanjuti lokasi Anda.",
                                fontSize = 13.sp,
                                color = Color(0xFF047857),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                shadowElevation = 2.dp
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("NOMOR TRACKING LAPORAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                    Text(
                                        text = successTrackingId!!,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF0F766E)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    viewModel.logoutCitizen()
                                    viewModel.navigateTo("tracking")
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Pantau Status Laporan", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    val reporterName = viewModel.currentCitizenName.ifBlank { viewModel.userProfile.name }
                    val reporterEmail = viewModel.currentCitizenEmail.ifBlank { viewModel.userProfile.email }

                    ScreenHeroHeader(
                        eyebrow = "Sistem Pengaduan Gangguan Air",
                        title = "Laporkan Keluhan Anda",
                        subtitle = "Pelapor: $reporterName ($reporterEmail)",
                        icon = Icons.Default.WaterDrop,
                        gradientColors = listOf(Color(0xFF0F766E), Color(0xFF2563EB))
                    )

                    if (errorMessage != null) {
                        Surface(
                            color = Color(0xFFFFE4E6),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFE11D48))
                                Text(text = errorMessage!!, color = Color(0xFF9F1239), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    // Uniform 2-Column Category Selector Grid
                    Text("Pilih Kategori Gangguan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        categoryOptions.chunked(2).forEach { rowList ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowList.forEach { opt ->
                                    val isSelected = selectedCategory == opt.name
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(66.dp)
                                            .clickable { selectedCategory = opt.name },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) opt.containerColor else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) opt.color else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) opt.color else Color.LightGray.copy(alpha = 0.3f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(opt.icon, contentDescription = null, tint = if (isSelected) Color.White else opt.color, modifier = Modifier.size(18.dp))
                                            }
                                            Text(
                                                text = opt.name,
                                                fontSize = 12.sp,
                                                lineHeight = 15.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) opt.color else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (rowList.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Lokasi / Alamat Lengkap Kejadian") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFE11D48)) },
                        modifier = Modifier.fillMaxWidth().testTag("input_comp_location"),
                        placeholder = { Text("Contoh: Jl. Soekarno-Hatta RT 02/RW 01, Mbay") },
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Nomor HP / WhatsApp Aktif") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF10B981)) },
                        modifier = Modifier.fillMaxWidth().testTag("input_comp_phone"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Detail & Uraian Pengaduan") },
                        leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null, tint = Color(0xFF2563EB)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("input_comp_desc"),
                        placeholder = { Text("Deskripsikan kondisi kebocoran, perkiraan waktu kejadian...") },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            viewModel.submitComplaint(selectedCategory, location, description, phone) { res ->
                                isLoading = false
                                res.onSuccess { trackingId ->
                                    successTrackingId = trackingId
                                }.onFailure { err ->
                                    errorMessage = err.message
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("btn_submit_comp"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Kirim Pengaduan Sekarang", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
