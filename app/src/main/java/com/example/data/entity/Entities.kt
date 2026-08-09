package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey val clientId: String,
    val clientCode: String = "",
    val companyName: String = "",
    val businessName: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val mobile: String = "",
    val email: String = "",
    val address: String = "",
    val pharmacyLicenseNumber: String = "",
    val licenseKey: String = "",
    val status: String = "ACTIVE", // ACTIVE, SUSPENDED, EXPIRED, BLOCKED
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "licenses")
data class LicenseEntity(
    @PrimaryKey val licenseId: String,
    val clientId: String,
    val licenseKey: String,
    val plan: String = "12 Months", // Monthly, 6 Months, 12 Months, Custom
    val status: String = "ACTIVE", // ACTIVE, TRIAL, EXPIRED, SUSPENDED, REVOKED
    val maxWindowsDevices: Int = 5,
    val maxAndroidDevices: Int = 1,
    val subscriptionStart: Long = System.currentTimeMillis(),
    val subscriptionEnd: Long = System.currentTimeMillis() + 365L * 24 * 3600 * 1000,
    val offlineGraceDays: Int = 7,
    val lastSuccessfulValidation: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val subscriptionId: String,
    val clientId: String,
    val licenseId: String = "",
    val planId: String = "12 Months", // Monthly, 6 Months, 12 Months, Custom
    val startDate: String = "",
    val expiryDate: String = "",
    val status: String = "ACTIVE", // ACTIVE, EXPIRING_SOON, EXPIRED, SUSPENDED, CANCELLED
    val autoRenew: Boolean = true,
    val gracePeriodDays: Int = 7,
    val offlineToken: String = ""
)

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val deviceId: String,
    val clientId: String,
    val licenseId: String = "",
    val deviceType: String = "WINDOWS", // WINDOWS, ANDROID
    val deviceName: String,
    val deviceFingerprint: String = "",
    val platform: String = "Windows", // Windows, Android, Web
    val appVersion: String = "1.0.0",
    val activationStatus: String = "ACTIVE", // ACTIVE, DEACTIVATED, BLOCKED
    val activatedAt: Long = System.currentTimeMillis(),
    val lastSeenAt: Long = System.currentTimeMillis(),
    val deactivatedAt: Long? = null
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val clientId: String,
    val username: String,
    val name: String,
    val role: String, // Super Admin, Pharmacy Owner/Admin, Manager, Cashier, Staff
    val passwordHash: String,
    val isActive: Boolean = true
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: String,
    val licenseId: String = "",
    val deviceId: String = "",
    val userId: String = "",
    val action: String, // LICENSE_CREATED, LICENSE_ACTIVATED, LICENSE_VALIDATED, DEVICE_ACTIVATED, DEVICE_DEACTIVATED, DEVICE_BLOCKED, SUBSCRIPTION_EXTENDED, LICENSE_SUSPENDED, LICENSE_REVOKED
    val details: String = "",
    val performedBy: String = "",
    val metadata: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey val companyId: String,
    val companyName: String,
    val phone: String = "",
    val address: String = "",
    val contactPerson: String = "",
    val email: String = "",
    val openingBalance: Double = 0.0,
    val balanceType: String = "PAYABLE", // PAYABLE, RECEIVABLE
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey val supplierId: String,
    val supplierName: String,
    val companyName: String = "",
    val contactPerson: String = "",
    val phone: String = "",
    val alternativePhone: String = "",
    val email: String = "",
    val address: String = "",
    val openingBalance: Double = 0.0,
    val balanceType: String = "PAYABLE", // PAYABLE, ADVANCE
    val creditLimit: Double = 0.0,
    val paymentTerms: String = "NET 30",
    val notes: String = "",
    val isActive: Boolean = true,
    val currentPayable: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "purchase_invoices")
