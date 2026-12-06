package com.example.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.launch

class ComplaintViewModel : ViewModel() {

    var quotaConfig by mutableStateOf(QuotaConfig(totalQuota = 500, usedQuota = 0))
        private set

    var userProfile by mutableStateOf(UserProfile())
        private set

    var banners by mutableStateOf(
        listOf(
            BannerSlide(
                id = 1,
                title = "Pasokan Air Bersih Terjaga 24 Jam",
                subtitle = "Dari Mata Air Alami Pegunungan Nagekeo",
                tag = "Kualitas Prima",
                imageUrl = "https://images.unsplash.com/photo-1548839140-29a749e1bc4e?w=800&auto=format&fit=crop&q=80",
                detail = "BLUD SPAM Nagekeo mengalirkan air pegunungan yang jernih, higienis, dan terdistribusi ke seluruh rumah warga secara stabil."
            ),
            BannerSlide(
                id = 2,
                title = "Pemeliharaan Rutin Jaringan Distribusi",
                subtitle = "Optimalisasi Pipa Transmisi Utama",
                tag = "Teknik Lapangan",
                imageUrl = "https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=800&auto=format&fit=crop&q=80",
                detail = "Petugas teknik sigap melakukan pencucian pipa berkala untuk mencegah pengendapan sedimen dan menjaga tekanan air tetap optimal."
            ),
            BannerSlide(
                id = 3,
                title = "Uji Kualitas Higienitas Air Teratur",
                subtitle = "Memenuhi Standar Baku Mutu Permenkes",
                tag = "Uji Lab Berkala",
                imageUrl = "https://images.unsplash.com/photo-1576086213369-97a306d36557?w=800&auto=format&fit=crop&q=80",
                detail = "Pemeriksaan mikrobiologi dan kimiawi air dilakukan secara berkala di laboratorium terakreditasi demi kesehatan masyarakat."
            ),
            BannerSlide(
                id = 4,
                title = "Program Pasang Baru Sambungan Rumah",
                subtitle = "Proses Cepat & Biaya Transparan",
                tag = "Pelayanan Prima",
                imageUrl = "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800&auto=format&fit=crop&q=80",
                detail = "Ajukan pemasangan meteran air baru (SR) langsung dari aplikasi. Survey lokasi cepat dan pemasangan resmi bersertifikat."
            ),
            BannerSlide(
                id = 5,
                title = "Gerakan Hemat & Peduli Air Bersih",
                subtitle = "Jaga Keberlanjutan Sumber Mata Air",
                tag = "Edukasi Warga",
                imageUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=800&auto=format&fit=crop&q=80",
                detail = "Gunakan air secara bijak dan laporkan segera apabila melihat kebocoran pipa di lingkungan sekitar Anda melalui menu pengaduan."
            )
        )
    )
        private set

    var selectedBanner by mutableStateOf<BannerSlide?>(null)

    var areaWaterStatuses by mutableStateOf(
        listOf(
            AreaWaterStatus("Zona 1: Mbay & Sekitarnya", "Normal Mengalir", "1.8 - 2.2 Bar", "Mengalir 24 Jam lancar"),
            AreaWaterStatus("Zona 2: Kelurahan Danga & Blok C", "Normal Mengalir", "1.5 - 1.9 Bar", "Mengalir 24 Jam lancar"),
            AreaWaterStatus("Zona 3: Desa Aeramo & Kawasan Pesisir", "Tekanan Rendah", "1.0 - 1.2 Bar", "Pengisian tandon atas bertahap"),
            AreaWaterStatus("Zona 4: Pelabuhan Marapokot", "Pemeliharaan Pipa", "0.5 Bar (Sementara)", "Pembersihan pipa s.d 17:00 WITA")
        )
    )
        private set

    var notifications by mutableStateOf(
        listOf(
            AppNotification(
                title = "Selamat Datang di SPAM Nagekeo",
                message = "Layanan air bersih resmi masyarakat Nagekeo. Hubungi kami bila ada kendala pipa atau pasokan air.",
                type = "INFO",
                timestamp = System.currentTimeMillis() - 86400000,
                isRead = false
            ),
            AppNotification(
                title = "Jadwal Pemeliharaan Pipa Zona 4",
                message = "Pembersihan pipa transmisi di Pelabuhan Marapokot dijadwalkan selesai hari ini pukul 17:00 WITA.",
                type = "WARNING",
                timestamp = System.currentTimeMillis() - 14400000,
                isRead = false
            ),
            AppNotification(
                title = "Kualitas Air Bersih Terverifikasi",
                message = "Hasil uji laboratorium mingguan menyatakan seluruh zona air bersih memenuhi standar baku mutu Permenkes.",
                type = "SUCCESS",
                timestamp = System.currentTimeMillis() - 3600000,
                isRead = false
            )
        )
    )
        private set

    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    var registrations by mutableStateOf(listOf<CitizenRegistration>())
        private set

    var complaints by mutableStateOf(mutableListOf<Complaint>())
        private set

    var newConnections by mutableStateOf(mutableListOf<NewConnectionRequest>())
        private set

    var currentScreen by mutableStateOf("home") // home, profile, notifications, register_pin, verify_pin, citizen_form, new_connection, tracking
        private set

    var currentCitizenEmail by mutableStateOf("")
        private set

    var currentCitizenName by mutableStateOf("")
        private set

    var currentCitizenPin by mutableStateOf("")
        private set

    var lastGeneratedPin by mutableStateOf("")
        private set

    var trackingResult by mutableStateOf<Complaint?>(null)
        private set

