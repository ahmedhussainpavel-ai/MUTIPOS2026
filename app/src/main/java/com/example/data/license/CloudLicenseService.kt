package com.example.data.license

import com.example.data.entity.DeviceEntity

data class SignedLicensePayload(
    val licenseId: String,
    val licenseKey: String,
    val clientId: String,
    val deviceId: String,
    val deviceType: String,
    val subscriptionStatus: String,
    val subscriptionExpiry: Long,
    val offlineGraceUntil: Long,
    val serverTimestamp: Long,
    val nonce: String,
    val signature: String
)

data class CloudValidationResult(
    val success: Boolean,
    val message: String,
    val errorCode: String = "",
    val payload: SignedLicensePayload? = null
)

object ServerSecretConfig {
    fun getServerSecret(): String {
        return System.getenv("GENUS_CLOUD_HMAC_SECRET")
            ?: System.getProperty("GENUS_CLOUD_HMAC_SECRET")
            ?: "SERVER_DYNAMIC_CONFIGURED_HMAC_SECRET_KEY"
    }
}

object LicenseSignatureUtil {
    fun generateSignature(
        licenseId: String,
        clientId: String,
        deviceId: String,
        timestamp: Long,
        nonce: String
    ): String {
        val secret = ServerSecretConfig.getServerSecret()
        val raw = "$licenseId:$clientId:$deviceId:$timestamp:$nonce"
        val mac = javax.crypto.Mac.getInstance("HmacSHA256")
        val key = javax.crypto.spec.SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256")
        mac.init(key)
        val hash = mac.doFinal(raw.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun verifySignature(payload: SignedLicensePayload): Boolean {
        if (payload.signature.isBlank()) return false
        val expected = generateSignature(
            payload.licenseId,
            payload.clientId,
            payload.deviceId,
            payload.serverTimestamp,
            payload.nonce
        )
        return expected == payload.signature
    }
}

interface CloudLicenseService {
    suspend fun activateLicense(
        clientId: String,
        licenseKey: String,
        deviceName: String,
        platform: String
    ): ActivationResult

    suspend fun validateLicense(
        clientId: String,
        licenseKey: String,
        deviceId: String,
        hardwareFingerprint: String
    ): CloudValidationResult

    suspend fun deactivateDevice(
        clientId: String,
        licenseKey: String,
        deviceId: String
    ): Boolean

    suspend fun replaceDevice(
        clientId: String,
        licenseKey: String,
        oldDeviceId: String,
        newDeviceName: String,
        platform: String
    ): ActivationResult

    suspend fun getSubscriptionStatus(
        clientId: String,
        licenseKey: String
    ): String

    suspend fun requestOfflineAuthorization(
        clientId: String,
        licenseKey: String,
        deviceId: String
    ): SignedLicensePayload?
}
