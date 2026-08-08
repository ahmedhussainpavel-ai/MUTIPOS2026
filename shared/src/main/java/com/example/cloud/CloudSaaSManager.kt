package com.example.cloud

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

object CloudSaaSManager {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    private val _metrics = MutableStateFlow(SaaSMetrics())
    val metrics: StateFlow<SaaSMetrics> = _metrics.asStateFlow()

    private val _clients = MutableStateFlow<List<CloudClient>>(
        listOf(
            CloudClient(
                id = "GP-CLIENT-88219",
                pharmacyName = "মেসার্স আল-মদীনা ফার্মেসী",
                ownerName = "মাওলানা আব্দুল করিম",
                phone = "01812-345678",
                email = "almadina@genuspos.bd",
                plan = "Enterprise (10 PC + 5 Mob)",
                maxDevices = 15,
                activeDevices = 8,
                status = "Active",
                joinedDate = "2025-01-15",
                monthlyFeeBdt = 4500.0
            ),
            CloudClient(
                id = "GP-CLIENT-99104",
                pharmacyName = "বিসমিল্লাহ মেডিকেল হল",
                ownerName = "মোঃ রফিকুল ইসলাম",
                phone = "01711-987654",
                email = "bismillah.med@gmail.com",
                plan = "Professional (5 PC + 1 Mob)",
                maxDevices = 6,
                activeDevices = 6,
                status = "Active",
                joinedDate = "2025-03-20",
                monthlyFeeBdt = 2500.0
            ),
            CloudClient(
                id = "GP-CLIENT-77312",
                pharmacyName = "সেবা ফার্মেসী অ্যান্ড সার্জিক্যাল",
                ownerName = "ডাঃ কামরুল হাসান",
                phone = "01913-556677",
                email = "sheba.pharmacy@gmail.com",
                plan = "Basic (2 PC)",
                maxDevices = 2,
                activeDevices = 2,
                status = "Grace Period",
                joinedDate = "2025-06-10",
                monthlyFeeBdt = 1200.0
            )
        )
    )
    val clients: StateFlow<List<CloudClient>> = _clients.asStateFlow()

    private val _licenses = MutableStateFlow<List<SaaSLicense>>(
        listOf(
            SaaSLicense(
                licenseKey = "GNS-PRO-2026-88219-X9A",
                clientId = "GP-CLIENT-88219",
                pharmacyName = "মেসার্স আল-মদীনা ফার্মেসী",
                planType = "Enterprise",
                activatedAt = "2025-01-15",
                expiresAt = "2027-01-15",
                maxPcCount = 10,
                maxMobileCount = 5,
                activePcCount = 6,
                activeMobileCount = 2,
                isHeartbeatActive = true,
                status = "ACTIVE"
            ),
            SaaSLicense(
                licenseKey = "GNS-PRO-2026-99104-B4K",
                clientId = "GP-CLIENT-99104",
                pharmacyName = "বিসমিল্লাহ মেডিকেল হল",
                planType = "Professional",
                activatedAt = "2025-03-20",
                expiresAt = "2026-08-15",
                maxPcCount = 5,
                maxMobileCount = 1,
                activePcCount = 5,
                activeMobileCount = 1,
                isHeartbeatActive = true,
                status = "EXPIRING_SOON"
            )
        )
    )
    val licenses: StateFlow<List<SaaSLicense>> = _licenses.asStateFlow()

    private val _devices = MutableStateFlow<List<RegisteredDevice>>(
        listOf(
            RegisteredDevice("DEV-WIN-01", "GP-CLIENT-88219", "Main Counter PC 1", "Windows 11 x64", "192.168.1.101", " Just now", true),
            RegisteredDevice("DEV-WIN-02", "GP-CLIENT-88219", "Store Room PC 2", "Windows 10 x64", "192.168.1.102", "2 mins ago", true),
            RegisteredDevice("DEV-MOB-01", "GP-CLIENT-88219", "Manager Tablet", "Android 13", "192.168.1.150", "Just now", true),
            RegisteredDevice("DEV-WIN-03", "GP-CLIENT-99104", "Front Counter PC", "Windows 11 x64", "10.0.0.45", "Just now", true)
        )
    )
    val devices: StateFlow<List<RegisteredDevice>> = _devices.asStateFlow()

