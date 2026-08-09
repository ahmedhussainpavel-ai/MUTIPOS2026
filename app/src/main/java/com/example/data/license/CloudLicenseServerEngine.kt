package com.example.data.license

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// M5.2 Cloud Database Records
data class CloudClientRecord(
    val id: String = UUID.randomUUID().toString(),
    val clientCode: String,
    val pharmacyName: String,
    val ownerName: String,
    val phone: String,
    val email: String,
    val address: String,
    var status: String = "ACTIVE", // ACTIVE, SUSPENDED, BLOCKED
    val createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
)

enum class SubscriptionPlan(val durationDays: Long, val defaultPriceBdt: Double) {
    TRIAL(14, 0.0),
    MONTHLY(30, 2500.0),
    QUARTERLY(90, 7000.0),
    YEARLY(365, 24000.0),
    LIFETIME(36500, 100000.0)
}

data class CloudLicenseRecord(
    val id: String = UUID.randomUUID().toString(),
    val licenseKey: String,
    val clientId: String,
    var plan: SubscriptionPlan = SubscriptionPlan.YEARLY,
    var status: String = "ACTIVE", // ACTIVE, SUSPENDED, EXPIRED, REVOKED
    val maxWindowsDevices: Int = 5,
    val maxAndroidDevices: Int = 1,
    var subscriptionStart: Long = System.currentTimeMillis(),
    var subscriptionEnd: Long = System.currentTimeMillis() + 365L * 86400000L,
    val offlineGraceDays: Int = 7,
    val createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
)

data class CloudDeviceRecord(
    val id: String = UUID.randomUUID().toString(),
    val clientId: String,
    val licenseId: String,
    val deviceType: String, // WINDOWS or ANDROID
    val hardwareFingerprint: String,
    val deviceName: String,
    val os: String,
    var status: String = "ACTIVE", // ACTIVE, DEACTIVATED, BLOCKED
    val activatedAt: Long = System.currentTimeMillis(),
    var lastSeenAt: Long = System.currentTimeMillis(),
    var lastValidatedAt: Long = System.currentTimeMillis()
)

data class CloudSubscriptionRecord(
    val id: String = UUID.randomUUID().toString(),
    val clientId: String,
    val licenseId: String,
    var plan: SubscriptionPlan,
    var priceBdt: Double,
    var status: String = "ACTIVE",
    var startDate: Long = System.currentTimeMillis(),
    var expiryDate: Long = System.currentTimeMillis() + 365L * 86400000L,
    val autoRenew: Boolean = false
)

data class CloudAuditLogRecord(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val actor: String,
    val action: String, // e.g. DEVICE_ACTIVATED, FAILED_ACTIVATION, etc.
    val clientId: String,
    val licenseId: String,
    val deviceId: String = "",
    val ipAddress: String = "127.0.0.1",
    val metadata: String = ""
)

data class ApiResponse<T>(
    val statusCode: Int,
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val errorCode: String = ""
)

object CloudLicenseServerEngine {
    private val activationMutex = Mutex()

    // Server InMemory Databases
    val clients = ConcurrentHashMap<String, CloudClientRecord>()
    val licenses = ConcurrentHashMap<String, CloudLicenseRecord>() // Keyed by licenseKey
    val devices = ConcurrentHashMap<String, CloudDeviceRecord>() // Keyed by device id
    val subscriptions = ConcurrentHashMap<String, CloudSubscriptionRecord>() // Keyed by licenseId
    val auditLogs = java.util.Collections.synchronizedList(mutableListOf<CloudAuditLogRecord>())

    init {
        seedInitialCloudData()
    }

