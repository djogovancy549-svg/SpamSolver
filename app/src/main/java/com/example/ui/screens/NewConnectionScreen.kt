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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ComplaintViewModel

data class BuildingTypeOption(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val containerColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewConnectionScreen(viewModel: ComplaintViewModel) {
    BackHandler { viewModel.navigateTo("home") }

    var name by remember { mutableStateOf(viewModel.userProfile.name) }
    var phone by remember { mutableStateOf(viewModel.userProfile.phone) }
    var address by remember { mutableStateOf(viewModel.userProfile.address) }

    val buildingTypes = listOf(
        BuildingTypeOption("Rumah Tinggal", Icons.Default.Home, Color(0xFF10B981), Color(0xFFD1FAE5)),
        BuildingTypeOption("Ruko / Toko", Icons.Default.Storefront, Color(0xFF2563EB), Color(0xFFDBEAFE)),
        BuildingTypeOption("Gedung Komersial", Icons.Default.Domain, Color(0xFF7C3AED), Color(0xFFEDE9FE)),
        BuildingTypeOption("Fasilitas Sosial", Icons.Default.Church, Color(0xFFEA580C), Color(0xFFFFEDD5))
    )
    var selectedBuildingType by remember { mutableStateOf(buildingTypes[0].name) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successTrackingId by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Permohonan Sambungan Baru", fontWeight = FontWeight.Bold) },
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
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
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
                                    .background(Color(0xFF2563EB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                            }
                            Text("Permohonan SR Berhasil Dikirim!", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = Color(0xFF1E40AF))
                            Text(
                                "Data permohonan pemasangan meteran baru telah diterima di server BLUD SPAM. Tim teknis akan menjadwalkan survey lokasi.",
                                fontSize = 13.sp,
                                color = Color(0xFF1E3A8A),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                shadowElevation = 2.dp
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("NOMOR REGISTRASI SR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                    Text(
                                        text = successTrackingId!!,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF2563EB)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.navigateTo("home") },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                            ) {
                                Text("Kembali ke Beranda", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    ScreenHeroHeader(
                        eyebrow = "Pemasangan Meteran Air Resmi",
                        title = "Sambungan Rumah Baru (SR)",
                        subtitle = "Survey lokasi cepat & instalasi standar pipa SNI.",
                        icon = Icons.Default.HomeWork,
                        gradientColors = listOf(Color(0xFF2563EB), Color(0xFF0284C7), Color(0xFF38BDF8))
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

                    Text("Pilih Tipe Bangunan / Properti", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        buildingTypes.chunked(2).forEach { rowList ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowList.forEach { opt ->
                                    val isSelected = selectedBuildingType == opt.name
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(66.dp)
                                            .clickable { selectedBuildingType = opt.name },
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
                            }
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Lengkap Pemohon (Sesuai KTP)") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF2563EB)) },
                        modifier = Modifier.fillMaxWidth().testTag("input_sr_name"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Nomor HP / WhatsApp Aktif") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF10B981)) },
                        modifier = Modifier.fillMaxWidth().testTag("input_sr_phone"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Alamat Lengkap Lokasi Pemasangan") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFE11D48)) },
                        modifier = Modifier.fillMaxWidth().testTag("input_sr_address"),
                        placeholder = { Text("Contoh: Jl. Soekarno-Hatta RT 03/RW 02, Mbay") },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            viewModel.submitNewConnection(name, phone, address, selectedBuildingType) { res ->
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
                            .testTag("btn_submit_sr"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Icon(Icons.Default.HomeWork, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text("Kirim Permohonan Sambungan Baru", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