data class PurchaseInvoiceEntity(
    @PrimaryKey val invoiceId: String, // e.g. "PUR-2026-0001"
    val purchaseNo: String,
    val supplierId: String,
    val supplierName: String,
    val purchaseDate: String, // e.g. "2026-08-04"
    val dueDate: String = "",
    val referenceNo: String = "",
    val subTotal: Double,
    val itemDiscount: Double = 0.0,
    val invoiceDiscount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val roundOff: Double = 0.0,
    val netTotal: Double,
    val paidAmount: Double = 0.0,
    val dueAmount: Double = 0.0,
    val paymentStatus: String = "DUE", // PAID, PARTIAL, DUE
    val paymentMethod: String = "CASH", // CASH, BANK, BKASH, NAGAD, CHEQUE, OTHER
    val notes: String = "",
    val createdBy: String = "USR-001",
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "CONFIRMED" // CONFIRMED, CANCELLED
)

@Entity(tableName = "purchase_items")
data class PurchaseItemEntity(
    @PrimaryKey val itemId: String,
    val invoiceId: String,
    val medicineId: String,
    val medicineName: String,
    val genericName: String = "",
    val batchId: String = "",
    val batchNumber: String,
    val manufacturingDate: String = "",
    val expiryDate: String, // e.g. "12/2027"
    val expiryMillis: Long,
    val purchasedQty: Int,
    val freeQty: Int = 0,
    val totalReceivedQty: Int, // purchasedQty + freeQty
    val purchasePrice: Double,
    val salePrice: Double,
    val mrp: Double = 0.0,
    val discountAmount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double
)

@Entity(tableName = "supplier_ledgers")
data class SupplierLedgerEntity(
    @PrimaryKey val ledgerId: String,
    val supplierId: String,
    val supplierName: String = "",
    val transactionType: String, // OPENING_BALANCE, PURCHASE, PAYMENT, PURCHASE_RETURN, ADVANCE, ADJUSTMENT
    val invoiceId: String = "",
    val referenceNo: String = "",
    val debitAmount: Double = 0.0, // Payments or returns reducing payable
    val creditAmount: Double = 0.0, // Purchases increasing payable
    val balanceAfter: Double,
    val paymentMethod: String = "",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String = "USR-001",
    val userName: String = "Admin"
)

@Entity(tableName = "purchase_returns")
data class PurchaseReturnEntity(
    @PrimaryKey val returnId: String, // e.g. "RET-2026-0001"
    val returnNo: String,
    val originalInvoiceId: String,
    val supplierId: String,
    val supplierName: String,
    val returnDate: String,
    val totalReturnAmount: Double,
    val status: String = "CONFIRMED", // CONFIRMED, CANCELLED
    val notes: String = "",
    val createdBy: String = "USR-001",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "purchase_return_items")
data class PurchaseReturnItemEntity(
    @PrimaryKey val returnItemId: String,
    val returnId: String,
    val originalInvoiceId: String,
    val medicineId: String,
    val batchId: String,
    val batchNumber: String,
    val returnQty: Int,
    val returnPrice: Double,
    val totalAmount: Double,
    val reason: String = ""
)

@Entity(tableName = "generics")
data class GenericEntity(
    @PrimaryKey val genericId: String,
    val genericName: String,
    val description: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val categoryId: String,
    val categoryName: String,
    val description: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey val medicineId: String,
    val name: String,
    val genericName: String,
    val companyName: String,
    val barcode: String,
    val productCode: String,
    val sellingPrice: Double,
    val unitCost: Double,
    val strength: String,
    val brandName: String = "",
    val companyId: String = "",
    val categoryId: String = "",
    val dosageForm: String = "Tablet", // Tablet, Capsule, Syrup, Suspension, Injection, Cream, Ointment, Drops, Inhaler, Suppository, Powder, Sachet, Other
    val unit: String = "Pcs",
    val minimumStock: Int = 10,
    val reorderQuantity: Int = 20,
    val isActive: Boolean = true,
    val isPrescriptionRequired: Boolean = false,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "medicine_batches")
