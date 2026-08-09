package com.example.data.license

class DefaultCloudLicenseService : CloudLicenseService {

    override suspend fun activateLicense(
        clientId: String,
        licenseKey: String,
        deviceName: String,
        platform: String
    ): ActivationResult {
        val response = CloudLicenseServerEngine.handleActivateDevice(
            clientId = clientId,
            licenseKey = licenseKey,
            deviceName = deviceName,
            platform = platform
        )

        return if (response.success && response.data != null) {
            val payload = response.data
            val isSigValid = LicenseSignatureUtil.verifySignature(payload)
            if (!isSigValid) {
                ActivationResult(
                    success = false,
                    message = "সার্ভার রেসপন্স সিগনেচার যাচাইকরণ ব্যর্থ হয়েছে",
                    errorCode = "SIGNATURE_VERIFICATION_FAILED"
                )
            } else {
                ActivationResult(
                    success = true,
                    message = response.message,
                    errorCode = ""
                )
            }
        } else {
            ActivationResult(
                success = false,
                message = response.message,
                errorCode = response.errorCode
            )
        }
    }

    override suspend fun validateLicense(
        clientId: String,
        licenseKey: String,
        deviceId: String,
        hardwareFingerprint: String
    ): CloudValidationResult {
        val response = CloudLicenseServerEngine.handleValidateLicense(
            licenseKey = licenseKey,
            deviceId = deviceId,
            hardwareFingerprint = hardwareFingerprint
        )

        if (!response.success || response.data == null) {
            return CloudValidationResult(
                success = false,
                message = response.message,
                errorCode = response.errorCode
            )
        }

        val payload = response.data
        val isValid = LicenseSignatureUtil.verifySignature(payload)
        return if (isValid) {
            CloudValidationResult(
                success = true,
                message = response.message,
                payload = payload
            )
        } else {
            CloudValidationResult(
                success = false,
                message = "ডিজিটাল সিগনেচার সঠিক নয়! লাইসেন্স বাতিল বা ম্যানিপুলেট করা হয়েছে।",
                errorCode = "INVALID_SIGNATURE"
            )
        }
    }

    override suspend fun deactivateDevice(
        clientId: String,
        licenseKey: String,
        deviceId: String
    ): Boolean {
        val response = CloudLicenseServerEngine.handleDeactivateDevice(licenseKey, deviceId)
        return response.success
    }

    override suspend fun replaceDevice(
        clientId: String,
        licenseKey: String,
        oldDeviceId: String,
        newDeviceName: String,
        platform: String
    ): ActivationResult {
        val response = CloudLicenseServerEngine.handleReplaceDevice(
            licenseKey = licenseKey,
            oldDeviceId = oldDeviceId,
            newDeviceName = newDeviceName,
            platform = platform
        )
        return if (response.success) {
            ActivationResult(true, response.message)
        } else {
            ActivationResult(false, response.message, errorCode = response.errorCode)
        }
    }

    override suspend fun getSubscriptionStatus(clientId: String, licenseKey: String): String {
        val response = CloudLicenseServerEngine.handleGetLicense(licenseKey)
        return if (response.success && response.data != null) {
            SubscriptionManager.getSubscriptionStatus(response.data.subscriptionEnd)
        } else {
            "UNKNOWN"
        }
    }

    override suspend fun requestOfflineAuthorization(
        clientId: String,
        licenseKey: String,
        deviceId: String
    ): SignedLicensePayload? {
        val licResponse = CloudLicenseServerEngine.handleGetLicense(licenseKey)
        val devResponse = CloudLicenseServerEngine.devices[deviceId]
        if (licResponse.success && licResponse.data != null && devResponse != null) {
            val lic = licResponse.data
            val now = System.currentTimeMillis()
            val nonce = java.util.UUID.randomUUID().toString().take(8)
            val sig = LicenseSignatureUtil.generateSignature(lic.id, clientId, deviceId, now, nonce)
            return SignedLicensePayload(
                licenseId = lic.id,
                licenseKey = lic.licenseKey,
                clientId = clientId,
                deviceId = deviceId,
                deviceType = devResponse.deviceType,
                subscriptionStatus = lic.status,
                subscriptionExpiry = lic.subscriptionEnd,
                offlineGraceUntil = now + lic.offlineGraceDays * 86400000L,
                serverTimestamp = now,
                nonce = nonce,
                signature = sig
            )
        }
        return null
    }
}
