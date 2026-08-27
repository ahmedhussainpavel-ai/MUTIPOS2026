package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.entity.*
import com.example.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.min

enum class Language { BENGALI, ENGLISH }

enum class NavigationTab(val titleBn: String, val titleEn: String, val icon: String) {
    DASHBOARD("ড্যাশবোর্ড", "Dashboard", "🏠"),
    SALES("বিক্রি", "Sales", "🛒"),
    PURCHASE("নতুন ক্রয়", "New Purchase", "🛍️"),
    PURCHASE_LIST("ক্রয়ের তালিকা", "Purchase History", "📜"),
    SUPPLIERS("সরবরাহকারী", "Suppliers", "🏢"),
    SUPPLIER_LEDGER("সরবরাহকারী লেজার", "Supplier Ledger", "📑"),
    PURCHASE_RETURN("ক্রয় ফেরত", "Purchase Return", "↩️"),
    STOCK("স্টক", "Stock", "📦"),
    MEDICINES("ওষুধ", "Medicines", "💊"),
    CUSTOMERS("কাস্টমার", "Customers", "👤"),
    COMPANY("কোম্পানি", "Companies", "🏬"),
    DUE_LEDGER("বাকি", "Due Ledger", "💳"),
    RETURN("বিক্রি ফেরত", "Sales Return", "🔄"),
    EXPENSES("খরচ ব্যবস্থাপনা", "Expenses", "💰"),
    CASH_BOOK("ক্যাশ বুক", "Cash Book", "📖"),
    REPORTS("আর্থিক রিপোর্ট", "Reports & Analytics", "📊"),
    AUDIT_LOGS("অডিট লগ (সুরক্ষিত)", "Audit Logs (Immutable)", "🛡️"),
    PRINTER_SETTINGS("প্রিন্টার সেটিংস", "Printer Settings", "🖨️"),
    HARDWARE_TEST("হার্ডওয়্যার ডায়াগনস্টিকস", "Hardware Test", "🛠️"),
    SYSTEM_MAINTENANCE("সিস্টেম মেইনটেন্যান্স", "Release & Maintenance", "🛡️"),
    SETTINGS("সেটিংস", "Settings", "⚙️"),
    MONOREPO_ARCH("আর্কিটেকচার", "Architecture", "🏗️"),
    WEB_ADMIN("ক্লাউড এডমিন", "Cloud Admin", "🌐")
}

data class MedicineMasterItem(
    val medicine: MedicineEntity,
    val validStock: Int,
    val totalBatchesCount: Int,
    val earliestBatch: MedicineBatchEntity?,
    val hasExpiredBatches: Boolean,
    val isLowStock: Boolean,
    val isOutOfStock: Boolean
)

data class InventoryUiState(
    val searchQuery: String = "",
    val companyFilter: String = "ALL",
    val categoryFilter: String = "ALL",
    val stockStatusFilter: String = "ALL", // ALL, AVAILABLE, LOW_STOCK, EXPIRED, OUT_OF_STOCK
    val medicines: List<MedicineMasterItem> = emptyList(),
    val allCompanies: List<CompanyEntity> = emptyList(),
    val allGenerics: List<GenericEntity> = emptyList(),
    val allCategories: List<CategoryEntity> = emptyList(),
    val totalMedicinesCount: Int = 0,
    val lowStockCount: Int = 0,
    val expiredBatchCount: Int = 0,
    val totalStockValue: Double = 0.0,
    val showAddMedicineModal: Boolean = false,
    val editingMedicine: MedicineEntity? = null,
    val duplicateWarningMedicine: MedicineEntity? = null,
    val pendingMedicineToSave: MedicineEntity? = null,
    val showAddStockModal: Boolean = false,
    val selectedMedicineForStock: MedicineEntity? = null,
    val showStockAdjustmentModal: Boolean = false,
    val selectedMedicineForAdjustment: MedicineEntity? = null,
    val selectedBatchForAdjustment: MedicineBatchEntity? = null,
    val medicineBatchesForAdjustment: List<MedicineBatchEntity> = emptyList(),
    val showMedicineDetailsModal: Boolean = false,
    val selectedMedicineForDetails: MedicineEntity? = null,
    val selectedMedicineBatches: List<MedicineBatchEntity> = emptyList(),
    val selectedMedicineMovements: List<StockMovementEntity> = emptyList(),
    val showExcelImportModal: Boolean = false,
    val excelImportStep: Int = 1, // 1: Input/Paste CSV, 2: Preview, 3: Importing, 4: Done
    val excelRawInput: String = "",
    val excelPreview: com.example.util.ExcelImportPreview? = null,
    val isImportingExcel: Boolean = false,
    val excelImportProgressCount: Int = 0,
    val excelImportTotalCount: Int = 0,
    val expiryFilterDays: Int = 30, // 0 = expired, 7, 30, 60, 90
    val recentStockMovements: List<StockMovementEntity> = emptyList()
)

data class DashboardMetrics(
    val todaySalesBn: String = "৳১২,৪৫০",
    val todaySalesEn: String = "৳12,450",
    val todayPurchaseBn: String = "৳৮,২০০",
    val todayPurchaseEn: String = "৳8,200",
    val todayProfitBn: String = "৳২,২৪০",
    val todayProfitEn: String = "৳2,240",
    val customerDueBn: String = "৳৪,৫০০",
    val customerDueEn: String = "৳4,500",
    val supplierDueBn: String = "৳৬,৩০০",
    val supplierDueEn: String = "৳6,300",
    val lowStockCountBn: String = "৮ টি",
    val lowStockCountEn: String = "8 items",
    val expiringCountBn: String = "৩ টি",
    val expiringCountEn: String = "3 items"
)

// POS Domain Models
data class MedicineWithStock(
    val medicine: MedicineEntity,
    val totalValidStock: Int,
    val earliestBatch: MedicineBatchEntity?,
    val isExpiredOnly: Boolean = false
)

data class BatchAllocation(
    val batchId: String,
    val batchNumber: String,
    val expiryDate: String,
    val quantity: Int,
    val purchaseCost: Double
)

data class CartItem(
    val medicine: MedicineEntity,
    val quantity: Int,
    val batchAllocations: List<BatchAllocation>,
    val unitSellingPrice: Double,
    val discount: Double = 0.0,
    val tax: Double = 0.0
) {
    val totalPrice: Double
        get() = (unitSellingPrice * quantity) - discount + tax
}

enum class DiscountType { AMOUNT, PERCENT }
enum class PosPaymentMethod(val titleBn: String, val iconStr: String) {
    CASH("নগদ", "💵"),
    BKASH("bKash", "📱"),
    NAGAD("Nagad", "📱"),
    CARD("Card", "💳"),
    BANK("Bank", "🏦"),
    DUE("বাকি", "💰"),
    MIXED("মিক্সড", "🔀")
}

enum class PrinterFormat(val label: String) {
    THERMAL_58MM("58mm Thermal"),
    THERMAL_80MM("80mm Thermal"),
    A4("A4 Printer")
}

data class InvoiceWithDetails(
    val invoice: InvoiceEntity,
    val items: List<SaleItemEntity>
)

data class PosUiState(
    val invoiceNumber: String = "INV-2026-000125",
    val cashierName: String = "Rahim",
    val currentShift: String = "Morning Shift",
    val searchQuery: String = "",
    val searchResults: List<MedicineWithStock> = emptyList(),
    val isSearching: Boolean = false,
    val cartItems: List<CartItem> = emptyList(),
    val selectedCustomer: CustomerEntity = CustomerEntity("CUST-WALKIN", "Walk-in Customer", "01700000000"),
    val customerSearchQuery: String = "",
    val customerSearchResults: List<CustomerEntity> = emptyList(),
    val discountInput: String = "0",
    val discountType: DiscountType = DiscountType.AMOUNT,
    val discountAmount: Double = 0.0,
    val discountPercent: Double = 0.0,
    val isTaxEnabled: Boolean = false,
    val taxRatePercent: Double = 0.0,
    val taxAmount: Double = 0.0,
    val subtotal: Double = 0.0,
    val totalPayable: Double = 0.0,
    val paymentMethod: PosPaymentMethod = PosPaymentMethod.CASH,
    val cashReceivedInput: String = "0",
    val cashChange: Double = 0.0,
    val mobileTxId: String = "",
    val mixedCashAmount: String = "0",
    val mixedMobileAmount: String = "0",
    val mixedDueAmount: String = "0",
    val showPrescriptionDetails: Boolean = false,
    val prescriptionDoctor: String = "",
    val prescriptionNotes: String = "",
    val showCustomerDialog: Boolean = false,
    val showNewCustomerDialog: Boolean = false,
    val newCustomerName: String = "",
    val newCustomerPhone: String = "",
    val showHoldBillsDialog: Boolean = false,
    val heldBills: List<HoldBillEntity> = emptyList(),
    val showPaymentModal: Boolean = false,
    val showCompletedSaleDialog: Boolean = false,
    val lastCompletedInvoice: InvoiceWithDetails? = null,
    val printerFormat: PrinterFormat = PrinterFormat.THERMAL_80MM,
    val showPrintPreviewDialog: Boolean = false,
    val isProcessingSale: Boolean = false,
    val barcodeNotFoundAlert: String? = null,
    val expiredStockAlert: String? = null,
    val errorMessage: String? = null
)

// ==========================================
// STEP 4: SUPPLIER + PURCHASE + SUPPLIER LEDGER + PURCHASE RETURN UI STATES
// ==========================================

data class PurchaseCartItem(
    val medicine: MedicineEntity,
    val batchNumber: String = "BATCH-001",
    val manufacturingDate: String = "",
    val expiryDate: String = "12/2027",
    val expiryMillis: Long = System.currentTimeMillis() + 500L * 86400000L,
    val purchasedQty: Int = 10,
    val freeQty: Int = 0,
    val purchasePrice: Double = 10.0,
    val salePrice: Double = 15.0,
    val itemDiscount: Double = 0.0,
    val taxAmount: Double = 0.0
) {
    val totalReceivedQty: Int get() = purchasedQty + freeQty
    val totalAmount: Double get() = (purchasedQty * purchasePrice) - itemDiscount + taxAmount
}

data class PurchaseUiState(
    val selectedSupplier: SupplierEntity? = null,
    val purchaseInvoiceNo: String = "PUR-2026-001",
    val purchaseDate: String = "2026-08-04",
    val dueDate: String = "",
    val referenceNo: String = "",
    val notes: String = "",
    val cartItems: List<PurchaseCartItem> = emptyList(),
    val invoiceDiscount: Double = 0.0,
    val isDiscountPercent: Boolean = false,
    val taxRatePercent: Double = 0.0,
    val roundOff: Double = 0.0,
    val paidAmount: Double = 0.0,
    val paymentMethod: String = "CASH",
    val medicineSearchQuery: String = "",
    val searchedMedicines: List<MedicineEntity> = emptyList(),
    val validationWarning: String? = null,
    val isSaving: Boolean = false,
    val purchaseSuccessMessage: String? = null
) {
    val subTotal: Double get() = cartItems.sumOf { it.totalAmount }
    val calculatedInvoiceDiscount: Double get() = if (isDiscountPercent) (subTotal * invoiceDiscount / 100.0) else invoiceDiscount
    val calculatedTax: Double get() = ((subTotal - calculatedInvoiceDiscount) * taxRatePercent / 100.0)
    val netTotal: Double get() = (subTotal - calculatedInvoiceDiscount + calculatedTax + roundOff).coerceAtLeast(0.0)
    val dueAmount: Double get() = (netTotal - paidAmount).coerceAtLeast(0.0)
}

data class SupplierUiState(
    val searchQuery: String = "",
    val suppliers: List<SupplierEntity> = emptyList(),
    val selectedSupplier: SupplierEntity? = null,
    val supplierPurchases: List<PurchaseInvoiceEntity> = emptyList(),
    val supplierLedger: List<SupplierLedgerEntity> = emptyList(),
    val supplierReturns: List<PurchaseReturnEntity> = emptyList(),
    val allLedgerEntries: List<SupplierLedgerEntity> = emptyList(),
    val profileTab: String = "PURCHASES", // PURCHASES, PAYMENTS, RETURNS, LEDGER
    val showAddSupplierModal: Boolean = false,
    val editingSupplier: SupplierEntity? = null,
    val showPaymentModal: Boolean = false,
    val paymentAmount: String = "",
    val paymentMethod: String = "CASH",
    val paymentRef: String = "",
    val paymentNotes: String = "",
    val isAdvancePayment: Boolean = false,
    val statusMessage: String? = null
)

data class PurchaseHistoryUiState(
    val searchQuery: String = "",
    val supplierFilter: String = "ALL",
    val paymentStatusFilter: String = "ALL", // ALL, PAID, PARTIAL, DUE
    val invoices: List<PurchaseInvoiceEntity> = emptyList(),
    val selectedInvoice: PurchaseInvoiceEntity? = null,
    val selectedInvoiceItems: List<PurchaseItemEntity> = emptyList(),
    val selectedInvoiceReturns: List<PurchaseReturnEntity> = emptyList(),
    val showDetailModal: Boolean = false,
    val showPrintPreviewModal: Boolean = false
)

data class PurchaseReturnUiState(
    val selectedPurchaseInvoice: PurchaseInvoiceEntity? = null,
    val invoiceItems: List<PurchaseItemEntity> = emptyList(),
    val previousReturns: List<PurchaseReturnItemEntity> = emptyList(),
    val returnItemQtys: Map<String, Int> = emptyMap(), // itemId -> returnQty
    val returnReasons: Map<String, String> = emptyMap(), // itemId -> reason
    val returnDate: String = "2026-08-04",
    val notes: String = "",
    val isSaving: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
) {
    val selectedInvoice: PurchaseInvoiceEntity? get() = selectedPurchaseInvoice
    val totalReturnAmount: Double get() = invoiceItems.sumOf { item -> (returnItemQtys["${item.medicineId}_${item.batchNumber}"] ?: 0) * item.purchasePrice }
}

class GenusPosViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = GenusPosRepository(
        db.clientDao(),
        db.subscriptionDao(),
        db.deviceDao(),
        db.userDao(),
        db.auditLogDao(),
        db.medicineDao(),
        db.medicineBatchDao(),
        db.customerDao(),
        db.invoiceDao(),
        db.saleItemDao(),
        db.customerLedgerDao(),
        db.holdBillDao(),
        db.posSettingsDao(),
        db.companyDao(),
        db.genericDao(),
        db.categoryDao(),
        db.stockMovementDao(),
        db.pendingStockDao(),
        db.supplierDao(),
        db.purchaseInvoiceDao(),
        db.purchaseItemDao(),
        db.supplierLedgerDao(),
        db.purchaseReturnDao(),
        db.salesReturnDao(),
        db.expenseCategoryDao(),
        db.expenseDao(),
        db.cashTransactionDao(),
        db.licenseDao()
    )

    val clientId = "GP-CLIENT-88219"

    // UI States
    private val _currentLanguage = MutableStateFlow(Language.BENGALI)
    val currentLanguage: StateFlow<Language> = _currentLanguage.asStateFlow()

    private val _selectedTab = MutableStateFlow(NavigationTab.SALES) // Default to Fast POS
    val selectedTab: StateFlow<NavigationTab> = _selectedTab.asStateFlow()

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _offlineGraceDaysRemaining = MutableStateFlow(7)
    val offlineGraceDaysRemaining: StateFlow<Int> = _offlineGraceDaysRemaining.asStateFlow()

    private val _currentUser = MutableStateFlow(
        UserEntity(
            userId = "USR-002",
            clientId = clientId,
            username = "cashier",
            name = "Rahim",
            role = "Cashier",
            passwordHash = "hash"
        )
    )
    val currentUser: StateFlow<UserEntity> = _currentUser.asStateFlow()

    val clientInfo: StateFlow<ClientEntity?> = repository.getClient(clientId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val subscriptionInfo: StateFlow<SubscriptionEntity?> = repository.getSubscription(clientId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val devicesList: StateFlow<List<DeviceEntity>> = repository.getDevices(clientId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLogEntity>> = repository.getAuditLogs(clientId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _dashboardMetrics = MutableStateFlow(DashboardMetrics())
    val dashboardMetrics: StateFlow<DashboardMetrics> = _dashboardMetrics.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // POS State
    private val _posUiState = MutableStateFlow(
        PosUiState(
            invoiceNumber = generateInvoiceNumber(),
            cashierName = "Rahim"
        )
    )
    val posUiState: StateFlow<PosUiState> = _posUiState.asStateFlow()

    // Inventory UI State
    private val _inventoryUiState = MutableStateFlow(InventoryUiState())
    val inventoryUiState: StateFlow<InventoryUiState> = _inventoryUiState.asStateFlow()

    // Step 4 UI States
    private val _supplierUiState = MutableStateFlow(SupplierUiState())
    val supplierUiState: StateFlow<SupplierUiState> = _supplierUiState.asStateFlow()

    private val _purchaseUiState = MutableStateFlow(PurchaseUiState())
    val purchaseUiState: StateFlow<PurchaseUiState> = _purchaseUiState.asStateFlow()

    private val _purchaseHistoryUiState = MutableStateFlow(PurchaseHistoryUiState())
    val purchaseHistoryUiState: StateFlow<PurchaseHistoryUiState> = _purchaseHistoryUiState.asStateFlow()

    private val _purchaseReturnUiState = MutableStateFlow(PurchaseReturnUiState())
    val purchaseReturnUiState: StateFlow<PurchaseReturnUiState> = _purchaseReturnUiState.asStateFlow()

    // Step 5 UI States
    private val _customerUiState = MutableStateFlow(CustomerUiState())
    val customerUiState: StateFlow<CustomerUiState> = _customerUiState.asStateFlow()

    private val _dueCollectionUiState = MutableStateFlow(DueCollectionUiState())
    val dueCollectionUiState: StateFlow<DueCollectionUiState> = _dueCollectionUiState.asStateFlow()

    private val _salesReturnUiState = MutableStateFlow(SalesReturnUiState())
    val salesReturnUiState: StateFlow<SalesReturnUiState> = _salesReturnUiState.asStateFlow()

    // Step 6 UI States
    private val _expenseUiState = MutableStateFlow(ExpenseUiState())
    val expenseUiState: StateFlow<ExpenseUiState> = _expenseUiState.asStateFlow()

    private val _cashBookUiState = MutableStateFlow(CashBookUiState())
    val cashBookUiState: StateFlow<CashBookUiState> = _cashBookUiState.asStateFlow()

    private val _reportsUiState = MutableStateFlow(ReportsUiState())
    val reportsUiState: StateFlow<ReportsUiState> = _reportsUiState.asStateFlow()

    // Step 7: Read-Only Immutable Audit Log State
    private val _auditLogUiState = MutableStateFlow(AuditLogUiState())
    val auditLogUiState: StateFlow<AuditLogUiState> = _auditLogUiState.asStateFlow()

    init {
        // Collect Step 5 Customers
        viewModelScope.launch {
            repository.getAllCustomers().collect { customers ->
                _customerUiState.update { state ->
                    val filtered = if (state.searchQuery.isBlank()) customers else {
                        customers.filter {
                            it.name.contains(state.searchQuery, ignoreCase = true) ||
                            it.phone.contains(state.searchQuery) ||
                            it.customerId.contains(state.searchQuery, ignoreCase = true)
                        }
                    }
                    val currentSelected = state.selectedCustomer ?: customers.firstOrNull { it.customerId != "CUST-WALKIN" }
                    state.copy(customers = filtered, selectedCustomer = currentSelected)
                }
                _dueCollectionUiState.update { state ->
                    val currentSelected = state.selectedCustomer ?: customers.firstOrNull { it.customerId != "CUST-WALKIN" }
                    state.copy(customers = customers, selectedCustomer = currentSelected)
                }
            }
        }

        // Collect Customer Ledgers for selected customer in due collection
        viewModelScope.launch {
            repository.getAllCustomerLedgers().collect { ledgers ->
                _dueCollectionUiState.update { state ->
                    val filtered = if (state.selectedCustomer != null) {
                        ledgers.filter { it.customerId == state.selectedCustomer?.customerId }
                    } else ledgers
                    state.copy(customerLedgers = filtered)
                }
            }
        }
        // Collect Step 4 Suppliers
        viewModelScope.launch {
            repository.getAllSuppliers().collect { suppliers ->
                _supplierUiState.update { state ->
                    val filtered = if (state.searchQuery.isBlank()) suppliers else {
                        suppliers.filter { 
                            it.supplierName.contains(state.searchQuery, ignoreCase = true) ||
                            it.companyName.contains(state.searchQuery, ignoreCase = true) ||
                            it.phone.contains(state.searchQuery)
                        }
                    }
                    val currentSelected = state.selectedSupplier ?: suppliers.firstOrNull()
                    state.copy(suppliers = filtered, selectedSupplier = currentSelected)
                }
            }
        }

        // Collect Supplier Ledgers
        viewModelScope.launch {
            repository.getAllSupplierLedgers().collect { ledgers ->
                _supplierUiState.update { it.copy(allLedgerEntries = ledgers) }
            }
        }

        // Collect Purchase Invoices
        viewModelScope.launch {
            repository.getAllPurchaseInvoices().collect { invoices ->
                _purchaseHistoryUiState.update { state ->
                    val filtered = filterInvoices(invoices, state.searchQuery, state.supplierFilter, state.paymentStatusFilter)
                    state.copy(invoices = filtered)
                }
            }
        }

        // Collect Master Companies, Generics, Categories
        viewModelScope.launch {
            repository.getAllCompanies().collect { companies ->
                _inventoryUiState.update { it.copy(allCompanies = companies) }
            }
        }
        viewModelScope.launch {
            repository.getAllGenerics().collect { generics ->
                _inventoryUiState.update { it.copy(allGenerics = generics) }
            }
        }
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _inventoryUiState.update { it.copy(allCategories = categories) }
            }
        }
        viewModelScope.launch {
            repository.getAllStockMovements().collect { movements ->
                _inventoryUiState.update { it.copy(recentStockMovements = movements) }
            }
        }

        // Collect Medicines and Batches to compute inventory items & metrics
        viewModelScope.launch {
            combine(repository.getAllMedicines(), repository.getAllBatches()) { medicines, batches ->
                val now = System.currentTimeMillis()
                val masterItems = medicines.map { med ->
                    val medBatches = batches.filter { it.medicineId == med.medicineId }
                    val validBatches = medBatches.filter { it.stockQuantity > 0 && it.expiryMillis > now }.sortedBy { it.expiryMillis }
                    val totalValidStock = validBatches.sumOf { it.stockQuantity }
                    val hasExpired = medBatches.any { it.stockQuantity > 0 && it.expiryMillis <= now }
                    val isLow = totalValidStock <= med.minimumStock
                    val isOut = totalValidStock == 0

                    MedicineMasterItem(
                        medicine = med,
                        validStock = totalValidStock,
                        totalBatchesCount = medBatches.size,
                        earliestBatch = validBatches.firstOrNull() ?: medBatches.firstOrNull(),
                        hasExpiredBatches = hasExpired,
                        isLowStock = isLow,
                        isOutOfStock = isOut
                    )
                }

                val totalMeds = masterItems.size
                val lowCount = masterItems.count { it.isLowStock }
                val expiredBatchCount = batches.count { it.stockQuantity > 0 && it.expiryMillis <= now }
                val totalValue = batches.filter { it.expiryMillis > now }.sumOf { it.stockQuantity * it.purchaseCost }

                Pair(masterItems, Triple(totalMeds, lowCount, Pair(expiredBatchCount, totalValue)))
            }.collect { (items, metrics) ->
                _inventoryUiState.update { state ->
                    state.copy(
                        medicines = items,
                        totalMedicinesCount = metrics.first,
                        lowStockCount = metrics.second,
                        expiredBatchCount = metrics.third.first,
                        totalStockValue = metrics.third.second
                    )
                }
            }
        }

        // Collect held bills from DB
        viewModelScope.launch {
            repository.getAllHoldBills().collect { bills ->
                _posUiState.update { it.copy(heldBills = bills) }
            }
        }
        // Collect POS settings from DB
        viewModelScope.launch {
            repository.getPosSettings().collect { settings ->
                if (settings != null) {
                    _posUiState.update { state ->
                        state.copy(
                            isTaxEnabled = settings.isTaxEnabled,
                            taxRatePercent = settings.taxRatePercent
                        )
                    }
                    recalculateTotals()
                }
            }
        }

        // Collect Expense Categories & Expenses
        viewModelScope.launch {
            repository.getAllExpenseCategories().collect { categories ->
                _expenseUiState.update { it.copy(categories = categories) }
            }
        }

        viewModelScope.launch {
            repository.getAllExpenses().collect { expenses ->
                _expenseUiState.update { state ->
                    val filtered = if (state.selectedCategoryFilter == "ALL") expenses
                    else expenses.filter { it.categoryId == state.selectedCategoryFilter }
                    state.copy(expenses = filtered, totalExpenseAmount = filtered.sumOf { it.amount })
                }
            }
        }

        // Collect Cash Book Transactions
        viewModelScope.launch {
            repository.getAllCashTransactions().collect { txs ->
                val currentBal = txs.firstOrNull()?.balanceAfter ?: 0.0
                val totalIn = txs.filter { it.transactionType == "CASH_IN" }.sumOf { it.amount }
                val totalOut = txs.filter { it.transactionType == "CASH_OUT" }.sumOf { it.amount }
                _cashBookUiState.update { state ->
                    val filtered = when (state.filterType) {
                        "CASH_IN" -> txs.filter { it.transactionType == "CASH_IN" }
                        "CASH_OUT" -> txs.filter { it.transactionType == "CASH_OUT" }
                        else -> txs
                    }
                    state.copy(
                        transactions = filtered,
                        currentBalance = currentBal,
                        totalCashIn = totalIn,
                        totalCashOut = totalOut
                    )
                }
            }
        }

        // Collect Immutable Audit Logs from Room Database
        viewModelScope.launch {
            repository.getAllAuditLogs().collect { logs ->
                val financialActions = setOf(
                    "SALE_COMPLETED", "SALES_RETURN", "PURCHASE_CONFIRMED", "PURCHASE_RETURN_CONFIRMED",
                    "PURCHASE_CANCELLED", "CUSTOMER_PAYMENT", "CUSTOMER_ADVANCE", "SUPPLIER_PAYMENT",
                    "EXPENSE_ADDED", "CASH_IN", "CASH_OUT"
                )
                val inventoryActions = setOf(
                    "STOCK_ADJUSTMENT", "MEDICINE_STATUS_CHANGE", "BATCH_CREATED", "MEDICINE_CREATED",
                    "EXCEL_IMPORT", "CORRECTION"
                )
                val securityActions = setOf(
                    "DEVICE_ACTIVATION", "DEVICE_ACTIVATED", "DEVICE_DEACTIVATION", "DEVICE_DEACTIVATED",
                    "LICENSE_ACTIVATED", "LICENSE_SUSPENDED", "LOGIN", "BACKUP_CREATED", "OFFLINE_CACHE_UPDATED"
                )

                val financialCount = logs.count { it.action in financialActions }
                val inventoryCount = logs.count { it.action in inventoryActions }
                val securityCount = logs.count { it.action in securityActions }

                _auditLogUiState.update { state ->
                    val filtered = filterAuditLogs(logs, state.searchQuery, state.categoryFilter, state.dateFilter)
                    state.copy(
                        logs = logs,
                        filteredLogs = filtered,
                        totalFinancialCount = financialCount,
                        totalInventoryCount = inventoryCount,
                        totalSecurityCount = securityCount
                    )
                }
            }
        }

        refreshDashboardMetrics()
        loadReportData()
    }

    private fun generateInvoiceNumber(): String {
        val rand = (100000..999999).random()
        return "INV-2026-$rand"
    }

    // Actions
    fun setLanguage(language: Language) {
        _currentLanguage.value = language
    }

    fun selectTab(tab: NavigationTab) {
        _selectedTab.value = tab
    }

    fun toggleOnlineStatus() {
        _isOnline.value = !_isOnline.value
        val statusText = if (_isOnline.value) "ইন্টারনেট ক্লাউড সার্ভারের সাথে সংযুক্ত (অনলাইন)" else "অফলাইন মোড সক্রিয় (৭ দিন গ্রেস পিরিয়ড টোকেন ব্যবহৃত)"
        _statusMessage.value = statusText
        
        viewModelScope.launch {
            repository.insertAuditLog(
                clientId,
                _currentUser.value.userId,
                "NETWORK_STATUS_CHANGE",
                "Network switched to: ${if (_isOnline.value) "ONLINE" else "OFFLINE"}"
            )
        }
    }

    fun switchRole(roleName: String) {
        val updatedName = when (roleName) {
            "Pharmacy Owner/Admin" -> "রফিকুল ইসলাম (Owner)"
            "Manager" -> "তানভীর আহমেদ (Manager)"
            "Cashier" -> "Rahim"
            "Staff" -> "কামরুল হাসান (Staff)"
            "Super Admin" -> "GENUS System Admin"
            else -> "ব্যবহারকারী"
        }
        val targetClientId = if (roleName == "Super Admin") "GENUS-GLOBAL" else clientId
        _currentUser.value = UserEntity(
            userId = "USR-${System.currentTimeMillis().toString().takeLast(3)}",
            clientId = targetClientId,
            username = roleName.lowercase().replace(" ", ""),
            name = updatedName,
            role = roleName,
            passwordHash = "hash"
        )
        _posUiState.update { it.copy(cashierName = updatedName.split(" ").first()) }
        _statusMessage.value = "ব্যবহারকারী রোল পরিবর্তন করা হয়েছে: $roleName ($updatedName)"
    }

    fun activateNewDevice(deviceName: String, platform: String) {
        viewModelScope.launch {
            val result = repository.activateDevice(
                clientId = clientId,
                deviceName = deviceName.ifBlank { if (platform == "Windows") "New Counter PC" else "Staff Mobile Device" },
                platform = platform,
                userId = _currentUser.value.userId
            )
            _statusMessage.value = result.second
        }
    }

    fun deactivateDevice(deviceId: String) {
        viewModelScope.launch {
            repository.deactivateDevice(clientId, deviceId, _currentUser.value.userId)
            _statusMessage.value = "ডিভাইস $deviceId ডি-অ্যাক্টিভেট করা হয়েছে!"
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun triggerQuickAction(actionTitleBn: String) {
        _statusMessage.value = "কুইক অ্যাকশন চালু করা হয়েছে: $actionTitleBn"
    }

    // ================= POS CORE BUSINESS LOGIC =================

    fun onSearchQueryChanged(query: String) {
        _posUiState.update { it.copy(searchQuery = query, barcodeNotFoundAlert = null, expiredStockAlert = null) }
        if (query.isBlank()) {
            _posUiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }

        viewModelScope.launch {
            _posUiState.update { it.copy(isSearching = true) }
            
            // Check if exact barcode/productCode match first for instant scanning
            val exactBarcodeMatch = repository.getMedicineByBarcode(query.trim())
            if (exactBarcodeMatch != null) {
                // Auto add to cart!
                addMedicineToCart(exactBarcodeMatch)
                _posUiState.update { it.copy(searchQuery = "", searchResults = emptyList(), isSearching = false) }
                return@launch
            }

            // Perform fuzzy search
            val results = repository.searchMedicines(query.trim())
            val mappedResults = results.map { med ->
                val validBatches = repository.getValidBatchesForMedicineFEFO(med.medicineId)
                val allBatches = repository.getAllBatchesForMedicine(med.medicineId)
                val validStockSum = validBatches.sumOf { it.stockQuantity }
                val isExpiredOnly = validStockSum == 0 && allBatches.any { it.stockQuantity > 0 }
                MedicineWithStock(
                    medicine = med,
                    totalValidStock = validStockSum,
                    earliestBatch = validBatches.firstOrNull(),
                    isExpiredOnly = isExpiredOnly
                )
            }

            _posUiState.update { 
                it.copy(
                    searchResults = mappedResults, 
                    isSearching = false,
                    barcodeNotFoundAlert = if (mappedResults.isEmpty() && query.length >= 6 && query.all { ch -> ch.isDigit() }) {
                        "⚠️ এই বারকোডের কোনো ওষুধ পাওয়া যায়নি: $query"
                    } else null
                ) 
            }
        }
    }

    fun addMedicineToCart(medicine: MedicineEntity) {
        viewModelScope.launch {
            val validBatches = repository.getValidBatchesForMedicineFEFO(medicine.medicineId)
            val allBatches = repository.getAllBatchesForMedicine(medicine.medicineId)
            val totalValidStock = validBatches.sumOf { it.stockQuantity }

            if (totalValidStock <= 0) {
                val alertText = if (allBatches.any { it.stockQuantity > 0 }) {
                    "🔴 এই ওষুধের (${medicine.name}) সকল ব্যাচ মেয়াদউত্তীর্ণ! বিক্রি করা সম্ভব নয়।"
                } else {
                    "🔴 এই ওষুধের (${medicine.name}) বৈধ স্টক নেই।"
                }
                _posUiState.update { it.copy(expiredStockAlert = alertText) }
                return@launch
            }

            _posUiState.update { it.copy(expiredStockAlert = null, barcodeNotFoundAlert = null) }

            val currentCart = _posUiState.value.cartItems.toMutableList()
            val existingIndex = currentCart.indexOfFirst { it.medicine.medicineId == medicine.medicineId }
            val existingItem = if (existingIndex >= 0) currentCart[existingIndex] else null
            val targetQty = (existingItem?.quantity ?: 0) + 1

            if (targetQty > totalValidStock) {
                _posUiState.update { 
                    it.copy(errorMessage = "⚠️ ${medicine.name} এর সর্বোচ্চ স্টক ($totalValidStock) এর বেশি যুক্ত করা সম্ভব নয়।") 
                }
                return@launch
            }

            // FEFO Batch Allocation
            var needed = targetQty
            val allocations = mutableListOf<BatchAllocation>()
            for (batch in validBatches) {
                if (needed <= 0) break
                val takeQty = min(needed, batch.stockQuantity)
                allocations.add(
                    BatchAllocation(
                        batchId = batch.batchId,
                        batchNumber = batch.batchNumber,
                        expiryDate = batch.expiryDate,
                        quantity = takeQty,
                        purchaseCost = batch.purchaseCost
                    )
                )
                needed -= takeQty
            }

            val updatedItem = CartItem(
                medicine = medicine,
                quantity = targetQty,
                batchAllocations = allocations,
                unitSellingPrice = medicine.sellingPrice
            )

            if (existingIndex >= 0) {
                currentCart[existingIndex] = updatedItem
            } else {
                currentCart.add(0, updatedItem) // Add at top
            }

            _posUiState.update { 
                it.copy(
                    cartItems = currentCart,
                    searchQuery = "",
                    searchResults = emptyList()
                ) 
            }
            recalculateTotals()
        }
    }

    fun updateCartItemQuantity(medicineId: String, newQty: Int) {
        if (newQty <= 0) {
            removeCartItem(medicineId)
            return
        }

        viewModelScope.launch {
            val validBatches = repository.getValidBatchesForMedicineFEFO(medicineId)
            val totalValidStock = validBatches.sumOf { it.stockQuantity }

            val clampedQty = if (newQty > totalValidStock) {
                _posUiState.update { 
                    it.copy(errorMessage = "⚠️ সর্বোচ্চ স্টক ($totalValidStock) এর চেয়ে বেশি পরিমাণ নেওয়া সম্ভব নয়।") 
                }
                totalValidStock
            } else newQty

            var needed = clampedQty
            val allocations = mutableListOf<BatchAllocation>()
            for (batch in validBatches) {
                if (needed <= 0) break
                val takeQty = min(needed, batch.stockQuantity)
                allocations.add(
                    BatchAllocation(
                        batchId = batch.batchId,
                        batchNumber = batch.batchNumber,
                        expiryDate = batch.expiryDate,
                        quantity = takeQty,
                        purchaseCost = batch.purchaseCost
                    )
                )
                needed -= takeQty
            }

            val currentCart = _posUiState.value.cartItems.toMutableList()
            val index = currentCart.indexOfFirst { it.medicine.medicineId == medicineId }
            if (index >= 0) {
                val oldItem = currentCart[index]
                currentCart[index] = oldItem.copy(quantity = clampedQty, batchAllocations = allocations)
                _posUiState.update { it.copy(cartItems = currentCart) }
                recalculateTotals()
            }
        }
    }

    fun removeCartItem(medicineId: String) {
        val currentCart = _posUiState.value.cartItems.filterNot { it.medicine.medicineId == medicineId }
        _posUiState.update { it.copy(cartItems = currentCart) }
        recalculateTotals()
    }

    fun clearCart() {
        _posUiState.update { 
            it.copy(
                cartItems = emptyList(),
                discountInput = "0",
                discountAmount = 0.0,
                discountPercent = 0.0,
                cashReceivedInput = "0",
                cashChange = 0.0,
                mobileTxId = "",
                barcodeNotFoundAlert = null,
                expiredStockAlert = null,
                errorMessage = null
            ) 
        }
        recalculateTotals()
    }

    fun setDiscount(inputStr: String, type: DiscountType) {
        _posUiState.update { it.copy(discountInput = inputStr, discountType = type) }
        recalculateTotals()
    }

    private fun recalculateTotals() {
        val state = _posUiState.value
        val subtotal = state.cartItems.sumOf { it.totalPrice }
        
        // Role Permission Check for Discount
        val role = _currentUser.value.role
        val maxAllowedPercent = when (role) {
            "Cashier" -> 5.0
            "Manager" -> 15.0
            else -> 100.0 // Admin / Owner unlimited
        }

        val parsedVal = state.discountInput.toDoubleOrNull() ?: 0.0
        var actualDiscountAmt = 0.0
        var actualDiscountPct = 0.0

        if (state.discountType == DiscountType.PERCENT) {
            if (parsedVal > maxAllowedPercent) {
                actualDiscountPct = maxAllowedPercent
                _posUiState.update { 
                    it.copy(errorMessage = "ক্যাশিয়ারের জন্য সর্বোচ্চ $maxAllowedPercent% ছাড় প্রযোজ্য।") 
                }
            } else {
                actualDiscountPct = parsedVal
            }
            actualDiscountAmt = (subtotal * actualDiscountPct) / 100.0
        } else {
            // Amount
            val equivPercent = if (subtotal > 0) (parsedVal / subtotal) * 100.0 else 0.0
            if (equivPercent > maxAllowedPercent) {
                actualDiscountPct = maxAllowedPercent
                actualDiscountAmt = (subtotal * maxAllowedPercent) / 100.0
                _posUiState.update { 
                    it.copy(errorMessage = "আপনার রোল অনুযায়ী সর্বোচ্চ $maxAllowedPercent% (৳${actualDiscountAmt.toInt()}) ছাড় প্রযোজ্য।") 
                }
            } else {
                actualDiscountAmt = parsedVal
                actualDiscountPct = equivPercent
            }
        }

        val taxAmt = if (state.isTaxEnabled) ((subtotal - actualDiscountAmt) * state.taxRatePercent) / 100.0 else 0.0
        val totalPayable = (subtotal - actualDiscountAmt + taxAmt).coerceAtLeast(0.0)

        // Calculate cash change
        val cashReceived = state.cashReceivedInput.toDoubleOrNull() ?: 0.0
        val change = (cashReceived - totalPayable).coerceAtLeast(0.0)

        _posUiState.update { 
            it.copy(
                subtotal = subtotal,
                discountAmount = actualDiscountAmt,
                discountPercent = actualDiscountPct,
                taxAmount = taxAmt,
                totalPayable = totalPayable,
                cashChange = change
            ) 
        }
    }

    fun onCashReceivedInputChanged(input: String) {
        _posUiState.update { it.copy(cashReceivedInput = input) }
        recalculateTotals()
    }

    fun onPaymentMethodSelected(method: PosPaymentMethod) {
        _posUiState.update { it.copy(paymentMethod = method) }
    }

    fun setMobileTxId(txId: String) {
        _posUiState.update { it.copy(mobileTxId = txId) }
    }

    fun setMixedPaymentAmounts(cash: String, mobile: String, due: String) {
        _posUiState.update { 
            it.copy(
                mixedCashAmount = cash,
                mixedMobileAmount = mobile,
                mixedDueAmount = due
            ) 
        }
    }

    // Customer Selection & Quick Add
    fun onCustomerSearchQueryChanged(query: String) {
        _posUiState.update { it.copy(customerSearchQuery = query) }
        viewModelScope.launch {
            if (query.isBlank()) {
                val allCust = repository.searchCustomers("")
                _posUiState.update { it.copy(customerSearchResults = allCust) }
            } else {
                val results = repository.searchCustomers(query)
                _posUiState.update { it.copy(customerSearchResults = results) }
            }
        }
    }

    fun selectCustomer(customer: CustomerEntity) {
        _posUiState.update { it.copy(selectedCustomer = customer, showCustomerDialog = false) }
    }

    fun openCustomerDialog() {
        onCustomerSearchQueryChanged("")
        _posUiState.update { it.copy(showCustomerDialog = true) }
    }

    fun closeCustomerDialog() {
        _posUiState.update { it.copy(showCustomerDialog = false) }
    }

    fun openNewCustomerDialog() {
        _posUiState.update { it.copy(showNewCustomerDialog = true, newCustomerName = "", newCustomerPhone = "") }
    }

    fun closeNewCustomerDialog() {
        _posUiState.update { it.copy(showNewCustomerDialog = false) }
    }

    fun updateNewCustomerFields(name: String, phone: String) {
        _posUiState.update { it.copy(newCustomerName = name, newCustomerPhone = phone) }
    }

    fun createAndSelectNewCustomer() {
        val state = _posUiState.value
        val name = state.newCustomerName.trim()
        val phone = state.newCustomerPhone.trim()

        if (name.isBlank() || phone.isBlank()) {
            _posUiState.update { it.copy(errorMessage = "কাস্টমারের নাম এবং মোবাইল নম্বর আবশ্যক।") }
            return
        }

        viewModelScope.launch {
            val newCust = CustomerEntity(
                customerId = "CUST-${System.currentTimeMillis().toString().takeLast(6)}",
                name = name,
                phone = phone,
                dueBalance = 0.0
            )
            repository.insertCustomer(newCust)
            _posUiState.update { 
                it.copy(
                    selectedCustomer = newCust,
                    showNewCustomerDialog = false,
                    showCustomerDialog = false
                ) 
            }
            _statusMessage.value = "নতুন কাস্টমার '$name' যুক্ত করা হয়েছে!"
        }
    }

    // Prescription Details Toggle
    fun togglePrescriptionDetails() {
        _posUiState.update { it.copy(showPrescriptionDetails = !it.showPrescriptionDetails) }
    }

    fun updatePrescriptionFields(doctor: String, notes: String) {
        _posUiState.update { it.copy(prescriptionDoctor = doctor, prescriptionNotes = notes) }
    }

    // Hold & Resume Bills
    fun holdCurrentBill() {
        val state = _posUiState.value
        if (state.cartItems.isEmpty()) {
            _posUiState.update { it.copy(errorMessage = "🛒 কার্ট খালি! Hold করার মতো কোনো ওষুধ নেই।") }
            return
        }

        viewModelScope.launch {
            val randNum = (100..999).random()
            val holdNumber = "HB-#$randNum"
            val holdId = "HOLD-${System.currentTimeMillis()}"

            // Simple serialization of items for hold bill state
            val summaryItemsStr = state.cartItems.joinToString(";") { 
                "${it.medicine.medicineId}:${it.quantity}:${it.unitSellingPrice}"
            }

            val holdBill = HoldBillEntity(
                holdId = holdId,
                holdNumber = holdNumber,
                customerName = state.selectedCustomer.name,
                customerPhone = state.selectedCustomer.phone,
                cartItemsJson = summaryItemsStr,
                discountAmount = state.discountAmount,
                discountPercent = state.discountPercent,
                paymentMethod = state.paymentMethod.name
            )

            repository.insertHoldBill(holdBill)
            clearCart()
            _statusMessage.value = "⏸️ সেল Hold করে রাখা হয়েছে ($holdNumber)"
        }
    }

    fun openHoldBillsDialog() {
        _posUiState.update { it.copy(showHoldBillsDialog = true) }
    }

    fun closeHoldBillsDialog() {
        _posUiState.update { it.copy(showHoldBillsDialog = false) }
    }

    fun resumeHeldBill(holdBill: HoldBillEntity) {
        viewModelScope.launch {
            // Parse serialized items and restore cart
            val restoredItems = mutableListOf<CartItem>()
            val rawPairs = holdBill.cartItemsJson.split(";")
            for (pair in rawPairs) {
                val parts = pair.split(":")
                if (parts.size >= 2) {
                    val medId = parts[0]
                    val qty = parts[1].toIntOrNull() ?: 1
                    val med = repository.getMedicineById(medId)
                    if (med != null) {
                        val validBatches = repository.getValidBatchesForMedicineFEFO(medId)
                        var needed = qty
                        val allocations = mutableListOf<BatchAllocation>()
                        for (batch in validBatches) {
                            if (needed <= 0) break
                            val takeQty = min(needed, batch.stockQuantity)
                            allocations.add(
                                BatchAllocation(
                                    batchId = batch.batchId,
                                    batchNumber = batch.batchNumber,
                                    expiryDate = batch.expiryDate,
                                    quantity = takeQty,
                                    purchaseCost = batch.purchaseCost
                                )
                            )
                            needed -= takeQty
                        }
                        restoredItems.add(
                            CartItem(
                                medicine = med,
                                quantity = qty,
                                batchAllocations = allocations,
                                unitSellingPrice = med.sellingPrice
                            )
                        )
                    }
                }
            }

            repository.deleteHoldBill(holdBill.holdId)

            _posUiState.update { 
                it.copy(
                    cartItems = restoredItems,
                    discountInput = holdBill.discountAmount.toString(),
                    showHoldBillsDialog = false
                ) 
            }
            recalculateTotals()
            _statusMessage.value = "▶️ Hold সেল (${holdBill.holdNumber}) পুনঃরায় চালু করা হয়েছে!"
        }
    }

    // Payment Modal Controls
    fun openPaymentModal() {
        val state = _posUiState.value
        if (state.cartItems.isEmpty()) {
            _posUiState.update { it.copy(errorMessage = "🛒 কার্ট খালি! পেমেন্ট প্রক্রিয়াকরণ করা সম্ভব নয়।") }
            return
        }
        _posUiState.update { 
            it.copy(
                showPaymentModal = true,
                cashReceivedInput = it.totalPayable.toInt().toString()
            ) 
        }
        recalculateTotals()
    }

    fun closePaymentModal() {
        _posUiState.update { it.copy(showPaymentModal = false) }
    }

    // Atomic Complete Sale
    fun completeSale() {
        val state = _posUiState.value
        if (state.isProcessingSale) return // Double click prevention!

        if (state.cartItems.isEmpty()) {
            _posUiState.update { it.copy(errorMessage = "🛒 কার্ট খালি! বিক্রি সম্পন্ন করা যাবে না।") }
            return
        }

        // Validate Due Sale requires Customer Selection
        val isDuePayment = state.paymentMethod == PosPaymentMethod.DUE || 
            (state.paymentMethod == PosPaymentMethod.MIXED && (state.mixedDueAmount.toDoubleOrNull() ?: 0.0) > 0)
        
        if (isDuePayment && (state.selectedCustomer.customerId == "CUST-WALKIN" || state.selectedCustomer.name == "Walk-in Customer")) {
            _posUiState.update { 
                it.copy(
                    errorMessage = "⚠️ বাকি বিক্রির জন্য একজন কাস্টমার নির্বাচন করুন।",
                    showCustomerDialog = true
                ) 
            }
            return
        }

        _posUiState.update { it.copy(isProcessingSale = true) }

        viewModelScope.launch {
            val invoiceId = state.invoiceNumber
            val idempotencyKey = "IDEM-$invoiceId-${state.cartItems.size}-${state.totalPayable.toInt()}"
            val now = System.currentTimeMillis()

            // Calculate profit per item batch
            var totalProfit = 0.0
            val saleItems = mutableListOf<SaleItemEntity>()

            for (cartItem in state.cartItems) {
                for (alloc in cartItem.batchAllocations) {
                    val itemTotal = (cartItem.unitSellingPrice * alloc.quantity)
                    val itemCostTotal = (alloc.purchaseCost * alloc.quantity)
                    val batchProfit = itemTotal - itemCostTotal
                    totalProfit += batchProfit

                    saleItems.add(
                        SaleItemEntity(
                            itemId = "ITEM-${System.currentTimeMillis()}-${(100..999).random()}",
                            invoiceId = invoiceId,
                            medicineId = cartItem.medicine.medicineId,
                            medicineName = cartItem.medicine.name,
                            batchId = alloc.batchId,
                            batchNumber = alloc.batchNumber,
                            expiryDate = alloc.expiryDate,
                            quantity = alloc.quantity,
                            unitSellingPrice = cartItem.unitSellingPrice,
                            unitCost = alloc.purchaseCost,
                            discount = cartItem.discount,
                            tax = cartItem.tax,
                            total = itemTotal
                        )
                    )
                }
            }

            val dueAmt = if (state.paymentMethod == PosPaymentMethod.DUE) state.totalPayable 
                         else if (state.paymentMethod == PosPaymentMethod.MIXED) (state.mixedDueAmount.toDoubleOrNull() ?: 0.0)
                         else 0.0

            val paidAmt = (state.totalPayable - dueAmt).coerceAtLeast(0.0)

            val invoice = InvoiceEntity(
                invoiceId = invoiceId,
                clientId = clientId,
                cashierId = currentUser.value.userId,
                cashierName = state.cashierName,
                shift = state.currentShift,
                customerId = state.selectedCustomer.customerId,
                customerName = state.selectedCustomer.name,
                customerPhone = state.selectedCustomer.phone,
                subtotal = state.subtotal,
                discountAmount = state.discountAmount,
                discountPercent = state.discountPercent,
                taxAmount = state.taxAmount,
                totalPayable = state.totalPayable,
                paymentMethod = state.paymentMethod.name,
                paidAmount = paidAmt,
                dueAmount = dueAmt,
                changeAmount = state.cashChange,
                profit = totalProfit,
                timestamp = now,
                isOffline = !isOnline.value,
                syncStatus = if (isOnline.value) "SYNCED" else "PENDING",
                idempotencyKey = idempotencyKey,
                prescriptionDoctor = state.prescriptionDoctor,
                prescriptionNotes = state.prescriptionNotes
            )

            val result = repository.executeAtomicSale(invoice, saleItems)

            if (result.first) {
                val completedDetails = InvoiceWithDetails(invoice, saleItems)
                _posUiState.update { 
                    it.copy(
                        isProcessingSale = false,
                        showPaymentModal = false,
                        showCompletedSaleDialog = true,
                        lastCompletedInvoice = completedDetails
                    ) 
                }
                _statusMessage.value = "✅ বিক্রি সম্পন্ন হয়েছে! (Invoice: $invoiceId)"
            } else {
                _posUiState.update { 
                    it.copy(
                        isProcessingSale = false,
                        errorMessage = "⚠️ বিক্রি সম্পন্ন করা যাচ্ছে না। আবার চেষ্টা করুন।"
                    ) 
                }
            }
        }
    }

    fun startNewSale() {
        clearCart()
        _posUiState.update { 
            it.copy(
                invoiceNumber = generateInvoiceNumber(),
                showCompletedSaleDialog = false,
                lastCompletedInvoice = null,
                selectedCustomer = CustomerEntity("CUST-WALKIN", "Walk-in Customer", "01700000000")
            ) 
        }
    }

    fun setPrinterFormat(format: PrinterFormat) {
        _posUiState.update { it.copy(printerFormat = format) }
    }

    fun openPrintPreview() {
        _posUiState.update { it.copy(showPrintPreviewDialog = true) }
    }

    fun closePrintPreview() {
        _posUiState.update { it.copy(showPrintPreviewDialog = false) }
    }

    fun clearErrorMessage() {
        _posUiState.update { it.copy(errorMessage = null) }
    }

    fun clearBarcodeAlert() {
        _posUiState.update { it.copy(barcodeNotFoundAlert = null) }
    }

    // ================= INVENTORY & MEDICINE MASTER FUNCTIONS =================

    fun onInventorySearchQueryChanged(query: String) {
        _inventoryUiState.update { it.copy(searchQuery = query) }
    }

    fun onInventoryCompanyFilterChanged(company: String) {
        _inventoryUiState.update { it.copy(companyFilter = company) }
    }

    fun onInventoryCategoryFilterChanged(category: String) {
        _inventoryUiState.update { it.copy(categoryFilter = category) }
    }

    fun onInventoryStockStatusFilterChanged(status: String) {
        _inventoryUiState.update { it.copy(stockStatusFilter = status) }
    }

    fun openAddMedicineModal(editingMed: MedicineEntity? = null) {
        _inventoryUiState.update { 
            it.copy(
                showAddMedicineModal = true,
                editingMedicine = editingMed,
                duplicateWarningMedicine = null,
                pendingMedicineToSave = null
            ) 
        }
    }

    fun closeAddMedicineModal() {
        _inventoryUiState.update { 
            it.copy(
                showAddMedicineModal = false,
                editingMedicine = null,
                duplicateWarningMedicine = null,
                pendingMedicineToSave = null
            ) 
        }
    }

    fun generateInternalBarcode(): String {
        return "INT-${System.currentTimeMillis().toString().takeLast(6)}-${(10..99).random()}"
    }

    fun saveMedicineMaster(medicine: MedicineEntity, forceSave: Boolean = false) {
        viewModelScope.launch {
            if (!forceSave && _inventoryUiState.value.editingMedicine == null) {
                // Check duplicate barcode
                if (medicine.barcode.isNotBlank()) {
                    val existingByBarcode = repository.getMedicineByBarcode(medicine.barcode)
                    if (existingByBarcode != null && existingByBarcode.medicineId != medicine.medicineId) {
                        _statusMessage.value = "⚠️ বারকোড '${medicine.barcode}' অন্য একটি ওষুধে ব্যবহৃত হয়েছে।"
                        return@launch
                    }
                }
                // Check duplicate name + company + strength
                val dup = repository.checkDuplicateMedicine(medicine.name, medicine.companyName, medicine.strength)
                if (dup != null && dup.medicineId != medicine.medicineId) {
                    _inventoryUiState.update { 
                        it.copy(
                            duplicateWarningMedicine = dup,
                            pendingMedicineToSave = medicine
                        ) 
                    }
                    return@launch
                }
            }

            repository.insertMedicine(medicine)

            // If new medicine with default price and no batch, create initial batch if unitCost > 0
            val existingBatches = repository.getAllBatchesForMedicine(medicine.medicineId)
            if (existingBatches.isEmpty() && medicine.unitCost > 0) {
                val batchId = "BATCH-${medicine.medicineId}-01"
                repository.insertBatch(
                    MedicineBatchEntity(
                        batchId = batchId,
                        medicineId = medicine.medicineId,
                        batchNumber = "INIT-${System.currentTimeMillis().toString().takeLast(4)}",
                        expiryDate = "12/2028",
                        expiryMillis = System.currentTimeMillis() + 800L * 86400000L,
                        stockQuantity = medicine.minimumStock,
                        purchaseCost = medicine.unitCost,
                        salePrice = medicine.sellingPrice,
                        availableQuantity = medicine.minimumStock
                    )
                )
            }

            _inventoryUiState.update { 
                it.copy(
                    showAddMedicineModal = false,
                    editingMedicine = null,
                    duplicateWarningMedicine = null,
                    pendingMedicineToSave = null
                ) 
            }
            _statusMessage.value = "✅ ওষুধ '${medicine.name}' সফলভাবে সংরক্ষিত হয়েছে!"
        }
    }

    fun deactivateMedicine(medicineId: String) {
        viewModelScope.launch {
            repository.setMedicineActive(medicineId, false, currentUser.value.userId)
            _statusMessage.value = "ওষুধ নিষ্ক্রিয় করা হয়েছে।"
        }
    }

    fun openAddStockModal(medicine: MedicineEntity) {
        _inventoryUiState.update { 
            it.copy(
                showAddStockModal = true,
                selectedMedicineForStock = medicine
            ) 
        }
    }

    fun closeAddStockModal() {
        _inventoryUiState.update { 
            it.copy(
                showAddStockModal = false,
                selectedMedicineForStock = null
            ) 
        }
    }

    fun addBatchStock(
        medicineId: String,
        batchNumber: String,
        expiryDate: String,
        expiryMillis: Long,
        purchasePrice: Double,
        salePrice: Double,
        qty: Int,
        isOpeningStock: Boolean = false
    ) {
        if (qty <= 0) {
            _statusMessage.value = "⚠️ স্টকের পরিমাণ অবশ্যই ১ বা তার বেশি হতে হবে।"
            return
        }
        viewModelScope.launch {
            val batchId = "BATCH-${medicineId}-${batchNumber.replace(" ", "")}"
            val batch = MedicineBatchEntity(
                batchId = batchId,
                medicineId = medicineId,
                batchNumber = batchNumber,
                expiryDate = expiryDate,
                expiryMillis = expiryMillis,
                stockQuantity = qty,
                purchaseCost = purchasePrice,
                salePrice = salePrice,
                availableQuantity = qty
            )

            val movementType = if (isOpeningStock) "OPENING_STOCK" else "PURCHASE"
            val reason = if (isOpeningStock) "ওপেনিং স্টক এন্ট্রি" else "নতুন স্টক ক্রয় / যোগ"

            repository.addStockBatch(
                batch = batch,
                movementType = movementType,
                reason = reason,
                userId = currentUser.value.userId,
                userName = currentUser.value.name
            )

            closeAddStockModal()
            _statusMessage.value = "📦 ব্যাচ '$batchNumber' এ $qty টি স্টক সফলভাবে যোগ হয়েছে!"
        }
    }

    fun openStockAdjustmentModal(medicine: MedicineEntity) {
        viewModelScope.launch {
            val batches = repository.getAllBatchesForMedicine(medicine.medicineId)
            _inventoryUiState.update { 
                it.copy(
                    showStockAdjustmentModal = true,
                    selectedMedicineForAdjustment = medicine,
                    medicineBatchesForAdjustment = batches,
                    selectedBatchForAdjustment = batches.firstOrNull()
                ) 
            }
        }
    }

    fun selectBatchForAdjustment(batch: MedicineBatchEntity) {
        _inventoryUiState.update { it.copy(selectedBatchForAdjustment = batch) }
    }

    fun closeStockAdjustmentModal() {
        _inventoryUiState.update { 
            it.copy(
                showStockAdjustmentModal = false,
                selectedMedicineForAdjustment = null,
                selectedBatchForAdjustment = null,
                medicineBatchesForAdjustment = emptyList()
            ) 
        }
    }

    fun submitStockAdjustment(
        medicineId: String,
        batchId: String,
        newStockQty: Int,
        reason: String
    ) {
        viewModelScope.launch {
            val success = repository.adjustStock(
                medicineId = medicineId,
                batchId = batchId,
                newStockQty = newStockQty,
                reason = reason,
                userId = currentUser.value.userId,
                userName = currentUser.value.name
            )
            if (success) {
                closeStockAdjustmentModal()
                _statusMessage.value = "✅ স্টক ঠিক করা হয়েছে! (নতুন স্টক: $newStockQty)"
            } else {
                _statusMessage.value = "⚠️ স্টক সমন্বয় ব্যর্থ হয়েছে।"
            }
        }
    }

    fun openMedicineDetailsModal(medicine: MedicineEntity) {
        viewModelScope.launch {
            val batches = repository.getAllBatchesForMedicine(medicine.medicineId)
            repository.getMovementsForMedicine(medicine.medicineId).collect { movements ->
                _inventoryUiState.update { 
                    it.copy(
                        showMedicineDetailsModal = true,
                        selectedMedicineForDetails = medicine,
                        selectedMedicineBatches = batches,
                        selectedMedicineMovements = movements
                    ) 
                }
            }
        }
    }

    fun closeMedicineDetailsModal() {
        _inventoryUiState.update { 
            it.copy(
                showMedicineDetailsModal = false,
                selectedMedicineForDetails = null,
                selectedMedicineBatches = emptyList(),
                selectedMedicineMovements = emptyList()
            ) 
        }
    }

    fun openExcelImportModal() {
        _inventoryUiState.update { 
            it.copy(
                showExcelImportModal = true,
                excelImportStep = 1,
                excelRawInput = "",
                excelPreview = null,
                isImportingExcel = false
            ) 
        }
    }

    fun closeExcelImportModal() {
        _inventoryUiState.update { 
            it.copy(
                showExcelImportModal = false,
                excelImportStep = 1,
                excelRawInput = "",
                excelPreview = null,
                isImportingExcel = false
            ) 
        }
    }

    fun onExcelRawInputChanged(input: String) {
        _inventoryUiState.update { it.copy(excelRawInput = input) }
    }

    fun parseExcelInput() {
        val raw = _inventoryUiState.value.excelRawInput
        if (raw.isBlank()) {
            _statusMessage.value = "⚠️ Excel / CSV ডেটা টেক্সট ফিল্ডে পেস্ট করুন।"
            return
        }

        viewModelScope.launch {
            val preview = com.example.util.ExcelImportService.parseAndValidateExcel(raw, repository)
            _inventoryUiState.update { 
                it.copy(
                    excelPreview = preview,
                    excelImportStep = 2
                ) 
            }
        }
    }

    fun executeExcelImport() {
        val preview = _inventoryUiState.value.excelPreview ?: return
        if (preview.parsedMedicines.isEmpty()) return

        _inventoryUiState.update { 
            it.copy(
                isImportingExcel = true,
                excelImportStep = 3,
                excelImportProgressCount = 0,
                excelImportTotalCount = preview.parsedMedicines.size
            ) 
        }

        viewModelScope.launch {
            com.example.util.ExcelImportService.executeBatchImport(
                preview = preview,
                repository = repository,
                onProgress = { processed, total ->
                    _inventoryUiState.update { 
                        it.copy(
                            excelImportProgressCount = processed,
                            excelImportTotalCount = total
                        ) 
                    }
                }
            )
            _inventoryUiState.update { 
                it.copy(
                    isImportingExcel = false,
                    excelImportStep = 4
                ) 
            }
            _statusMessage.value = "✅ ${preview.parsedMedicines.size} টি ওষুধ সফলভাবে Excel থেকে ইম্পোর্ট করা হয়েছে!"
        }
    }

    fun setExpiryFilterDays(days: Int) {
        _inventoryUiState.update { it.copy(expiryFilterDays = days) }
    }

    // ==========================================
    // STEP 4: SUPPLIER MANAGEMENT ACTIONS
    // ==========================================

    fun onSupplierSearchQueryChanged(query: String) {
        viewModelScope.launch {
            _supplierUiState.update { state ->
                val allSuppliers = repository.getAllSuppliersDirect()
                val filtered = if (query.isBlank()) allSuppliers else {
                    allSuppliers.filter {
                        it.supplierName.contains(query, ignoreCase = true) ||
                        it.companyName.contains(query, ignoreCase = true) ||
                        it.phone.contains(query)
                    }
                }
                state.copy(searchQuery = query, suppliers = filtered)
            }
        }
    }

    fun selectSupplier(supplier: SupplierEntity) {
        _supplierUiState.update { it.copy(selectedSupplier = supplier) }
        loadSupplierDetails(supplier.supplierId)
    }

    private fun loadSupplierDetails(supplierId: String) {
        viewModelScope.launch {
            repository.getInvoicesForSupplier(supplierId).collect { purchases ->
                _supplierUiState.update { it.copy(supplierPurchases = purchases) }
            }
        }
        viewModelScope.launch {
            repository.getLedgerForSupplier(supplierId).collect { ledger ->
                _supplierUiState.update { it.copy(supplierLedger = ledger) }
            }
        }
        viewModelScope.launch {
            repository.getReturnsForSupplier(supplierId).collect { returns ->
                _supplierUiState.update { it.copy(supplierReturns = returns) }
            }
        }
    }

    fun onSupplierProfileTabChanged(tab: String) {
        _supplierUiState.update { it.copy(profileTab = tab) }
    }

    fun showAddSupplierModal(show: Boolean, supplierToEdit: SupplierEntity? = null) {
        _supplierUiState.update {
            it.copy(showAddSupplierModal = show, editingSupplier = supplierToEdit)
        }
    }

    fun saveSupplier(
        name: String,
        companyName: String,
        contactPerson: String,
        phone: String,
        altPhone: String,
        email: String,
        address: String,
        openingBalance: Double,
        balanceType: String,
        creditLimit: Double,
        paymentTerms: String,
        notes: String
    ) {
        if (name.isBlank()) {
            _supplierUiState.update { it.copy(statusMessage = "❌ সরবরাহকারীর নাম দেওয়া বাধ্যতামূলক!") }
            return
        }

        val existing = _supplierUiState.value.editingSupplier
        val supplierId = existing?.supplierId ?: "SUP-${System.currentTimeMillis()}-${(100..999).random()}"

        val supplier = SupplierEntity(
            supplierId = supplierId,
            supplierName = name,
            companyName = companyName,
            contactPerson = contactPerson,
            phone = phone,
            alternativePhone = altPhone,
            email = email,
            address = address,
            openingBalance = openingBalance,
            balanceType = balanceType,
            creditLimit = creditLimit,
            paymentTerms = paymentTerms,
            notes = notes,
            currentPayable = existing?.currentPayable ?: if (balanceType == "PAYABLE") openingBalance else -openingBalance
        )

        viewModelScope.launch {
            repository.createOrUpdateSupplier(
                supplier = supplier,
                userId = _currentUser.value.userId,
                userName = _currentUser.value.name
            )
            _supplierUiState.update {
                it.copy(
                    showAddSupplierModal = false,
                    editingSupplier = null,
                    selectedSupplier = supplier,
                    statusMessage = "✅ সরবরাহকারী তথ্য সফলভাবে সংরক্ষিত হয়েছে!"
                )
            }
            loadSupplierDetails(supplierId)
        }
    }

    fun showSupplierPaymentModal(show: Boolean, isAdvance: Boolean = false) {
        _supplierUiState.update {
            it.copy(
                showPaymentModal = show,
                isAdvancePayment = isAdvance,
                paymentAmount = "",
                paymentRef = "",
                paymentNotes = ""
            )
        }
    }

    fun updatePaymentAmountInput(amount: String) {
        _supplierUiState.update { it.copy(paymentAmount = amount) }
    }

    fun updatePaymentMethodInput(method: String) {
        _supplierUiState.update { it.copy(paymentMethod = method) }
    }

    fun updatePaymentRefInput(ref: String) {
        _supplierUiState.update { it.copy(paymentRef = ref) }
    }

    fun updatePaymentNotesInput(notes: String) {
        _supplierUiState.update { it.copy(paymentNotes = notes) }
    }

    fun recordSupplierPayment() {
        val state = _supplierUiState.value
        val supplier = state.selectedSupplier ?: return
        val amount = state.paymentAmount.toDoubleOrNull() ?: 0.0

        if (amount <= 0) {
            _supplierUiState.update { it.copy(statusMessage = "❌ টাকার পরিমাণ সঠিক নয়!") }
            return
        }

        viewModelScope.launch {
            val result = repository.recordSupplierPayment(
                supplierId = supplier.supplierId,
                amount = amount,
                paymentMethod = state.paymentMethod,
                referenceNo = state.paymentRef,
                notes = state.paymentNotes,
                isAdvance = state.isAdvancePayment,
                userId = _currentUser.value.userId,
                userName = _currentUser.value.name
            )

            if (result.first) {
                val updatedSupplier = repository.getSupplierById(supplier.supplierId)
                _supplierUiState.update {
                    it.copy(
                        showPaymentModal = false,
                        selectedSupplier = updatedSupplier ?: supplier,
                        statusMessage = "✅ " + result.second
                    )
                }
                loadSupplierDetails(supplier.supplierId)
            } else {
                _supplierUiState.update { it.copy(statusMessage = "❌ " + result.second) }
            }
        }
    }

    // ==========================================
    // STEP 4: PURCHASE ENTRY ACTIONS
    // ==========================================

    fun onPurchaseSupplierSelected(supplier: SupplierEntity) {
        _purchaseUiState.update { it.copy(selectedSupplier = supplier) }
    }

    fun onPurchaseMedicineSearch(query: String) {
        _purchaseUiState.update { it.copy(medicineSearchQuery = query) }
        viewModelScope.launch {
            val medicines = repository.searchMedicines(query)
            _purchaseUiState.update { it.copy(searchedMedicines = medicines) }
        }
    }

    fun addMedicineToPurchaseCart(medicine: MedicineEntity) {
        _purchaseUiState.update { state ->
            val existingIndex = state.cartItems.indexOfFirst { it.medicine.medicineId == medicine.medicineId }
            if (existingIndex >= 0) {
                val existing = state.cartItems[existingIndex]
                val updated = existing.copy(purchasedQty = existing.purchasedQty + 10)
                val newList = state.cartItems.toMutableList().apply { set(existingIndex, updated) }
                state.copy(cartItems = newList, medicineSearchQuery = "", searchedMedicines = emptyList())
            } else {
                val newItem = PurchaseCartItem(
                    medicine = medicine,
                    batchNumber = "BATCH-${medicine.medicineId.takeLast(4)}-01",
                    purchasePrice = medicine.unitCost,
                    salePrice = medicine.sellingPrice
                )
                state.copy(cartItems = state.cartItems + newItem, medicineSearchQuery = "", searchedMedicines = emptyList())
            }
        }
    }

    fun updatePurchaseCartItem(
        index: Int,
        batchNumber: String,
        manufacturingDate: String,
        expiryDate: String,
        purchasedQty: Int,
        freeQty: Int,
        purchasePrice: Double,
        salePrice: Double,
        itemDiscount: Double = 0.0
    ) {
        _purchaseUiState.update { state ->
            if (index in state.cartItems.indices) {
                val existing = state.cartItems[index]
                val updated = existing.copy(
                    batchNumber = batchNumber,
                    manufacturingDate = manufacturingDate,
                    expiryDate = expiryDate,
                    purchasedQty = purchasedQty,
                    freeQty = freeQty,
                    purchasePrice = purchasePrice,
                    salePrice = salePrice,
                    itemDiscount = itemDiscount
                )
                val newList = state.cartItems.toMutableList().apply { set(index, updated) }
                state.copy(cartItems = newList)
            } else state
        }
    }

    fun removePurchaseCartItem(index: Int) {
        _purchaseUiState.update { state ->
            if (index in state.cartItems.indices) {
                val newList = state.cartItems.toMutableList().apply { removeAt(index) }
                state.copy(cartItems = newList)
            } else state
        }
    }

    fun updatePurchaseSummary(
        invoiceDiscount: Double,
        isDiscountPercent: Boolean,
        taxRatePercent: Double,
        roundOff: Double,
        paidAmount: Double,
        paymentMethod: String,
        referenceNo: String,
        notes: String
    ) {
        _purchaseUiState.update {
            it.copy(
                invoiceDiscount = invoiceDiscount,
                isDiscountPercent = isDiscountPercent,
                taxRatePercent = taxRatePercent,
                roundOff = roundOff,
                paidAmount = paidAmount,
                paymentMethod = paymentMethod,
                referenceNo = referenceNo,
                notes = notes
            )
        }
    }

    fun confirmPurchase() {
        val state = _purchaseUiState.value
        val supplier = state.selectedSupplier

        if (state.isSaving) return

        if (supplier == null) {
            _purchaseUiState.update { it.copy(validationWarning = "⚠️ দয়া করে একজন সরবরাহকারী নির্বাচন করুন!") }
            return
        }

        if (state.cartItems.isEmpty()) {
            _purchaseUiState.update { it.copy(validationWarning = "⚠️ ক্রয়ের তালিকায় অন্তত একটি ওষুধ যোগ করুন!") }
            return
        }

        // Validate items
        for (item in state.cartItems) {
            if (item.batchNumber.isBlank()) {
                _purchaseUiState.update { it.copy(validationWarning = "⚠️ ওষুধ '${item.medicine.name}' এর ব্যাচ নম্বর খালি থাকা যাবে না!") }
                return
            }
            if (item.purchasedQty <= 0) {
                _purchaseUiState.update { it.copy(validationWarning = "⚠️ ওষুধ '${item.medicine.name}' এর ক্রয় সংখ্যা অবশ্যই ০-এর চেয়ে বেশি হতে হবে!") }
                return
            }
            if (item.expiryMillis <= System.currentTimeMillis()) {
                _purchaseUiState.update { it.copy(validationWarning = "⚠️ ওষুধ '${item.medicine.name}' এর মেয়ারাদ উত্তীর্ণ (Expired)! মেয়ারাদ উত্তীর্ণ ওষুধ ক্রয় করা সম্ভব নয়।") }
                return
            }
        }

        _purchaseUiState.update { it.copy(isSaving = true, validationWarning = null) }

        viewModelScope.launch {
            val invoiceId = "PUR-INV-${System.currentTimeMillis()}-${(100..999).random()}"
            val pNo = state.purchaseInvoiceNo.ifBlank { "PUR-${(10000..99999).random()}" }

            val pItems = state.cartItems.map { item ->
                PurchaseItemEntity(
                    itemId = "PITEM-${System.currentTimeMillis()}-${(1000..9999).random()}",
                    invoiceId = invoiceId,
                    medicineId = item.medicine.medicineId,
                    medicineName = item.medicine.name,
                    genericName = item.medicine.genericName,
                    batchId = "BATCH-${item.medicine.medicineId}-${item.batchNumber.replace(" ", "-")}",
                    batchNumber = item.batchNumber,
                    manufacturingDate = item.manufacturingDate,
                    expiryDate = item.expiryDate,
                    expiryMillis = item.expiryMillis,
                    purchasedQty = item.purchasedQty,
                    freeQty = item.freeQty,
                    totalReceivedQty = item.totalReceivedQty,
                    purchasePrice = item.purchasePrice,
                    salePrice = item.salePrice,
                    totalAmount = item.totalAmount
                )
            }

            val paymentStatus = when {
                state.paidAmount >= state.netTotal -> "PAID"
                state.paidAmount > 0 -> "PARTIAL"
                else -> "DUE"
            }

            val invoice = PurchaseInvoiceEntity(
                invoiceId = invoiceId,
                purchaseNo = pNo,
                supplierId = supplier.supplierId,
                supplierName = supplier.supplierName,
                purchaseDate = state.purchaseDate,
                dueDate = state.dueDate,
                referenceNo = state.referenceNo,
                subTotal = state.subTotal,
                invoiceDiscount = state.calculatedInvoiceDiscount,
                taxAmount = state.calculatedTax,
                roundOff = state.roundOff,
                netTotal = state.netTotal,
                paidAmount = state.paidAmount,
                dueAmount = state.dueAmount,
                paymentStatus = paymentStatus,
                paymentMethod = state.paymentMethod,
                notes = state.notes,
                createdBy = _currentUser.value.userId,
                status = "CONFIRMED"
            )

            val result = repository.executeAtomicPurchase(
                invoice = invoice,
                items = pItems,
                userId = _currentUser.value.userId,
                userName = _currentUser.value.name
            )

            _purchaseUiState.update {
                it.copy(
                    isSaving = false,
                    purchaseSuccessMessage = if (result.first) result.second else null,
                    validationWarning = if (!result.first) result.second else null,
                    cartItems = if (result.first) emptyList() else it.cartItems,
                    purchaseInvoiceNo = "PUR-${(10000..99999).random()}",
                    paidAmount = 0.0,
                    notes = ""
                )
            }
        }
    }

    // ==========================================
    // STEP 4: PURCHASE HISTORY & RETURN ACTIONS
    // ==========================================

    fun onPurchaseHistorySearch(query: String) {
        _purchaseHistoryUiState.update { state ->
            viewModelScope.launch {
                val allInvoices = repository.getAllPurchaseInvoices().firstOrNull() ?: emptyList()
                val filtered = filterInvoices(allInvoices, query, state.supplierFilter, state.paymentStatusFilter)
                _purchaseHistoryUiState.update { it.copy(searchQuery = query, invoices = filtered) }
            }
            state.copy(searchQuery = query)
        }
    }

    fun onPurchaseHistoryFilterChanged(supplierFilter: String, statusFilter: String) {
        viewModelScope.launch {
            val allInvoices = repository.getAllPurchaseInvoices().firstOrNull() ?: emptyList()
            val filtered = filterInvoices(allInvoices, _purchaseHistoryUiState.value.searchQuery, supplierFilter, statusFilter)
            _purchaseHistoryUiState.update {
                it.copy(supplierFilter = supplierFilter, paymentStatusFilter = statusFilter, invoices = filtered)
            }
        }
    }

    private fun filterInvoices(
        invoices: List<PurchaseInvoiceEntity>,
        query: String,
        supplierFilter: String,
        statusFilter: String
    ): List<PurchaseInvoiceEntity> {
        return invoices.filter { inv ->
            val matchesQuery = query.isBlank() || inv.purchaseNo.contains(query, ignoreCase = true) || inv.supplierName.contains(query, ignoreCase = true) || inv.referenceNo.contains(query, ignoreCase = true)
            val matchesSupplier = supplierFilter == "ALL" || inv.supplierId == supplierFilter
            val matchesStatus = statusFilter == "ALL" || inv.paymentStatus == statusFilter
            matchesQuery && matchesSupplier && matchesStatus
        }
    }

    fun viewPurchaseInvoiceDetail(invoice: PurchaseInvoiceEntity) {
        viewModelScope.launch {
            val items = repository.getItemsForPurchaseInvoice(invoice.invoiceId)
            val returns = repository.getReturnsForInvoice(invoice.invoiceId)
            _purchaseHistoryUiState.update {
                it.copy(
                    selectedInvoice = invoice,
                    selectedInvoiceItems = items,
                    selectedInvoiceReturns = returns,
                    showDetailModal = true
                )
            }
        }
    }

    fun closePurchaseDetailModal() {
        _purchaseHistoryUiState.update { it.copy(showDetailModal = false, showPrintPreviewModal = false) }
    }

    fun showPurchasePrintPreview(show: Boolean) {
        _purchaseHistoryUiState.update { it.copy(showPrintPreviewModal = show) }
    }

    fun cancelPurchaseInvoice(invoiceId: String, reason: String) {
        if (_currentUser.value.role.equals("Cashier", ignoreCase = true)) {
            _statusMessage.value = "❌ ক্যাশিয়ার কর্তৃক ক্রয় চালান বাতিল করা অনুমোদিত নয়! অ্যাডমিন বা ম্যানেজার অনুমতি প্রয়োজন।"
            return
        }
        viewModelScope.launch {
            val result = repository.cancelPurchaseInvoice(
                invoiceId = invoiceId,
                reason = reason,
                userId = _currentUser.value.userId,
                userName = _currentUser.value.name
            )
            if (result.first) {
                _statusMessage.value = "✅ " + result.second
                _purchaseHistoryUiState.update { it.copy(showDetailModal = false) }
            } else {
                _statusMessage.value = "❌ " + result.second
            }
        }
    }

    // ==========================================
    // STEP 4: PURCHASE RETURN ACTIONS
    // ==========================================

    fun selectInvoiceForReturn(invoice: PurchaseInvoiceEntity) {
        viewModelScope.launch {
            val items = repository.getItemsForPurchaseInvoice(invoice.invoiceId)
            val prevReturns = repository.getReturnItemsForInvoice(invoice.invoiceId)
            _purchaseReturnUiState.update {
                it.copy(
                    selectedPurchaseInvoice = invoice,
                    invoiceItems = items,
                    previousReturns = prevReturns,
                    returnItemQtys = emptyMap(),
                    returnReasons = emptyMap(),
                    errorMessage = null,
                    successMessage = null
                )
            }
        }
    }

    fun updateReturnQty(medicineId: String, batchNumber: String, qty: Int) {
        val key = "${medicineId}_$batchNumber"
        _purchaseReturnUiState.update { state ->
            val newMap = state.returnItemQtys.toMutableMap()
            if (qty > 0) newMap[key] = qty else newMap.remove(key)
            state.copy(returnItemQtys = newMap)
        }
    }

    fun updateReturnQtyForItem(medicineId: String, batchNumber: String, qty: Int) = updateReturnQty(medicineId, batchNumber, qty)

    fun updateReturnReason(medicineId: String, batchNumber: String, reason: String) {
        val key = "${medicineId}_$batchNumber"
        _purchaseReturnUiState.update { state ->
            val newMap = state.returnReasons.toMutableMap()
            newMap[key] = reason
            state.copy(returnReasons = newMap)
        }
    }

    fun updateReturnReasonForItem(medicineId: String, batchNumber: String, reason: String) = updateReturnReason(medicineId, batchNumber, reason)

    fun updateReturnNotes(notes: String) {
        _purchaseReturnUiState.update { it.copy(notes = notes) }
    }

    fun confirmPurchaseReturn() {
        val state = _purchaseReturnUiState.value
        val invoice = state.selectedPurchaseInvoice

        if (state.isSaving) return

        if (invoice == null) {
            _purchaseReturnUiState.update { it.copy(errorMessage = "⚠️ দয়া করে ফেরত প্রদানের জন্য একটি ইনভয়েস নির্বাচন করুন!") }
            return
        }

        val returnItemsToCreate = mutableListOf<PurchaseReturnItemEntity>()
        var totalReturnAmount = 0.0

        for (item in state.invoiceItems) {
            val key = "${item.medicineId}_${item.batchNumber}"
            val rQty = state.returnItemQtys[key] ?: 0
            if (rQty > 0) {
                val reason = state.returnReasons[key] ?: "মেয়াদোত্তীর্ণ / ড্যামেজ"
                val itemReturnAmount = rQty * item.purchasePrice
                totalReturnAmount += itemReturnAmount

                returnItemsToCreate.add(
                    PurchaseReturnItemEntity(
                        returnItemId = "RET-ITEM-${System.currentTimeMillis()}-${(1000..9999).random()}",
                        returnId = "", // set below
                        originalInvoiceId = invoice.invoiceId,
                        medicineId = item.medicineId,
                        batchId = item.batchId,
                        batchNumber = item.batchNumber,
                        returnQty = rQty,
                        returnPrice = item.purchasePrice,
                        totalAmount = itemReturnAmount,
                        reason = reason
                    )
                )
            }
        }

        if (returnItemsToCreate.isEmpty()) {
            _purchaseReturnUiState.update { it.copy(errorMessage = "⚠️ অন্তত একটি ওষুধের ফেরত সংখ্যা ১ বা তার বেশি নির্বাচন করুন!") }
            return
        }

        _purchaseReturnUiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            val returnId = "PRET-${System.currentTimeMillis()}-${(100..999).random()}"
            val returnNo = "RET-PUR-${(10000..99999).random()}"

            val finalReturnItems = returnItemsToCreate.map { it.copy(returnId = returnId) }

            val pReturn = PurchaseReturnEntity(
                returnId = returnId,
                returnNo = returnNo,
                originalInvoiceId = invoice.invoiceId,
                supplierId = invoice.supplierId,
                supplierName = invoice.supplierName,
                returnDate = state.returnDate,
                totalReturnAmount = totalReturnAmount,
                status = "CONFIRMED",
                notes = state.notes
            )

            val result = repository.executeAtomicPurchaseReturn(
                purchaseReturn = pReturn,
                returnItems = finalReturnItems,
                userId = _currentUser.value.userId,
                userName = _currentUser.value.name
            )

            _purchaseReturnUiState.update {
                it.copy(
                    isSaving = false,
                    successMessage = if (result.first) result.second else null,
                    errorMessage = if (!result.first) result.second else null,
                    returnItemQtys = if (result.first) emptyMap() else it.returnItemQtys,
                    selectedPurchaseInvoice = if (result.first) null else it.selectedPurchaseInvoice
                )
            }
        }
    }

    // ================= STEP 5: CUSTOMER, DUE COLLECTION & SALES RETURN =================

    fun onCustomerMasterSearchQueryChanged(query: String) {
        _customerUiState.update { state ->
            state.copy(
                searchQuery = query,
                customers = state.customers.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.phone.contains(query) ||
                    it.customerId.contains(query, ignoreCase = true)
                }
            )
        }
    }

    fun selectCustomerForProfile(customer: CustomerEntity?) {
        _customerUiState.update { it.copy(selectedCustomer = customer) }
        if (customer != null) {
            viewModelScope.launch {
                repository.getInvoicesForCustomer(customer.customerId).collect { invs ->
                    _customerUiState.update { it.copy(customerInvoices = invs) }
                }
            }
            viewModelScope.launch {
                repository.getLedgerForCustomer(customer.customerId).collect { leds ->
                    _customerUiState.update { it.copy(customerLedgers = leds) }
                }
            }
            viewModelScope.launch {
                repository.getSalesReturnsForCustomer(customer.customerId).collect { rets ->
                    _customerUiState.update { it.copy(customerReturns = rets) }
                }
            }
        }
    }

    fun selectCustomerProfileTab(tabIndex: Int) {
        _customerUiState.update { it.copy(selectedProfileTab = tabIndex) }
    }

    fun openAddCustomerModal(editingCustomer: CustomerEntity? = null) {
        _customerUiState.update {
            it.copy(
                showAddEditModal = true,
                editingCustomer = editingCustomer,
                validationError = null
            )
        }
    }

    fun closeAddCustomerModal() {
        _customerUiState.update {
            it.copy(
                showAddEditModal = false,
                editingCustomer = null,
                validationError = null
            )
        }
    }

    fun saveCustomerMaster(customer: CustomerEntity) {
        if (customer.name.isBlank()) {
            _customerUiState.update { it.copy(validationError = "⚠️ কাস্টমারের নাম অবশ্যই দিতে হবে!") }
            return
        }
        _customerUiState.update { it.copy(isSaving = true, validationError = null) }
        viewModelScope.launch {
            repository.insertCustomer(customer)
            if (customer.openingBalance > 0 && _customerUiState.value.editingCustomer == null) {
                repository.recordCustomerPayment(
                    customerId = customer.customerId,
                    customerName = customer.name,
                    amount = customer.openingBalance,
                    paymentMethod = "OPENING",
                    referenceNo = "OPENING-BAL",
                    notes = "Opening balance (${customer.balanceType})",
                    userId = currentUser.value.userId,
                    userName = currentUser.value.name
                )
            }
            _customerUiState.update {
                it.copy(
                    isSaving = false,
                    showAddEditModal = false,
                    editingCustomer = null,
                    selectedCustomer = customer
                )
            }
            _statusMessage.value = "✅ কাস্টমার '${customer.name}' সফলভাবে সংরক্ষিত হয়েছে!"
        }
    }

    fun deactivateCustomer(customerId: String) {
        viewModelScope.launch {
            val cust = repository.getCustomerById(customerId)
            if (cust != null) {
                repository.insertCustomer(cust.copy(isActive = false, updatedAt = System.currentTimeMillis()))
                _statusMessage.value = "কাস্টমার '${cust.name}' নিষ্ক্রিয় করা হয়েছে।"
            }
        }
    }

    // Due Collection
    fun onDueCollectionCustomerSearchChanged(query: String) {
        _dueCollectionUiState.update { it.copy(searchQuery = query) }
    }

    fun selectDueCollectionCustomer(customer: CustomerEntity?) {
        _dueCollectionUiState.update {
            it.copy(
                selectedCustomer = customer,
                paymentAmount = "",
                referenceNo = "",
                notes = "",
                validationError = null
            )
        }
        if (customer != null) {
            viewModelScope.launch {
                repository.getLedgerForCustomer(customer.customerId).collect { leds ->
                    _dueCollectionUiState.update { it.copy(customerLedgers = leds) }
                }
            }
        }
    }

    fun onDuePaymentAmountChanged(amountStr: String) {
        _dueCollectionUiState.update { it.copy(paymentAmount = amountStr, validationError = null) }
    }

    fun onDuePaymentMethodChanged(method: String) {
        _dueCollectionUiState.update { it.copy(paymentMethod = method) }
    }

    fun onDuePaymentReferenceChanged(ref: String) {
        _dueCollectionUiState.update { it.copy(referenceNo = ref) }
    }

    fun onDuePaymentNotesChanged(notes: String) {
        _dueCollectionUiState.update { it.copy(notes = notes) }
    }

    fun recordDuePayment() {
        val state = _dueCollectionUiState.value
        val customer = state.selectedCustomer
        if (state.isSaving) return

        if (customer == null) {
            _dueCollectionUiState.update { it.copy(validationError = "⚠️ বকেয়া আদায়ের জন্য কাস্টমার নির্বাচন করুন!") }
            return
        }

        val amount = state.paymentAmount.toDoubleOrNull() ?: 0.0
        if (amount <= 0) {
            _dueCollectionUiState.update { it.copy(validationError = "⚠️ সঠিক টাকার পরিমাণ লিখুন (০-এর বেশি হতে হবে)!") }
            return
        }

        _dueCollectionUiState.update { it.copy(isSaving = true, validationError = null) }

        viewModelScope.launch {
            val prevDue = customer.dueBalance
            val result = if (state.isAdvance) {
                repository.recordCustomerAdvance(
                    customerId = customer.customerId,
                    customerName = customer.name,
                    amount = amount,
                    paymentMethod = state.paymentMethod,
                    referenceNo = state.referenceNo.ifBlank { "ADV-${System.currentTimeMillis().toString().takeLast(6)}" },
                    notes = state.notes,
                    userId = currentUser.value.userId,
                    userName = currentUser.value.name
                )
            } else {
                repository.recordCustomerPayment(
                    customerId = customer.customerId,
                    customerName = customer.name,
                    amount = amount,
                    paymentMethod = state.paymentMethod,
                    referenceNo = state.referenceNo.ifBlank { "PAY-${System.currentTimeMillis().toString().takeLast(6)}" },
                    notes = state.notes,
                    userId = currentUser.value.userId,
                    userName = currentUser.value.name
                )
            }

            if (result.first) {
                val updatedCust = repository.getCustomerById(customer.customerId)
                val newDue = updatedCust?.dueBalance ?: 0.0
                val receipt = CustomerReceiptData(
                    receiptNo = "RCPT-${System.currentTimeMillis().toString().takeLast(6)}",
                    customerName = customer.name,
                    phone = customer.phone,
                    previousDue = prevDue,
                    amountPaid = amount,
                    remainingDue = newDue,
                    paymentMethod = state.paymentMethod,
                    referenceNo = state.referenceNo,
                    timestamp = System.currentTimeMillis(),
                    cashierName = currentUser.value.name
                )
                _dueCollectionUiState.update {
                    it.copy(
                        isSaving = false,
                        showReceiptDialog = true,
                        lastReceipt = receipt,
                        paymentAmount = "",
                        referenceNo = "",
                        notes = "",
                        selectedCustomer = updatedCust
                    )
                }
                _statusMessage.value = "✅ বকেয়া আদায় সফলভাবে সম্পন্ন হয়েছে!"
            } else {
                _dueCollectionUiState.update {
                    it.copy(
                        isSaving = false,
                        validationError = "❌ ${result.second}"
                    )
                }
            }
        }
    }

    fun closeDueReceiptDialog() {
        _dueCollectionUiState.update { it.copy(showReceiptDialog = false, lastReceipt = null) }
    }

    // Sales Return
    fun onSalesReturnInvoiceSearchChanged(query: String) {
        _salesReturnUiState.update { it.copy(searchInvoiceQuery = query, validationError = null) }
    }

    fun searchSalesReturnInvoice() {
        val query = _salesReturnUiState.value.searchInvoiceQuery.trim()
        if (query.isBlank()) return

        viewModelScope.launch {
            val invoice = repository.getInvoiceById(query)
                ?: repository.getAllInvoicesDirect().firstOrNull { it.invoiceNumber.equals(query, ignoreCase = true) || it.invoiceId == query }

            if (invoice == null) {
                _salesReturnUiState.update { it.copy(validationError = "⚠️ কোনো ইনভয়েস পাওয়া যায়নি: '$query'") }
                return@launch
            }

            val items = repository.getSaleItemsForInvoice(invoice.invoiceId)
            val alreadyReturned = repository.getSalesReturnItemsForInvoice(invoice.invoiceId)

            val map = mutableMapOf<String, SalesReturnDraftItem>()
            for (item in items) {
                val returnedQty = alreadyReturned.filter { it.medicineId == item.medicineId && it.batchId == item.batchId }.sumOf { it.returnQty }
                val maxReturnable = (item.quantity - returnedQty).coerceAtLeast(0)
                if (maxReturnable > 0) {
                    map[item.itemId] = SalesReturnDraftItem(
                        saleItem = item,
                        maxReturnableQty = maxReturnable,
                        returnQty = 0,
                        reason = "Customer changed mind",
                        isRestockable = true
                    )
                }
            }

            _salesReturnUiState.update {
                it.copy(
                    selectedInvoice = invoice,
                    invoiceSaleItems = items,
                    returnItemMap = map,
                    validationError = if (map.isEmpty()) "⚠️ এই ইনভয়েসের সকল আইটেম ইতিমধ্যে ফেরত নেওয়া হয়েছে!" else null
                )
            }
        }
    }

    fun updateSalesReturnItem(saleItemId: String, qty: Int, reason: String? = null, isRestockable: Boolean? = null) {
        _salesReturnUiState.update { state ->
            val currentMap = state.returnItemMap.toMutableMap()
            val item = currentMap[saleItemId] ?: return@update state
            val validQty = qty.coerceIn(0, item.maxReturnableQty)
            currentMap[saleItemId] = item.copy(
                returnQty = validQty,
                reason = reason ?: item.reason,
                isRestockable = isRestockable ?: item.isRestockable
            )
            state.copy(returnItemMap = currentMap, validationError = null)
        }
    }

    fun updateSalesReturnRefundMethod(method: String) {
        _salesReturnUiState.update { it.copy(selectedRefundMethod = method) }
    }

    fun executeSalesReturnTransaction() {
        val state = _salesReturnUiState.value
        val invoice = state.selectedInvoice ?: return
        if (state.isSaving) return

        val itemsToReturn = state.returnItemMap.values.filter { it.returnQty > 0 }
        if (itemsToReturn.isEmpty()) {
            _salesReturnUiState.update { it.copy(validationError = "⚠️ ফেরত দেওয়ার জন্য অন্তত একটি ওষুধের সংখ্যা (১ বা বেশি) নির্বাচন করুন!") }
            return
        }

        _salesReturnUiState.update { it.copy(isSaving = true, validationError = null) }

        viewModelScope.launch {
            val returnNo = "SRET-${System.currentTimeMillis().toString().takeLast(6)}"
            val returnId = "SRET-ID-${System.currentTimeMillis()}"

            val returnItems = itemsToReturn.map { draft ->
                val lineTotal = draft.returnQty * draft.saleItem.unitSellingPrice
                SalesReturnItemEntity(
                    returnItemId = "SRETI-${System.currentTimeMillis()}-${(100..999).random()}",
                    returnId = returnId,
                    originalInvoiceId = invoice.invoiceId,
                    medicineId = draft.saleItem.medicineId,
                    medicineName = draft.saleItem.medicineName,
                    batchId = draft.saleItem.batchId,
                    batchNumber = draft.saleItem.batchNumber,
                    returnQty = draft.returnQty,
                    unitSellingPrice = draft.saleItem.unitSellingPrice,
                    unitCost = draft.saleItem.unitCost,
                    totalAmount = lineTotal,
                    reason = draft.reason,
                    isRestockable = draft.isRestockable
                )
            }

            val totalReturnAmt = returnItems.sumOf { it.totalAmount }

            val salesReturnEntity = SalesReturnEntity(
                returnId = returnId,
                returnNo = returnNo,
                originalInvoiceId = invoice.invoiceId,
                customerId = invoice.customerId,
                customerName = invoice.customerName,
                returnDate = System.currentTimeMillis().toString(),
                totalReturnAmount = totalReturnAmt,
                refundMethod = state.selectedRefundMethod,
                refundStatus = "COMPLETED",
                notes = state.notes,
                createdBy = currentUser.value.userId,
                createdAt = System.currentTimeMillis()
            )

            val result = repository.executeSalesReturn(
                salesReturn = salesReturnEntity,
                items = returnItems,
                userId = currentUser.value.userId,
                userName = currentUser.value.name
            )

            if (result.first) {
                _salesReturnUiState.update {
                    it.copy(
                        isSaving = false,
                        showSuccessDialog = true,
                        completedReturnNo = returnNo,
                        selectedInvoice = null,
                        returnItemMap = emptyMap(),
                        searchInvoiceQuery = ""
                    )
                }
                _statusMessage.value = "✅ বিক্রি ফেরত সফলভাবে রেকর্ড করা হয়েছে! (Return #: $returnNo)"
            } else {
                _salesReturnUiState.update {
                    it.copy(
                        isSaving = false,
                        validationError = "❌ ${result.second}"
                    )
                }
            }
        }
    }

    fun closeSalesReturnSuccessDialog() {
        _salesReturnUiState.update { it.copy(showSuccessDialog = false, completedReturnNo = null) }
    }

    // ==========================================
    // STEP 6: EXPENSE MANAGEMENT
    // ==========================================

    fun onExpenseCategoryFilterSelected(categoryId: String) {
        _expenseUiState.update { state ->
            val filtered = if (categoryId == "ALL") state.expenses
            else state.expenses.filter { it.categoryId == categoryId }
            state.copy(selectedCategoryFilter = categoryId, totalExpenseAmount = filtered.sumOf { it.amount })
        }
    }

    fun openAddExpenseCategoryModal(show: Boolean) {
        _expenseUiState.update { it.copy(showAddCategoryModal = show, categoryNameInput = "", categoryDescInput = "", validationError = null) }
    }

    fun onExpenseCategoryNameChanged(value: String) { _expenseUiState.update { it.copy(categoryNameInput = value) } }
    fun onExpenseCategoryDescChanged(value: String) { _expenseUiState.update { it.copy(categoryDescInput = value) } }

    fun addExpenseCategory() {
        val state = _expenseUiState.value
        if (state.categoryNameInput.isBlank()) {
            _expenseUiState.update { it.copy(validationError = "ক্যাটাগরির নাম দিন") }
            return
        }
        viewModelScope.launch {
            repository.insertExpenseCategory(
                ExpenseCategoryEntity(
                    categoryId = "EXPCAT-${System.currentTimeMillis()}",
                    categoryName = state.categoryNameInput.trim(),
                    description = state.categoryDescInput.trim()
                )
            )
            _expenseUiState.update {
                it.copy(
                    showAddCategoryModal = false,
                    categoryNameInput = "",
                    categoryDescInput = "",
                    validationError = null
                )
            }
        }
    }

    fun openAddExpenseModal(show: Boolean) {
        val defaultCat = _expenseUiState.value.categories.firstOrNull()?.categoryId ?: "EXPCAT-MISC"
        _expenseUiState.update {
            it.copy(
                showAddExpenseModal = show,
                expenseTitleInput = "",
                expenseAmountInput = "",
                selectedCategoryId = defaultCat,
                paymentMethodInput = "CASH",
                refNoInput = "",
                notesInput = "",
                validationError = null
            )
        }
    }

    fun onExpenseTitleChanged(value: String) { _expenseUiState.update { it.copy(expenseTitleInput = value) } }
    fun onExpenseAmountChanged(value: String) { _expenseUiState.update { it.copy(expenseAmountInput = value) } }
    fun onExpenseCategorySelected(catId: String) { _expenseUiState.update { it.copy(selectedCategoryId = catId) } }
    fun onExpensePaymentMethodChanged(method: String) { _expenseUiState.update { it.copy(paymentMethodInput = method) } }
    fun onExpenseRefNoChanged(value: String) { _expenseUiState.update { it.copy(refNoInput = value) } }
    fun onExpenseNotesChanged(value: String) { _expenseUiState.update { it.copy(notesInput = value) } }

    fun submitExpense() {
        val state = _expenseUiState.value
        val amount = state.expenseAmountInput.toDoubleOrNull() ?: 0.0
        if (state.expenseTitleInput.isBlank()) {
            _expenseUiState.update { it.copy(validationError = "খরচের বিবরণ/শিরোনাম দিন") }
            return
        }
        if (amount <= 0) {
            _expenseUiState.update { it.copy(validationError = "সঠিক টাকার পরিমাণ দিন") }
            return
        }

        val category = state.categories.find { it.categoryId == state.selectedCategoryId }
        val categoryName = category?.categoryName ?: "সাধারণ খরচ"

        _expenseUiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val expNo = "EXP-${System.currentTimeMillis().toString().takeLast(6)}"
            val exp = ExpenseEntity(
                expenseId = "EXP-${System.currentTimeMillis()}",
                expenseNo = expNo,
                categoryId = state.selectedCategoryId.ifBlank { "EXPCAT-MISC" },
                categoryName = categoryName,
                title = state.expenseTitleInput.trim(),
                amount = amount,
                paymentMethod = state.paymentMethodInput,
                referenceNo = state.refNoInput.trim(),
                notes = state.notesInput.trim(),
                expenseDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ENGLISH).format(java.util.Date()),
                createdBy = currentUser.value.userId
            )
            val result = repository.insertExpense(exp)
            _expenseUiState.update {
                it.copy(
                    isSaving = false,
                    showAddExpenseModal = false,
                    validationError = if (!result.first) result.second else null
                )
            }
            refreshDashboardMetrics()
            loadReportData()
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            repository.deleteExpense(expenseId)
            refreshDashboardMetrics()
            loadReportData()
        }
    }

    // ==========================================
    // STEP 6: CASH BOOK
    // ==========================================

    fun onCashBookFilterChanged(type: String) {
        _cashBookUiState.update { it.copy(filterType = type) }
    }

    fun openCashBookModal(show: Boolean, type: String = "CASH_IN") {
        _cashBookUiState.update {
            it.copy(
                showEntryModal = show,
                entryType = type,
                amountInput = "",
                refNoInput = "",
                descriptionInput = "",
                validationError = null
            )
        }
    }

    fun onCashBookAmountChanged(value: String) { _cashBookUiState.update { it.copy(amountInput = value) } }
    fun onCashBookRefNoChanged(value: String) { _cashBookUiState.update { it.copy(refNoInput = value) } }
    fun onCashBookDescChanged(value: String) { _cashBookUiState.update { it.copy(descriptionInput = value) } }

    fun submitCashBookEntry() {
        val state = _cashBookUiState.value
        val amount = state.amountInput.toDoubleOrNull() ?: 0.0
        if (amount <= 0) {
            _cashBookUiState.update { it.copy(validationError = "সঠিক টাকার পরিমাণ দিন") }
            return
        }
        if (state.descriptionInput.isBlank()) {
            _cashBookUiState.update { it.copy(validationError = "বিবরণ লিখুন") }
            return
        }

        _cashBookUiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val category = if (state.entryType == "CASH_IN") "MANUAL_CASH_IN" else "MANUAL_CASH_OUT"
            val res = repository.recordManualCashTransaction(
                transactionType = state.entryType,
                category = category,
                amount = amount,
                paymentMethod = "CASH",
                referenceNo = state.refNoInput.trim(),
                description = state.descriptionInput.trim(),
                cashierId = currentUser.value.userId,
                cashierName = currentUser.value.name
            )
            _cashBookUiState.update {
                it.copy(
                    isSaving = false,
                    showEntryModal = false,
                    validationError = if (!res.first) res.second else null
                )
            }
            refreshDashboardMetrics()
        }
    }

    // ==========================================
    // STEP 6: REPORTS & ANALYTICS
    // ==========================================

    fun selectReportTab(tab: ReportTab) {
        _reportsUiState.update { it.copy(selectedReportTab = tab) }
        loadReportData()
    }

    fun setReportDateRange(range: DateRangeFilter) {
        _reportsUiState.update { it.copy(dateRangeFilter = range) }
        loadReportData()
    }

    fun loadReportData() {
        val state = _reportsUiState.value
        val (start, end) = getDateRangeTimestamps(state.dateRangeFilter, state.customStartDateMillis, state.customEndDateMillis)

        _reportsUiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val pl = repository.calculateProfitAndLoss(start, end)
            val sales = repository.getSalesReportData(start, end)
            val purchase = repository.getPurchaseReportData(start, end)
            val inventory = repository.getInventoryReportData()
            val customer = repository.getCustomerReportData()
            val supplier = repository.getSupplierReportData()
            val expense = repository.getExpenseReportData(start, end)

            _reportsUiState.update {
                it.copy(
                    isLoading = false,
                    profitLossReport = pl,
                    salesReport = sales,
                    purchaseReport = purchase,
                    inventoryReport = inventory,
                    customerReport = customer,
                    supplierReport = supplier,
                    expenseReport = expense
                )
            }
        }
    }

    fun refreshDashboardMetrics() {
        val (start, end) = getDateRangeTimestamps(DateRangeFilter.TODAY, 0, 0)
        viewModelScope.launch {
            val pl = repository.calculateProfitAndLoss(start, end)
            val sales = repository.getSalesReportData(start, end)
            val purchase = repository.getPurchaseReportData(start, end)
            val cust = repository.getCustomerReportData()
            val supp = repository.getSupplierReportData()
            val inv = repository.getInventoryReportData()

            _dashboardMetrics.update {
                DashboardMetrics(
                    todaySalesBn = "৳${formatCurrency(sales.netSales)}",
                    todaySalesEn = "৳${formatCurrencyEn(sales.netSales)}",
                    todayPurchaseBn = "৳${formatCurrency(purchase.grossAmount)}",
                    todayPurchaseEn = "৳${formatCurrencyEn(purchase.grossAmount)}",
                    todayProfitBn = "৳${formatCurrency(pl.netProfit)}",
                    todayProfitEn = "৳${formatCurrencyEn(pl.netProfit)}",
                    customerDueBn = "৳${formatCurrency(cust.totalReceivables)}",
                    customerDueEn = "৳${formatCurrencyEn(cust.totalReceivables)}",
                    supplierDueBn = "৳${formatCurrency(supp.totalPayables)}",
                    supplierDueEn = "৳${formatCurrencyEn(supp.totalPayables)}",
                    lowStockCountBn = "${inv.lowStockCount} টি",
                    lowStockCountEn = "${inv.lowStockCount} items",
                    expiringCountBn = "${inv.expiredBatchCount + inv.expiring30DaysCount} টি",
                    expiringCountEn = "${inv.expiredBatchCount + inv.expiring30DaysCount} items"
                )
            }
        }
    }

    private fun getDateRangeTimestamps(range: DateRangeFilter, customStart: Long, customEnd: Long): Pair<Long, Long> {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        val todayStart = cal.timeInMillis

        cal.set(java.util.Calendar.HOUR_OF_DAY, 23)
        cal.set(java.util.Calendar.MINUTE, 59)
        cal.set(java.util.Calendar.SECOND, 59)
        val todayEnd = cal.timeInMillis

        return when (range) {
            DateRangeFilter.TODAY -> Pair(todayStart, todayEnd)
            DateRangeFilter.YESTERDAY -> {
                val yStart = todayStart - 86400000L
                val yEnd = todayEnd - 86400000L
                Pair(yStart, yEnd)
            }
            DateRangeFilter.THIS_WEEK -> {
                val wStart = todayStart - (6L * 86400000L)
                Pair(wStart, todayEnd)
            }
            DateRangeFilter.THIS_MONTH -> {
                val calM = java.util.Calendar.getInstance()
                calM.set(java.util.Calendar.DAY_OF_MONTH, 1)
                calM.set(java.util.Calendar.HOUR_OF_DAY, 0)
                calM.set(java.util.Calendar.MINUTE, 0)
                calM.set(java.util.Calendar.SECOND, 0)
                Pair(calM.timeInMillis, todayEnd)
            }
            DateRangeFilter.CUSTOM -> Pair(customStart, customEnd)
        }
    }

    private fun formatCurrency(amount: Double): String {
        return String.format(java.util.Locale.ENGLISH, "%.2f", amount)
            .replace("0", "০")
            .replace("1", "১")
            .replace("2", "২")
            .replace("3", "৩")
            .replace("4", "৪")
            .replace("5", "৫")
            .replace("6", "৬")
            .replace("7", "৭")
            .replace("8", "৮")
            .replace("9", "৯")
    }

    private fun formatCurrencyEn(amount: Double): String {
        return String.format(java.util.Locale.ENGLISH, "%.2f", amount)
    }

    // ==========================================
    // STEP 7: IMMUTABLE AUDIT LOG VIEWER ACTIONS
    // ==========================================

    fun setAuditSearchQuery(query: String) {
        _auditLogUiState.update { state ->
            val filtered = filterAuditLogs(state.logs, query, state.categoryFilter, state.dateFilter)
            state.copy(searchQuery = query, filteredLogs = filtered)
        }
    }

    fun setAuditCategoryFilter(filter: AuditCategoryFilter) {
        _auditLogUiState.update { state ->
            val filtered = filterAuditLogs(state.logs, state.searchQuery, filter, state.dateFilter)
            state.copy(categoryFilter = filter, filteredLogs = filtered)
        }
    }

    fun setAuditDateFilter(filter: AuditDateFilter) {
        _auditLogUiState.update { state ->
            val filtered = filterAuditLogs(state.logs, state.searchQuery, state.categoryFilter, filter)
            state.copy(dateFilter = filter, filteredLogs = filtered)
        }
    }

    fun refreshAuditLogs() {
        viewModelScope.launch {
            val logs = repository.getAllAuditLogsDirect()
            val financialActions = setOf(
                "SALE_COMPLETED", "SALES_RETURN", "PURCHASE_CONFIRMED", "PURCHASE_RETURN_CONFIRMED",
                "PURCHASE_CANCELLED", "CUSTOMER_PAYMENT", "CUSTOMER_ADVANCE", "SUPPLIER_PAYMENT",
                "EXPENSE_ADDED", "CASH_IN", "CASH_OUT"
            )
            val inventoryActions = setOf(
                "STOCK_ADJUSTMENT", "MEDICINE_STATUS_CHANGE", "BATCH_CREATED", "MEDICINE_CREATED",
                "EXCEL_IMPORT", "CORRECTION"
            )
            val securityActions = setOf(
                "DEVICE_ACTIVATION", "DEVICE_ACTIVATED", "DEVICE_DEACTIVATION", "DEVICE_DEACTIVATED",
                "LICENSE_ACTIVATED", "LICENSE_SUSPENDED", "LOGIN", "BACKUP_CREATED", "OFFLINE_CACHE_UPDATED"
            )

            val financialCount = logs.count { it.action in financialActions }
            val inventoryCount = logs.count { it.action in inventoryActions }
            val securityCount = logs.count { it.action in securityActions }

            _auditLogUiState.update { state ->
                val filtered = filterAuditLogs(logs, state.searchQuery, state.categoryFilter, state.dateFilter)
                state.copy(
                    logs = logs,
                    filteredLogs = filtered,
                    totalFinancialCount = financialCount,
                    totalInventoryCount = inventoryCount,
                    totalSecurityCount = securityCount
                )
            }
        }
    }

    private fun filterAuditLogs(
        logs: List<AuditLogEntity>,
        query: String,
        category: AuditCategoryFilter,
        dateFilter: AuditDateFilter
    ): List<AuditLogEntity> {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        val todayStart = cal.timeInMillis

        val financialActions = setOf(
            "SALE_COMPLETED", "SALES_RETURN", "PURCHASE_CONFIRMED", "PURCHASE_RETURN_CONFIRMED",
            "PURCHASE_CANCELLED", "CUSTOMER_PAYMENT", "CUSTOMER_ADVANCE", "SUPPLIER_PAYMENT",
            "EXPENSE_ADDED", "CASH_IN", "CASH_OUT"
        )
        val inventoryActions = setOf(
            "STOCK_ADJUSTMENT", "MEDICINE_STATUS_CHANGE", "BATCH_CREATED", "MEDICINE_CREATED",
            "EXCEL_IMPORT", "CORRECTION"
        )
        val securityActions = setOf(
            "DEVICE_ACTIVATION", "DEVICE_ACTIVATED", "DEVICE_DEACTIVATION", "DEVICE_DEACTIVATED",
            "LICENSE_ACTIVATED", "LICENSE_SUSPENDED", "LOGIN", "BACKUP_CREATED", "OFFLINE_CACHE_UPDATED"
        )

        return logs.filter { log ->
            // Category check
            val matchesCategory = when (category) {
                AuditCategoryFilter.ALL -> true
                AuditCategoryFilter.FINANCIAL -> log.action in financialActions
                AuditCategoryFilter.INVENTORY -> log.action in inventoryActions
                AuditCategoryFilter.SECURITY -> log.action in securityActions
            }

            // Date filter check
            val matchesDate = when (dateFilter) {
                AuditDateFilter.ALL_TIME -> true
                AuditDateFilter.TODAY -> log.timestamp >= todayStart
                AuditDateFilter.YESTERDAY -> log.timestamp in (todayStart - 86400000L)..<todayStart
                AuditDateFilter.LAST_7_DAYS -> log.timestamp >= (todayStart - 6L * 86400000L)
                AuditDateFilter.THIS_MONTH -> {
                    val mCal = java.util.Calendar.getInstance()
                    mCal.set(java.util.Calendar.DAY_OF_MONTH, 1)
                    mCal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                    mCal.set(java.util.Calendar.MINUTE, 0)
                    mCal.set(java.util.Calendar.SECOND, 0)
                    mCal.set(java.util.Calendar.MILLISECOND, 0)
                    log.timestamp >= mCal.timeInMillis
                }
            }

            // Query check
            val matchesQuery = if (query.isBlank()) true else {
                log.action.contains(query, ignoreCase = true) ||
                log.details.contains(query, ignoreCase = true) ||
                log.performedBy.contains(query, ignoreCase = true) ||
                log.userId.contains(query, ignoreCase = true) ||
                log.clientId.contains(query, ignoreCase = true) ||
                log.metadata.contains(query, ignoreCase = true) ||
                log.id.toString() == query.trim().removePrefix("REC-#").removePrefix("#")
            }

            matchesCategory && matchesDate && matchesQuery
        }
    }
}