data class MedicineBatchEntity(
    @PrimaryKey val batchId: String,
    val medicineId: String,
    val batchNumber: String,
    val expiryDate: String, // e.g. "12/2026" or "2026-12-31"
    val expiryMillis: Long,
    val stockQuantity: Int,
    val purchaseCost: Double,
    val manufacturingDate: String = "",
    val salePrice: Double = 0.0,
    val reservedQuantity: Int = 0,
    val availableQuantity: Int = 0,
    val supplierId: String = "",
    val purchaseReference: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey val movementId: String,
    val medicineId: String,
    val medicineName: String,
    val batchId: String = "",
    val batchNumber: String = "",
    val movementType: String, // OPENING_STOCK, PURCHASE, SALE, SALE_RETURN, PURCHASE_RETURN, ADJUSTMENT, EXPIRY, DAMAGE, CORRECTION
    val quantityChanged: Int,
    val previousStock: Int,
    val newStock: Int,
    val reason: String = "",
    val referenceId: String = "",
    val userId: String = "",
    val userName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "pending_stocks")
data class PendingStockEntity(
    @PrimaryKey val pendingId: String,
    val supplierId: String = "",
    val supplierName: String = "",
    val medicineId: String,
    val medicineName: String,
    val batchNumber: String,
    val expiryDate: String,
    val deliveredQuantity: Int,
    val verifiedQuantity: Int = 0,
    val pendingQuantity: Int,
    val status: String = "PENDING", // PENDING, CONFIRMED, CANCELLED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val customerId: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val address: String = "",
    val customerType: String = "Regular", // Walk-in, Regular, Wholesale, Other
    val creditLimit: Double = 0.0,
    val openingBalance: Double = 0.0,
    val balanceType: String = "RECEIVABLE", // RECEIVABLE, ADVANCE
    val notes: String = "",
    val isActive: Boolean = true,
    val dueBalance: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val advanceBalance: Double get() = if (dueBalance < 0) -dueBalance else 0.0
}

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val invoiceId: String, // e.g. "INV-2026-000125"
    val clientId: String,
    val cashierId: String,
    val cashierName: String,
    val shift: String = "Morning Shift",
    val customerId: String,
    val customerName: String,
    val customerPhone: String = "",
    val subtotal: Double,
    val discountAmount: Double,
    val discountPercent: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalPayable: Double,
    val paymentMethod: String, // CASH, BKASH, NAGAD, CARD, BANK, DUE, MIXED
    val paidAmount: Double,
    val dueAmount: Double = 0.0,
    val changeAmount: Double = 0.0,
    val profit: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val isOffline: Boolean = false,
    val syncStatus: String = "SYNCED", // PENDING, SYNCED
    val idempotencyKey: String = "",
    val prescriptionDoctor: String = "",
    val prescriptionNotes: String = ""
) {
    val invoiceNumber: String get() = invoiceId
}

@Entity(tableName = "sale_items")
data class SaleItemEntity(
    @PrimaryKey val itemId: String,
    val invoiceId: String,
    val medicineId: String,
    val medicineName: String,
    val batchId: String,
    val batchNumber: String,
    val expiryDate: String,
    val quantity: Int,
    val unitSellingPrice: Double,
    val unitCost: Double,
    val discount: Double = 0.0,
    val tax: Double = 0.0,
    val total: Double
)

@Entity(tableName = "customer_ledgers")
data class CustomerLedgerEntity(
    @PrimaryKey val ledgerId: String,
    val customerId: String,
    val customerName: String = "",
    val transactionType: String, // OPENING_BALANCE, SALE, PAYMENT, SALES_RETURN, ADVANCE, ADJUSTMENT
    val invoiceId: String = "",
    val referenceNo: String = "",
    val debitAmount: Double = 0.0, // Receivable increase (Due sale / Opening)
    val creditAmount: Double = 0.0, // Receivable decrease (Payment / Return)
    val balanceAfter: Double = 0.0,
    val paymentMethod: String = "",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String = "USR-001",
    val userName: String = "Admin"
) {
    val type: String get() = transactionType
    val debit: Double get() = debitAmount
    val credit: Double get() = creditAmount
    val createdAt: Long get() = timestamp
}

