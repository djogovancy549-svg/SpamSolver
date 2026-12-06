package com.example.data

data class Complaint(
    val id: String = "",
    val trackingId: String = "",
    val citizenName: String = "",
    val citizenEmail: String = "",
    val phone: String = "",
    val category: String = "Kebocoran Pipa",
    val location: String = "",
    val description: String = "",
    val pinUsed: String = "",
    val status: String = "Menunggu", // Menunggu, Diproses, Selesai, Ditolak
    val adminNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class NewConnectionRequest(
    val id: String = "",
    val trackingId: String = "",
    val applicantName: String = "",
    val phone: String = "",
    val address: String = "",
    val buildingType: String = "Rumah Tinggal",
    val status: String = "Menunggu Survey", // Menunggu Survey, Disetujui, Pemasangan, Selesai, Ditolak
    val adminNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class CitizenRegistration(
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val pin: String = "",
    val isUsed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class QuotaConfig(
    val totalQuota: Int = 500, // Total global quota (500, 600, 800, 1000)
    val usedQuota: Int = 3
)

data class UserProfile(
    val name: String = "Budi Santoso",
    val email: String = "budi.santoso@gmail.com",
    val phone: String = "0812-3456-7890",
    val customerNumber: String = "SPAM-NGK-2041",
    val address: String = "Jl. Soekarno-Hatta RT 02/RW 01, Mbay, Nagekeo",
    val avatarUrl: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200&auto=format&fit=crop&q=80",
    val category: String = "Pelanggan Rumah Tangga (A2)",
    val notificationsActive: Boolean = true
)

data class BannerSlide(
    val id: Int,
    val title: String,
    val subtitle: String,
    val tag: String,
    val imageUrl: String,
    val detail: String
)

data class AreaWaterStatus(
    val areaName: String,
    val status: String, // Normal, Pemeliharaan, Tekanan Rendah
    val pressure: String,
    val scheduleNote: String
)

data class AppNotification(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "INFO", // INFO, SUCCESS, WARNING
    val isRead: Boolean = false
)
