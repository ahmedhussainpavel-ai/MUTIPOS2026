package com.example.data.repository

import com.example.data.dao.*
import com.example.data.entity.*
import com.example.ui.viewmodel.MedicineMasterItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GenusPosRepository(
    private val clientDao: ClientDao,
    private val subscriptionDao: SubscriptionDao,
    private val deviceDao: DeviceDao,
    private val userDao: UserDao,
    private val auditLogDao: AuditLogDao,
    private val medicineDao: MedicineDao,
    private val medicineBatchDao: MedicineBatchDao,
    private val customerDao: CustomerDao,
    private val invoiceDao: InvoiceDao,
    private val saleItemDao: SaleItemDao,
    private val customerLedgerDao: CustomerLedgerDao,
    private val holdBillDao: HoldBillDao,
    private val posSettingsDao: PosSettingsDao,
    private val companyDao: CompanyDao,
    private val genericDao: GenericDao,
    private val categoryDao: CategoryDao,
    private val stockMovementDao: StockMovementDao,
    private val pendingStockDao: PendingStockDao,
    private val supplierDao: SupplierDao? = null,
    private val purchaseInvoiceDao: PurchaseInvoiceDao? = null,
    private val purchaseItemDao: PurchaseItemDao? = null,
    private val supplierLedgerDao: SupplierLedgerDao? = null,
    private val purchaseReturnDao: PurchaseReturnDao? = null,
    private val salesReturnDao: SalesReturnDao? = null,
    private val expenseCategoryDao: ExpenseCategoryDao? = null,
    private val expenseDao: ExpenseDao? = null,
    private val cashTransactionDao: CashTransactionDao? = null,
    private val licenseDao: LicenseDao? = null
) {
    fun getClient(clientId: String): Flow<ClientEntity?> = clientDao.getClientById(clientId)
    suspend fun getClientDirect(clientId: String): ClientEntity? = clientDao.getClientByIdDirect(clientId)
    suspend fun insertClient(client: ClientEntity) = clientDao.insertClient(client)
    suspend fun updateClientStatus(clientId: String, status: String) = clientDao.updateClientStatus(clientId, status)
    
    fun getSubscription(clientId: String): Flow<SubscriptionEntity?> = subscriptionDao.getSubscriptionForClient(clientId)
    suspend fun getSubscriptionDirect(clientId: String): SubscriptionEntity? = subscriptionDao.getSubscriptionForClientDirect(clientId)
    suspend fun insertSubscription(subscription: SubscriptionEntity) = subscriptionDao.insertSubscription(subscription)

    fun getLicense(clientId: String): Flow<LicenseEntity?> = licenseDao?.getLicenseForClient(clientId) ?: flowOf(null)
    suspend fun getLicenseDirect(clientId: String): LicenseEntity? = licenseDao?.getLicenseForClientDirect(clientId)
    suspend fun getLicenseByKey(licenseKey: String): LicenseEntity? = licenseDao?.getLicenseByKey(licenseKey)
    suspend fun insertLicense(license: LicenseEntity) { licenseDao?.insertLicense(license) }
    suspend fun updateLicenseStatus(licenseId: String, status: String) { licenseDao?.updateLicenseStatus(licenseId, status) }
    
    fun getDevices(clientId: String): Flow<List<DeviceEntity>> = deviceDao.getDevicesForClient(clientId)
    suspend fun getDevicesDirect(clientId: String): List<DeviceEntity> = deviceDao.getDevicesForClientDirect(clientId)
    suspend fun getDeviceByFingerprint(fingerprint: String, clientId: String): DeviceEntity? = deviceDao.getDeviceByFingerprint(fingerprint, clientId)
    suspend fun getDeviceById(deviceId: String): DeviceEntity? = deviceDao.getDeviceById(deviceId)
    suspend fun insertDevice(device: DeviceEntity) = deviceDao.insertDevice(device)
    suspend fun updateDeviceStatus(deviceId: String, status: String) = deviceDao.updateDeviceStatus(deviceId, status)
    suspend fun deactivateDevice(deviceId: String) = deviceDao.deactivateDevice(deviceId)
    suspend fun deleteDevice(deviceId: String) = deviceDao.deleteDevice(deviceId)
    
    fun getAuditLogs(clientId: String): Flow<List<AuditLogEntity>> = auditLogDao.getLogsForClient(clientId)
    suspend fun insertAuditLog(log: AuditLogEntity) = auditLogDao.insertLog(log)

    // Master Data
    fun getAllCompanies(): Flow<List<CompanyEntity>> = companyDao.getAllCompanies()
    fun getAllGenerics(): Flow<List<GenericEntity>> = genericDao.getAllGenerics()
    fun getAllCategories(): Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    fun getAllStockMovements(): Flow<List<StockMovementEntity>> = stockMovementDao.getAllStockMovements()
    fun getMovementsForMedicine(medicineId: String): Flow<List<StockMovementEntity>> = stockMovementDao.getMovementsForMedicine(medicineId)

    suspend fun insertCompany(company: CompanyEntity) = companyDao.insertCompany(company)
    suspend fun insertGeneric(generic: GenericEntity) = genericDao.insertGeneric(generic)
    suspend fun insertCategory(category: CategoryEntity) = categoryDao.insertCategory(category)

    // POS & Medicine Master Methods
    fun getAllMedicines(): Flow<List<MedicineEntity>> = medicineDao.getAllMedicines()
    fun getAllBatches(): Flow<List<MedicineBatchEntity>> = medicineBatchDao.getAllBatches()

    suspend fun getAllMedicinesDirect(): List<MedicineEntity> = medicineDao.getAllMedicinesDirect()
    suspend fun getAllBatchesDirect(): List<MedicineBatchEntity> = medicineBatchDao.getAllBatchesDirect()

    suspend fun searchMedicines(query: String): List<MedicineEntity> = medicineDao.searchMedicines(query)

    suspend fun getMedicineByBarcode(barcode: String): MedicineEntity? = medicineDao.getMedicineByBarcode(barcode)

    suspend fun checkDuplicateMedicine(name: String, company: String, strength: String): MedicineEntity? {
        return medicineDao.checkDuplicateMedicine(name.trim(), company.trim(), strength.trim())
    }

    suspend fun getMedicineById(id: String): MedicineEntity? = medicineDao.getMedicineById(id)

    suspend fun insertMedicine(medicine: MedicineEntity) = medicineDao.insertMedicine(medicine)
    suspend fun insertMedicines(medicines: List<MedicineEntity>) = medicineDao.insertMedicines(medicines)

    suspend fun setMedicineActive(medicineId: String, isActive: Boolean, userId: String = "") {
        medicineDao.setMedicineActive(medicineId, isActive)
        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = "MEDICINE_STATUS_CHANGE",
                details = "Medicine $medicineId active status set to $isActive"
            )
        )
    }

    suspend fun insertBatch(batch: MedicineBatchEntity) = medicineBatchDao.insertBatch(batch)
    suspend fun insertBatches(batches: List<MedicineBatchEntity>) = medicineBatchDao.insertBatches(batches)

    suspend fun getValidBatchesForMedicineFEFO(medicineId: String): List<MedicineBatchEntity> {
        val now = System.currentTimeMillis()
        return medicineBatchDao.getValidBatchesForMedicineFEFO(medicineId, now)
    }

    suspend fun getAllBatchesForMedicine(medicineId: String): List<MedicineBatchEntity> {
        return medicineBatchDao.getAllBatchesForMedicine(medicineId)
    }

    suspend fun addStockBatch(
        batch: MedicineBatchEntity,
        movementType: String, // PURCHASE, OPENING_STOCK
        reason: String,
        userId: String = "",
        userName: String = ""
    ) {
        val existingBatch = medicineBatchDao.getBatchById(batch.batchId)
        val prevStock = existingBatch?.stockQuantity ?: 0
        val newStock = prevStock + batch.stockQuantity
        val finalBatch = batch.copy(stockQuantity = newStock, availableQuantity = newStock)
        
        medicineBatchDao.insertBatch(finalBatch)

        val med = medicineDao.getMedicineById(batch.medicineId)
        stockMovementDao.insertMovement(
            StockMovementEntity(
                movementId = "MOV-${System.currentTimeMillis()}-${(100..999).random()}",
                medicineId = batch.medicineId,
                medicineName = med?.name ?: "Unknown Medicine",
                batchId = batch.batchId,
                batchNumber = batch.batchNumber,
                movementType = movementType,
                quantityChanged = batch.stockQuantity,
                previousStock = prevStock,
                newStock = newStock,
                reason = reason,
                userId = userId,
                userName = userName
            )
        )
    }

    suspend fun adjustStock(
        medicineId: String,
        batchId: String,
        newStockQty: Int,
        reason: String,
        userId: String = "",
        userName: String = ""
    ): Boolean {
        val batch = medicineBatchDao.getBatchById(batchId) ?: return false
        val med = medicineDao.getMedicineById(medicineId) ?: return false
        val prevStock = batch.stockQuantity
        val diff = newStockQty - prevStock

        if (diff == 0) return true

        medicineBatchDao.updateBatchStock(batchId, newStockQty)

        stockMovementDao.insertMovement(
            StockMovementEntity(
                movementId = "ADJ-${System.currentTimeMillis()}-${(100..999).random()}",
                medicineId = medicineId,
                medicineName = med.name,
                batchId = batchId,
                batchNumber = batch.batchNumber,
                movementType = "ADJUSTMENT",
                quantityChanged = diff,
                previousStock = prevStock,
                newStock = newStockQty,
                reason = reason,
                userId = userId,
                userName = userName
            )
        )

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = "STOCK_ADJUSTMENT",
                details = "Stock adjusted for ${med.name} (Batch: ${batch.batchNumber}). Prev: $prevStock, New: $newStockQty. Reason: $reason"
            )
        )
        return true
    }

    fun getAllCustomers(): Flow<List<CustomerEntity>> = customerDao.getAllCustomers()

    suspend fun searchCustomers(query: String): List<CustomerEntity> = customerDao.searchCustomers(query)

    suspend fun getCustomerById(id: String): CustomerEntity? = customerDao.getCustomerById(id)

    suspend fun insertCustomer(customer: CustomerEntity) {
        customerDao.insertCustomer(customer)
    }

    fun getAllHoldBills(): Flow<List<HoldBillEntity>> = holdBillDao.getAllHoldBills()

    suspend fun insertHoldBill(holdBill: HoldBillEntity) {
        holdBillDao.insertHoldBill(holdBill)
    }

    suspend fun deleteHoldBill(holdId: String) {
        holdBillDao.deleteHoldBill(holdId)
    }

    fun getPosSettings(): Flow<PosSettingsEntity?> = posSettingsDao.getSettings()

    suspend fun getPosSettingsDirect(): PosSettingsEntity {
        return posSettingsDao.getSettingsDirect() ?: PosSettingsEntity()
    }

    suspend fun updatePosSettings(settings: PosSettingsEntity) {
        posSettingsDao.insertSettings(settings)
    }

    fun getAllInvoices(): Flow<List<InvoiceEntity>> = invoiceDao.getAllInvoices()

    suspend fun getAllInvoicesDirect(): List<InvoiceEntity> = invoiceDao.getAllInvoicesDirect()

    suspend fun getInvoiceById(invoiceId: String): InvoiceEntity? = invoiceDao.getInvoiceById(invoiceId)

    suspend fun getSaleItemsForInvoice(invoiceId: String): List<SaleItemEntity> = saleItemDao.getItemsForInvoice(invoiceId)

    suspend fun getInvoiceByIdempotencyKey(key: String): InvoiceEntity? = invoiceDao.getInvoiceByIdempotencyKey(key)

    suspend fun executeAtomicSale(
        invoice: InvoiceEntity,
        saleItems: List<SaleItemEntity>
    ): Pair<Boolean, String> {
        // Idempotency check to prevent double click or duplicate offline submissions
        if (invoice.idempotencyKey.isNotBlank()) {
            val existing = invoiceDao.getInvoiceByIdempotencyKey(invoice.idempotencyKey)
            if (existing != null) {
                return Pair(true, "পূর্বে সম্পন্ন করা বিল (Duplicate prevented)")
            }
        }

        // Validate stock before deducting
        for (item in saleItems) {
            medicineBatchDao.deductBatchStock(item.batchId, item.quantity)
        }

        // Insert Invoice
        invoiceDao.insertInvoice(invoice)

        // Insert Sale Items
        saleItemDao.insertSaleItems(saleItems)

        // If Due sale -> record customer ledger
        if (invoice.dueAmount > 0 && invoice.customerId.isNotBlank() && invoice.customerId != "CUST-WALKIN") {
            customerDao.updateDueBalance(invoice.customerId, invoice.dueAmount)
            val currentCust = customerDao.getCustomerById(invoice.customerId)
            val newBalance = (currentCust?.dueBalance ?: 0.0)
            customerLedgerDao.insertLedgerEntry(
                CustomerLedgerEntity(
                    ledgerId = "CLEDGER-${System.currentTimeMillis()}-${(100..999).random()}",
                    customerId = invoice.customerId,
                    customerName = invoice.customerName,
                    invoiceId = invoice.invoiceId,
                    referenceNo = invoice.invoiceNumber,
                    transactionType = "SALE",
                    debitAmount = invoice.dueAmount,
                    creditAmount = 0.0,
                    balanceAfter = newBalance,
                    paymentMethod = invoice.paymentMethod,
                    notes = "বিক্রি (Invoice #${invoice.invoiceNumber})",
                    userId = invoice.cashierId,
                    userName = invoice.cashierName
                )
            )
        }

        // Log audit
        if (invoice.paidAmount > 0 && cashTransactionDao != null) {
            val previousCash = cashTransactionDao.getLatestTransaction()?.balanceAfter ?: 0.0
            val newCash = previousCash + invoice.paidAmount
            cashTransactionDao.insertTransaction(
                CashTransactionEntity(
                    transactionId = "CASH-INV-${System.currentTimeMillis()}-${(100..999).random()}",
                    transactionType = "CASH_IN",
                    category = "SALE",
                    amount = invoice.paidAmount,
                    paymentMethod = invoice.paymentMethod,
                    referenceId = invoice.invoiceId,
                    referenceNo = invoice.invoiceNumber,
                    description = "বিক্রি নগদ গ্রহণ - ইনভয়েস #${invoice.invoiceNumber} (${invoice.customerName})",
                    cashierId = invoice.cashierId,
                    cashierName = invoice.cashierName,
                    balanceAfter = newCash,
                    timestamp = invoice.timestamp
                )
            )
        }

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = invoice.clientId,
                userId = invoice.cashierId,
                action = "SALE_COMPLETED",
                details = "Invoice ${invoice.invoiceId} completed. Total: ৳${invoice.totalPayable}, Paid: ৳${invoice.paidAmount}, Due: ৳${invoice.dueAmount}"
            )
        )

        return Pair(true, "বিক্রি সফলভাবে সম্পন্ন হয়েছে!")
    }

    suspend fun getActiveDeviceCount(clientId: String, platform: String): Int {
        return deviceDao.getActiveDeviceCount(clientId, platform)
    }

    suspend fun activateDevice(
        clientId: String,
        deviceName: String,
        platform: String,
        userId: String
    ): Pair<Boolean, String> {
        val maxLimit = if (platform.equals("Windows", ignoreCase = true)) 5 else 1
        val currentActive = deviceDao.getActiveDeviceCount(clientId, platform)

        if (currentActive >= maxLimit) {
            val limitMsg = if (platform.equals("Windows", ignoreCase = true)) {
                "Windows PC ডিভাইস সীমা পূর্ণ হয়েছে! (সর্বোচ্চ ৫ PC)। নতুন PC চালু করতে পূর্বের ডিভাইস ডি-অ্যাক্টিভেট করুন।"
            } else {
                "Android ডিভাইস সীমা পূর্ণ হয়েছে! (সর্বোচ্চ ১ Mobile)। নতুন মোবাইল যুক্ত করতে পূর্বের ডিভাইস ডি-অ্যাক্টিভেট করুন।"
            }
            return Pair(false, limitMsg)
        }

        val deviceId = "${platform.uppercase()}-${System.currentTimeMillis().toString().takeLast(6)}"
        val newDevice = DeviceEntity(
            deviceId = deviceId,
            clientId = clientId,
            platform = platform,
            deviceName = deviceName,
            activationStatus = "Active",
            activatedAt = System.currentTimeMillis(),
            lastSeenAt = System.currentTimeMillis()
        )
        deviceDao.insertDevice(newDevice)

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = clientId,
                userId = userId,
                action = "DEVICE_ACTIVATION",
                details = "নতুন ডিভাইস '$deviceName' ($platform) সফলভাবে অ্যাক্টিভেট করা হয়েছে। ID: $deviceId"
            )
        )

        return Pair(true, "ডিভাইস '$deviceName' সফলভাবে অ্যাক্টিভেট হয়েছে!")
    }

    suspend fun deactivateDevice(clientId: String, deviceId: String, userId: String) {
        deviceDao.deactivateDevice(deviceId)
        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = clientId,
                userId = userId,
                action = "DEVICE_DEACTIVATION",
                details = "ডিভাইস (ID: $deviceId) ডি-অ্যাক্টিভেট করা হয়েছে।"
            )
        )
    }

    suspend fun login(username: String): UserEntity? {
        return userDao.getUserByUsername(username)
    }

    fun getAllAuditLogs(): Flow<List<AuditLogEntity>> = auditLogDao.getAllLogs()

    fun getAuditLogsForClient(clientId: String): Flow<List<AuditLogEntity>> = auditLogDao.getLogsForClient(clientId)

    suspend fun getAllAuditLogsDirect(): List<AuditLogEntity> = auditLogDao.getAllLogsDirect()

    suspend fun insertAuditLog(clientId: String, userId: String, action: String, details: String, performedBy: String = "", metadata: String = "") {
        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = clientId,
                userId = userId,
                action = action,
                details = details,
                performedBy = performedBy,
                metadata = metadata
            )
        )
    }

    // ==========================================
    // STEP 4: SUPPLIER + PURCHASE + SUPPLIER LEDGER + PURCHASE RETURN
    // ==========================================

    fun getAllSuppliers(): Flow<List<SupplierEntity>> {
        return supplierDao?.getAllSuppliers() ?: flowOf(emptyList())
    }

    suspend fun getAllSuppliersDirect(): List<SupplierEntity> {
        return supplierDao?.getAllSuppliersDirect() ?: emptyList()
    }

    suspend fun getSupplierById(supplierId: String): SupplierEntity? {
        return supplierDao?.getSupplierById(supplierId)
    }

    suspend fun searchSuppliers(query: String): List<SupplierEntity> {
        return supplierDao?.searchSuppliers(query) ?: emptyList()
    }

    suspend fun createOrUpdateSupplier(supplier: SupplierEntity, userId: String = "USR-001", userName: String = "Admin") {
        val sDao = supplierDao ?: return
        val existing = sDao.getSupplierById(supplier.supplierId)
        
        if (existing == null) {
            // New supplier
            val initialPayable = if (supplier.balanceType == "PAYABLE") supplier.openingBalance else -supplier.openingBalance
            val supplierToSave = supplier.copy(currentPayable = initialPayable)
            sDao.insertSupplier(supplierToSave)

            // Record opening balance in supplier ledger if opening balance != 0
            if (supplier.openingBalance != 0.0) {
                val isAdvance = supplier.balanceType == "ADVANCE"
                val ledgerType = if (isAdvance) "ADVANCE" else "OPENING_BALANCE"
                supplierLedgerDao?.insertLedgerEntry(
                    SupplierLedgerEntity(
                        ledgerId = "LEDGER-${System.currentTimeMillis()}-${(100..999).random()}",
                        supplierId = supplier.supplierId,
                        supplierName = supplier.supplierName,
                        transactionType = ledgerType,
                        referenceNo = "OPENING-BAL",
                        debitAmount = if (isAdvance) supplier.openingBalance else 0.0,
                        creditAmount = if (!isAdvance) supplier.openingBalance else 0.0,
                        balanceAfter = initialPayable,
                        notes = "Opening balance: ${supplier.balanceType} ৳${supplier.openingBalance}",
                        userId = userId,
                        userName = userName
                    )
                )
            }
        } else {
            // Updating existing supplier details (keeping currentPayable intact)
            val updatedSupplier = supplier.copy(currentPayable = existing.currentPayable, updatedAt = System.currentTimeMillis())
            sDao.insertSupplier(updatedSupplier)
        }

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = if (existing == null) "SUPPLIER_CREATED" else "SUPPLIER_UPDATED",
                details = "Supplier '${supplier.supplierName}' (${supplier.companyName}) saved."
            )
        )
    }

    fun getAllPurchaseInvoices(): Flow<List<PurchaseInvoiceEntity>> {
        return purchaseInvoiceDao?.getAllPurchaseInvoices() ?: flowOf(emptyList())
    }

    suspend fun getPurchaseInvoiceById(invoiceId: String): PurchaseInvoiceEntity? {
        return purchaseInvoiceDao?.getInvoiceById(invoiceId)
    }

    suspend fun getItemsForPurchaseInvoice(invoiceId: String): List<PurchaseItemEntity> {
        return purchaseItemDao?.getItemsForInvoice(invoiceId) ?: emptyList()
    }

    fun getInvoicesForSupplier(supplierId: String): Flow<List<PurchaseInvoiceEntity>> {
        return purchaseInvoiceDao?.getInvoicesForSupplier(supplierId) ?: flowOf(emptyList())
    }

    fun getLedgerForSupplier(supplierId: String): Flow<List<SupplierLedgerEntity>> {
        return supplierLedgerDao?.getLedgerForSupplier(supplierId) ?: flowOf(emptyList())
    }

    fun getAllSupplierLedgers(): Flow<List<SupplierLedgerEntity>> {
        return supplierLedgerDao?.getAllLedgers() ?: flowOf(emptyList())
    }

    fun getAllPurchaseReturns(): Flow<List<PurchaseReturnEntity>> {
        return purchaseReturnDao?.getAllReturns() ?: flowOf(emptyList())
    }

    fun getReturnsForSupplier(supplierId: String): Flow<List<PurchaseReturnEntity>> {
        return purchaseReturnDao?.getReturnsForSupplier(supplierId) ?: flowOf(emptyList())
    }

    suspend fun getReturnsForInvoice(invoiceId: String): List<PurchaseReturnEntity> {
        return purchaseReturnDao?.getReturnsForInvoice(invoiceId) ?: emptyList()
    }

    suspend fun getReturnItemsForInvoice(invoiceId: String): List<PurchaseReturnItemEntity> {
        return purchaseReturnDao?.getReturnItemsForInvoice(invoiceId) ?: emptyList()
    }

    suspend fun executeAtomicPurchase(
        invoice: PurchaseInvoiceEntity,
        items: List<PurchaseItemEntity>,
        userId: String = "USR-001",
        userName: String = "Admin"
    ): Pair<Boolean, String> {
        val pInvDao = purchaseInvoiceDao ?: return Pair(false, "Purchase DAO missing")
        val pItemDao = purchaseItemDao ?: return Pair(false, "Purchase Item DAO missing")
        val sDao = supplierDao ?: return Pair(false, "Supplier DAO missing")

        // 1. Insert Purchase Invoice & Purchase Items
        pInvDao.insertPurchaseInvoice(invoice)
        pItemDao.insertPurchaseItems(items)

        // 2. Add Stock & Batches into Inventory Architecture
        for (item in items) {
            val totalReceived = item.totalReceivedQty // purchasedQty + freeQty
            val existingBatch = if (item.batchId.isNotBlank()) medicineBatchDao.getBatchById(item.batchId) else null
            
            val newStock = (existingBatch?.stockQuantity ?: 0) + totalReceived
            val newAvail = (existingBatch?.availableQuantity ?: 0) + totalReceived
            val batchIdToUse = if (item.batchId.isNotBlank()) item.batchId else "BATCH-${item.medicineId}-${item.batchNumber.replace(" ", "-")}"

            val finalBatch = MedicineBatchEntity(
                batchId = batchIdToUse,
                medicineId = item.medicineId,
                batchNumber = item.batchNumber,
                expiryDate = item.expiryDate,
                expiryMillis = item.expiryMillis,
                stockQuantity = newStock,
                purchaseCost = item.purchasePrice,
                manufacturingDate = item.manufacturingDate,
                salePrice = item.salePrice,
                availableQuantity = newAvail,
                supplierId = invoice.supplierId,
                purchaseReference = invoice.purchaseNo,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            medicineBatchDao.insertBatch(finalBatch)

            // Insert Stock Movement
            val prevStock = existingBatch?.stockQuantity ?: 0
            stockMovementDao.insertMovement(
                StockMovementEntity(
                    movementId = "MOV-PUR-${System.currentTimeMillis()}-${(100..999).random()}",
                    medicineId = item.medicineId,
                    medicineName = item.medicineName,
                    batchId = batchIdToUse,
                    batchNumber = item.batchNumber,
                    movementType = "PURCHASE",
                    quantityChanged = totalReceived,
                    previousStock = prevStock,
                    newStock = newStock,
                    reason = "ক্রয় চালান #${invoice.purchaseNo} (Purchased: ${item.purchasedQty}, Free: ${item.freeQty})",
                    referenceId = invoice.invoiceId,
                    userId = userId,
                    userName = userName
                )
            )
        }

        // 3. Update Supplier Ledger & Current Payable
        val currentSupplier = sDao.getSupplierById(invoice.supplierId)
        val prevPayable = currentSupplier?.currentPayable ?: 0.0

        // Purchase increases payable by netTotal
        val afterPurchasePayable = prevPayable + invoice.netTotal
        sDao.updateSupplierPayable(invoice.supplierId, invoice.netTotal)

        // Record Purchase Ledger Entry
        supplierLedgerDao?.insertLedgerEntry(
            SupplierLedgerEntity(
                ledgerId = "LEDGER-${System.currentTimeMillis()}-PUR",
                supplierId = invoice.supplierId,
                supplierName = invoice.supplierName,
                transactionType = "PURCHASE",
                invoiceId = invoice.invoiceId,
                referenceNo = invoice.purchaseNo,
                creditAmount = invoice.netTotal,
                balanceAfter = afterPurchasePayable,
                notes = "ক্রয় ইনভয়েস #${invoice.purchaseNo}",
                userId = userId,
                userName = userName
            )
        )

        // If paidAmount > 0, record Payment Ledger Entry & reduce payable
        if (invoice.paidAmount > 0) {
            val finalPayable = afterPurchasePayable - invoice.paidAmount
            sDao.updateSupplierPayable(invoice.supplierId, -invoice.paidAmount)

            supplierLedgerDao?.insertLedgerEntry(
                SupplierLedgerEntity(
                    ledgerId = "LEDGER-${System.currentTimeMillis()}-PAY",
                    supplierId = invoice.supplierId,
                    supplierName = invoice.supplierName,
                    transactionType = "PAYMENT",
                    invoiceId = invoice.invoiceId,
                    referenceNo = invoice.purchaseNo,
                    debitAmount = invoice.paidAmount,
                    balanceAfter = finalPayable,
                    paymentMethod = invoice.paymentMethod,
                    notes = "ক্রয় পেমেন্ট (চালান #${invoice.purchaseNo})",
                    userId = userId,
                    userName = userName
                )
            )
        }

        // 4. Record Audit Log
        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = "PURCHASE_CONFIRMED",
                details = "Purchase #${invoice.purchaseNo} confirmed for supplier '${invoice.supplierName}'. Net Total: ৳${invoice.netTotal}, Paid: ৳${invoice.paidAmount}, Due: ৳${invoice.dueAmount}"
            )
        )

        return Pair(true, "ক্রয় সফলভাবে সংরক্ষণ ও স্টক আপডেট করা হয়েছে!")
    }

    suspend fun recordSupplierPayment(
        supplierId: String,
        amount: Double,
        paymentMethod: String = "CASH",
        referenceNo: String = "",
        notes: String = "",
        isAdvance: Boolean = false,
        userId: String = "USR-001",
        userName: String = "Admin"
    ): Pair<Boolean, String> {
        val sDao = supplierDao ?: return Pair(false, "Supplier DAO missing")
        val supplier = sDao.getSupplierById(supplierId) ?: return Pair(false, "সরবরাহকারী পাওয়া যায়নি!")

        if (amount <= 0) return Pair(false, "টাকার পরিমাণ অবশ্যই ০-এর চেয়ে বেশি হতে হবে!")

        val prevPayable = supplier.currentPayable
        val newPayable = prevPayable - amount
        sDao.updateSupplierPayable(supplierId, -amount)

        val transactionType = if (isAdvance) "ADVANCE" else "PAYMENT"
        supplierLedgerDao?.insertLedgerEntry(
            SupplierLedgerEntity(
                ledgerId = "LEDGER-${System.currentTimeMillis()}-PMT",
                supplierId = supplierId,
                supplierName = supplier.supplierName,
                transactionType = transactionType,
                referenceNo = referenceNo,
                debitAmount = amount,
                balanceAfter = newPayable,
                paymentMethod = paymentMethod,
                notes = if (notes.isNotBlank()) notes else if (isAdvance) "অ্যাডভান্স পেমেন্ট" else "সরবরাহকারী পেমেন্ট",
                userId = userId,
                userName = userName
            )
        )

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = "SUPPLIER_PAYMENT",
                details = "Payment of ৳$amount made to supplier '${supplier.supplierName}' via $paymentMethod. Ref: $referenceNo"
            )
        )

        return Pair(true, "পেমেন্ট সফলভাবে সংরক্ষিত হয়েছে!")
    }

    suspend fun executeAtomicPurchaseReturn(
        purchaseReturn: PurchaseReturnEntity,
        returnItems: List<PurchaseReturnItemEntity>,
        userId: String = "USR-001",
        userName: String = "Admin"
    ): Pair<Boolean, String> {
        val pReturnDao = purchaseReturnDao ?: return Pair(false, "Purchase Return DAO missing")
        val sDao = supplierDao ?: return Pair(false, "Supplier DAO missing")

        // 1. Return validation check against stock & purchase qty
        val originalItems = purchaseItemDao?.getItemsForInvoice(purchaseReturn.originalInvoiceId) ?: emptyList()
        val previousReturns = pReturnDao.getReturnItemsForInvoice(purchaseReturn.originalInvoiceId)

        for (retItem in returnItems) {
            val origItem = originalItems.find { it.medicineId == retItem.medicineId && it.batchNumber == retItem.batchNumber }
            val origQty = origItem?.purchasedQty ?: 0
            val alreadyReturned = previousReturns.filter { it.medicineId == retItem.medicineId && it.batchNumber == retItem.batchNumber }.sumOf { it.returnQty }
            val maxAllowedReturn = origQty - alreadyReturned

            if (retItem.returnQty > maxAllowedReturn) {
                return Pair(false, "ওষুধ '${retItem.medicineId}' এর পূর্বের ক্রয়কৃত পরিমাণের চেয়ে বেশি ফেরত দেওয়া যাবে না! (সর্বোচ্চ ফেরত যোগ্য: $maxAllowedReturn)")
            }

            // Check current batch stock
            val batch = medicineBatchDao.getBatchById(retItem.batchId)
            val currentStock = batch?.stockQuantity ?: 0
            if (currentStock < retItem.returnQty) {
                return Pair(false, "ব্যাচ '${retItem.batchNumber}' এ পর্যাপ্ত স্টক নেই! (বর্তমান স্টক: $currentStock, ফেরত চেষ্টা: ${retItem.returnQty})")
            }
        }

        // 2. Insert Purchase Return & Items
        pReturnDao.insertPurchaseReturn(purchaseReturn)
        pReturnDao.insertReturnItems(returnItems)

        // 3. Deduct stock from Inventory & record StockMovement
        for (retItem in returnItems) {
            val batch = medicineBatchDao.getBatchById(retItem.batchId)
            val prevStock = batch?.stockQuantity ?: 0
            val newStock = (prevStock - retItem.returnQty).coerceAtLeast(0)

            if (batch != null) {
                medicineBatchDao.updateBatchStock(retItem.batchId, newStock)
            }

            val med = medicineDao.getMedicineById(retItem.medicineId)
            stockMovementDao.insertMovement(
                StockMovementEntity(
                    movementId = "MOV-RET-${System.currentTimeMillis()}-${(100..999).random()}",
                    medicineId = retItem.medicineId,
                    medicineName = med?.name ?: "Unknown",
                    batchId = retItem.batchId,
                    batchNumber = retItem.batchNumber,
                    movementType = "PURCHASE_RETURN",
                    quantityChanged = -retItem.returnQty,
                    previousStock = prevStock,
                    newStock = newStock,
                    reason = "ক্রয় ফেরত #${purchaseReturn.returnNo}. কারণ: ${retItem.reason}",
                    referenceId = purchaseReturn.returnId,
                    userId = userId,
                    userName = userName
                )
            )
        }

        // 4. Update Supplier Payable & Supplier Ledger
        val currentSupplier = sDao.getSupplierById(purchaseReturn.supplierId)
        val prevPayable = currentSupplier?.currentPayable ?: 0.0
        val newPayable = prevPayable - purchaseReturn.totalReturnAmount
        sDao.updateSupplierPayable(purchaseReturn.supplierId, -purchaseReturn.totalReturnAmount)

        supplierLedgerDao?.insertLedgerEntry(
            SupplierLedgerEntity(
                ledgerId = "LEDGER-${System.currentTimeMillis()}-RET",
                supplierId = purchaseReturn.supplierId,
                supplierName = purchaseReturn.supplierName,
                transactionType = "PURCHASE_RETURN",
                invoiceId = purchaseReturn.originalInvoiceId,
                referenceNo = purchaseReturn.returnNo,
                debitAmount = purchaseReturn.totalReturnAmount,
                balanceAfter = newPayable,
                notes = "ক্রয় ফেরত #${purchaseReturn.returnNo}",
                userId = userId,
                userName = userName
            )
        )

        // 5. Audit Log
        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = "PURCHASE_RETURN_CONFIRMED",
                details = "Purchase Return #${purchaseReturn.returnNo} confirmed for supplier '${purchaseReturn.supplierName}'. Amount: ৳${purchaseReturn.totalReturnAmount}"
            )
        )

        return Pair(true, "ক্রয় ফেরত সফলভাবে সম্পন্ন হয়েছে এবং স্টক ও লেজার আপডেট করা হয়েছে!")
    }

    suspend fun cancelPurchaseInvoice(
        invoiceId: String,
        reason: String,
        userId: String = "USR-001",
        userName: String = "Admin"
    ): Pair<Boolean, String> {
        val invoice = purchaseInvoiceDao?.getInvoiceById(invoiceId) ?: return Pair(false, "চালান পাওয়া যায়নি!")
        if (invoice.status == "CANCELLED") return Pair(false, "চালানটি ইতিমধ্যে বাতিল করা হয়েছে!")

        val items = purchaseItemDao?.getItemsForInvoice(invoiceId) ?: emptyList()

        // Check stock availability before reversing
        for (item in items) {
            val batch = medicineBatchDao.getBatchById(item.batchId)
            val currentStock = batch?.stockQuantity ?: 0
            if (currentStock < item.totalReceivedQty) {
                return Pair(false, "ওষুধ '${item.medicineName}' (ব্যাচ: ${item.batchNumber}) এর অংশ ইতিমধ্যে বিক্রি বা ব্যবহৃত হয়েছে! স্টক স্বয়ংক্রিয়ভাবে ব্যাক করা নিরাপদ নয়।")
            }
        }

        // Reverse stock
        for (item in items) {
            val batch = medicineBatchDao.getBatchById(item.batchId)
            val prevStock = batch?.stockQuantity ?: 0
            val newStock = prevStock - item.totalReceivedQty
            if (batch != null) {
                medicineBatchDao.updateBatchStock(item.batchId, newStock)
            }

            stockMovementDao.insertMovement(
                StockMovementEntity(
                    movementId = "MOV-CANCEL-${System.currentTimeMillis()}-${(100..999).random()}",
                    medicineId = item.medicineId,
                    medicineName = item.medicineName,
                    batchId = item.batchId,
                    batchNumber = item.batchNumber,
                    movementType = "CORRECTION",
                    quantityChanged = -item.totalReceivedQty,
                    previousStock = prevStock,
                    newStock = newStock,
                    reason = "ক্রয় বাতিল #${invoice.purchaseNo}: $reason",
                    referenceId = invoiceId,
                    userId = userId,
                    userName = userName
                )
            )
        }

        // Revert invoice status
        purchaseInvoiceDao?.updateInvoiceStatus(invoiceId, "CANCELLED")

        // Reverse supplier balance
        val supplier = supplierDao?.getSupplierById(invoice.supplierId)
        val prevPayable = supplier?.currentPayable ?: 0.0
        val payableReversal = invoice.netTotal - invoice.paidAmount
        val newPayable = prevPayable - payableReversal
        supplierDao?.updateSupplierPayable(invoice.supplierId, -payableReversal)

        supplierLedgerDao?.insertLedgerEntry(
            SupplierLedgerEntity(
                ledgerId = "LEDGER-${System.currentTimeMillis()}-CNCL",
                supplierId = invoice.supplierId,
                supplierName = invoice.supplierName,
                transactionType = "ADJUSTMENT",
                invoiceId = invoiceId,
                referenceNo = invoice.purchaseNo,
                debitAmount = payableReversal,
                balanceAfter = newPayable,
                notes = "চালান #${invoice.purchaseNo} বাতিল করা হয়েছে ($reason)",
                userId = userId,
                userName = userName
            )
        )

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = "PURCHASE_CANCELLED",
                details = "Purchase #${invoice.purchaseNo} cancelled. Reason: $reason"
            )
        )

        return Pair(true, "চালান #${invoice.purchaseNo} সফলভাবে বাতিল করা হয়েছে!")
    }

    // --- STEP 5: CUSTOMER LEDGER, DUE COLLECTION & SALES RETURN ---

    fun getAllCustomerLedgers(): Flow<List<CustomerLedgerEntity>> = customerLedgerDao.getAllLedgers()

    fun getLedgerForCustomer(customerId: String): Flow<List<CustomerLedgerEntity>> =
        customerLedgerDao.getLedgerForCustomer(customerId)

    fun getInvoicesForCustomer(customerId: String): Flow<List<InvoiceEntity>> =
        invoiceDao.getInvoicesForCustomer(customerId)

    suspend fun recordCustomerPayment(
        customerId: String,
        customerName: String,
        amount: Double,
        paymentMethod: String,
        referenceNo: String,
        notes: String,
        userId: String,
        userName: String
    ): Pair<Boolean, String> {
        if (amount <= 0) return Pair(false, "পেমেন্টের পরিমাণ অবশ্যই ০-এর চেয়ে বেশি হতে হবে")
        val customer = customerDao.getCustomerById(customerId) ?: return Pair(false, "কাস্টমার পাওয়া যায়নি")

        customerDao.updateDueBalance(customerId, -amount)
        val updatedCust = customerDao.getCustomerById(customerId)
        val newDue = updatedCust?.dueBalance ?: 0.0

        val ledgerId = "CLEDGER-${System.currentTimeMillis()}-${(100..999).random()}"
        customerLedgerDao.insertLedgerEntry(
            CustomerLedgerEntity(
                ledgerId = ledgerId,
                customerId = customerId,
                customerName = customerName.ifBlank { customer.name },
                transactionType = "PAYMENT",
                referenceNo = referenceNo,
                debitAmount = 0.0,
                creditAmount = amount,
                balanceAfter = newDue,
                paymentMethod = paymentMethod,
                notes = notes,
                userId = userId,
                userName = userName
            )
        )

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = "CUSTOMER_PAYMENT",
                details = "Received payment of ৳$amount from ${customer.name} via $paymentMethod. Ref: $referenceNo"
            )
        )
        return Pair(true, "কাস্টমার বকেয়া পরিশোধ সফলভাবে সম্পন্ন হয়েছে!")
    }

    suspend fun recordCustomerAdvance(
        customerId: String,
        customerName: String,
        amount: Double,
        paymentMethod: String,
        referenceNo: String,
        notes: String,
        userId: String,
        userName: String
    ): Pair<Boolean, String> {
        if (amount <= 0) return Pair(false, "অগ্রিমের পরিমাণ অবশ্যই ০-এর চেয়ে বেশি হতে হবে")
        val customer = customerDao.getCustomerById(customerId) ?: return Pair(false, "কাস্টমার পাওয়া যায়নি")

        customerDao.updateDueBalance(customerId, -amount)
        val updatedCust = customerDao.getCustomerById(customerId)
        val newDue = updatedCust?.dueBalance ?: 0.0

        val ledgerId = "CLEDGER-${System.currentTimeMillis()}-${(100..999).random()}"
        customerLedgerDao.insertLedgerEntry(
            CustomerLedgerEntity(
                ledgerId = ledgerId,
                customerId = customerId,
                customerName = customerName.ifBlank { customer.name },
                transactionType = "ADVANCE",
                referenceNo = referenceNo,
                debitAmount = 0.0,
                creditAmount = amount,
                balanceAfter = newDue,
                paymentMethod = paymentMethod,
                notes = notes,
                userId = userId,
                userName = userName
            )
        )
        return Pair(true, "কাস্টমার অগ্রিম জমা সফলভাবে রেকর্ড হয়েছে!")
    }

    fun getAllSalesReturns(): Flow<List<SalesReturnEntity>> =
        salesReturnDao?.getAllReturns() ?: flowOf(emptyList())

    fun getSalesReturnsForCustomer(customerId: String): Flow<List<SalesReturnEntity>> =
        salesReturnDao?.getReturnsForCustomer(customerId) ?: flowOf(emptyList())

    suspend fun getSalesReturnItemsForInvoice(invoiceId: String): List<SalesReturnItemEntity> =
        salesReturnDao?.getReturnItemsForInvoice(invoiceId) ?: emptyList()

    suspend fun executeSalesReturn(
        salesReturn: SalesReturnEntity,
        items: List<SalesReturnItemEntity>,
        userId: String,
        userName: String
    ): Pair<Boolean, String> {
        if (items.isEmpty()) return Pair(false, "ফেরতের জন্য কোনো ওষুধ নির্বাচন করা হয়নি")

        val invoice = invoiceDao.getInvoiceById(salesReturn.originalInvoiceId)
            ?: return Pair(false, "মূল বিক্রি ইনভয়েস পাওয়া যায়নি")

        val totalAmount = items.sumOf { it.totalAmount }

        salesReturnDao?.insertSalesReturn(salesReturn.copy(totalReturnAmount = totalAmount))
        salesReturnDao?.insertReturnItems(items)

        for (item in items) {
            if (item.isRestockable && item.reason != "Expired" && item.reason != "Damaged") {
                medicineBatchDao.addBatchStock(item.batchId, item.returnQty)
                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        movementId = "MOV-SRET-${System.currentTimeMillis()}-${(100..999).random()}",
                        medicineId = item.medicineId,
                        medicineName = item.medicineName,
                        batchId = item.batchId,
                        batchNumber = item.batchNumber,
                        movementType = "SALES_RETURN",
                        quantityChanged = item.returnQty,
                        previousStock = 0,
                        newStock = 0,
                        reason = "Sales Return (${item.reason})",
                        userId = userId,
                        userName = userName
                    )
                )
            } else {
                stockMovementDao.insertMovement(
                    StockMovementEntity(
                        movementId = "MOV-QUAR-${System.currentTimeMillis()}-${(100..999).random()}",
                        medicineId = item.medicineId,
                        medicineName = item.medicineName,
                        batchId = item.batchId,
                        batchNumber = item.batchNumber,
                        movementType = "QUARANTINED_RETURN",
                        quantityChanged = item.returnQty,
                        previousStock = 0,
                        newStock = 0,
                        reason = "Quarantined Sales Return (${item.reason})",
                        userId = userId,
                        userName = userName
                    )
                )
            }
        }

        val custId = salesReturn.customerId.ifBlank { invoice.customerId }
        if (custId.isNotBlank() && custId != "CUST-WALKIN") {
            customerDao.updateDueBalance(custId, -totalAmount)
            val updatedCust = customerDao.getCustomerById(custId)
            val newDue = updatedCust?.dueBalance ?: 0.0

            customerLedgerDao.insertLedgerEntry(
                CustomerLedgerEntity(
                    ledgerId = "CLEDGER-${System.currentTimeMillis()}-${(100..999).random()}",
                    customerId = custId,
                    customerName = salesReturn.customerName.ifBlank { invoice.customerName },
                    transactionType = "SALES_RETURN",
                    invoiceId = salesReturn.originalInvoiceId,
                    referenceNo = salesReturn.returnNo,
                    debitAmount = 0.0,
                    creditAmount = totalAmount,
                    balanceAfter = newDue,
                    notes = "বিক্রয় ফেরত (Invoice #${invoice.invoiceNumber})",
                    userId = userId,
                    userName = userName
                )
            )
        }

        if (salesReturn.totalReturnAmount > 0 && cashTransactionDao != null) {
            val previousCash = cashTransactionDao.getLatestTransaction()?.balanceAfter ?: 0.0
            val newCash = previousCash - salesReturn.totalReturnAmount
            cashTransactionDao.insertTransaction(
                CashTransactionEntity(
                    transactionId = "CASH-SRET-${System.currentTimeMillis()}-${(100..999).random()}",
                    transactionType = "CASH_OUT",
                    category = "SALE_RETURN",
                    amount = salesReturn.totalReturnAmount,
                    paymentMethod = salesReturn.refundMethod,
                    referenceId = salesReturn.returnId,
                    referenceNo = salesReturn.returnNo,
                    description = "বিক্রি ফেরত ক্যাশ প্রদান - মেমো #${salesReturn.returnNo}",
                    cashierId = userId,
                    cashierName = userName,
                    balanceAfter = newCash,
                    timestamp = System.currentTimeMillis()
                )
            )
        }

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = userId,
                action = "SALES_RETURN",
                details = "Sales return ${salesReturn.returnNo} for invoice #${invoice.invoiceNumber}. Total: ৳$totalAmount"
            )
        )

        return Pair(true, "বিক্রি ফেরত সফলভাবে সম্পন্ন হয়েছে!")
    }

    // ==========================================
    // STEP 6: EXPENSE MANAGEMENT & CATEGORIES
    // ==========================================

    fun getAllExpenseCategories(): Flow<List<ExpenseCategoryEntity>> =
        expenseCategoryDao?.getAllCategories() ?: flowOf(emptyList())

    suspend fun getAllExpenseCategoriesDirect(): List<ExpenseCategoryEntity> =
        expenseCategoryDao?.getAllCategoriesDirect() ?: emptyList()

    suspend fun insertExpenseCategory(category: ExpenseCategoryEntity) {
        expenseCategoryDao?.insertCategory(category)
    }

    suspend fun deleteExpenseCategory(categoryId: String) {
        expenseCategoryDao?.deleteCategory(categoryId)
    }

    fun getAllExpenses(): Flow<List<ExpenseEntity>> =
        expenseDao?.getAllExpenses() ?: flowOf(emptyList())

    fun getExpensesBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<ExpenseEntity>> =
        expenseDao?.getExpensesBetween(startTimestamp, endTimestamp) ?: flowOf(emptyList())

    suspend fun getExpensesBetweenList(startTimestamp: Long, endTimestamp: Long): List<ExpenseEntity> =
        expenseDao?.getExpensesBetweenList(startTimestamp, endTimestamp) ?: emptyList()

    suspend fun insertExpense(expense: ExpenseEntity): Pair<Boolean, String> {
        if (expense.amount <= 0) return Pair(false, "খরচের পরিমাণ ০ এর চেয়ে বেশি হতে হবে")
        
        expenseDao?.insertExpense(expense)

        // Auto-record in Cash Book if payment method is CASH
        if (expense.paymentMethod.equals("CASH", ignoreCase = true) && cashTransactionDao != null) {
            val previousCash = cashTransactionDao.getLatestTransaction()?.balanceAfter ?: 0.0
            val newCash = previousCash - expense.amount
            cashTransactionDao.insertTransaction(
                CashTransactionEntity(
                    transactionId = "CASH-EXP-${System.currentTimeMillis()}-${(100..999).random()}",
                    transactionType = "CASH_OUT",
                    category = "EXPENSE",
                    amount = expense.amount,
                    paymentMethod = expense.paymentMethod,
                    referenceId = expense.expenseId,
                    referenceNo = expense.expenseNo,
                    description = "খরচ পরিশোধ - ${expense.categoryName}: ${expense.title}",
                    cashierId = expense.createdBy,
                    cashierName = "Staff",
                    balanceAfter = newCash,
                    timestamp = expense.timestamp
                )
            )
        }

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = expense.createdBy,
                action = "EXPENSE_ADDED",
                details = "Expense added ${expense.title} (${expense.categoryName}): ৳${expense.amount}"
            )
        )

        return Pair(true, "খরচ সফলভাবে এন্ট্রি হয়েছে!")
    }

    suspend fun deleteExpense(expenseId: String) {
        expenseDao?.deleteExpense(expenseId)
    }

    // ==========================================
    // STEP 6: CASH BOOK
    // ==========================================

    fun getAllCashTransactions(): Flow<List<CashTransactionEntity>> =
        cashTransactionDao?.getAllTransactions() ?: flowOf(emptyList())

    fun getCashTransactionsBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<CashTransactionEntity>> =
        cashTransactionDao?.getTransactionsBetween(startTimestamp, endTimestamp) ?: flowOf(emptyList())

    suspend fun recordManualCashTransaction(
        transactionType: String, // CASH_IN or CASH_OUT
        category: String, // MANUAL_CASH_IN, MANUAL_CASH_OUT, INVESTMENT, DRAWING, etc.
        amount: Double,
        paymentMethod: String = "CASH",
        referenceNo: String = "",
        description: String,
        cashierId: String,
        cashierName: String
    ): Pair<Boolean, String> {
        if (amount <= 0) return Pair(false, "টাকার পরিমাণ ০ এর চেয়ে বেশি হতে হবে")
        if (cashTransactionDao == null) return Pair(false, "ক্যাশ বুক উপলব্ধ নয়")

        val previousCash = cashTransactionDao.getLatestTransaction()?.balanceAfter ?: 0.0
        val isCashIn = transactionType == "CASH_IN"
        val newCash = if (isCashIn) previousCash + amount else previousCash - amount

        cashTransactionDao.insertTransaction(
            CashTransactionEntity(
                transactionId = "CASH-MAN-${System.currentTimeMillis()}-${(100..999).random()}",
                transactionType = transactionType,
                category = category,
                amount = amount,
                paymentMethod = paymentMethod,
                referenceNo = referenceNo,
                description = description,
                cashierId = cashierId,
                cashierName = cashierName,
                balanceAfter = newCash,
                timestamp = System.currentTimeMillis()
            )
        )

        auditLogDao.insertLog(
            AuditLogEntity(
                clientId = "GP-CLIENT-88219",
                userId = cashierId,
                action = if (isCashIn) "CASH_IN" else "CASH_OUT",
                details = "Manual ${if (isCashIn) "Cash In" else "Cash Out"} of ৳$amount ($category): $description. Balance: ৳$newCash",
                performedBy = cashierName,
                metadata = "ref=$referenceNo, method=$paymentMethod"
            )
        )

        return Pair(true, if (isCashIn) "ক্যাশ ইন সফল হয়েছে!" else "ক্যাশ আউট সফল হয়েছে!")
    }

    suspend fun getCurrentCashBalance(): Double {
        return cashTransactionDao?.getLatestTransaction()?.balanceAfter ?: 0.0
    }

    // ==========================================
    // STEP 6: PROFIT & LOSS ENGINE & REPORTS
    // ==========================================

    suspend fun calculateProfitAndLoss(startTimestamp: Long, endTimestamp: Long): ProfitAndLossReport {
        val invoices = invoiceDao.getInvoicesBetweenList(startTimestamp, endTimestamp)
        val totalSalesRevenue = invoices.sumOf { it.totalPayable }
        val invoiceCount = invoices.size

        val salesReturns = salesReturnDao?.getReturnsBetweenList(startTimestamp, endTimestamp) ?: emptyList()
        val totalSalesReturnAmount = salesReturns.sumOf { it.totalReturnAmount }
        val returnCount = salesReturns.size

        val netSalesRevenue = (totalSalesRevenue - totalSalesReturnAmount).coerceAtLeast(0.0)

        // COGS calculation using original batch purchase cost stored on each sale item
        val saleItems = saleItemDao.getSaleItemsBetween(startTimestamp, endTimestamp)
        val grossCOGS = saleItems.sumOf { it.quantity * it.unitCost }

        val returnItems = salesReturnDao?.getReturnItemsBetween(startTimestamp, endTimestamp) ?: emptyList()
        val returnCOGS = returnItems.sumOf { it.returnQty * it.unitCost }

        val netCOGS = (grossCOGS - returnCOGS).coerceAtLeast(0.0)
        val grossProfit = netSalesRevenue - netCOGS

        val totalExpenses = expenseDao?.getTotalExpenseBetween(startTimestamp, endTimestamp) ?: 0.0
        val netProfit = grossProfit - totalExpenses

        return ProfitAndLossReport(
            totalSalesRevenue = totalSalesRevenue,
            totalSalesReturnAmount = totalSalesReturnAmount,
            netSalesRevenue = netSalesRevenue,
            grossCOGS = grossCOGS,
            returnCOGS = returnCOGS,
            netCOGS = netCOGS,
            grossProfit = grossProfit,
            totalExpenses = totalExpenses,
            netProfit = netProfit,
            invoiceCount = invoiceCount,
            returnCount = returnCount
        )
    }

    suspend fun getSalesReportData(startTimestamp: Long, endTimestamp: Long): SalesReportData {
        val invoices = invoiceDao.getInvoicesBetweenList(startTimestamp, endTimestamp)
        val totalInvoices = invoices.size
        val grossSales = invoices.sumOf { it.subtotal }
        val discountGiven = invoices.sumOf { it.discountAmount }
        val taxCollected = invoices.sumOf { it.taxAmount }
        val netSales = invoices.sumOf { it.totalPayable }
        val paidAmount = invoices.sumOf { it.paidAmount }
        val dueAmount = invoices.sumOf { it.dueAmount }

        val cashCollected = invoices.filter { it.paymentMethod == "CASH" }.sumOf { it.paidAmount }
        val bkashNagadCollected = invoices.filter { it.paymentMethod == "BKASH" || it.paymentMethod == "NAGAD" }.sumOf { it.paidAmount }
        val cardBankCollected = invoices.filter { it.paymentMethod == "CARD" || it.paymentMethod == "BANK" }.sumOf { it.paidAmount }

        val topSelling = saleItemDao.getTopSellingMedicinesBetween(startTimestamp, endTimestamp, 10)

        return SalesReportData(
            totalInvoices = totalInvoices,
            grossSales = grossSales,
            discountGiven = discountGiven,
            taxCollected = taxCollected,
            netSales = netSales,
            paidAmount = paidAmount,
            dueAmount = dueAmount,
            cashCollected = cashCollected,
            bkashNagadCollected = bkashNagadCollected,
            cardBankCollected = cardBankCollected,
            invoices = invoices,
            topSellingMedicines = topSelling
        )
    }

    suspend fun getPurchaseReportData(startTimestamp: Long, endTimestamp: Long): PurchaseReportData {
        val purchases = purchaseInvoiceDao?.getPurchasesBetweenList(startTimestamp, endTimestamp) ?: emptyList()
        val totalPurchases = purchases.size
        val grossAmount = purchases.sumOf { it.netTotal }
        val paidAmount = purchases.sumOf { it.paidAmount }
        val dueAmount = purchases.sumOf { it.dueAmount }

        return PurchaseReportData(
            totalPurchases = totalPurchases,
            grossAmount = grossAmount,
            paidAmount = paidAmount,
            dueAmount = dueAmount,
            purchaseList = purchases
        )
    }

    suspend fun getInventoryReportData(): InventoryReportData {
        val medicines = medicineDao.getAllMedicinesDirect()
        val batches = medicineBatchDao.getAllBatchesDirect()
        val now = System.currentTimeMillis()
        val thirtyDaysMillis = now + (30L * 86400000L)

        var totalStockQuantity = 0
        var totalValueAtCost = 0.0
        var totalValueAtSale = 0.0
        val lowStockItems = mutableListOf<MedicineMasterItem>()
        val expiredBatches = mutableListOf<MedicineBatchEntity>()
        var lowStockCount = 0
        var expiredBatchCount = 0
        var expiring30DaysCount = 0

        val medicineMap = medicines.associateBy { it.medicineId }

        for (m in medicines) {
            val mBatches = batches.filter { it.medicineId == m.medicineId }
            val validStock = mBatches.filter { it.expiryMillis > now }.sumOf { it.availableQuantity }
            if (validStock <= m.minimumStock) lowStockCount++

            val isLow = validStock <= m.minimumStock && validStock > 0
            val isOut = validStock <= 0
            val hasExpired = mBatches.any { it.expiryMillis <= now && it.availableQuantity > 0 }
            val earliest = mBatches.filter { it.availableQuantity > 0 }.minByOrNull { it.expiryMillis }

            if (isLow || isOut) {
                lowStockItems.add(
                    MedicineMasterItem(
                        medicine = m,
                        validStock = validStock,
                        totalBatchesCount = mBatches.size,
                        earliestBatch = earliest,
                        hasExpiredBatches = hasExpired,
                        isLowStock = isLow,
                        isOutOfStock = isOut
                    )
                )
            }
        }

        for (b in batches) {
            if (b.availableQuantity > 0) {
                totalStockQuantity += b.availableQuantity
                totalValueAtCost += (b.availableQuantity * b.purchaseCost)

                val med = medicineMap[b.medicineId]
                val sellingPrice = if (b.salePrice > 0) b.salePrice else (med?.sellingPrice ?: 0.0)
                totalValueAtSale += (b.availableQuantity * sellingPrice)

                if (b.expiryMillis <= now) {
                    expiredBatchCount++
                    expiredBatches.add(b)
                } else if (b.expiryMillis <= thirtyDaysMillis) {
                    expiring30DaysCount++
                }
            }
        }

        val potentialGrossProfit = (totalValueAtSale - totalValueAtCost).coerceAtLeast(0.0)

        return InventoryReportData(
            totalMedicineItems = medicines.size,
            totalStockQuantity = totalStockQuantity,
            totalValueAtCost = totalValueAtCost,
            totalValueAtSale = totalValueAtSale,
            potentialGrossProfit = potentialGrossProfit,
            lowStockCount = lowStockCount,
            expiredBatchCount = expiredBatchCount,
            expiring30DaysCount = expiring30DaysCount,
            lowStockItems = lowStockItems,
            expiredBatches = expiredBatches
        )
    }

    suspend fun getCustomerReportData(): CustomerReportData {
        val customers = customerDao.getAllCustomersDirect()
        val totalReceivables = customers.sumOf { it.dueBalance.coerceAtLeast(0.0) }

        return CustomerReportData(
            totalCustomers = customers.size,
            totalReceivables = totalReceivables,
            customerList = customers
        )
    }

    suspend fun getSupplierReportData(): SupplierReportData {
        val suppliers = supplierDao?.getAllSuppliersDirect() ?: emptyList()
        val totalPayables = suppliers.sumOf { it.currentPayable.coerceAtLeast(0.0) }

        return SupplierReportData(
            totalSuppliers = suppliers.size,
            totalPayables = totalPayables,
            supplierList = suppliers
        )
    }

    suspend fun getExpenseReportData(startTimestamp: Long, endTimestamp: Long): ExpenseReportData {
        val expenses = expenseDao?.getExpensesBetweenList(startTimestamp, endTimestamp) ?: emptyList()
        val totalAmount = expenses.sumOf { it.amount }
        val categoryBreakdown = expenses.groupBy { it.categoryName }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        return ExpenseReportData(
            totalExpenseAmount = totalAmount,
            totalExpenseCount = expenses.size,
            categoryBreakdown = categoryBreakdown,
            expenseList = expenses
        )
    }
}

