package com.example.data.license

import com.example.data.entity.*
import com.example.data.repository.GenusPosRepository
import java.security.MessageDigest
import kotlin.random.Random

object LicenseKeyGenerator {
    private const val CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"

    fun generateLicenseKey(): String {
        fun randomSegment(length: Int = 4): String {
            val sb = StringBuilder()
            repeat(length) {
                sb.append(CHARS[Random.nextInt(CHARS.length)])
            }
            return sb.toString()
        }
        return "GENUS-BD-${randomSegment()}-${randomSegment()}-${randomSegment()}"
    }

    fun isValidFormat(key: String): Boolean {
        val regex = Regex("^GENUS-BD-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}$", RegexOption.IGNORE_CASE)
        return regex.matches(key.trim())
    }
}

object DeviceFingerprintUtil {
    fun generateFingerprint(platform: String, deviceName: String): String {
        val raw = "${platform.uppercase()}_${deviceName.trim().lowercase()}"
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(16).uppercase()
    }
}

data class ActivationResult(
    val success: Boolean,
    val message: String,
    val device: DeviceEntity? = null,
    val errorCode: String = ""
)

object DeviceActivationManager {
    suspend fun activateDevice(
        repository: GenusPosRepository,
        clientId: String,
        licenseKey: String,
        deviceName: String,
        platform: String,
        performedBy: String = "Admin"
    ): ActivationResult {
        // 1. Validate license key format
        if (!LicenseKeyGenerator.isValidFormat(licenseKey)) {
            return ActivationResult(
                success = false,
                message = "লাইসেন্স কী এর ফরম্যাট সঠিক নয় (Format: GENUS-BD-XXXX-XXXX-XXXX)",
                errorCode = "INVALID_KEY_FORMAT"
            )
        }

        // 2. Lookup Client
        val client = repository.getClientDirect(clientId)
            ?: return ActivationResult(false, "ক্লায়েন্ট পাওয়া যায়নি", errorCode = "CLIENT_NOT_FOUND")

        if (client.status.equals("SUSPENDED", ignoreCase = true) || client.status.equals("BLOCKED", ignoreCase = true)) {
            return ActivationResult(false, "ক্লায়েন্ট অ্যাকাউন্ট স্থগিত বা ব্লক করা আছে", errorCode = "CLIENT_SUSPENDED")
        }

        // 3. Lookup License
        val license = repository.getLicenseByKey(licenseKey)
            ?: repository.getLicenseDirect(clientId)
            ?: return ActivationResult(false, "প্রদত্ত লাইসেন্সটি পাওয়া যায়নি", errorCode = "INVALID_LICENSE")

        when (license.status.uppercase()) {
            "EXPIRED" -> return ActivationResult(false, "লাইসেন্সের মেয়াদ শেষ হয়ে গেছে", errorCode = "LICENSE_EXPIRED")
            "SUSPENDED" -> return ActivationResult(false, "লাইসেন্সটি স্থগিত রয়েছে", errorCode = "LICENSE_SUSPENDED")
            "REVOKED" -> return ActivationResult(false, "লাইসেন্সটি বাতিল করা হয়েছে", errorCode = "LICENSE_REVOKED")
        }

        // Check subscription dates
        val now = System.currentTimeMillis()
        if (license.subscriptionEnd < now) {
            return ActivationResult(false, "সাবস্ক্রিপশনের মেয়াদ শেষ", errorCode = "SUBSCRIPTION_EXPIRED")
        }

        // 4. Platform and limits check
        val normalizedPlatform = if (platform.contains("Android", ignoreCase = true)) "ANDROID" else "WINDOWS"
        val maxLimit = if (normalizedPlatform == "WINDOWS") license.maxWindowsDevices else license.maxAndroidDevices

        val fingerprint = DeviceFingerprintUtil.generateFingerprint(normalizedPlatform, deviceName)
        val existingDevice = repository.getDeviceByFingerprint(fingerprint, clientId)

        if (existingDevice != null) {
            if (existingDevice.activationStatus.equals("BLOCKED", ignoreCase = true)) {
                return ActivationResult(false, "এই ডিভাইসটি ব্লক করা আছে", errorCode = "DEVICE_BLOCKED")
            }
            if (existingDevice.activationStatus.equals("ACTIVE", ignoreCase = true)) {
                repository.updateDeviceStatus(existingDevice.deviceId, "ACTIVE")
                return ActivationResult(true, "ডিভাইস পুনরায় যুক্ত হয়েছে", device = existingDevice)
            }
        }

        // Check current active count
        val activeCount = repository.getActiveDeviceCount(clientId, normalizedPlatform)
        if (activeCount >= maxLimit) {
            val limitName = if (normalizedPlatform == "WINDOWS") "Windows PC (সর্বোচ্চ $maxLimit টি)" else "Android (সর্বোচ্চ $maxLimit টি)"
            return ActivationResult(
                success = false,
                message = "লাইসেন্সের অনুমোদিত ডিভাইস সীমা পূর্ণ হয়েছে: $limitName",
                errorCode = "DEVICE_LIMIT_EXCEEDED"
            )
        }

        // Register device
        val newDeviceId = "DEV-${normalizedPlatform}-${System.currentTimeMillis().toString().takeLast(6)}"
        val device = DeviceEntity(
            deviceId = newDeviceId,
            clientId = clientId,
            licenseId = license.licenseId,
            deviceType = normalizedPlatform,
            deviceName = deviceName,
            deviceFingerprint = fingerprint,
            platform = if (normalizedPlatform == "WINDOWS") "Windows" else "Android",
            appVersion = "1.0.0",
            activationStatus = "ACTIVE",
            activatedAt = now,
            lastSeenAt = now
        )

        repository.insertDevice(device)
        repository.insertAuditLog(
            AuditLogEntity(
                clientId = clientId,
                licenseId = license.licenseId,
                deviceId = newDeviceId,
                action = "DEVICE_ACTIVATED",
                details = "Device $deviceName ($normalizedPlatform) activated successfully.",
                performedBy = performedBy
            )
        )

        return ActivationResult(true, "ডিভাইস সফলভাবে সক্রিয় করা হয়েছে", device = device)
    }