    private val _notifications = MutableStateFlow<List<BroadcastNotification>>(
        listOf(
            BroadcastNotification("NOTIF-101", "জরুরী সিস্টেম মেইনটেন্যান্স", "আজ রাত ২:০০ টায় ক্লাউড সিঙ্ক ৩০ মিনিটের জন্য বন্ধ থাকবে।", "MAINTENANCE", "ALL", "2026-08-05 18:00", 380),
            BroadcastNotification("NOTIF-102", "নতুন ভার্সন v2.4.0 অবমুক্ত", "অটোমেটিক ব্যাকআপ ও হার্ডওয়্যার প্রিন্টিং টিউনিং সহ নতুন আপডেট প্রস্তুত।", "UPDATE_NOTICE", "ALL", "2026-08-06 00:30", 385)
        )
    )
    val notifications: StateFlow<List<BroadcastNotification>> = _notifications.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLogEntry>>(
        listOf(
            AuditLogEntry("LOG-901", "2026-08-06 02:15:22", "admin@genuspos.com", "License Renewal", "POST /api/v1/licenses/renew", "200 OK", "103.24.18.5"),
            AuditLogEntry("LOG-902", "2026-08-06 02:10:05", "pos_client_device_99104", "Heartbeat Ping", "POST /api/v1/heartbeat", "200 OK", "203.112.4.12"),
            AuditLogEntry("LOG-903", "2026-08-06 01:55:18", "unauthorized_ip", "Token Request", "POST /api/v1/auth/token", "401 Unauthorized", "45.142.120.9")
        )
    )
    val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

    fun createClient(name: String, owner: String, phone: String, email: String, plan: String): CloudClient {
        val nowStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val clientId = "GP-CLIENT-${(80000..99999).random()}"
        val maxDev = when {
            plan.contains("Enterprise") -> 15
            plan.contains("Professional") -> 6
            else -> 2
        }
        val fee = when {
            plan.contains("Enterprise") -> 4500.0
            plan.contains("Professional") -> 2500.0
            else -> 1200.0
        }

        val newClient = CloudClient(
            id = clientId,
            pharmacyName = name,
            ownerName = owner,
            phone = phone,
            email = email,
            plan = plan,
            maxDevices = maxDev,
            activeDevices = 1,
            status = "Active",
            joinedDate = nowStr,
            monthlyFeeBdt = fee
        )
        _clients.value = _clients.value + newClient

        // Auto generate license
        val licenseKey = "GNS-PRO-2026-${(1000..9999).random()}-X${(10..99).random()}"
        val newLic = SaaSLicense(
            licenseKey = licenseKey,
            clientId = clientId,
            pharmacyName = name,
            planType = plan,
            activatedAt = nowStr,
            expiresAt = "2027-08-06",
            maxPcCount = if (maxDev > 2) maxDev - 1 else 2,
            maxMobileCount = if (maxDev > 2) 1 else 0,
            activePcCount = 1,
            activeMobileCount = 0,
            isHeartbeatActive = true,
            status = "ACTIVE"
        )
        _licenses.value = _licenses.value + newLic

        // Log audit
        addAudit("admin@genuspos.com", "POST /api/v1/clients/create", "200 OK ($clientId created)")
        return newClient
    }

    fun renewLicense(licenseKey: String): String {
        _licenses.value = _licenses.value.map { lic ->
            if (lic.licenseKey == licenseKey) {
                lic.copy(expiresAt = "2027-08-06", status = "ACTIVE")
            } else lic
        }
        addAudit("admin@genuspos.com", "POST /api/v1/licenses/renew", "200 OK ($licenseKey extended)")
        return "লাইসেন্স সফলভাবে ১ বছরের জন্য রিনিউ করা হয়েছে!"
    }

    fun removeDevice(deviceId: String) {
        _devices.value = _devices.value.filter { it.deviceId != deviceId }
        addAudit("admin@genuspos.com", "DELETE /api/v1/devices/$deviceId", "200 OK")
    }

    fun sendNotification(title: String, message: String, type: String, target: String): BroadcastNotification {
        val notif = BroadcastNotification(
            id = "NOTIF-${(100..999).random()}",
            title = title,
            message = message,
            type = type,
            targetChannel = target,
            sentAt = dateFormat.format(Date()),
            deliveredCount = _metrics.value.onlineDevices
        )
        _notifications.value = listOf(notif) + _notifications.value
        addAudit("admin@genuspos.com", "POST /api/v1/notifications/broadcast", "200 OK")
        return notif
    }

    private fun addAudit(actor: String, action: String, status: String) {
        val entry = AuditLogEntry(
            id = "LOG-${(900..999).random()}",
            timestamp = dateFormat.format(Date()),
            actor = actor,
            action = action,
            endpoint = action,
            status = status,
            ipAddress = "127.0.0.1"
        )
        _auditLogs.value = listOf(entry) + _auditLogs.value.take(20)
    }
}