data class ProfitAndLossReport(
    val totalSalesRevenue: Double = 0.0,
    val totalSalesReturnAmount: Double = 0.0,
    val netSalesRevenue: Double = 0.0,
    val grossCOGS: Double = 0.0,
    val returnCOGS: Double = 0.0,
    val netCOGS: Double = 0.0,
    val grossProfit: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netProfit: Double = 0.0,
    val invoiceCount: Int = 0,
    val returnCount: Int = 0
)

data class SalesReportData(
    val totalInvoices: Int = 0,
    val grossSales: Double = 0.0,
    val discountGiven: Double = 0.0,
    val taxCollected: Double = 0.0,
    val netSales: Double = 0.0,
    val paidAmount: Double = 0.0,
    val dueAmount: Double = 0.0,
    val cashCollected: Double = 0.0,
    val bkashNagadCollected: Double = 0.0,
    val cardBankCollected: Double = 0.0,
    val invoices: List<InvoiceEntity> = emptyList(),
    val topSellingMedicines: List<TopSellingMedicineDto> = emptyList()
)

data class PurchaseReportData(
    val totalPurchases: Int = 0,
    val grossAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val dueAmount: Double = 0.0,
    val purchaseList: List<PurchaseInvoiceEntity> = emptyList()
)

data class InventoryReportData(
    val totalMedicineItems: Int = 0,
    val totalStockQuantity: Int = 0,
    val totalValueAtCost: Double = 0.0,
    val totalValueAtSale: Double = 0.0,
    val potentialGrossProfit: Double = 0.0,
    val lowStockCount: Int = 0,
    val expiredBatchCount: Int = 0,
    val expiring30DaysCount: Int = 0,
    val lowStockItems: List<MedicineMasterItem> = emptyList(),
    val expiredBatches: List<MedicineBatchEntity> = emptyList()
)

data class CustomerReportData(
    val totalCustomers: Int = 0,
    val totalReceivables: Double = 0.0,
    val customerList: List<CustomerEntity> = emptyList()
)

data class SupplierReportData(
    val totalSuppliers: Int = 0,
    val totalPayables: Double = 0.0,
    val supplierList: List<SupplierEntity> = emptyList()
)

data class ExpenseReportData(
    val totalExpenseAmount: Double = 0.0,
    val totalExpenseCount: Int = 0,
    val categoryBreakdown: Map<String, Double> = emptyMap(),
    val expenseList: List<ExpenseEntity> = emptyList()
)