    suspend fun deactivateDevice(
        repository: GenusPosRepository,
        clientId: String,
        deviceId: String,
        performedBy: String = "Admin"
    ) {
        repository.updateDeviceStatus(deviceId, "DEACTIVATED")
        repository.insertAuditLog(
            AuditLogEntity(
                clientId = clientId,
                deviceId = deviceId,
                action = "DEVICE_DEACTIVATED",
                details = "Device $deviceId deactivated",
                performedBy = performedBy
            )
        )
    }

    suspend fun blockDevice(
        repository: GenusPosRepository,
        clientId: String,
        deviceId: String,
        performedBy: String = "Admin"
    ) {
        repository.updateDeviceStatus(deviceId, "BLOCKED")
        repository.insertAuditLog(
            AuditLogEntity(
                clientId = clientId,
                deviceId = deviceId,
                action = "DEVICE_BLOCKED",
                details = "Device $deviceId blocked",
                performedBy = performedBy
            )
        )
    }
}

object SubscriptionManager {
    fun getSubscriptionStatus(expiryTimeMs: Long, currentTimeMs: Long = System.currentTimeMillis()): String {
        val daysRemaining = (expiryTimeMs - currentTimeMs) / (24 * 3600 * 1000L)
        return when {
            daysRemaining > 30 -> "ACTIVE"
            daysRemaining in 1..30 -> "EXPIRING_SOON"
            else -> "EXPIRED"
        }
    }

    fun getExpiryWarningMessage(expiryTimeMs: Long, currentTimeMs: Long = System.currentTimeMillis()): String? {
        val days = (expiryTimeMs - currentTimeMs) / (24 * 3600 * 1000L)
        return when (days.toInt()) {
            30 -> "আপনার লাইসেন্সের মেয়াদ ৩০ দিন পর শেষ হবে।"
            15 -> "আপনার লাইসেন্সের মেয়াদ ১৫ দিন পর শেষ হবে।"
            7 -> "আপনার লাইসেন্সের মেয়াদ ৭ দিন পর শেষ হবে! অনুগ্রহ করে নবায়ন করুন।"
            3 -> "জরুরী: লাইসেন্সের মেয়াদ ৩ দিনের মধ্যে শেষ হবে!"
            1 -> "সতর্কতা: আগামীকাল লাইসেন্সের মেয়াদ শেষ হচ্ছে!"
            0 -> "সতর্কতা: আজ লাইসেন্সের মেয়াদ শেষ হচ্ছে!"
            else -> if (days < 0) "লাইসেন্সের মেয়াদ শেষ হয়ে গেছে।" else null
        }
    }
}

object OfflineGraceManager {
    fun evaluateOfflineAccess(
        lastValidationTimeMs: Long,
        offlineGraceDays: Int = 7,
        currentTimeMs: Long = System.currentTimeMillis()
    ): Pair<Boolean, String> {
        val gracePeriodMs = offlineGraceDays * 24 * 3600 * 1000L
        val graceUntilMs = lastValidationTimeMs + gracePeriodMs
        val remainingDays = maxOf(0L, (graceUntilMs - currentTimeMs) / (24 * 3600 * 1000L))

        return if (currentTimeMs <= graceUntilMs) {
            Pair(true, "অফলাইন সুবিধা সক্রিয় (অবশিষ্ট সময়: $remainingDays দিন)")
        } else {
            Pair(false, "অফলাইন গ্রেস পিরিয়ড শেষ। লাইসেন্স অনলাইন যাচাই প্রয়োজন।")
        }
    }
}

object RoleSecurityManager {
    fun canManageLicense(role: String): Boolean {
        val r = role.uppercase()
        return r.contains("ADMIN") || r.contains("SUPER") || r.contains("OWNER")
    }

    fun canViewLicense(role: String): Boolean {
        val r = role.uppercase()
        return canManageLicense(r) || r.contains("MANAGER")
    }
}
