package com.example

import com.example.data.license.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CloudLicenseTest {

    private val cloudService: CloudLicenseService = DefaultCloudLicenseService()
    private val testClientId = "GP-CLIENT-88219"
    private val testLicenseKey = "GENUS-BD-7K4P-X92M-8QTR"

    @Before
    fun setup() {
        // Reset Cloud Server Engine state
        CloudLicenseServerEngine.licenses[testLicenseKey]?.apply {
            status = "ACTIVE"
            subscriptionEnd = System.currentTimeMillis() + 365L * 86400000L
        }
        CloudLicenseServerEngine.clients[testClientId]?.status = "ACTIVE"
        CloudLicenseServerEngine.devices.clear()
    }

    @Test
    fun test01_FirstWindowsActivation() = runBlocking {
        val res = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-01", "Windows")
        assertTrue("First Windows activation must succeed", res.success)
    }

    @Test
    fun test02_SecondWindowsActivation() = runBlocking {
        cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-01", "Windows")
        val res2 = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-02", "Windows")
        assertTrue("Second Windows activation must succeed", res2.success)
    }

    @Test
    fun test03_FifthWindowsActivation() = runBlocking {
        for (i in 1..5) {
            val res = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-0$i", "Windows")
            assertTrue("Windows PC #$i activation must succeed", res.success)
        }
    }

    @Test
    fun test04_SixthWindowsActivationRejection() = runBlocking {
        for (i in 1..5) {
            cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-0$i", "Windows")
        }
        val res6 = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-06", "Windows")
        assertFalse("Sixth Windows activation must be rejected", res6.success)
        assertEquals("DEVICE_LIMIT_EXCEEDED", res6.errorCode)
        assertTrue(res6.message.contains("সর্বোচ্চ ৫টি Windows PC"))
    }

    @Test
    fun test05_FirstAndroidActivation() = runBlocking {
        val res = cloudService.activateLicense(testClientId, testLicenseKey, "Samsung-Tab-01", "Android")
        assertTrue("First Android activation must succeed", res.success)
    }

    @Test
    fun test06_SecondAndroidActivationRejection() = runBlocking {
        val res1 = cloudService.activateLicense(testClientId, testLicenseKey, "Samsung-Tab-01", "Android")
        assertTrue(res1.success)

        val res2 = cloudService.activateLicense(testClientId, testLicenseKey, "Samsung-Tab-02", "Android")
        assertFalse("Second Android activation must be rejected", res2.success)
        assertEquals("DEVICE_LIMIT_EXCEEDED", res2.errorCode)
        assertTrue(res2.message.contains("সর্বোচ্চ ১টি Android ডিভাইস"))
    }

    @Test
    fun test07_ExistingDeviceRevalidation() = runBlocking {
        val res1 = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-01", "Windows")
        assertTrue(res1.success)

        val dev = CloudLicenseServerEngine.devices.values.first { it.deviceName == "Win-PC-01" }
        val valRes = cloudService.validateLicense(testClientId, testLicenseKey, dev.id, dev.hardwareFingerprint)
        assertTrue("Existing device validation must succeed", valRes.success)
        assertNotNull(valRes.payload)
    }

    @Test
    fun test08_DeviceReplacement() = runBlocking {
        for (i in 1..5) {
            cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-0$i", "Windows")
        }
        val dev1 = CloudLicenseServerEngine.devices.values.first { it.deviceName == "Win-PC-01" }
        val replaceRes = cloudService.replaceDevice(testClientId, testLicenseKey, dev1.id, "Win-PC-New", "Windows")
        assertTrue("Device replacement must succeed when replacing existing device", replaceRes.success)
    }

    @Test
    fun test09_SuspendedLicense() = runBlocking {
        CloudLicenseServerEngine.handleSuspendLicense(testLicenseKey)
        val res = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-01", "Windows")
        assertFalse("Suspended license must be rejected", res.success)
        assertEquals("LICENSE_SUSPENDED", res.errorCode)
    }

    @Test
    fun test10_ExpiredSubscription() = runBlocking {
        CloudLicenseServerEngine.licenses[testLicenseKey]?.apply {
            status = "ACTIVE"
            subscriptionEnd = System.currentTimeMillis() - 86400000L
        }
        val res = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-01", "Windows")
        assertFalse("Expired license must be rejected", res.success)
        assertEquals("SUBSCRIPTION_EXPIRED", res.errorCode)
    }

    @Test
    fun test11_ValidOfflineGrace() {
        val now = System.currentTimeMillis()
        val (isValid, msg) = OfflineGraceManager.evaluateOfflineAccess(now - (3 * 86400000L), 7, now)
        assertTrue(isValid)
        assertTrue(msg.contains("অফলাইন"))
    }

    @Test
    fun test12_ExpiredOfflineGrace() {
        val now = System.currentTimeMillis()
        val (isValid, msg) = OfflineGraceManager.evaluateOfflineAccess(now - (10 * 86400000L), 7, now)
        assertFalse(isValid)
        assertTrue(msg.contains("শেষ"))
    }

    @Test
    fun test13_InvalidSignature() {
        val tamperedPayload = SignedLicensePayload(
            licenseId = "LIC-01",
            licenseKey = testLicenseKey,
            clientId = testClientId,
            deviceId = "DEV-01",
            deviceType = "WINDOWS",
            subscriptionStatus = "ACTIVE",
            subscriptionExpiry = System.currentTimeMillis() + 100000L,
            offlineGraceUntil = System.currentTimeMillis() + 100000L,
            serverTimestamp = System.currentTimeMillis(),
            nonce = "1234",
            signature = "TAMPERED_INVALID_SIGNATURE_HASH"
        )
        assertFalse("Tampered payload signature must be rejected", LicenseSignatureUtil.verifySignature(tamperedPayload))
    }

    @Test
    fun test14_InvalidLicenseKey() = runBlocking {
        val res = cloudService.activateLicense(testClientId, "INVALID-KEY-1234", "Win-PC-01", "Windows")
        assertFalse("Invalid license key format must be rejected", res.success)
        assertEquals("INVALID_KEY_FORMAT", res.errorCode)
    }

    @Test
    fun test15_DuplicateActivationRequest() = runBlocking {
        val res1 = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-01", "Windows")
        assertTrue(res1.success)

        val res2 = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-01", "Windows")
        assertTrue("Duplicate activation for same device fingerprint must succeed without consuming extra quota", res2.success)
        assertEquals(1, CloudLicenseServerEngine.devices.values.count { it.status == "ACTIVE" })
    }

    @Test
    fun test16_ConcurrentActivationRequests() = runBlocking {
        val jobs = (1..10).map { index ->
            async {
                cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-$index", "Windows")
            }
        }
        val results = jobs.awaitAll()
        val successCount = results.count { it.success }
        assertEquals("Only 5 activations must succeed concurrently", 5, successCount)
    }

    @Test
    fun test17_ServerTimeoutAndFallback() = runBlocking {
        val actRes = cloudService.activateLicense(testClientId, testLicenseKey, "Win-PC-Offline", "Windows")
        assertTrue(actRes.success)
        val devId = CloudLicenseServerEngine.devices.values.first { it.deviceName == "Win-PC-Offline" }.id
        val offlinePayload = cloudService.requestOfflineAuthorization(testClientId, testLicenseKey, devId)
        assertNotNull("Server must provide offline authorization token for fallback", offlinePayload)
    }

    @Test
    fun test18_NetworkUnavailableFallback() {
        val now = System.currentTimeMillis()
        val lastVal = now - (2 * 86400000L) // 2 days ago
        val (isValid, _) = OfflineGraceManager.evaluateOfflineAccess(lastVal, 7, now)
        assertTrue("System must allow local POS operation during internet outage within 7-day grace", isValid)
    }

    @Test
    fun test19_AdminAuthorization() {
        assertTrue(RoleSecurityManager.canManageLicense("Super Admin"))
        assertTrue(RoleSecurityManager.canManageLicense("Pharmacy Owner/Admin"))
    }

    @Test
    fun test20_CashierAuthorizationRejection() {
        assertFalse("Cashier must not be authorized to manage licenses", RoleSecurityManager.canManageLicense("Cashier"))
        assertFalse("Cashier must not be authorized to view sensitive license credentials", RoleSecurityManager.canViewLicense("Cashier"))
    }
}
