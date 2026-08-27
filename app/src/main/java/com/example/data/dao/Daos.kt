package com.example.data.dao

import androidx.room.*
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients WHERE clientId = :clientId LIMIT 1")
    fun getClientById(clientId: String): Flow<ClientEntity?>

    @Query("SELECT * FROM clients WHERE clientId = :clientId LIMIT 1")
    suspend fun getClientByIdDirect(clientId: String): ClientEntity?

    @Query("SELECT * FROM clients")
    fun getAllClients(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients")
    suspend fun getAllClientsDirect(): List<ClientEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity)

    @Query("UPDATE clients SET status = :status, updatedAt = :updatedAt WHERE clientId = :clientId")
    suspend fun updateClientStatus(clientId: String, status: String, updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface LicenseDao {
    @Query("SELECT * FROM licenses WHERE licenseId = :licenseId LIMIT 1")
    suspend fun getLicenseById(licenseId: String): LicenseEntity?

    @Query("SELECT * FROM licenses WHERE licenseKey = :licenseKey LIMIT 1")
    suspend fun getLicenseByKey(licenseKey: String): LicenseEntity?

    @Query("SELECT * FROM licenses WHERE clientId = :clientId LIMIT 1")
    fun getLicenseForClient(clientId: String): Flow<LicenseEntity?>

    @Query("SELECT * FROM licenses WHERE clientId = :clientId LIMIT 1")
    suspend fun getLicenseForClientDirect(clientId: String): LicenseEntity?

    @Query("SELECT * FROM licenses")
    fun getAllLicenses(): Flow<List<LicenseEntity>>

    @Query("SELECT * FROM licenses")
    suspend fun getAllLicensesDirect(): List<LicenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLicense(license: LicenseEntity)

    @Query("UPDATE licenses SET status = :status, updatedAt = :updatedAt WHERE licenseId = :licenseId")
    suspend fun updateLicenseStatus(licenseId: String, status: String, updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions WHERE clientId = :clientId LIMIT 1")
    fun getSubscriptionForClient(clientId: String): Flow<SubscriptionEntity?>

    @Query("SELECT * FROM subscriptions WHERE clientId = :clientId LIMIT 1")
    suspend fun getSubscriptionForClientDirect(clientId: String): SubscriptionEntity?

    @Query("SELECT * FROM subscriptions")
    fun getAllSubscriptions(): Flow<List<SubscriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: SubscriptionEntity)
}

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices WHERE clientId = :clientId ORDER BY activatedAt DESC")
    fun getDevicesForClient(clientId: String): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE clientId = :clientId")
    suspend fun getDevicesForClientDirect(clientId: String): List<DeviceEntity>

    @Query("SELECT * FROM devices")
    suspend fun getAllDevicesDirect(): List<DeviceEntity>

    @Query("SELECT COUNT(*) FROM devices WHERE clientId = :clientId AND (deviceType = :type OR platform = :type OR (deviceType = 'WINDOWS' AND :type = 'Windows') OR (deviceType = 'ANDROID' AND :type = 'Android')) AND (activationStatus = 'ACTIVE' OR activationStatus = 'Active')")
    suspend fun getActiveDeviceCount(clientId: String, type: String): Int

    @Query("SELECT * FROM devices WHERE deviceFingerprint = :fingerprint AND clientId = :clientId LIMIT 1")
    suspend fun getDeviceByFingerprint(fingerprint: String, clientId: String): DeviceEntity?

    @Query("SELECT * FROM devices WHERE deviceId = :deviceId LIMIT 1")
    suspend fun getDeviceById(deviceId: String): DeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity)

    @Query("UPDATE devices SET activationStatus = :status, deactivatedAt = :deactivatedAt WHERE deviceId = :deviceId")
    suspend fun updateDeviceStatus(deviceId: String, status: String, deactivatedAt: Long? = System.currentTimeMillis())

    @Query("UPDATE devices SET activationStatus = 'DEACTIVATED', deactivatedAt = :deactivatedAt WHERE deviceId = :deviceId")
    suspend fun deactivateDevice(deviceId: String, deactivatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE devices SET lastSeenAt = :lastSeenAt WHERE deviceId = :deviceId")
    suspend fun updateLastSeen(deviceId: String, lastSeenAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM devices WHERE deviceId = :deviceId")
    suspend fun deleteDevice(deviceId: String)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE clientId = :clientId")
    fun getUsersForClient(clientId: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersDirect(): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs WHERE clientId = :clientId ORDER BY timestamp DESC LIMIT 100")
    fun getLogsForClient(clientId: String): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    suspend fun getAllLogsDirect(): List<AuditLogEntity>

    @Query("SELECT * FROM audit_logs WHERE timestamp BETWEEN :startTimestamp AND :endTimestamp ORDER BY timestamp DESC")
    fun getLogsBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs WHERE action LIKE :actionFilter || '%' ORDER BY timestamp DESC")
    fun getLogsByActionPrefix(actionFilter: String): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<AuditLogEntity>)
}

@Dao
interface CompanyDao {
    @Query("SELECT * FROM companies ORDER BY companyName ASC")
    fun getAllCompanies(): Flow<List<CompanyEntity>>

    @Query("SELECT * FROM companies WHERE companyId = :id LIMIT 1")
    suspend fun getCompanyById(id: String): CompanyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: CompanyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompanies(companies: List<CompanyEntity>)
}

@Dao
interface GenericDao {
    @Query("SELECT * FROM generics ORDER BY genericName ASC")
    fun getAllGenerics(): Flow<List<GenericEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeneric(generic: GenericEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGenerics(generics: List<GenericEntity>)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY categoryName ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)
}

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY name ASC")
    fun getAllMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines ORDER BY name ASC")
    suspend fun getAllMedicinesDirect(): List<MedicineEntity>

    @Query("SELECT * FROM medicines WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' OR LOWER(genericName) LIKE '%' || LOWER(:query) || '%' OR LOWER(companyName) LIKE '%' || LOWER(:query) || '%' OR LOWER(brandName) LIKE '%' || LOWER(:query) || '%' OR barcode = :query OR productCode = :query ORDER BY name ASC")
    suspend fun searchMedicines(query: String): List<MedicineEntity>

    @Query("SELECT * FROM medicines WHERE barcode = :barcode OR productCode = :barcode LIMIT 1")
    suspend fun getMedicineByBarcode(barcode: String): MedicineEntity?

    @Query("SELECT * FROM medicines WHERE LOWER(name) = LOWER(:name) AND LOWER(companyName) = LOWER(:company) AND LOWER(strength) = LOWER(:strength) LIMIT 1")
    suspend fun checkDuplicateMedicine(name: String, company: String, strength: String): MedicineEntity?

    @Query("SELECT * FROM medicines WHERE medicineId = :medicineId LIMIT 1")
    suspend fun getMedicineById(medicineId: String): MedicineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: MedicineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(medicines: List<MedicineEntity>)

    @Query("UPDATE medicines SET isActive = :isActive, updatedAt = :updatedAt WHERE medicineId = :medicineId")
    suspend fun setMedicineActive(medicineId: String, isActive: Boolean, updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface MedicineBatchDao {
    @Query("SELECT * FROM medicine_batches WHERE medicineId = :medicineId AND stockQuantity > 0 AND expiryMillis > :nowMs ORDER BY expiryMillis ASC")
    suspend fun getValidBatchesForMedicineFEFO(medicineId: String, nowMs: Long = System.currentTimeMillis()): List<MedicineBatchEntity>

    @Query("SELECT * FROM medicine_batches WHERE medicineId = :medicineId ORDER BY expiryMillis ASC")
    suspend fun getAllBatchesForMedicine(medicineId: String): List<MedicineBatchEntity>

    @Query("SELECT * FROM medicine_batches ORDER BY expiryMillis ASC")
    fun getAllBatches(): Flow<List<MedicineBatchEntity>>

    @Query("SELECT * FROM medicine_batches ORDER BY expiryMillis ASC")
    suspend fun getAllBatchesDirect(): List<MedicineBatchEntity>

    @Query("SELECT * FROM medicine_batches WHERE batchId = :batchId LIMIT 1")
    suspend fun getBatchById(batchId: String): MedicineBatchEntity?

    @Query("UPDATE medicine_batches SET stockQuantity = stockQuantity - :deductQty, updatedAt = :updatedAt WHERE batchId = :batchId")
    suspend fun deductBatchStock(batchId: String, deductQty: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE medicine_batches SET stockQuantity = stockQuantity + :addQty, updatedAt = :updatedAt WHERE batchId = :batchId")
    suspend fun addBatchStock(batchId: String, addQty: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE medicine_batches SET stockQuantity = :newStock, updatedAt = :updatedAt WHERE batchId = :batchId")
    suspend fun updateBatchStock(batchId: String, newStock: Int, updatedAt: Long = System.currentTimeMillis())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: MedicineBatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<MedicineBatchEntity>)
}

@Dao
interface StockMovementDao {
    @Query("SELECT * FROM stock_movements ORDER BY timestamp DESC")
    fun getAllStockMovements(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements WHERE medicineId = :medicineId ORDER BY timestamp DESC")
    fun getMovementsForMedicine(medicineId: String): Flow<List<StockMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: StockMovementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovements(movements: List<StockMovementEntity>)
}

@Dao
interface PendingStockDao {
    @Query("SELECT * FROM pending_stocks ORDER BY createdAt DESC")
    fun getAllPendingStocks(): Flow<List<PendingStockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingStock(pendingStock: PendingStockEntity)

    @Query("UPDATE pending_stocks SET status = :status WHERE pendingId = :pendingId")
    suspend fun updateStatus(pendingId: String, status: String)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY name ASC")
    suspend fun getAllCustomersDirect(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' OR phone LIKE '%' || :query || '%' OR customerId LIKE '%' || :query || '%' ORDER BY name ASC")
    suspend fun searchCustomers(query: String): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE customerId = :id LIMIT 1")
    suspend fun getCustomerById(id: String): CustomerEntity?

    @Query("UPDATE customers SET dueBalance = dueBalance + :amount, updatedAt = :updatedAt WHERE customerId = :customerId")
    suspend fun updateDueBalance(customerId: String, amount: Double, updatedAt: Long = System.currentTimeMillis())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(customers: List<CustomerEntity>)
}

data class TopSellingMedicineDto(
    val medicineId: String,
    val medicineName: String,
    val totalQty: Int,
    val totalAmount: Double,
    val totalCost: Double
)

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY timestamp DESC")
    fun getAllInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices ORDER BY timestamp DESC")
    suspend fun getAllInvoicesDirect(): List<InvoiceEntity>

    @Query("SELECT * FROM invoices WHERE invoiceId = :invoiceId LIMIT 1")
    suspend fun getInvoiceById(invoiceId: String): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getInvoicesForCustomer(customerId: String): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE idempotencyKey = :key LIMIT 1")
    suspend fun getInvoiceByIdempotencyKey(key: String): InvoiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity)

    @Query("UPDATE invoices SET syncStatus = 'SYNCED' WHERE invoiceId = :invoiceId")
    suspend fun updateSyncStatus(invoiceId: String)

    @Query("SELECT * FROM invoices WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp ORDER BY timestamp DESC")
    fun getInvoicesBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp ORDER BY timestamp DESC")
    suspend fun getInvoicesBetweenList(startTimestamp: Long, endTimestamp: Long): List<InvoiceEntity>

    @Query("SELECT COALESCE(SUM(totalPayable), 0.0) FROM invoices WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalSalesBetween(startTimestamp: Long, endTimestamp: Long): Double

    @Query("SELECT COALESCE(SUM(paidAmount), 0.0) FROM invoices WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalPaidBetween(startTimestamp: Long, endTimestamp: Long): Double

    @Query("SELECT COALESCE(SUM(dueAmount), 0.0) FROM invoices WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalDueBetween(startTimestamp: Long, endTimestamp: Long): Double

    @Query("SELECT COALESCE(SUM(profit), 0.0) FROM invoices WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalProfitBetween(startTimestamp: Long, endTimestamp: Long): Double

    @Query("SELECT COUNT(*) FROM invoices WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getInvoiceCountBetween(startTimestamp: Long, endTimestamp: Long): Int
}

@Dao
interface SaleItemDao {
    @Query("SELECT * FROM sale_items WHERE invoiceId = :invoiceId")
    suspend fun getItemsForInvoice(invoiceId: String): List<SaleItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItemEntity>)

    @Query("SELECT si.* FROM sale_items si INNER JOIN invoices inv ON si.invoiceId = inv.invoiceId WHERE inv.timestamp >= :startTimestamp AND inv.timestamp <= :endTimestamp")
    suspend fun getSaleItemsBetween(startTimestamp: Long, endTimestamp: Long): List<SaleItemEntity>

    @Query("SELECT si.medicineId, si.medicineName, SUM(si.quantity) as totalQty, SUM(si.total) as totalAmount, SUM(si.quantity * si.unitCost) as totalCost FROM sale_items si INNER JOIN invoices inv ON si.invoiceId = inv.invoiceId WHERE inv.timestamp >= :startTimestamp AND inv.timestamp <= :endTimestamp GROUP BY si.medicineId, si.medicineName ORDER BY totalQty DESC LIMIT :limit")
    suspend fun getTopSellingMedicinesBetween(startTimestamp: Long, endTimestamp: Long, limit: Int = 10): List<TopSellingMedicineDto>
}

@Dao
interface CustomerLedgerDao {
    @Query("SELECT * FROM customer_ledgers WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getLedgerForCustomer(customerId: String): Flow<List<CustomerLedgerEntity>>

    @Query("SELECT * FROM customer_ledgers ORDER BY timestamp DESC")
    fun getAllLedgers(): Flow<List<CustomerLedgerEntity>>

    @Query("SELECT * FROM customer_ledgers WHERE customerId = :customerId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestLedgerForCustomer(customerId: String): CustomerLedgerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntry(entry: CustomerLedgerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntries(entries: List<CustomerLedgerEntity>)
}

@Dao
interface SalesReturnDao {
    @Query("SELECT * FROM sales_returns ORDER BY createdAt DESC")
    fun getAllReturns(): Flow<List<SalesReturnEntity>>

    @Query("SELECT * FROM sales_returns ORDER BY createdAt DESC")
    suspend fun getAllReturnsDirect(): List<SalesReturnEntity>

    @Query("SELECT * FROM sales_returns WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getReturnsForCustomer(customerId: String): Flow<List<SalesReturnEntity>>

    @Query("SELECT * FROM sales_returns WHERE originalInvoiceId = :invoiceId")
    suspend fun getReturnsForInvoice(invoiceId: String): List<SalesReturnEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalesReturn(salesReturn: SalesReturnEntity)

    @Query("SELECT * FROM sales_returns WHERE createdAt >= :startTimestamp AND createdAt <= :endTimestamp ORDER BY createdAt DESC")
    suspend fun getReturnsBetweenList(startTimestamp: Long, endTimestamp: Long): List<SalesReturnEntity>

    @Query("SELECT * FROM sales_return_items WHERE originalInvoiceId = :invoiceId")
    suspend fun getReturnItemsForInvoice(invoiceId: String): List<SalesReturnItemEntity>

    @Query("SELECT sri.* FROM sales_return_items sri INNER JOIN sales_returns sr ON sri.returnId = sr.returnId WHERE sr.createdAt >= :startTimestamp AND sr.createdAt <= :endTimestamp")
    suspend fun getReturnItemsBetween(startTimestamp: Long, endTimestamp: Long): List<SalesReturnItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReturnItems(items: List<SalesReturnItemEntity>)
}

@Dao
interface HoldBillDao {
    @Query("SELECT * FROM hold_bills ORDER BY createdAt DESC")
    fun getAllHoldBills(): Flow<List<HoldBillEntity>>

    @Query("SELECT * FROM hold_bills WHERE holdId = :holdId LIMIT 1")
    suspend fun getHoldBillById(holdId: String): HoldBillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHoldBill(holdBill: HoldBillEntity)

    @Query("DELETE FROM hold_bills WHERE holdId = :holdId")
    suspend fun deleteHoldBill(holdId: String)
}

@Dao
interface PosSettingsDao {
    @Query("SELECT * FROM pos_settings WHERE id = 'DEFAULT_SETTINGS' LIMIT 1")
    fun getSettings(): Flow<PosSettingsEntity?>

    @Query("SELECT * FROM pos_settings WHERE id = 'DEFAULT_SETTINGS' LIMIT 1")
    suspend fun getSettingsDirect(): PosSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: PosSettingsEntity)
}

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers ORDER BY supplierName ASC")
    fun getAllSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers ORDER BY supplierName ASC")
    suspend fun getAllSuppliersDirect(): List<SupplierEntity>

    @Query("SELECT * FROM suppliers WHERE supplierId = :supplierId LIMIT 1")
    suspend fun getSupplierById(supplierId: String): SupplierEntity?

    @Query("SELECT * FROM suppliers WHERE LOWER(supplierName) LIKE '%' || LOWER(:query) || '%' OR LOWER(companyName) LIKE '%' || LOWER(:query) || '%' OR phone LIKE '%' || :query || '%' ORDER BY supplierName ASC")
    suspend fun searchSuppliers(query: String): List<SupplierEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuppliers(suppliers: List<SupplierEntity>)

    @Query("UPDATE suppliers SET currentPayable = currentPayable + :amountChange, updatedAt = :updatedAt WHERE supplierId = :supplierId")
    suspend fun updateSupplierPayable(supplierId: String, amountChange: Double, updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface PurchaseInvoiceDao {
    @Query("SELECT * FROM purchase_invoices ORDER BY createdAt DESC")
    fun getAllPurchaseInvoices(): Flow<List<PurchaseInvoiceEntity>>

    @Query("SELECT * FROM purchase_invoices WHERE invoiceId = :invoiceId LIMIT 1")
    suspend fun getInvoiceById(invoiceId: String): PurchaseInvoiceEntity?

    @Query("SELECT * FROM purchase_invoices WHERE supplierId = :supplierId ORDER BY createdAt DESC")
    fun getInvoicesForSupplier(supplierId: String): Flow<List<PurchaseInvoiceEntity>>

    @Query("SELECT * FROM purchase_invoices WHERE createdAt >= :startTimestamp AND createdAt <= :endTimestamp ORDER BY createdAt DESC")
    suspend fun getPurchasesBetweenList(startTimestamp: Long, endTimestamp: Long): List<PurchaseInvoiceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseInvoice(invoice: PurchaseInvoiceEntity)

    @Query("UPDATE purchase_invoices SET status = :status WHERE invoiceId = :invoiceId")
    suspend fun updateInvoiceStatus(invoiceId: String, status: String)

    @Query("UPDATE purchase_invoices SET paidAmount = paidAmount + :paidDelta, dueAmount = dueAmount - :paidDelta, paymentStatus = :paymentStatus WHERE invoiceId = :invoiceId")
    suspend fun updateInvoicePayment(invoiceId: String, paidDelta: Double, paymentStatus: String)
}

@Dao
interface PurchaseItemDao {
    @Query("SELECT * FROM purchase_items WHERE invoiceId = :invoiceId")
    suspend fun getItemsForInvoice(invoiceId: String): List<PurchaseItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseItems(items: List<PurchaseItemEntity>)
}

@Dao
interface SupplierLedgerDao {
    @Query("SELECT * FROM supplier_ledgers WHERE supplierId = :supplierId ORDER BY timestamp DESC")
    fun getLedgerForSupplier(supplierId: String): Flow<List<SupplierLedgerEntity>>

    @Query("SELECT * FROM supplier_ledgers ORDER BY timestamp DESC")
    fun getAllLedgers(): Flow<List<SupplierLedgerEntity>>

    @Query("SELECT * FROM supplier_ledgers WHERE supplierId = :supplierId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestLedgerForSupplier(supplierId: String): SupplierLedgerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntry(entry: SupplierLedgerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntries(entries: List<SupplierLedgerEntity>)
}

@Dao
interface PurchaseReturnDao {
    @Query("SELECT * FROM purchase_returns ORDER BY createdAt DESC")
    fun getAllReturns(): Flow<List<PurchaseReturnEntity>>

    @Query("SELECT * FROM purchase_returns WHERE supplierId = :supplierId ORDER BY createdAt DESC")
    fun getReturnsForSupplier(supplierId: String): Flow<List<PurchaseReturnEntity>>

    @Query("SELECT * FROM purchase_returns WHERE originalInvoiceId = :invoiceId")
    suspend fun getReturnsForInvoice(invoiceId: String): List<PurchaseReturnEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseReturn(purchaseReturn: PurchaseReturnEntity)

    @Query("SELECT * FROM purchase_return_items WHERE originalInvoiceId = :invoiceId")
    suspend fun getReturnItemsForInvoice(invoiceId: String): List<PurchaseReturnItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReturnItems(items: List<PurchaseReturnItemEntity>)
}

@Dao
interface ExpenseCategoryDao {
    @Query("SELECT * FROM expense_categories ORDER BY categoryName ASC")
    fun getAllCategories(): Flow<List<ExpenseCategoryEntity>>

    @Query("SELECT * FROM expense_categories ORDER BY categoryName ASC")
    suspend fun getAllCategoriesDirect(): List<ExpenseCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: ExpenseCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<ExpenseCategoryEntity>)

    @Query("DELETE FROM expense_categories WHERE categoryId = :categoryId")
    suspend fun deleteCategory(categoryId: String)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    suspend fun getAllExpensesDirect(): List<ExpenseEntity>

    @Query("SELECT * FROM expenses WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp ORDER BY timestamp DESC")
    fun getExpensesBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp ORDER BY timestamp DESC")
    suspend fun getExpensesBetweenList(startTimestamp: Long, endTimestamp: Long): List<ExpenseEntity>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalExpenseBetween(startTimestamp: Long, endTimestamp: Long): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE expenseId = :expenseId")
    suspend fun deleteExpense(expenseId: String)
}

@Dao
interface CashTransactionDao {
    @Query("SELECT * FROM cash_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<CashTransactionEntity>>

    @Query("SELECT * FROM cash_transactions WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp ORDER BY timestamp DESC")
    fun getTransactionsBetween(startTimestamp: Long, endTimestamp: Long): Flow<List<CashTransactionEntity>>

    @Query("SELECT * FROM cash_transactions WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp ORDER BY timestamp DESC")
    suspend fun getTransactionsBetweenList(startTimestamp: Long, endTimestamp: Long): List<CashTransactionEntity>

    @Query("SELECT * FROM cash_transactions ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestTransaction(): CashTransactionEntity?

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM cash_transactions WHERE transactionType = 'CASH_IN' AND timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalCashInBetween(startTimestamp: Long, endTimestamp: Long): Double

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM cash_transactions WHERE transactionType = 'CASH_OUT' AND timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalCashOutBetween(startTimestamp: Long, endTimestamp: Long): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CashTransactionEntity)
}