    private fun seedInitialCloudData() {
        if (clients.isNotEmpty()) return

        val clientId = "GP-CLIENT-88219"
        val licenseKey = "GENUS-BD-7K4P-X92M-8QTR"
        val licenseId = "LIC-BD-88219"

        val client = CloudClientRecord(
            id = clientId,
            clientCode = "CL-88219",
            pharmacyName = "মেসার্স আল-মদীনা ফার্মেসী",
            ownerName = "মোহাম্মদ রফিকুল ইসলাম",
            phone = "01711-987654",
            email = "almadina@genuspos.bd",
            address = "মিরপুর-১০, ঢাকা-১২১৬",
            status = "ACTIVE"
        )
        clients[clientId] = client

        val lic = CloudLicenseRecord(
            id = licenseId,
            licenseKey = licenseKey,
            clientId = clientId,
            plan = SubscriptionPlan.YEARLY,
            status = "ACTIVE",
            maxWindowsDevices = 5,
            maxAndroidDevices = 1,
            subscriptionStart = System.currentTimeMillis() - 30L * 86400000L,
            subscriptionEnd = System.currentTimeMillis() + 335L * 86400000L,
            offlineGraceDays = 7
        )
        licenses[licenseKey] = lic

        val sub = CloudSubscriptionRecord(
            id = "SUB-88219",
            clientId = clientId,
            licenseId = licenseId,
            plan = SubscriptionPlan.YEARLY,
            priceBdt = 24000.0,
            status = "ACTIVE",
            startDate = lic.subscriptionStart,
            expiryDate = lic.subscriptionEnd
        )
        subscriptions[licenseId] = sub

        logAudit("SYSTEM", "LICENSE_CREATED", clientId, licenseId, metadata = "Initial cloud seed")
    }

    fun logAudit(
        actor: String,
        action: String,
        clientId: String,
        licenseId: String,
        deviceId: String = "",
        ip: String = "127.0.0.1",
        metadata: String = ""
    ) {
        val entry = CloudAuditLogRecord(
            actor = actor,
            action = action,
            clientId = clientId,
            licenseId = licenseId,
            deviceId = deviceId,
            ipAddress = ip,
            metadata = metadata
        )
        auditLogs.add(0, entry)
    }

    // REST API Endpoint Handlers (M5.1)

    // POST /api/v1/auth/login
    fun handleAuthLogin(username: String, passwordHash: String): ApiResponse<Map<String, String>> {
        if (username == "admin@genuspos.com" || username == "admin") {
            logAudit(username, "ADMIN_LOGIN", "SERVER", "SERVER")
            return ApiResponse(
                statusCode = 200,
                success = true,
                message = "সফলভাবে লগইন করা হয়েছে",
                data = mapOf("token" to "JWT-GENUS-CLOUD-SECURE-TOKEN-2026", "role" to "SUPER_ADMIN")
            )
        }
        return ApiResponse(statusCode = 401, success = false, message = "অননুমোদিত অ্যাক্সেস", errorCode = "UNAUTHORIZED")
    }

    // POST /api/v1/clients
    fun handleCreateClient(pharmacyName: String, ownerName: String, phone: String, email: String, address: String): ApiResponse<CloudClientRecord> {
        val clientCode = "CL-${(10000..99999).random()}"
        val record = CloudClientRecord(
            clientCode = clientCode,
            pharmacyName = pharmacyName,
            ownerName = ownerName,
            phone = phone,
            email = email,
            address = address
        )
        clients[record.id] = record
        logAudit("ADMIN", "CLIENT_CREATED", record.id, "")
        return ApiResponse(statusCode = 201, success = true, message = "নতুন ক্লায়েন্ট নিবন্ধিত হয়েছে", data = record)
    }

    // GET /api/v1/clients/:id
    fun handleGetClient(clientId: String): ApiResponse<CloudClientRecord> {
        val client = clients[clientId] ?: clients.values.find { it.clientCode == clientId }
        return if (client != null) {
            ApiResponse(200, true, "ক্লায়েন্ট তথ্য পাওয়া গেছে", client)
        } else {
            ApiResponse(404, false, "ক্লায়েন্ট পাওয়া যায়নি", errorCode = "CLIENT_NOT_FOUND")
        }
    }

