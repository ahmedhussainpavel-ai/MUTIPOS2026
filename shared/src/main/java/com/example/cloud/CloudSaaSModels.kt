package com.example.cloud

data class CloudClient(
    val id: String,
    val pharmacyName: String,
    val ownerName: String,
    val phone: String,
    val email: String,
    val plan: String, // Basic, Professional, Enterprise
    val maxDevices: Int,
    val activeDevices: Int,
    val status: String, // Active, Suspended, Grace Period
    val joinedDate: String,
    val monthlyFeeBdt: Double
)

data class SaaSLicense(
    val licenseKey: String,
    val clientId: String,
    val pharmacyName: String,
    val planType: String,
    val activatedAt: String,
    val expiresAt: String,
    val maxPcCount: Int,
    val maxMobileCount: Int,
    val activePcCount: Int,
    val activeMobileCount: Int,
    val isHeartbeatActive: Boolean = true,
    val status: String = "ACTIVE"
)

data class RegisteredDevice(
    val deviceId: String,
    val clientId: String,
    val deviceName: String,
    val osType: String, // Windows 11 x64, Android 13, etc.
    val ipAddress: String,
    val lastHeartbeat: String,
    val isOnline: Boolean = true
)

data class BroadcastNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: String, // UPDATE_NOTICE, LICENSE_EXPIRY, PROMO, MAINTENANCE
    val targetChannel: String, // ALL, BETA_USERS, EXPIRING_CLIENTS
    val sentAt: String,
    val deliveredCount: Int
)

data class AuditLogEntry(
    val id: String,
    val timestamp: String,
    val actor: String,
    val action: String,
    val endpoint: String,
    val status: String, // 200 OK, 401 Unauthorized, 429 RateLimited
    val ipAddress: String
)

data class SaaSMetrics(
    val totalClients: Int = 148,
    val activeLicenses: Int = 142,
    val onlineDevices: Int = 385,
    val expiringLicensesThisWeek: Int = 6,
    val totalMonthlyRevenueBdt: Double = 445000.0,
    val monthlyRenewalsCount: Int = 32,
    val dailyActivationsCount: Int = 5
)