@Entity(tableName = "sales_returns")
data class SalesReturnEntity(
    @PrimaryKey val returnId: String, // e.g. "SRET-2026-0001"
    val returnNo: String,
    val originalInvoiceId: String,
    val customerId: String,
    val customerName: String,
    val returnDate: String,
    val totalReturnAmount: Double,
    val refundMethod: String = "CASH", // CASH, BKASH, CREDIT_NOTE, ADVANCE
    val refundStatus: String = "COMPLETED", // PENDING, APPROVED, COMPLETED, REJECTED
    val notes: String = "",
    val createdBy: String = "USR-001",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sales_return_items")
data class SalesReturnItemEntity(
    @PrimaryKey val returnItemId: String,
    val returnId: String,
    val originalInvoiceId: String,
    val medicineId: String,
    val medicineName: String,
    val batchId: String,
    val batchNumber: String,
    val returnQty: Int,
    val unitSellingPrice: Double,
    val unitCost: Double,
    val totalAmount: Double,
    val reason: String = "", // Wrong medicine, Damaged, Customer changed mind, Expired, Defective, Other
    val isRestockable: Boolean = true
)

@Entity(tableName = "hold_bills")
data class HoldBillEntity(
    @PrimaryKey val holdId: String,
    val holdNumber: String,
    val customerName: String,
    val customerPhone: String = "",
    val cartItemsJson: String,
    val discountAmount: Double = 0.0,
    val discountPercent: Double = 0.0,
    val paymentMethod: String = "CASH",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pos_settings")
data class PosSettingsEntity(
    @PrimaryKey val id: String = "DEFAULT_SETTINGS",
    val pharmacyName: String = "GENUS Pharma & Healthcare",
    val pharmacyAddress: String = "Dhanmondi, Dhaka, Bangladesh",
    val pharmacyPhone: String = "+880 1711-000000",
    val isTaxEnabled: Boolean = false,
    val taxRatePercent: Double = 0.0,
    val cashierMaxDiscountPercent: Double = 5.0,
    val managerMaxDiscountPercent: Double = 15.0,
    val allowMixedPayments: Boolean = true,
    val allowNegativeStock: Boolean = false,
    val defaultPrinterFormat: String = "THERMAL_80MM"
)

@Entity(tableName = "expense_categories")
data class ExpenseCategoryEntity(
    @PrimaryKey val categoryId: String,
    val categoryName: String,
    val description: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val expenseId: String, // e.g. "EXP-2026-0001"
    val expenseNo: String,
    val categoryId: String,
    val categoryName: String,
    val title: String,
    val amount: Double,
    val paymentMethod: String = "CASH", // CASH, BKASH, NAGAD, BANK, CARD
    val referenceNo: String = "",
    val notes: String = "",
    val expenseDate: String, // e.g. "2026-08-06"
    val timestamp: Long = System.currentTimeMillis(),
    val createdBy: String = "USR-001"
)

@Entity(tableName = "cash_transactions")
data class CashTransactionEntity(
    @PrimaryKey val transactionId: String, // e.g. "CASH-2026-0001"
    val transactionType: String, // CASH_IN or CASH_OUT
    val category: String, // SALE, SALE_RETURN, DUE_COLLECTION, PURCHASE, PURCHASE_RETURN, SUPPLIER_PAYMENT, EXPENSE, MANUAL_CASH_IN, MANUAL_CASH_OUT
    val amount: Double,
    val paymentMethod: String = "CASH",
    val referenceId: String = "",
    val referenceNo: String = "",
    val description: String = "",
    val cashierId: String = "USR-001",
    val cashierName: String = "Admin",
    val balanceAfter: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