    // POST /api/v1/licenses
    fun handleCreateLicense(clientId: String, plan: SubscriptionPlan = SubscriptionPlan.YEARLY): ApiResponse<CloudLicenseRecord> {
        val client = clients[clientId] ?: return ApiResponse(404, false, "ক্লায়েন্ট পাওয়া যায়নি", errorCode = "CLIENT_NOT_FOUND")
        val key = LicenseKeyGenerator.generateLicenseKey()
        val licenseId = "LIC-${UUID.randomUUID().toString().take(8).uppercase()}"
        
        val lic = CloudLicenseRecord(
            id = licenseId,
            licenseKey = key,
            clientId = client.id,
            plan = plan,
            status = "ACTIVE",
            maxWindowsDevices = 5,
            maxAndroidDevices = 1,
            subscriptionStart = System.currentTimeMillis(),
            subscriptionEnd = System.currentTimeMillis() + plan.durationDays * 86400000L
        )
        licenses[key] = lic

        val sub = CloudSubscriptionRecord(
            clientId = client.id,
            licenseId = licenseId,
            plan = plan,
            priceBdt = plan.defaultPriceBdt,
            status = "ACTIVE",
            startDate = lic.subscriptionStart,
            expiryDate = lic.subscriptionEnd
        )
        subscriptions[licenseId] = sub

        logAudit("ADMIN", "LICENSE_CREATED", client.id, licenseId, metadata = "Plan: ${plan.name}")
        return ApiResponse(201, true, "নতুন লাইসেন্স তৈরি করা হয়েছে", lic)
    }

    // GET /api/v1/licenses/:key
    fun handleGetLicense(key: String): ApiResponse<CloudLicenseRecord> {
        val lic = licenses[key.trim()]
        return if (lic != null) {
            ApiResponse(200, true, "লাইসেন্স তথ্য পাওয়া গেছে", lic)
        } else {
            ApiResponse(404, false, "লাইসেন্স পাওয়া যায়নি", errorCode = "INVALID_LICENSE")
        }
    }

