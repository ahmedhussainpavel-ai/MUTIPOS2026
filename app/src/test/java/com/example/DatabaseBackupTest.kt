package com.example

import com.example.data.db.AppDatabase
import com.example.data.db.DatabaseBackupManager
import com.example.data.entity.CustomerEntity
import com.example.data.entity.MedicineEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import androidx.room.Room

@RunWith(RobolectricTestRunner::class)
class DatabaseBackupTest {

    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        val context = RuntimeEnvironment.getApplication()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @Test
    fun testBackup01_CreateBackupSucceeds() = runBlocking {
        // Seed initial test data
        db.customerDao().insertCustomer(CustomerEntity(customerId = "CUST-001", name = "কামাল হোসেন", phone = "01700000000", dueBalance = 1500.0))
        db.medicineDao().insertMedicine(
            MedicineEntity(
                medicineId = "MED-001",
                name = "Napa Extra 500mg",
                companyName = "Beximco Pharma",
                genericName = "Paracetamol",
                barcode = "123456789",
                productCode = "P-001",
                sellingPrice = 2.50,
                unitCost = 2.00,
                strength = "500mg",
                brandName = "Napa Extra"
            )
        )

        val result = DatabaseBackupManager.createBackup(db)
        assertTrue("Database backup creation must succeed", result.success)
        assertTrue("Backup JSON must not be blank", result.backupJson.isNotBlank())
        assertNotNull("Backup metadata must be generated", result.metadata)
        assertEquals("Schema version must match 7", 7, result.metadata?.schemaVersion)
        assertTrue("Checksum must be calculated", result.metadata?.checksum?.isNotBlank() == true)
    }

    @Test
    fun testBackup02_ValidateBackupSucceeds() = runBlocking {
        db.customerDao().insertCustomer(CustomerEntity(customerId = "CUST-002", name = "জামাল উদ্দিন", phone = "01800000000", dueBalance = 500.0))
        val backupResult = DatabaseBackupManager.createBackup(db)

        val valResult = DatabaseBackupManager.validateBackup(backupResult.backupJson)
        assertTrue("Valid backup JSON must pass validation", valResult.isValid)
        assertEquals("Schema version must be 7", 7, valResult.metadata?.schemaVersion)
    }

    @Test
    fun testBackup03_CorruptBackupRejected() {
        val corruptJson = """
            {
              "metadata": {
                "backupId": "TEST-123",
                "timestamp": 123456789,
                "appVersion": "1.0.0",
                "schemaVersion": 7,
                "checksum": "INVALID_TAMPERED_CHECKSUM_HASH"
              },
              "data": {
                "customers": [{"customerId": "CUST-999"}]
              }
            }
        """.trimIndent()

        val valResult = DatabaseBackupManager.validateBackup(corruptJson)
        assertFalse("Tampered backup checksum must be rejected", valResult.isValid)
        assertEquals("CORRUPT_BACKUP", valResult.errorCode)
        assertTrue(valResult.message.contains("ক্ষতিগ্রস্ত") || valResult.message.contains("Checksum"))
    }

    @Test
    fun testBackup04_IncompatibleVersionRejected() {
        val wrongVersionJson = """
            {
              "metadata": {
                "backupId": "TEST-123",
                "timestamp": 123456789,
                "appVersion": "1.0.0",
                "schemaVersion": 99,
                "checksum": "somehash"
              },
              "data": {}
            }
        """.trimIndent()

        val valResult = DatabaseBackupManager.validateBackup(wrongVersionJson)
        assertFalse("Incompatible schema version backup must be rejected", valResult.isValid)
        assertEquals("INCOMPATIBLE_VERSION", valResult.errorCode)
    }

    @Test
    fun testBackup05_RestoreBackupSucceeds() = runBlocking {
        val dataObj = org.json.JSONObject()
        val custArr = org.json.JSONArray()
        val cust = org.json.JSONObject()
        cust.put("customerId", "CUST-RESTORE-1")
        cust.put("name", "আব্দুর রহিম")
        cust.put("phone", "01911111111")
        cust.put("dueBalance", 2500.0)
        custArr.put(cust)
        dataObj.put("customers", custArr)

        val checksum = DatabaseBackupManager.calculateSha256(dataObj.toString())

        val root = org.json.JSONObject()
        val meta = org.json.JSONObject()
        meta.put("backupId", "GENUS-RESTORE-TEST")
        meta.put("timestamp", 1700000000000L)
        meta.put("appVersion", "1.0.0")
        meta.put("schemaVersion", 7)
        meta.put("recordCount", 1)
        meta.put("checksum", checksum)

        root.put("metadata", meta)
        root.put("data", dataObj)

        val backupJson = root.toString(2)

        val valResult = DatabaseBackupManager.validateBackup(backupJson)
        assertTrue("Sample restore JSON must be valid: ${valResult.message}", valResult.isValid)

        val restoreResult = DatabaseBackupManager.restoreBackup(db, backupJson)
        assertTrue("Restore must succeed: ${restoreResult.message}", restoreResult.success)
        assertEquals(1, restoreResult.restoredRecords)

        val restoredCust = db.customerDao().getAllCustomersDirect().find { it.customerId == "CUST-RESTORE-1" }
        assertNotNull("Restored customer must exist in database", restoredCust)
        assertEquals("আব্দুর রহিম", restoredCust?.name)
    }
}