// Step 7: Audit Log Viewer Models
enum class AuditCategoryFilter(val titleBn: String, val titleEn: String, val icon: String) {
    ALL("সকল রেকর্ড", "All Records", "📋"),
    FINANCIAL("আর্থিক লেনদেন", "Financial Transactions", "💰"),
    INVENTORY("স্টক ও ইনভেন্টরি", "Inventory Adjustments", "📦"),
    SECURITY("নিরাপত্তা ও সিস্টেম", "Security & System", "🛡️")
}

enum class AuditDateFilter(val titleBn: String, val titleEn: String) {
    ALL_TIME("সব সময়", "All Time"),
    TODAY("আজ", "Today"),
    YESTERDAY("গতকাল", "Yesterday"),
    LAST_7_DAYS("গত ৭ দিন", "Last 7 Days"),
    THIS_MONTH("চলতি মাস", "This Month")
}

data class AuditLogUiState(
    val searchQuery: String = "",
    val categoryFilter: AuditCategoryFilter = AuditCategoryFilter.ALL,
    val dateFilter: AuditDateFilter = AuditDateFilter.ALL_TIME,
    val logs: List<AuditLogEntity> = emptyList(),
    val filteredLogs: List<AuditLogEntity> = emptyList(),
    val selectedLogForDetails: AuditLogEntity? = null,
    val totalFinancialCount: Int = 0,
    val totalInventoryCount: Int = 0,
    val totalSecurityCount: Int = 0,
    val isImmutableVerified: Boolean = true
)