    // POST /api/v1/licenses/:key/devices/activate (M5.3 Device Activation Algorithm)
    suspend fun handleActivateDevice(
        clientId: String,
        licenseKey: String,
        deviceName: String,
        platform: String,
        osName: String = "Windows 11"
    ): ApiResponse<SignedLicensePayload> = activationMutex.withLock {
        val key = licenseKey.trim()

        // 1. Format Check
        if (!LicenseKeyGenerator.isValidFormat(key)) {
            logAudit("DEVICE", "FAILED_ACTIVATION", clientId, "", metadata = "Invalid format: $key")
            return ApiResponse(400, false, "লাইসেন্স কী এর ফরম্যাট সঠিক নয় (Format: GENUS-BD-XXXX-XXXX-XXXX)", errorCode = "INVALID_KEY_FORMAT")
        }

        // 2. Client Check
        val client = clients[clientId] ?: clients.values.find { it.id == clientId }
        if (client == null) {
            logAudit("DEVICE", "FAILED_ACTIVATION", clientId, "", metadata = "Client not found")
            return ApiResponse(404, false, "ক্লায়েন্ট অ্যাকাউন্ট পাওয়া যায়নি", errorCode = "CLIENT_NOT_FOUND")
        }

        if (client.status.equals("SUSPENDED", ignoreCase = true) || client.status.equals("BLOCKED", ignoreCase = true)) {
            logAudit("DEVICE", "FAILED_ACTIVATION", clientId, "", metadata = "Client suspended")
            return ApiResponse(403, false, "ক্লায়েন্ট অ্যাকাউন্ট স্থগিত বা ব্লক করা আছে", errorCode = "CLIENT_SUSPENDED")
        }

        // 3. License Check
        val lic = licenses[key]
        if (lic == null) {
            logAudit("DEVICE", "FAILED_ACTIVATION", clientId, "", metadata = "License key not found: $key")
            return ApiResponse(404, false, "প্রদত্ত লাইসেন্সটি পাওয়া যায়নি", errorCode = "INVALID_LICENSE")
        }

        if (!lic.status.equals("ACTIVE", ignoreCase = true)) {
            val err = "LICENSE_${lic.status.uppercase()}"
            val msg = when (lic.status.uppercase()) {
                "EXPIRED" -> "লাইসেন্সের মেয়াদ শেষ হয়ে গেছে"
                "SUSPENDED" -> "লাইসেন্সটি স্থগিত রয়েছে"
                else -> "লাইসেন্সটি বাতিল বা নিষ্ক্রিয় করা হয়েছে"
            }
            logAudit("DEVICE", "FAILED_ACTIVATION", clientId, lic.id, metadata = err)
            return ApiResponse(403, false, msg, errorCode = err)
        }

        val now = System.currentTimeMillis()
        if (lic.subscriptionEnd < now) {
            lic.status = "EXPIRED"
            logAudit("DEVICE", "FAILED_ACTIVATION", clientId, lic.id, metadata = "SUBSCRIPTION_EXPIRED")
            return ApiResponse(403, false, "সাবস্ক্রিপশনের মেয়াদ শেষ হয়েছে", errorCode = "SUBSCRIPTION_EXPIRED")
        }

        // 4. Platform and limits check
        val normalizedPlatform = if (platform.contains("Android", ignoreCase = true)) "ANDROID" else "WINDOWS"
        val fingerprint = DeviceFingerprintUtil.generateFingerprint(normalizedPlatform, deviceName)

        // Existing device check
        val existingDevice = devices.values.find { it.hardwareFingerprint == fingerprint && it.clientId == client.id }
        if (existingDevice != null) {
            if (existingDevice.status.equals("BLOCKED", ignoreCase = true)) {
                logAudit("DEVICE", "FAILED_ACTIVATION", clientId, lic.id, existingDevice.id, metadata = "Device blocked")
                return ApiResponse(403, false, "এই ডিভাইসটি ব্লক করা আছে", errorCode = "DEVICE_BLOCKED")
            }
            existingDevice.status = "ACTIVE"
            existingDevice.lastSeenAt = now
            existingDevice.lastValidatedAt = now

            val nonce = UUID.randomUUID().toString().take(8)
            val signature = LicenseSignatureUtil.generateSignature(lic.id, client.id, existingDevice.id, now, nonce)
            val payload = SignedLicensePayload(
                licenseId = lic.id,
                licenseKey = lic.licenseKey,
                clientId = client.id,
                deviceId = existingDevice.id,
                deviceType = normalizedPlatform,
                subscriptionStatus = lic.status,
                subscriptionExpiry = lic.subscriptionEnd,
                offlineGraceUntil = now + lic.offlineGraceDays * 86400000L,
                serverTimestamp = now,
                nonce = nonce,
                signature = signature
            )
            logAudit("DEVICE", "DEVICE_ACTIVATED", client.id, lic.id, existingDevice.id, metadata = "Existing device revalidated")
            return ApiResponse(200, true, "ডিভাইস সফলভাবে যাচাই করা হয়েছে", payload)
        }

        // Active Count Check per commercial rule
        val activeCount = devices.values.count {
            it.clientId == client.id && it.deviceType == normalizedPlatform && it.status.equals("ACTIVE", ignoreCase = true)
        }

        val maxAllowed = if (normalizedPlatform == "WINDOWS") lic.maxWindowsDevices else lic.maxAndroidDevices
        if (activeCount >= maxAllowed) {
            val limitMsg = if (normalizedPlatform == "WINDOWS") {
                "এই লাইসেন্সে সর্বোচ্চ ৫টি Windows PC সক্রিয় আছে"
            } else {
                "এই লাইসেন্সে সর্বোচ্চ ১টি Android ডিভাইস সক্রিয় আছে"
            }
            logAudit("DEVICE", "FAILED_ACTIVATION", client.id, lic.id, metadata = "Limit exceeded: $normalizedPlatform ($activeCount/$maxAllowed)")
            return ApiResponse(400, false, limitMsg, errorCode = "DEVICE_LIMIT_EXCEEDED")
        }

        // 5. Create new device record
        val devId = "DEV-${normalizedPlatform}-${(100000..999999).random()}"
        val newDev = CloudDeviceRecord(
            id = devId,
            clientId = client.id,
            licenseId = lic.id,
            deviceType = normalizedPlatform,
            hardwareFingerprint = fingerprint,
            deviceName = deviceName,
            os = osName,
            status = "ACTIVE",
            activatedAt = now,
            lastSeenAt = now,
            lastValidatedAt = now
        )
        devices[devId] = newDev

        val nonce = UUID.randomUUID().toString().take(8)
        val signature = LicenseSignatureUtil.generateSignature(lic.id, client.id, devId, now, nonce)
        val payload = SignedLicensePayload(
            licenseId = lic.id,
            licenseKey = lic.licenseKey,
            clientId = client.id,
            deviceId = devId,
            deviceType = normalizedPlatform,
            subscriptionStatus = lic.status,
            subscriptionExpiry = lic.subscriptionEnd,
            offlineGraceUntil = now + lic.offlineGraceDays * 86400000L,
            serverTimestamp = now,
            nonce = nonce,
            signature = signature
        )

        logAudit("DEVICE", "DEVICE_ACTIVATED", client.id, lic.id, devId, metadata = "New device activated: $deviceName ($normalizedPlatform)")
        return ApiResponse(201, true, "ডিভাইস সফলভাবে সক্রিয় করা হয়েছে", payload)
    }

