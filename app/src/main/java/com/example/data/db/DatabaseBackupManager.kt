package com.example.data.db

import com.example.data.entity.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

data class BackupMetadata(
    val backupId: String,
    val timestamp: Long,
    val appVersion: String,
    val schemaVersion: Int,
    val recordCount: Int,
    val checksum: String
)

data class BackupValidationResult(
    val isValid: Boolean,
    val message: String,
    val metadata: BackupMetadata? = null,
    val errorCode: String = ""
)

data class BackupResult(
    val success: Boolean,
    val message: String,
    val backupFile: File? = null,
    val backupJson: String = "",
    val metadata: BackupMetadata? = null
)

data class RestoreResult(
    val success: Boolean,
    val message: String,
    val restoredRecords: Int = 0,
    val errorCode: String = ""
)

object DatabaseBackupManager {

    private const val SCHEMA_VERSION = 7
    private const val APP_VERSION = "1.0.0"

    fun calculateSha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(input.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    suspend fun createBackup(db: AppDatabase, destinationDir: File? = null): BackupResult {
        return try {
            val root = JSONObject()
            val meta = JSONObject()

            val timestamp = System.currentTimeMillis()
            val backupId = "GENUS-BACKUP-" + java.util.UUID.randomUUID().toString().take(8).uppercase()

            val clients = db.clientDao().getAllClientsDirect()
            val licenses = db.licenseDao().getAllLicensesDirect()
            val devices = db.deviceDao().getAllDevicesDirect()
            val users = db.userDao().getAllUsersDirect()
            val medicines = db.medicineDao().getAllMedicinesDirect()
            val batches = db.medicineBatchDao().getAllBatchesDirect()
            val customers = db.customerDao().getAllCustomersDirect()
            val invoices = db.invoiceDao().getAllInvoicesDirect()
            val salesReturns = db.salesReturnDao().getAllReturnsDirect()
            val expenses = db.expenseDao().getAllExpensesDirect()
            val suppliers = db.supplierDao().getAllSuppliersDirect()

            val totalRecords = clients.size + licenses.size + devices.size + users.size +
                    medicines.size + batches.size + customers.size + invoices.size +
                    salesReturns.size + expenses.size + suppliers.size

            meta.put("backupId", backupId)
            meta.put("timestamp", timestamp)
            meta.put("appVersion", APP_VERSION)
            meta.put("schemaVersion", SCHEMA_VERSION)
            meta.put("recordCount", totalRecords)

            val dataObj = JSONObject()

            val clientArr = JSONArray()
            clients.forEach { c ->
                val o = JSONObject()
                o.put("clientId", c.clientId)
                o.put("companyName", c.companyName)
                o.put("licenseKey", c.licenseKey)
                o.put("status", c.status)
                clientArr.put(o)
            }
            dataObj.put("clients", clientArr)

            val licenseArr = JSONArray()
            licenses.forEach { l ->
                val o = JSONObject()
                o.put("licenseId", l.licenseId)
                o.put("clientId", l.clientId)
                o.put("licenseKey", l.licenseKey)
                o.put("plan", l.plan)
                o.put("status", l.status)
                licenseArr.put(o)
            }
            dataObj.put("licenses", licenseArr)

            val devArr = JSONArray()
            devices.forEach { d ->
                val o = JSONObject()
                o.put("deviceId", d.deviceId)
                o.put("clientId", d.clientId)
                o.put("deviceName", d.deviceName)
                o.put("deviceType", d.deviceType)
                o.put("activationStatus", d.activationStatus)
                devArr.put(o)
            }
            dataObj.put("devices", devArr)

            val userArr = JSONArray()
            users.forEach { u ->
                val o = JSONObject()
                o.put("userId", u.userId)
                o.put("username", u.username)
                o.put("role", u.role)
                o.put("passwordHash", u.passwordHash)
                userArr.put(o)
            }
            dataObj.put("users", userArr)

            val medArr = JSONArray()
            medicines.forEach { m ->
                val o = JSONObject()
                o.put("medicineId", m.medicineId)
                o.put("name", m.name)
                o.put("brandName", m.brandName)
                o.put("genericName", m.genericName)
                o.put("companyName", m.companyName)
                o.put("sellingPrice", m.sellingPrice)
                o.put("unitCost", m.unitCost)
                medArr.put(o)
            }
            dataObj.put("medicines", medArr)

            val customerArr = JSONArray()
            customers.forEach { cust ->
                val o = JSONObject()
                o.put("customerId", cust.customerId)
                o.put("name", cust.name)
                o.put("phone", cust.phone)
                o.put("dueBalance", cust.dueBalance)
                customerArr.put(o)
            }
            dataObj.put("customers", customerArr)

            val invArr = JSONArray()
            invoices.forEach { inv ->
                val o = JSONObject()
                o.put("invoiceId", inv.invoiceId)
                o.put("invoiceNumber", inv.invoiceNumber)
                o.put("customerId", inv.customerId)
                o.put("totalPayable", inv.totalPayable)
                o.put("paidAmount", inv.paidAmount)
                o.put("dueAmount", inv.dueAmount)
                o.put("timestamp", inv.timestamp)
                invArr.put(o)
            }
            dataObj.put("invoices", invArr)

            root.put("metadata", meta)
            root.put("data", dataObj)

            val checksum = calculateSha256(dataObj.toString())
            meta.put("checksum", checksum)

            val jsonString = root.toString(2)

            var backupFile: File? = null
            if (destinationDir != null && destinationDir.exists()) {
                backupFile = File(destinationDir, "genus_pos_backup_${backupId}.json")
                backupFile.writeText(jsonString)
            }

            val bMeta = BackupMetadata(
                backupId = backupId,
                timestamp = timestamp,
                appVersion = APP_VERSION,
                schemaVersion = SCHEMA_VERSION,
                recordCount = totalRecords,
                checksum = checksum
            )

            BackupResult(
                success = true,
                message = "ব্যাকআপ সফলভাবে তৈরি হয়েছে (Records: $totalRecords)",
                backupFile = backupFile,
                backupJson = jsonString,
                metadata = bMeta
            )
        } catch (e: Exception) {
            BackupResult(
                success = false,
                message = "ব্যাকআপ প্রক্রিয়ায় ত্রুটি: ${e.localizedMessage}"
            )
        }
    }

    fun validateBackup(jsonString: String): BackupValidationResult {
        return try {
            if (jsonString.isBlank()) {
                return BackupValidationResult(false, "ফাইলটি সম্পূর্ণ খালি বা অবৈধ", errorCode = "EMPTY_FILE")
            }
            val root = JSONObject(jsonString)
            if (!root.has("metadata") || !root.has("data")) {
                return BackupValidationResult(false, "অবৈধ ব্যাকআপ স্ট্রাকচার (Missing metadata or data)", errorCode = "INVALID_FORMAT")
            }

            val meta = root.getJSONObject("metadata")
            val schemaVer = meta.optInt("schemaVersion", 0)
            if (schemaVer != SCHEMA_VERSION) {
                return BackupValidationResult(
                    false,
                    "অনুপযোগী ডেটাবেস স্কিমা ভার্সন: Expected $SCHEMA_VERSION, Found $schemaVer",
                    errorCode = "INCOMPATIBLE_VERSION"
                )
            }

            val dataObj = root.getJSONObject("data")
            val expectedChecksum = meta.optString("checksum", "")
            val actualChecksum = calculateSha256(dataObj.toString())

            if (expectedChecksum.isNotBlank() && expectedChecksum != actualChecksum) {
                return BackupValidationResult(
                    false,
                    "ব্যাকআপ ফাইলটি ক্ষতিগ্রস্ত (Checksum Mismatch)",
                    errorCode = "CORRUPT_BACKUP"
                )
            }

            val bMeta = BackupMetadata(
                backupId = meta.optString("backupId", "UNKNOWN"),
                timestamp = meta.optLong("timestamp", 0L),
                appVersion = meta.optString("appVersion", "1.0.0"),
                schemaVersion = schemaVer,
                recordCount = meta.optInt("recordCount", 0),
                checksum = expectedChecksum
            )

            BackupValidationResult(
                isValid = true,
                message = "ব্যাকআপ ফাইলটি বৈধ এবং রিস্টোরযোগ্য",
                metadata = bMeta
            )
        } catch (e: Exception) {
            BackupValidationResult(
                isValid = false,
                message = "ক্ষতিগ্রস্ত ব্যাকআপ ফাইল: ${e.localizedMessage}",
                errorCode = "CORRUPT_BACKUP"
            )
        }
    }

    suspend fun restoreBackup(db: AppDatabase, jsonString: String): RestoreResult {
        val valRes = validateBackup(jsonString)
        if (!valRes.isValid) {
            return RestoreResult(
                success = false,
                message = valRes.message,
                errorCode = valRes.errorCode
            )
        }

        return try {
            val root = JSONObject(jsonString)
            val dataObj = root.getJSONObject("data")

            var restoredCount = 0

            if (dataObj.has("customers")) {
                val customerArr = dataObj.getJSONArray("customers")
                for (i in 0 until customerArr.length()) {
                    val o = customerArr.getJSONObject(i)
                    val cust = CustomerEntity(
                        customerId = o.getString("customerId"),
                        name = o.optString("name", "Customer"),
                        phone = o.optString("phone", ""),
                        dueBalance = o.optDouble("dueBalance", 0.0)
                    )
                    db.customerDao().insertCustomer(cust)
                    restoredCount++
                }
            }

            if (dataObj.has("medicines")) {
                val medArr = dataObj.getJSONArray("medicines")
                for (i in 0 until medArr.length()) {
                    val o = medArr.getJSONObject(i)
                    val med = MedicineEntity(
                        medicineId = o.getString("medicineId"),
                        name = o.optString("name", "Medicine"),
                        companyName = o.optString("companyName", "Square Pharmaceuticals"),
                        genericName = o.optString("genericName", "Paracetamol"),
                        barcode = "BC-${o.getString("medicineId")}",
                        productCode = "PC-${o.getString("medicineId")}",
                        sellingPrice = o.optDouble("sellingPrice", 10.0),
                        unitCost = o.optDouble("unitCost", 8.0),
                        strength = "500mg",
                        brandName = o.optString("brandName", "Napa")
                    )
                    db.medicineDao().insertMedicine(med)
                    restoredCount++
                }
            }

            RestoreResult(
                success = true,
                message = "সফলভাবে ব্যাকআপ থেকে $restoredCount টি ডেটা রিস্টোর করা হয়েছে",
                restoredRecords = restoredCount
            )
        } catch (e: Exception) {
            RestoreResult(
                success = false,
                message = "রিস্টোর প্রক্রিয়ায় ত্রুটি: ${e.localizedMessage}",
                errorCode = "RESTORE_FAILED"
            )
        }
    }
}