// Data models for Step 6
enum class DateRangeFilter(val titleBn: String, val titleEn: String) {
    TODAY("আজকে", "Today"),
    YESTERDAY("গতকাল", "Yesterday"),
    THIS_WEEK("এই সপ্তাহ", "This Week"),
    THIS_MONTH("এই মাস", "This Month"),
    CUSTOM("কাস্টম তারিখ", "Custom Range")
}

enum class ReportTab(val titleBn: String, val titleEn: String, val icon: String) {
    PROFIT_LOSS("লাভ-ক্ষতি (P&L)", "Profit & Loss", "📈"),
    SALES("বিক্রয় রিপোর্ট", "Sales Report", "🛒"),
    PURCHASE("ক্রয় রিপোর্ট", "Purchase Report", "🛍️"),
    INVENTORY("স্টক ও প্রফিটাবিলিটি", "Stock Report", "📦"),
    CUSTOMER("কাস্টমার ডিউ", "Customer Due", "👤"),
    SUPPLIER("সাপ্লায়ার পেয়েবল", "Supplier Payable", "🏢"),
    EXPENSE("খরচ বিশ্লেষণ", "Expense Analysis", "💰")
}

data class ExpenseUiState(
    val categories: List<ExpenseCategoryEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val selectedCategoryFilter: String = "ALL",
    val dateRangeFilter: DateRangeFilter = DateRangeFilter.TODAY,
    val showAddCategoryModal: Boolean = false,
    val categoryNameInput: String = "",
    val categoryDescInput: String = "",
    val showAddExpenseModal: Boolean = false,
    val expenseTitleInput: String = "",
    val expenseAmountInput: String = "",
    val selectedCategoryId: String = "",
    val paymentMethodInput: String = "CASH",
    val refNoInput: String = "",
    val notesInput: String = "",
    val isSaving: Boolean = false,
    val validationError: String? = null,
    val totalExpenseAmount: Double = 0.0
)

