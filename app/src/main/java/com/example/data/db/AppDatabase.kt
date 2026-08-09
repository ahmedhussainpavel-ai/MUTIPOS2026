package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.*
import com.example.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ClientEntity::class,
        LicenseEntity::class,
        SubscriptionEntity::class,
        DeviceEntity::class,
        UserEntity::class,
        AuditLogEntity::class,
        MedicineEntity::class,
        MedicineBatchEntity::class,
        CustomerEntity::class,
        InvoiceEntity::class,
        SaleItemEntity::class,
        CustomerLedgerEntity::class,
        HoldBillEntity::class,
        PosSettingsEntity::class,
        CompanyEntity::class,
        GenericEntity::class,
        CategoryEntity::class,
        StockMovementEntity::class,
        PendingStockEntity::class,
        SupplierEntity::class,
        PurchaseInvoiceEntity::class,
        PurchaseItemEntity::class,
        SupplierLedgerEntity::class,
        PurchaseReturnEntity::class,
        PurchaseReturnItemEntity::class,
        SalesReturnEntity::class,
        SalesReturnItemEntity::class,
        ExpenseCategoryEntity::class,
        ExpenseEntity::class,
        CashTransactionEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun clientDao(): ClientDao
    abstract fun licenseDao(): LicenseDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun deviceDao(): DeviceDao
    abstract fun userDao(): UserDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun medicineDao(): MedicineDao
    abstract fun medicineBatchDao(): MedicineBatchDao
    abstract fun customerDao(): CustomerDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun saleItemDao(): SaleItemDao
    abstract fun customerLedgerDao(): CustomerLedgerDao
    abstract fun holdBillDao(): HoldBillDao
    abstract fun posSettingsDao(): PosSettingsDao
    abstract fun companyDao(): CompanyDao
    abstract fun genericDao(): GenericDao
    abstract fun categoryDao(): CategoryDao
    abstract fun stockMovementDao(): StockMovementDao
    abstract fun pendingStockDao(): PendingStockDao
    abstract fun supplierDao(): SupplierDao
    abstract fun purchaseInvoiceDao(): PurchaseInvoiceDao
    abstract fun purchaseItemDao(): PurchaseItemDao
    abstract fun supplierLedgerDao(): SupplierLedgerDao
    abstract fun purchaseReturnDao(): PurchaseReturnDao
    abstract fun salesReturnDao(): SalesReturnDao
    abstract fun expenseCategoryDao(): ExpenseCategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun cashTransactionDao(): CashTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "genus_pos_db"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }
        }

        private suspend fun populateDatabase(db: AppDatabase) {
            val clientId = "GP-CLIENT-88219"

            // Seed Client
            db.clientDao().insertClient(
                ClientEntity(
                    clientId = clientId,
                    clientCode = "CL-88219",
                    companyName = "মেসার্স আল-মদীনা ফার্মেসী",
                    businessName = "মেসার্স আল-মদীনা ফার্মেসী",
                    ownerName = "মোহাম্মদ রফিকুল ইসলাম",
                    phone = "01711-987654",
                    mobile = "01711-987654",
                    email = "almadina@genuspos.bd",
                    address = "মিরপুর-১০, ঢাকা-১২১৬",
                    pharmacyLicenseNumber = "DGDA-DHK-2025-08129",
                    licenseKey = "GENUS-BD-7K4P-X92M-8QTR",
                    status = "ACTIVE"
                )
            )

            // Seed License
            val licenseId = "LIC-BD-88219"
            db.licenseDao().insertLicense(
                LicenseEntity(
                    licenseId = licenseId,
                    clientId = clientId,
                    licenseKey = "GENUS-BD-7K4P-X92M-8QTR",
                    plan = "12 Months",
                    status = "ACTIVE",
                    maxWindowsDevices = 5,
                    maxAndroidDevices = 1,
                    subscriptionStart = System.currentTimeMillis() - 30L * 86400000L,
                    subscriptionEnd = System.currentTimeMillis() + 335L * 86400000L,
                    offlineGraceDays = 7,
                    lastSuccessfulValidation = System.currentTimeMillis()
                )
            )

            // Seed Subscription
            db.subscriptionDao().insertSubscription(
                SubscriptionEntity(
                    subscriptionId = "SUB-2026-001",
                    clientId = clientId,
                    planId = "Professional Plan (5 PC + 1 Mobile)",
                    startDate = "2026-01-01",
                    expiryDate = "2026-12-31",
                    status = "Active",
                    autoRenew = true,
                    gracePeriodDays = 7,
                    offlineToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.genus_signed_offline_token_2026"
                )
            )

            // Seed Devices (3 PCs out of 5, 1 Android Mobile out of 1)
            val now = System.currentTimeMillis()
            db.deviceDao().insertDevice(
                DeviceEntity(
                    deviceId = "PC-MAIN-COUNTER-01",
                    clientId = clientId,
                    platform = "Windows",
                    deviceName = "Counter-01 Desktop (Tauri)",
                    activationStatus = "Active",
                    activatedAt = now - 864000000L,
                    lastSeenAt = now
                )
            )
            db.deviceDao().insertDevice(
                DeviceEntity(
                    deviceId = "PC-STORE-DESK-02",
                    clientId = clientId,
                    platform = "Windows",
                    deviceName = "Store Room PC-02",
                    activationStatus = "Active",
                    activatedAt = now - 432000000L,
                    lastSeenAt = now - 3600000L
                )
            )
            db.deviceDao().insertDevice(
                DeviceEntity(
                    deviceId = "PC-BACKOFFICE-03",
                    clientId = clientId,
                    platform = "Windows",
                    deviceName = "Owner Office Laptop PC-03",
                    activationStatus = "Active",
                    activatedAt = now - 216000000L,
                    lastSeenAt = now - 7200000L
                )
            )
            db.deviceDao().insertDevice(
                DeviceEntity(
                    deviceId = "ANDROID-POS-MOBILE-01",
                    clientId = clientId,
                    platform = "Android",
                    deviceName = "Samsung Galaxy Tab / POS Mobile",
                    activationStatus = "Active",
                    activatedAt = now - 100000000L,
                    lastSeenAt = now
                )
            )

            // Seed Users
            db.userDao().insertUser(
                UserEntity(
                    userId = "USR-001",
                    clientId = clientId,
                    username = "owner",
                    name = "রফিকুল ইসলাম (Owner)",
                    role = "Pharmacy Owner/Admin",
                    passwordHash = "hash_owner123"
                )
            )
            db.userDao().insertUser(
                UserEntity(
                    userId = "USR-002",
                    clientId = clientId,
                    username = "cashier",
                    name = "আব্দুর রহমান (Cashier)",
                    role = "Cashier",
                    passwordHash = "hash_cashier123"
                )
            )
            db.userDao().insertUser(
                UserEntity(
                    userId = "USR-003",
                    clientId = clientId,
                    username = "manager",
                    name = "তানভীর আহমেদ (Manager)",
                    role = "Manager",
                    passwordHash = "hash_manager123"
                )
            )
            db.userDao().insertUser(
                UserEntity(
                    userId = "USR-ADMIN",
                    clientId = "GENUS-GLOBAL",
                    username = "superadmin",
                    name = "GENUS Company Administrator",
                    role = "Super Admin",
                    passwordHash = "hash_admin123"
                )
            )

            // Seed Audit Logs
            db.auditLogDao().insertLog(
                AuditLogEntity(
                    clientId = clientId,
                    userId = "USR-001",
                    action = "DEVICE_ACTIVATED",
                    details = "Device 'Samsung Galaxy Tab' activated on Android platform."
                )
            )
            db.auditLogDao().insertLog(
                AuditLogEntity(
                    clientId = clientId,
                    userId = "USR-001",
                    action = "OFFLINE_CACHE_UPDATED",
                    details = "Signed 7-day offline verification authorization token refreshed."
                )
            )

            // Seed POS Settings
            db.posSettingsDao().insertSettings(
                PosSettingsEntity(
                    id = "DEFAULT_SETTINGS",
                    pharmacyName = "আল-মদীনা ফার্মেসী & হেলথকেয়ার",
                    pharmacyAddress = "ধানমন্ডি ২৭, ঢাকা-১২০৯",
                    pharmacyPhone = "+880 1711-987654",
                    isTaxEnabled = false,
                    taxRatePercent = 0.0,
                    cashierMaxDiscountPercent = 5.0,
                    managerMaxDiscountPercent = 15.0,
                    allowMixedPayments = true,
                    allowNegativeStock = false
                )
            )

            // Seed Companies
            db.companyDao().insertCompanies(
                listOf(
                    CompanyEntity("COMP-001", "Beximco Pharmaceuticals", "02-58611001", "Dhanmondi, Dhaka", "Rafiq Khan"),
                    CompanyEntity("COMP-002", "Square Pharmaceuticals", "02-8833047", "Uttara, Dhaka", "Sultana Begum"),
                    CompanyEntity("COMP-003", "Renata Limited", "02-8011013", "Mirpur, Dhaka", "Ahsanullah"),
                    CompanyEntity("COMP-004", "Incepta Pharmaceuticals", "02-8891688", "Tejgaon, Dhaka", "Kamrul Islam"),
                    CompanyEntity("COMP-005", "ACI Limited", "02-9885694", "Tejgaon, Dhaka", "Ziaur Rahman"),
                    CompanyEntity("COMP-006", "Opsonin Pharma", "02-9556385", "Barisal / Dhaka", "Nizam Uddin")
                )
            )

            // Seed Generics
            db.genericDao().insertGenerics(
                listOf(
                    GenericEntity("GEN-001", "Paracetamol", "Analgesic & Antipyretic"),
                    GenericEntity("GEN-002", "Omeprazole", "Proton Pump Inhibitor"),
                    GenericEntity("GEN-003", "Esomeprazole", "Proton Pump Inhibitor"),
                    GenericEntity("GEN-004", "Azithromycin", "Macrolide Antibiotic"),
                    GenericEntity("GEN-005", "Ciprofloxacin", "Fluoroquinolone Antibiotic"),
                    GenericEntity("GEN-006", "Amoxicillin", "Penicillin Antibiotic"),
                    GenericEntity("GEN-007", "Metformin", "Anti-diabetic"),
                    GenericEntity("GEN-008", "Atorvastatin", "Statin / Cholesterol"),
                    GenericEntity("GEN-009", "Montelukast", "Leukotriene Receptor Antagonist")
                )
            )

            // Seed Categories
            val categories = listOf(
                CategoryEntity("CAT-001", "Painkiller", "ব্যথানাশক ওষুধ"),
                CategoryEntity("CAT-002", "Gastric", "গ্যাস্ট্রিক ও গ্যাস্ট্রো ইনটেস্টাইনাল"),
                CategoryEntity("CAT-003", "Antibiotic", "অ্যান্টিবায়োটিক"),
                CategoryEntity("CAT-004", "Diabetes", "ডায়াবেটিস নিয়ন্ত্রণ"),
                CategoryEntity("CAT-005", "Blood Pressure", "প্রেসার ও হার্ট"),
                CategoryEntity("CAT-006", "Vitamin", "ভিটামিন ও সাপ্লিমেন্ট"),
                CategoryEntity("CAT-007", "Pediatric", "শিশু স্বাস্থ্য"),
                CategoryEntity("CAT-008", "Skin", "ত্বক ও চর্মরোগ"),
                CategoryEntity("CAT-009", "Eye", "চোখের ড্রপ ও মলম"),
                CategoryEntity("CAT-010", "ENT", "কান, নাক, গলা")
            )
            categories.forEach { db.categoryDao().insertCategory(it) }

            // Seed Customers
            db.customerDao().insertCustomer(
                CustomerEntity(
                    customerId = "CUST-WALKIN",
                    name = "Walk-in Customer",
                    phone = "01700000000",
                    dueBalance = 0.0
                )
            )
            db.customerDao().insertCustomer(
                CustomerEntity(
                    customerId = "CUST-001",
                    name = "রহিম উদ্দিন",
                    phone = "01819000001",
                    address = "ধানমন্ডি, ঢাকা",
                    dueBalance = 450.0
                )
            )
            db.customerDao().insertCustomer(
                CustomerEntity(
                    customerId = "CUST-002",
                    name = "করিম খান",
                    phone = "01912000002",
                    address = "মিরপুর, ঢাকা",
                    dueBalance = 0.0
                )
            )

            // Seed Medicines & Batches
            val nowMs = System.currentTimeMillis()
            val yearFutureMs = nowMs + 365L * 86400000L
            val twoYearsFutureMs = nowMs + 730L * 86400000L
            val expiredMs = nowMs - 30L * 86400000L // 30 days ago (expired)

            db.medicineDao().insertMedicines(
                listOf(
                    MedicineEntity(
                        medicineId = "MED-001",
                        name = "Napa 500mg",
                        genericName = "Paracetamol",
                        brandName = "Napa",
                        companyName = "Beximco Pharmaceuticals",
                        companyId = "COMP-001",
                        categoryId = "CAT-001",
                        dosageForm = "Tablet",
                        unit = "Pcs",
                        barcode = "8801234567891",
                        productCode = "NAPA500",
                        sellingPrice = 15.0,
                        unitCost = 10.0,
                        strength = "500mg",
                        minimumStock = 20,
                        reorderQuantity = 50
                    ),
                    MedicineEntity(
                        medicineId = "MED-002",
                        name = "Napa Extra",
                        genericName = "Paracetamol + Caffeine",
                        brandName = "Napa Extra",
                        companyName = "Beximco Pharmaceuticals",
                        companyId = "COMP-001",
                        categoryId = "CAT-001",
                        dosageForm = "Tablet",
                        unit = "Pcs",
                        barcode = "8801234567892",
                        productCode = "NAPAEXT",
                        sellingPrice = 25.0,
                        unitCost = 18.0,
                        strength = "500mg+65mg",
                        minimumStock = 15,
                        reorderQuantity = 30
                    ),
                    MedicineEntity(
                        medicineId = "MED-003",
                        name = "Napa Extend",
                        genericName = "Paracetamol SR",
                        brandName = "Napa Extend",
                        companyName = "Beximco Pharmaceuticals",
                        companyId = "COMP-001",
                        categoryId = "CAT-001",
                        dosageForm = "Tablet",
                        unit = "Pcs",
                        barcode = "8801234567893",
                        productCode = "NAPAEXTD",
                        sellingPrice = 30.0,
                        unitCost = 22.0,
                        strength = "665mg",
                        minimumStock = 10,
                        reorderQuantity = 20
                    ),
                    MedicineEntity(
                        medicineId = "MED-004",
                        name = "Seclo 20mg",
                        genericName = "Omeprazole",
                        brandName = "Seclo",
                        companyName = "Square Pharmaceuticals",
                        companyId = "COMP-002",
                        categoryId = "CAT-002",
                        dosageForm = "Capsule",
                        unit = "Pcs",
                        barcode = "8801234567894",
                        productCode = "SECLO20",
                        sellingPrice = 60.0,
                        unitCost = 45.0,
                        strength = "20mg",
                        minimumStock = 20,
                        reorderQuantity = 40,
                        isPrescriptionRequired = true
                    ),
                    MedicineEntity(
                        medicineId = "MED-005",
                        name = "Ace 500mg",
                        genericName = "Paracetamol",
                        brandName = "Ace",
                        companyName = "Square Pharmaceuticals",
                        companyId = "COMP-002",
                        categoryId = "CAT-001",
                        dosageForm = "Tablet",
                        unit = "Pcs",
                        barcode = "8801234567895",
                        productCode = "ACE500",
                        sellingPrice = 12.0,
                        unitCost = 8.0,
                        strength = "500mg",
                        minimumStock = 30,
                        reorderQuantity = 60
                    ),
                    MedicineEntity(
                        medicineId = "MED-006",
                        name = "ExpiredMed Test",
                        genericName = "Expired Compound",
                        brandName = "ExpTest",
                        companyName = "Generic Pharma",
                        companyId = "COMP-003",
                        categoryId = "CAT-003",
                        dosageForm = "Syrup",
                        unit = "Bottle",
                        barcode = "8809999999999",
                        productCode = "EXPMED",
                        sellingPrice = 50.0,
                        unitCost = 30.0,
                        strength = "100mg",
                        minimumStock = 10,
                        reorderQuantity = 20
                    )
                )
            )

            // Seed Batches (FEFO order + Multi batch for Napa + Expired test batch)
            db.medicineBatchDao().insertBatches(
                listOf(
                    // Napa 500mg Batch A (Earliest expiry 12/2026, stock 5)
                    MedicineBatchEntity(
                        batchId = "BATCH-NAPA-A",
                        medicineId = "MED-001",
                        batchNumber = "BATCH-A-2026",
                        expiryDate = "12/2026",
                        expiryMillis = yearFutureMs,
                        stockQuantity = 5,
                        purchaseCost = 10.0
                    ),
                    // Napa 500mg Batch B (Later expiry 05/2027, stock 120)
                    MedicineBatchEntity(
                        batchId = "BATCH-NAPA-B",
                        medicineId = "MED-001",
                        batchNumber = "BATCH-B-2027",
                        expiryDate = "05/2027",
                        expiryMillis = twoYearsFutureMs,
                        stockQuantity = 120,
                        purchaseCost = 9.50
                    ),
                    // Napa Extra
                    MedicineBatchEntity(
                        batchId = "BATCH-NAPAX-01",
                        medicineId = "MED-002",
                        batchNumber = "BATCH-NX-01",
                        expiryDate = "08/2027",
                        expiryMillis = twoYearsFutureMs,
                        stockQuantity = 80,
                        purchaseCost = 18.0
                    ),
                    // Napa Extend
                    MedicineBatchEntity(
                        batchId = "BATCH-NAPAEXT-01",
                        medicineId = "MED-003",
                        batchNumber = "BATCH-NE-01",
                        expiryDate = "10/2027",
                        expiryMillis = twoYearsFutureMs,
                        stockQuantity = 50,
                        purchaseCost = 22.0
                    ),
                    // Seclo 20mg
                    MedicineBatchEntity(
                        batchId = "BATCH-SECLO-01",
                        medicineId = "MED-004",
                        batchNumber = "BATCH-S20-01",
                        expiryDate = "11/2027",
                        expiryMillis = twoYearsFutureMs,
                        stockQuantity = 60,
                        purchaseCost = 45.0
                    ),
                    // Ace 500mg
                    MedicineBatchEntity(
                        batchId = "BATCH-ACE-01",
                        medicineId = "MED-005",
                        batchNumber = "BATCH-ACE-01",
                        expiryDate = "06/2027",
                        expiryMillis = twoYearsFutureMs,
                        stockQuantity = 200,
                        purchaseCost = 8.0
                    ),
                    // Expired Batch for ExpiredMed Test (all batches expired)
                    MedicineBatchEntity(
                        batchId = "BATCH-EXP-01",
                        medicineId = "MED-006",
                        batchNumber = "BATCH-EXPIRED-99",
                        expiryDate = "01/2025",
                        expiryMillis = expiredMs,
                        stockQuantity = 100,
                        purchaseCost = 30.0
                    )
                )
            )

            // Seed Suppliers
            db.supplierDao().insertSuppliers(
                listOf(
                    SupplierEntity(
                        supplierId = "SUP-001",
                        supplierName = "Rahman Pharma Agency",
                        companyName = "Beximco Distributors Ltd",
                        contactPerson = "আতাউর রহমান",
                        phone = "01711223344",
                        alternativePhone = "01811223344",
                        email = "rahman.pharma@gmail.com",
                        address = "ধানমন্ডি, ঢাকা",
                        openingBalance = 25500.0,
                        balanceType = "PAYABLE",
                        creditLimit = 100000.0,
                        paymentTerms = "NET 15",
                        notes = "Primary distributor for Beximco",
                        currentPayable = 25500.0
                    ),
                    SupplierEntity(
                        supplierId = "SUP-002",
                        supplierName = "Square Pharma Agency",
                        companyName = "Square Pharmaceuticals Sales",
                        contactPerson = "মোস্তাফিজুর রহমান",
                        phone = "01799887766",
                        alternativePhone = "",
                        email = "square.dist@square.com",
                        address = "উত্তরা, ঢাকা",
                        openingBalance = 12000.0,
                        balanceType = "PAYABLE",
                        creditLimit = 150000.0,
                        paymentTerms = "NET 30",
                        notes = "Direct Square company agent",
                        currentPayable = 12000.0
                    ),
                    SupplierEntity(
                        supplierId = "SUP-003",
                        supplierName = "Renata Express Suppliers",
                        companyName = "Renata Pharma Trade",
                        contactPerson = "কামরুল হাসান",
                        phone = "01822334455",
                        alternativePhone = "",
                        email = "renata.trade@gmail.com",
                        address = "মিরপুর, ঢাকা",
                        openingBalance = 5000.0,
                        balanceType = "ADVANCE",
                        creditLimit = 80000.0,
                        paymentTerms = "NET 15",
                        notes = "Advance paid supplier",
                        currentPayable = -5000.0
                    )
                )
            )

            // Seed Supplier Ledger Opening Balance
            db.supplierLedgerDao().insertLedgerEntries(
                listOf(
                    SupplierLedgerEntity(
                        ledgerId = "LEDGER-SUP-001-OPEN",
                        supplierId = "SUP-001",
                        supplierName = "Rahman Pharma Agency",
                        transactionType = "OPENING_BALANCE",
                        referenceNo = "INIT-REF-001",
                        creditAmount = 25500.0,
                        balanceAfter = 25500.0,
                        notes = "Initial opening due balance"
                    ),
                    SupplierLedgerEntity(
                        ledgerId = "LEDGER-SUP-002-OPEN",
                        supplierId = "SUP-002",
                        supplierName = "Square Pharma Agency",
                        transactionType = "OPENING_BALANCE",
                        referenceNo = "INIT-REF-002",
                        creditAmount = 12000.0,
                        balanceAfter = 12000.0,
                        notes = "Initial opening due balance"
                    ),
                    SupplierLedgerEntity(
                        ledgerId = "LEDGER-SUP-003-OPEN",
                        supplierId = "SUP-003",
                        supplierName = "Renata Express Suppliers",
                        transactionType = "ADVANCE",
                        referenceNo = "ADV-REF-003",
                        debitAmount = 5000.0,
                        balanceAfter = -5000.0,
                        notes = "Initial advance paid"
                    )
                )
            )

            // Seed Expense Categories
            db.expenseCategoryDao().insertCategories(
                listOf(
                    ExpenseCategoryEntity(categoryId = "EXPCAT-RENT", categoryName = "দোকান ভাড়া (Shop Rent)", description = "মাসিক দোকান ভাড়া"),
                    ExpenseCategoryEntity(categoryId = "EXPCAT-ELEC", categoryName = "বিদ্যুৎ বিল (Electricity)", description = "মাসিক বিদ্যুৎ বিল ও মিটার চার্জ"),
                    ExpenseCategoryEntity(categoryId = "EXPCAT-SALARY", categoryName = "কর্মচারী বেতন (Staff Salary)", description = "ফার্মেসী কর্মচারীদের বেতন ও বোনাস"),
                    ExpenseCategoryEntity(categoryId = "EXPCAT-TEA", categoryName = "চা নাস্তা / আপ্যায়ন (Refreshments)", description = "কাস্টমার ও স্টাফ আপ্যায়ন খরচ"),
                    ExpenseCategoryEntity(categoryId = "EXPCAT-TRANS", categoryName = "যাতায়াত ও মালামাল পরিবহন (Transport)", description = "ওষুধ বহন ও যাতায়াত খরচ"),
                    ExpenseCategoryEntity(categoryId = "EXPCAT-PKG", categoryName = "প্যাকেজিং ও পলি ব্যাগ (Packaging)", description = "প্যাকেজিং ব্যাগ, কার্টুন ও স্টিকার খরচ"),
                    ExpenseCategoryEntity(categoryId = "EXPCAT-MISC", categoryName = "অন্যান্য খরচ (Miscellaneous)", description = "অন্যান্য সাধারণ খরচ")
                )
            )

            // Seed Initial Cash In
            db.cashTransactionDao().insertTransaction(
                CashTransactionEntity(
                    transactionId = "CASH-OPENING-001",
                    transactionType = "CASH_IN",
                    category = "MANUAL_CASH_IN",
                    amount = 50000.0,
                    paymentMethod = "CASH",
                    referenceNo = "INIT-CASH",
                    description = "প্রারম্ভিক ক্যাশ ফান্ড (Opening Cash Balance)",
                    balanceAfter = 50000.0,
                    timestamp = System.currentTimeMillis() - 86400000L * 7
                )
            )
        }
    }
}