    var trackingConnectionResult by mutableStateOf<NewConnectionRequest?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var topUpRequested by mutableStateOf(false)
        private set

    init {
        refreshQuota()
    }

    fun updateProfile(newProfile: UserProfile) {
        userProfile = newProfile
        addNotification(
            title = "Profil Berhasil Diperbarui",
            message = "Data profil warga dan foto avatar telah berhasil disimpan.",
            type = "SUCCESS"
        )
    }

    fun updateBanner(id: Int, title: String, subtitle: String, imageUrl: String) {
        banners = banners.map {
            if (it.id == id) it.copy(title = title, subtitle = subtitle, imageUrl = imageUrl) else it
        }
    }

    fun addNotification(title: String, message: String, type: String = "INFO") {
        val newNotif = AppNotification(
            title = title,
            message = message,
            type = type,
            timestamp = System.currentTimeMillis(),
            isRead = false
        )
        notifications = listOf(newNotif) + notifications
    }

    fun markAllNotificationsAsRead() {
        notifications = notifications.map { it.copy(isRead = true) }
    }

    fun refreshQuota() {
        viewModelScope.launch {
            try {
                quotaConfig = AppsScriptRepository.fetchQuota()
            } catch (e: Exception) {
                // Keep default if offline
            }
        }
    }

    fun navigateTo(screen: String) {
        currentScreen = screen
        if (screen == "home") {
            refreshQuota()
        }
    }

    fun requestPin(name: String, email: String, phone: String, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = AppsScriptRepository.postAction("requestPin", mapOf("name" to name, "email" to email, "phone" to phone))
                val pin = res.optString("pin", "123456")
                lastGeneratedPin = pin
                refreshQuota()
                addNotification(
                    title = "PIN Pengaduan Diterima",
                    message = "Kode PIN 6 digit Anda adalah $pin. Notifikasi telah dikirimkan ke $email.",
                    type = "SUCCESS"
                )
                isLoading = false
                onResult(Result.success(pin))
            } catch (e: Exception) {
                isLoading = false
                onResult(Result.failure(e))
            }
        }
    }

    fun verifyPin(email: String, pin: String, onResult: (Result<Boolean>) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = AppsScriptRepository.postAction("verifyPin", mapOf("email" to email, "pin" to pin))
                currentCitizenEmail = email.trim()
                currentCitizenName = res.optString("name", "Warga")
                currentCitizenPin = pin.trim()
                isLoading = false
                onResult(Result.success(true))
            } catch (e: Exception) {
                isLoading = false
                onResult(Result.failure(e))
            }
        }
    }

    fun submitComplaint(category: String, location: String, description: String, phone: String, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = AppsScriptRepository.postAction("submitComplaint", mapOf(
                    "email" to currentCitizenEmail,
                    "pin" to currentCitizenPin,
                    "category" to category,
                    "location" to location,
                    "description" to description,
                    "phone" to phone
                ))
                val trackingId = res.optString("trackingId", "SPAM-000000")
                refreshQuota()
                addNotification(
                    title = "Pengaduan Berhasil Dikirim",
                    message = "Laporan $category di $location tersimpan dengan nomor tracking $trackingId.",
                    type = "SUCCESS"
                )
                isLoading = false
                onResult(Result.success(trackingId))
            } catch (e: Exception) {
                isLoading = false
                onResult(Result.failure(e))
            }
        }
    }

    fun submitNewConnection(applicantName: String, phone: String, address: String, buildingType: String, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val res = AppsScriptRepository.postAction("submitNewConnection", mapOf(
                    "applicantName" to applicantName,
                    "phone" to phone,
                    "address" to address,
                    "buildingType" to buildingType
                ))
                val trackingId = res.optString("trackingId", "SR-000000")
                addNotification(
                    title = "Permohonan Sambungan Baru",
                    message = "Permohonan pemasangan SR atas nama $applicantName berhasil dikirim (ID: $trackingId).",
                    type = "SUCCESS"
                )
                isLoading = false
                onResult(Result.success(trackingId))
            } catch (e: Exception) {
                isLoading = false
                onResult(Result.failure(e))
            }
        }
    }

    fun requestQuotaTopUp(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val email = if (currentCitizenEmail.isNotBlank()) currentCitizenEmail else userProfile.email
                val res = AppsScriptRepository.postAction("requestQuotaTopUp", mapOf("email" to email))
                topUpRequested = true
                addNotification(
                    title = "Permohonan Tambah Kuota",
                    message = "Permohonan penambahan kuota pengaduan telah dikirimkan ke Admin BLUD SPAM.",
                    type = "INFO"
                )
                isLoading = false
                onResult(Result.success(res.optString("message", "Permohonan penambahan kuota berhasil dikirim ke Admin.")))
            } catch (e: Exception) {
                isLoading = false
                onResult(Result.failure(e))
            }
        }
    }

    fun trackComplaintByNumber(trackingId: String) {
        viewModelScope.launch {
            try {
                val res = AppsScriptRepository.postAction("trackComplaint", mapOf("trackingId" to trackingId))
                trackingResult = Complaint(
                    trackingId = res.optString("trackingId"),
                    citizenName = res.optString("citizenName"),
                    category = res.optString("category"),
                    location = res.optString("location"),
                    description = res.optString("description"),
                    status = res.optString("status"),
                    adminNote = res.optString("adminNote")
                )
            } catch (e: Exception) {
                trackingResult = null
            }
        }
    }

    fun logoutCitizen() {
        currentCitizenEmail = ""
        currentCitizenName = ""
        currentCitizenPin = ""
        navigateTo("home")
    }
}
