package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ComplaintViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifyPinScreen(viewModel: ComplaintViewModel) {
    BackHandler { viewModel.navigateTo("home") }

    var email by remember { mutableStateOf(viewModel.currentCitizenEmail.ifBlank { viewModel.userProfile.email }) }
    var pin by remember { mutableStateOf(viewModel.lastGeneratedPin) }
    var pinVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Autentikasi PIN Warga", fontWeight = FontWeight.Bold) },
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
                ScreenHeroHeader(
                    eyebrow = "Sistem Akses Pengaduan Aman",
                    title = "Verifikasi PIN Sekali Pakai",
                    subtitle = "Masukkan 6 digit PIN untuk membuka formulir pelaporan.",
                    icon = Icons.Default.Lock,
                    gradientColors = listOf(Color(0xFF6D28D9), Color(0xFF7C3AED), Color(0xFFA855F7))
                )

                if (viewModel.lastGeneratedPin.isNotBlank()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE9FE)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color(0xFF7C3AED))
                            Column {
                                Text("PIN Otomatis Terdeteksi", fontSize = 11.sp, color = Color(0xFF6D28D9), fontWeight = FontWeight.Bold)
                                Text("Kode: ${viewModel.lastGeneratedPin}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF5B21B6))
                            }
                        }
                    }
                }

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

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Alamat Email Warga") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF7C3AED)) },
                    modifier = Modifier.fillMaxWidth().testTag("input_verify_email"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it },
                    label = { Text("PIN 6 Digit") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF7C3AED)) },
                    trailingIcon = {
                        IconButton(onClick = { pinVisible = !pinVisible }) {
                            Icon(
                                imageVector = if (pinVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (pinVisible) "Sembunyikan PIN" else "Tampilkan PIN"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("input_verify_pin"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        viewModel.verifyPin(email, pin) { res ->
                            isLoading = false
                            res.onSuccess {
                                viewModel.navigateTo("citizen_form")
                            }.onFailure { err ->
                                errorMessage = err.message
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("btn_verify_pin"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Icon(Icons.Default.LockOpen, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text("Verifikasi PIN & Lanjut", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(
                    onClick = { viewModel.navigateTo("register_pin") },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Belum punya PIN? Daftar & Minta PIN di sini", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