    // POST /api/v1/licenses/:key/validate (M5.4)
    fun handleValidateLicense(
        licenseKey: String,
        deviceId: String,
        hardwareFingerprint: String
    ): ApiResponse<SignedLicensePayload> {
        val key = licenseKey.trim()
        val lic = licenses[key] ?: return ApiResponse(404, false, "লাইসেন্স পাওয়া যায়নি", errorCode = "INVALID_LICENSE")
        val dev = devices[deviceId] ?: return ApiResponse(404, false, "ডিভাইস পাওয়া যায়নি", errorCode = "DEVICE_NOT_FOUND")

        if (!dev.status.equals("ACTIVE", ignoreCase = true)) {
            logAudit("DEVICE", "FAILED_VALIDATION", dev.clientId, lic.id, deviceId, metadata = "Device status: ${dev.status}")
            return ApiResponse(403, false, "ডিভাইসটি সক্রিয় নেই", errorCode = "DEVICE_INACTIVE")
        }

        if (!lic.status.equals("ACTIVE", ignoreCase = true)) {
            logAudit("DEVICE", "FAILED_VALIDATION", dev.clientId, lic.id, deviceId, metadata = "License status: ${lic.status}")
            return ApiResponse(403, false, "লাইসেন্সটি সক্রিয় নেই", errorCode = "LICENSE_${lic.status.uppercase()}")
        }

        val now = System.currentTimeMillis()
        if (lic.subscriptionEnd < now) {
            lic.status = "EXPIRED"
            logAudit("DEVICE", "FAILED_VALIDATION", dev.clientId, lic.id, deviceId, metadata = "Subscription expired")
            return ApiResponse(403, false, "সাবস্ক্রিপশনের মেয়াদ শেষ হয়েছে", errorCode = "SUBSCRIPTION_EXPIRED")
        }

        dev.lastSeenAt = now
        dev.lastValidatedAt = now

        val nonce = UUID.randomUUID().toString().take(8)
        val signature = LicenseSignatureUtil.generateSignature(lic.id, dev.clientId, deviceId, now, nonce)
        val payload = SignedLicensePayload(
            licenseId = lic.id,
            licenseKey = lic.licenseKey,
            clientId = dev.clientId,
            deviceId = deviceId,
            deviceType = dev.deviceType,
            subscriptionStatus = lic.status,
            subscriptionExpiry = lic.subscriptionEnd,
            offlineGraceUntil = now + lic.offlineGraceDays * 86400000L,
            serverTimestamp = now,
            nonce = nonce,
            signature = signature
        )

        logAudit("DEVICE", "LICENSE_VALIDATED", dev.clientId, lic.id, deviceId)
        return ApiResponse(200, true, "লাইসেন্স সফলভাবে যাচাই করা হয়েছে", payload)
    }

    // POST /api/v1/licenses/:key/suspend
    fun handleSuspendLicense(licenseKey: String, actor: String = "ADMIN"): ApiResponse<CloudLicenseRecord> {
        val lic = licenses[licenseKey.trim()] ?: return ApiResponse(404, false, "লাইসেন্স পাওয়া যায়নি", errorCode = "INVALID_LICENSE")
        lic.status = "SUSPENDED"
        logAudit(actor, "LICENSE_SUSPENDED", lic.clientId, lic.id)
        return ApiResponse(200, true, "লাইসেন্সটি স্থগিত করা হয়েছে", lic)
    }