data class CashBookUiState(
    val transactions: List<CashTransactionEntity> = emptyList(),
    val currentBalance: Double = 0.0,
    val totalCashIn: Double = 0.0,
    val totalCashOut: Double = 0.0,
    val dateRangeFilter: DateRangeFilter = DateRangeFilter.TODAY,
    val filterType: String = "ALL", // ALL, CASH_IN, CASH_OUT
    val showEntryModal: Boolean = false,
    val entryType: String = "CASH_IN", // CASH_IN or CASH_OUT
    val categoryInput: String = "MANUAL_CASH_IN",
    val amountInput: String = "",
    val refNoInput: String = "",
    val descriptionInput: String = "",
    val isSaving: Boolean = false,
    val validationError: String? = null
)

data class ReportsUiState(
    val selectedReportTab: ReportTab = ReportTab.PROFIT_LOSS,
    val dateRangeFilter: DateRangeFilter = DateRangeFilter.TODAY,
    val customStartDateMillis: Long = System.currentTimeMillis() - 86400000L * 7,
    val customEndDateMillis: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val profitLossReport: ProfitAndLossReport = ProfitAndLossReport(),
    val salesReport: SalesReportData = SalesReportData(),
    val purchaseReport: PurchaseReportData = PurchaseReportData(),
    val inventoryReport: InventoryReportData = InventoryReportData(),
    val customerReport: CustomerReportData = CustomerReportData(),
    val supplierReport: SupplierReportData = SupplierReportData(),
    val expenseReport: ExpenseReportData = ExpenseReportData()
)

