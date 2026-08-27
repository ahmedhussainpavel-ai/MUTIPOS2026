package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.AppDatabase
import com.example.data.entity.*
import com.example.data.repository.GenusPosRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PharmacySimulationTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: GenusPosRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = GenusPosRepository(
            clientDao = db.clientDao(),
            subscriptionDao = db.subscriptionDao(),
            deviceDao = db.deviceDao(),
            userDao = db.userDao(),
            auditLogDao = db.auditLogDao(),
            medicineDao = db.medicineDao(),
            medicineBatchDao = db.medicineBatchDao(),
            customerDao = db.customerDao(),
            invoiceDao = db.invoiceDao(),
            saleItemDao = db.saleItemDao(),
            customerLedgerDao = db.customerLedgerDao(),
            holdBillDao = db.holdBillDao(),
            posSettingsDao = db.posSettingsDao(),
            companyDao = db.companyDao(),
            genericDao = db.genericDao(),
            categoryDao = db.categoryDao(),
            stockMovementDao = db.stockMovementDao(),
            pendingStockDao = db.pendingStockDao(),
            supplierDao = db.supplierDao(),
            purchaseInvoiceDao = db.purchaseInvoiceDao(),
            purchaseItemDao = db.purchaseItemDao(),
            supplierLedgerDao = db.supplierLedgerDao(),
            purchaseReturnDao = db.purchaseReturnDao(),
            salesReturnDao = db.salesReturnDao(),
            expenseCategoryDao = db.expenseCategoryDao(),
            expenseDao = db.expenseDao(),
            cashTransactionDao = db.cashTransactionDao(),
            licenseDao = db.licenseDao()
        )
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun test01_PurchaseAndStockIngestion() = runBlocking {
        val medicine = MedicineEntity(
            medicineId = "MED-001",
            name = "Napa 500mg",
            genericName = "Paracetamol",
            companyName = "Beximco Pharmaceuticals",
            barcode = "880123456789",
            productCode = "PROD-001",
            sellingPrice = 1.20,
            unitCost = 0.80,
            strength = "500mg"
        )
        repository.insertMedicine(medicine)

        val batch1 = MedicineBatchEntity(
            batchId = "BATCH-A1",
            medicineId = "MED-001",
            batchNumber = "A101",
            expiryDate = "12/2026",
            expiryMillis = System.currentTimeMillis() + (180L * 24 * 3600 * 1000),
            stockQuantity = 100,
            availableQuantity = 100,
            purchaseCost = 0.80,
            salePrice = 1.20
        )
        repository.addStockBatch(batch1, "PURCHASE", "Initial Stock Ingestion", "ADMIN-01", "Admin")

        val retrievedMed = repository.getMedicineById("MED-001")
        assertNotNull(retrievedMed)

        val batches = repository.getAllBatchesForMedicine("MED-001")
        assertEquals(1, batches.size)
        assertEquals(100, batches[0].stockQuantity)
    }

    @Test
    fun test02_MultiBatchFEFOSorting() = runBlocking {
        val medicine = MedicineEntity(
            medicineId = "MED-FEFO",
            name = "Aztor 10mg",
            genericName = "Atorvastatin",
            companyName = "Square Pharma",
            barcode = "880987654321",
            productCode = "PROD-FEFO",
            sellingPrice = 15.0,
            unitCost = 10.0,
            strength = "10mg"
        )
        repository.insertMedicine(medicine)

        val now = System.currentTimeMillis()
        val nearExpiryBatch = MedicineBatchEntity(
            batchId = "BATCH-EARLY",
            medicineId = "MED-FEFO",
            batchNumber = "B-EARLY",
            expiryDate = "09/2026",
            expiryMillis = now + (30L * 24 * 3600 * 1000),
            stockQuantity = 50,
            availableQuantity = 50,
            purchaseCost = 10.0,
            salePrice = 15.0
        )
        val laterExpiryBatch = MedicineBatchEntity(
            batchId = "BATCH-LATER",
            medicineId = "MED-FEFO",
            batchNumber = "B-LATER",
            expiryDate = "08/2027",
            expiryMillis = now + (365L * 24 * 3600 * 1000),
            stockQuantity = 100,
            availableQuantity = 100,
            purchaseCost = 11.0,
            salePrice = 15.0
        )

        repository.addStockBatch(laterExpiryBatch, "PURCHASE", "Purchase 2", "ADMIN-01", "Admin")
        repository.addStockBatch(nearExpiryBatch, "PURCHASE", "Purchase 1", "ADMIN-01", "Admin")

        val sortedBatches = repository.getValidBatchesForMedicineFEFO("MED-FEFO")
        assertEquals(2, sortedBatches.size)
        assertEquals("BATCH-EARLY", sortedBatches[0].batchId)
    }

    @Test
    fun test03_CustomerLedgerAndDueCollection() = runBlocking {
        val customer = CustomerEntity(
            customerId = "CUST-101",
            name = "Rahim Uddin",
            phone = "01700000000",
            dueBalance = 500.0
        )
        repository.insertCustomer(customer)

        val initialCust = repository.getCustomerById("CUST-101")
        assertNotNull(initialCust)
        assertEquals(500.0, initialCust!!.dueBalance, 0.01)
    }

    @Test
    fun test04_ExpenseAndCashBookTransaction() = runBlocking {
        val expenseCat = ExpenseCategoryEntity(
            categoryId = "CAT-E1",
            categoryName = "Electricity Bill"
        )
        repository.insertExpenseCategory(expenseCat)

        val expense = ExpenseEntity(
            expenseId = "EXP-001",
            expenseNo = "EXP-2026-001",
            categoryId = "CAT-E1",
            categoryName = "Electricity Bill",
            title = "Monthly Bill",
            amount = 1500.0,
            paymentMethod = "CASH",
            expenseDate = "2026-08-09",
            createdBy = "Admin"
        )
        repository.insertExpense(expense)

        val allExpenses = repository.getAllExpenses().first()
        assertEquals(1, allExpenses.size)
        assertEquals(1500.0, allExpenses[0].amount, 0.01)
    }

    @Test
    fun test05_FullDaySimulationReconciliation() = runBlocking {
        val med = MedicineEntity(
            medicineId = "SIM-MED-1",
            name = "Seclo 20mg Capsule",
            genericName = "Omeprazole",
            companyName = "Square Pharmaceuticals",
            barcode = "880555444333",
            productCode = "PROD-SIM",
            sellingPrice = 6.0,
            unitCost = 4.0,
            strength = "20mg"
        )
        repository.insertMedicine(med)

        val batch = MedicineBatchEntity(
            batchId = "SIM-BATCH-1",
            medicineId = "SIM-MED-1",
            batchNumber = "SIM-B101",
            expiryDate = "12/2026",
            expiryMillis = System.currentTimeMillis() + (120L * 24 * 3600 * 1000),
            stockQuantity = 200,
            availableQuantity = 200,
            purchaseCost = 4.0,
            salePrice = 6.0
        )
        repository.addStockBatch(batch, "OPENING_STOCK", "Opening balance", "USER-1", "Pharmacist")

        val adjustSuccess = repository.adjustStock("SIM-MED-1", "SIM-BATCH-1", 180, "Damage box removed", "USER-1", "Pharmacist")
        assertTrue(adjustSuccess)

        val updatedBatch = repository.getAllBatchesForMedicine("SIM-MED-1")[0]
        assertEquals(180, updatedBatch.stockQuantity)

        val logs = repository.getAllAuditLogs().first()
        assertTrue(logs.isNotEmpty())
    }
}