    // POST /api/v1/licenses/:key/reactivate
    fun handleReactivateLicense(licenseKey: String, actor: String = "ADMIN"): ApiResponse<CloudLicenseRecord> {
        val lic = licenses[licenseKey.trim()] ?: return ApiResponse(404, false, "লাইসেন্স পাওয়া যায়নি", errorCode = "INVALID_LICENSE")
        lic.status = "ACTIVE"
        logAudit(actor, "LICENSE_REACTIVATED", lic.clientId, lic.id)
        return ApiResponse(200, true, "লাইসেন্সটি পুনরায় সক্রিয় করা হয়েছে", lic)
    }

    // POST /api/v1/licenses/:key/devices/deactivate
    fun handleDeactivateDevice(licenseKey: String, deviceId: String, actor: String = "ADMIN"): ApiResponse<Boolean> {
        val dev = devices[deviceId] ?: return ApiResponse(404, false, "ডিভাইস পাওয়া যায়নি", errorCode = "DEVICE_NOT_FOUND")
        dev.status = "DEACTIVATED"
        logAudit(actor, "DEVICE_DEACTIVATED", dev.clientId, dev.licenseId, deviceId)
        return ApiResponse(200, true, "ডিভাইস নিষ্ক্রিয় করা হয়েছে", true)
    }

    // POST /api/v1/licenses/:key/devices/replace
    suspend fun handleReplaceDevice(
        licenseKey: String,
        oldDeviceId: String,
        newDeviceName: String,
        platform: String,
        actor: String = "ADMIN"
    ): ApiResponse<SignedLicensePayload> {
        val dev = devices[oldDeviceId]
        if (dev != null) {
            dev.status = "DEACTIVATED"
            logAudit(actor, "DEVICE_REPLACED", dev.clientId, dev.licenseId, oldDeviceId, metadata = "Deactivated old device")
        }
        val lic = licenses[licenseKey.trim()] ?: return ApiResponse(404, false, "লাইসেন্স পাওয়া যায়নি", errorCode = "INVALID_LICENSE")
        return handleActivateDevice(lic.clientId, licenseKey, newDeviceName, platform)
    }

    // POST /api/v1/licenses/:key/subscription/renew
    fun handleRenewSubscription(licenseKey: String, plan: SubscriptionPlan = SubscriptionPlan.YEARLY, actor: String = "ADMIN"): ApiResponse<CloudLicenseRecord> {
        val lic = licenses[licenseKey.trim()] ?: return ApiResponse(404, false, "লাইসেন্স পাওয়া যায়নি", errorCode = "INVALID_LICENSE")
        val now = System.currentTimeMillis()
        val baseStart = if (lic.subscriptionEnd > now) lic.subscriptionEnd else now
        lic.subscriptionEnd = baseStart + plan.durationDays * 86400000L
        lic.status = "ACTIVE"
        lic.plan = plan

        val sub = subscriptions[lic.id]
        if (sub != null) {
            sub.expiryDate = lic.subscriptionEnd
            sub.status = "ACTIVE"
            sub.plan = plan
        }

        logAudit(actor, "SUBSCRIPTION_RENEWED", lic.clientId, lic.id, metadata = "Extended to ${lic.subscriptionEnd}")
        return ApiResponse(200, true, "লাইসেন্স সফলভাবে নবায়ন করা হয়েছে", lic)
    }

    // GET /api/v1/licenses/:key/audit
    fun handleGetAuditLogs(licenseKey: String): ApiResponse<List<CloudAuditLogRecord>> {
        val lic = licenses[licenseKey.trim()]
        val filtered = if (lic != null) {
            auditLogs.filter { it.licenseId == lic.id || it.clientId == lic.clientId }
        } else {
            auditLogs.toList()
        }
        return ApiResponse(200, true, "অডিট লগ প্রাপ্ত হয়েছে", filtered)
    }
}