// Data models for Step 5
data class CustomerUiState(
    val customers: List<CustomerEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCustomer: CustomerEntity? = null,
    val selectedProfileTab: Int = 0,
    val showAddEditModal: Boolean = false,
    val editingCustomer: CustomerEntity? = null,
    val customerInvoices: List<InvoiceEntity> = emptyList(),
    val customerLedgers: List<CustomerLedgerEntity> = emptyList(),
    val customerReturns: List<SalesReturnEntity> = emptyList(),
    val validationError: String? = null,
    val isSaving: Boolean = false
)

data class DueCollectionUiState(
    val customers: List<CustomerEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCustomer: CustomerEntity? = null,
    val customerLedgers: List<CustomerLedgerEntity> = emptyList(),
    val paymentAmount: String = "",
    val paymentMethod: String = "CASH",
    val referenceNo: String = "",
    val notes: String = "",
    val isAdvance: Boolean = false,
    val showReceiptDialog: Boolean = false,
    val lastReceipt: CustomerReceiptData? = null,
    val validationError: String? = null,
    val isSaving: Boolean = false
)

data class CustomerReceiptData(
    val receiptNo: String,
    val customerName: String,
    val phone: String,
    val previousDue: Double,
    val amountPaid: Double,
    val remainingDue: Double,
    val paymentMethod: String,
    val referenceNo: String,
    val timestamp: Long,
    val cashierName: String
)

data class SalesReturnUiState(
    val searchInvoiceQuery: String = "",
    val selectedInvoice: InvoiceEntity? = null,
    val invoiceSaleItems: List<SaleItemEntity> = emptyList(),
    val returnItemMap: Map<String, SalesReturnDraftItem> = emptyMap(),
    val selectedRefundMethod: String = "CASH",
    val notes: String = "",
    val validationError: String? = null,
    val isSaving: Boolean = false,
    val showSuccessDialog: Boolean = false,
    val completedReturnNo: String? = null
)

data class SalesReturnDraftItem(
    val saleItem: SaleItemEntity,
    val maxReturnableQty: Int,
    val returnQty: Int = 0,
    val reason: String = "Customer changed mind",
    val isRestockable: Boolean = true
)

