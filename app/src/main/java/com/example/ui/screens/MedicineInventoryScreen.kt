package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.*
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.InventoryUiState
import com.example.ui.viewmodel.MedicineMasterItem
import java.text.SimpleDateFormat
import java.util.*

enum class InventoryTab(val titleBn: String, val icon: String) {
    MEDICINE_LIST("ওষুধের তালিকা", "💊"),
    BATCH_EXPIRY("ব্যাচ ও মেয়াদ", "🏷️"),
    LOW_STOCK("কম স্টক", "⚠️"),
    STOCK_LOGS("স্টক হিস্ট্রি", "🔄")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineInventoryScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.inventoryUiState.collectAsState()
    val statusMsg by viewModel.statusMessage.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var selectedTab by remember { mutableStateOf(InventoryTab.MEDICINE_LIST) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header & Metrics Banner
        InventoryHeaderMetricsSection(state = state)

        // Action Toolbar: Search, Filters, Add buttons
        InventoryToolbar(
            state = state,
            onSearchChange = viewModel::onInventorySearchQueryChanged,
            onCompanyFilterChange = viewModel::onInventoryCompanyFilterChanged,
            onCategoryFilterChange = viewModel::onInventoryCategoryFilterChanged,
            onStatusFilterChange = viewModel::onInventoryStockStatusFilterChanged,
            onOpenAddMedicine = { viewModel.openAddMedicineModal() },
            onOpenExcelImport = { viewModel.openExcelImportModal() }
        )

        // Navigation Tabs
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = Color.White,
            contentColor = Color(0xFF0F766E),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
        ) {
            InventoryTab.values().forEach { tab ->
                val badgeCount = when (tab) {
                    InventoryTab.LOW_STOCK -> if (state.lowStockCount > 0) "${state.lowStockCount}" else null
                    InventoryTab.BATCH_EXPIRY -> if (state.expiredBatchCount > 0) "${state.expiredBatchCount}" else null
                    else -> null
                }
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(tab.icon, fontSize = 16.sp)
                            Text(
                                tab.titleBn,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                            if (badgeCount != null) {
                                Surface(
                                    color = Color(0xFFEF4444),
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = badgeCount,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }

        // Tab Contents
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                InventoryTab.MEDICINE_LIST -> MedicineListTabContent(
                    state = state,
                    currentUserRole = currentUser.role,
                    onViewDetails = viewModel::openMedicineDetailsModal,
                    onEdit = viewModel::openAddMedicineModal,
                    onAddStock = viewModel::openAddStockModal,
                    onAdjustStock = viewModel::openStockAdjustmentModal,
                    onDeactivate = viewModel::deactivateMedicine
                )
                InventoryTab.BATCH_EXPIRY -> BatchExpiryTabContent(
                    state = state,
                    onExpiryFilterChange = viewModel::setExpiryFilterDays,
                    onAddStock = viewModel::openAddStockModal
                )
                InventoryTab.LOW_STOCK -> LowStockTabContent(
                    state = state,
                    onAddStock = viewModel::openAddStockModal
                )
                InventoryTab.STOCK_LOGS -> StockLogsTabContent(state = state)
            }
        }
    }

    // Modals
    if (state.showAddMedicineModal) {
        AddEditMedicineDialog(
            editingMedicine = state.editingMedicine,
            allCompanies = state.allCompanies,
            allGenerics = state.allGenerics,
            allCategories = state.allCategories,
            duplicateWarning = state.duplicateWarningMedicine,
            pendingSave = state.pendingMedicineToSave,
            onGenerateBarcode = viewModel::generateInternalBarcode,
            onSave = { med, force -> viewModel.saveMedicineMaster(med, force) },
            onDismiss = viewModel::closeAddMedicineModal
        )
    }

    if (state.showAddStockModal && state.selectedMedicineForStock != null) {
        AddStockDialog(
            medicine = state.selectedMedicineForStock!!,
            onAddStock = { medId, batchNum, expiryDate, expiryMillis, pPrice, sPrice, qty, isOpening ->
                viewModel.addBatchStock(medId, batchNum, expiryDate, expiryMillis, pPrice, sPrice, qty, isOpening)
            },
            onDismiss = viewModel::closeAddStockModal
        )
    }

    if (state.showStockAdjustmentModal && state.selectedMedicineForAdjustment != null) {
        StockAdjustmentDialog(
            medicine = state.selectedMedicineForAdjustment!!,
            batches = state.medicineBatchesForAdjustment,
            selectedBatch = state.selectedBatchForAdjustment,
            onSelectBatch = viewModel::selectBatchForAdjustment,
            onSubmit = viewModel::submitStockAdjustment,
            onDismiss = viewModel::closeStockAdjustmentModal
        )
    }

    if (state.showMedicineDetailsModal && state.selectedMedicineForDetails != null) {
        MedicineDetailsDialog(
            medicine = state.selectedMedicineForDetails!!,
            batches = state.selectedMedicineBatches,
            movements = state.selectedMedicineMovements,
            onDismiss = viewModel::closeMedicineDetailsModal
        )
    }

    if (state.showExcelImportModal) {
        ExcelImportDialog(
            state = state,
            onRawInputChanged = viewModel::onExcelRawInputChanged,
            onParse = viewModel::parseExcelInput,
            onExecuteImport = viewModel::executeExcelImport,
            onDismiss = viewModel::closeExcelImportModal
        )
    }
}

// ================= HEADER METRICS =================
@Composable
private fun InventoryHeaderMetricsSection(state: InventoryUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetricCard(
            title = "মোট ওষুধ",
            value = "${state.totalMedicinesCount} টি",
            icon = "💊",
            color = Color(0xFF0D9488),
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            title = "কম স্টক",
            value = "${state.lowStockCount} টি",
            icon = "⚠️",
            color = Color(0xFFF59E0B),
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            title = "মেয়াদউত্তীর্ণ ব্যাচ",
            value = "${state.expiredBatchCount} টি",
            icon = "🔴",
            color = Color(0xFFEF4444),
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            title = "ইনভেন্টরি মোট মূল্য",
            value = "৳${String.format("%,.0f", state.totalStockValue)}",
            icon = "💰",
            color = Color(0xFF2563EB),
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 20.sp)
            }
            Column {
                Text(title, fontSize = 12.sp, color = Color(0xFF64748B))
                Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
            }
        }
    }
}

// ================= TOOLBAR =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventoryToolbar(
    state: InventoryUiState,
    onSearchChange: (String) -> Unit,
    onCompanyFilterChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onOpenAddMedicine: () -> Unit,
    onOpenExcelImport: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search Input
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("inventory_search_input"),
                    placeholder = { Text("ওষুধের নাম, জেনেরিক, ব্র্যান্ড, বারকোড দিয়ে খুঁজুন...") },
                    leadingIcon = { Text("🔍", fontSize = 16.sp) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Text("❌", fontSize = 12.sp)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                // Add Medicine Button
                Button(
                    onClick = onOpenAddMedicine,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_medicine_button")
                ) {
                    Text("➕ নতুন ওষুধ", fontWeight = FontWeight.Bold)
                }

                // Excel Import Button
                OutlinedButton(
                    onClick = onOpenExcelImport,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("excel_import_button")
                ) {
                    Text("📥 Excel ইম্পোর্ট", fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
                }
            }

            // Status & Category Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ফিল্টার:", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF64748B))

                val statusOptions = listOf(
                    "ALL" to "সব স্টক",
                    "AVAILABLE" to "🟢 স্টক আছে",
                    "LOW_STOCK" to "🟡 কম স্টক",
                    "EXPIRED" to "🔴 মেয়াদ শেষ",
                    "OUT_OF_STOCK" to "⚪ স্টক নাই"
                )
                statusOptions.forEach { (code, label) ->
                    FilterChip(
                        selected = state.stockStatusFilter == code,
                        onClick = { onStatusFilterChange(code) },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
        }
    }
}

// ================= MEDICINE LIST TAB =================
@Composable
private fun MedicineListTabContent(
    state: InventoryUiState,
    currentUserRole: String,
    onViewDetails: (MedicineEntity) -> Unit,
    onEdit: (MedicineEntity) -> Unit,
    onAddStock: (MedicineEntity) -> Unit,
    onAdjustStock: (MedicineEntity) -> Unit,
    onDeactivate: (String) -> Unit
) {
    val filteredMedicines = remember(state.medicines, state.searchQuery, state.stockStatusFilter, state.companyFilter, state.categoryFilter) {
        state.medicines.filter { item ->
            val med = item.medicine
            val queryMatch = state.searchQuery.isBlank() ||
                med.name.contains(state.searchQuery, ignoreCase = true) ||
                med.genericName.contains(state.searchQuery, ignoreCase = true) ||
                med.brandName.contains(state.searchQuery, ignoreCase = true) ||
                med.companyName.contains(state.searchQuery, ignoreCase = true) ||
                med.barcode == state.searchQuery ||
                med.productCode == state.searchQuery

            val statusMatch = when (state.stockStatusFilter) {
                "AVAILABLE" -> item.validStock > 0
                "LOW_STOCK" -> item.isLowStock
                "EXPIRED" -> item.hasExpiredBatches
                "OUT_OF_STOCK" -> item.isOutOfStock
                else -> true
            }

            queryMatch && statusMatch
        }
    }

    if (filteredMedicines.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("💊", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("কোনো ওষুধ পাওয়া যায়নি", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                Text("নতুন ওষুধ যোগ করুন বা ফিল্টার পরিবর্তন করুন", fontSize = 13.sp, color = Color(0xFF94A3B8))
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredMedicines, key = { it.medicine.medicineId }) { item ->
                MedicineMasterRowCard(
                    item = item,
                    currentUserRole = currentUserRole,
                    onViewDetails = { onViewDetails(item.medicine) },
                    onEdit = { onEdit(item.medicine) },
                    onAddStock = { onAddStock(item.medicine) },
                    onAdjustStock = { onAdjustStock(item.medicine) },
                    onDeactivate = { onDeactivate(item.medicine.medicineId) }
                )
            }
        }
    }
}

@Composable
private fun MedicineMasterRowCard(
    item: MedicineMasterItem,
    currentUserRole: String,
    onViewDetails: () -> Unit,
    onEdit: () -> Unit,
    onAddStock: () -> Unit,
    onAdjustStock: () -> Unit,
    onDeactivate: () -> Unit
) {
    val med = item.medicine
    val isCashier = currentUserRole == "Cashier"

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Status Indicator Circle
            val statusColor = when {
                item.isOutOfStock -> Color(0xFF94A3B8)
                item.hasExpiredBatches -> Color(0xFFEF4444)
                item.isLowStock -> Color(0xFFF59E0B)
                else -> Color(0xFF10B981)
            }
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(statusColor, CircleShape)
            )

            // Main Info
            Column(modifier = Modifier.weight(1.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(med.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                    Surface(
                        color = Color(0xFFE0F2FE),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(med.strength, fontSize = 11.sp, color = Color(0xFF0369A1), modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                    if (med.isPrescriptionRequired) {
                        Text("℞", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text("${med.genericName} • ${med.companyName}", fontSize = 12.sp, color = Color(0xFF64748B), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (med.barcode.isNotBlank()) {
                    Text("Barcode: ${med.barcode}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                }
            }

            // Pricing Info
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(100.dp)) {
                Text("৳${med.sellingPrice}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F766E))
                if (!isCashier) {
                    Text("ক্রয়: ৳${med.unitCost}", fontSize = 11.sp, color = Color(0xFF64748B))
                }
            }

            // Stock Badge
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(90.dp)) {
                Surface(
                    color = when {
                        item.isOutOfStock -> Color(0xFFF1F5F9)
                        item.isLowStock -> Color(0xFFFEF3C7)
                        else -> Color(0xFFD1FAE5)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${item.validStock} ${med.unit}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = when {
                            item.isOutOfStock -> Color(0xFF64748B)
                            item.isLowStock -> Color(0xFFD97706)
                            else -> Color(0xFF047857)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (item.earliestBatch != null) {
                    Text("মেয়াদ: ${item.earliestBatch.expiryDate}", fontSize = 11.sp, color = Color(0xFF64748B))
                }
            }

            // Quick Actions
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onViewDetails) {
                    Text("👁️", fontSize = 16.sp)
                }
                if (!isCashier) {
                    IconButton(onClick = onAddStock) {
                        Text("📦", fontSize = 16.sp)
                    }
                    IconButton(onClick = onAdjustStock) {
                        Text("🔧", fontSize = 16.sp)
                    }
                    IconButton(onClick = onEdit) {
                        Text("✏️", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

// ================= BATCH & EXPIRY TAB =================
@Composable
private fun BatchExpiryTabContent(
    state: InventoryUiState,
    onExpiryFilterChange: (Int) -> Unit,
    onAddStock: (MedicineEntity) -> Unit
) {
    val now = System.currentTimeMillis()
    val filterDaysMs = state.expiryFilterDays * 86400000L
    val targetThresholdMs = now + filterDaysMs

    val allBatches = state.medicines.flatMap { item ->
        val batches = item.totalBatchesCount
        val med = item.medicine
        // Map batches for display
        listOf(item)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Filter Days Chips
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("মেয়াদ ফিল্টার:", fontSize = 13.sp, color = Color(0xFF64748B))
            val daysList = listOf(0 to "🔴 মেয়াদ শেষ", 7 to "৭ দিন", 30 to "৩০ দিন", 60 to "৬০ দিন", 90 to "৯০ দিন")
            daysList.forEach { (days, label) ->
                FilterChip(
                    selected = state.expiryFilterDays == days,
                    onClick = { onExpiryFilterChange(days) },
                    label = { Text(label, fontSize = 12.sp) }
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.medicines) { item ->
                if (item.earliestBatch != null) {
                    val batch = item.earliestBatch
                    val isExpired = batch.expiryMillis <= now
                    val isExpiringSoon = !isExpired && (batch.expiryMillis <= targetThresholdMs)

                    if (state.expiryFilterDays == 0 && isExpired || state.expiryFilterDays > 0 && (isExpired || isExpiringSoon)) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (isExpired) "🔴" else "🟠",
                                    fontSize = 20.sp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.medicine.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("ব্যাচ: ${batch.batchNumber} • কোম্পানি: ${item.medicine.companyName}", fontSize = 12.sp, color = Color(0xFF64748B))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        color = if (isExpired) Color(0xFFFEE2E2) else Color(0xFFFEF3C7),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = if (isExpired) "মেয়াদ শেষ: ${batch.expiryDate}" else "মেয়াদউত্তীর্ণ হবে: ${batch.expiryDate}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isExpired) Color(0xFFDC2626) else Color(0xFFD97706),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("স্টক: ${batch.stockQuantity} ${item.medicine.unit} (মূল্য: ৳${batch.stockQuantity * batch.purchaseCost})", fontSize = 12.sp, color = Color(0xFF64748B))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= LOW STOCK TAB =================
@Composable
private fun LowStockTabContent(
    state: InventoryUiState,
    onAddStock: (MedicineEntity) -> Unit
) {
    val lowStockItems = state.medicines.filter { it.isLowStock || it.isOutOfStock }

    if (lowStockItems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✅", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("সকল ওষুধের পর্যাপ্ত স্টক রয়েছে", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(lowStockItems) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(if (item.isOutOfStock) "⚪" else "🟡", fontSize = 20.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.medicine.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("জেনেরিক: ${item.medicine.genericName} • কোম্পানি: ${item.medicine.companyName}", fontSize = 12.sp, color = Color(0xFF64748B))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("বর্তমান স্টক: ${item.validStock}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFDC2626))
                            Text("ন্যূনতম স্টক সীমা: ${item.medicine.minimumStock}", fontSize = 12.sp, color = Color(0xFF64748B))
                            Text("প্রস্তাবিত অর্ডার: ${item.medicine.reorderQuantity} টি", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F766E))
                        }
                        Button(
                            onClick = { onAddStock(item.medicine) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("📦 স্টক যোগ", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ================= STOCK LOGS TAB =================
@Composable
private fun StockLogsTabContent(state: InventoryUiState) {
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    if (state.recentStockMovements.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("কোনো স্টক ট্রানজ্যাকশন হিস্ট্রি পাওয়া যায়নি", color = Color(0xFF64748B))
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.recentStockMovements) { mov ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val icon = when (mov.movementType) {
                            "PURCHASE", "OPENING_STOCK" -> "📥"
                            "SALE" -> "🛒"
                            "ADJUSTMENT" -> "🔧"
                            else -> "🔄"
                        }
                        Text(icon, fontSize = 20.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mov.medicineName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("ধরণ: ${mov.movementType} • ব্যাচ: ${mov.batchNumber} • কারণ: ${mov.reason}", fontSize = 12.sp, color = Color(0xFF64748B))
                            Text("${dateFormat.format(Date(mov.timestamp))} • ব্যবহারকারী: ${mov.userName}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val qtyText = if (mov.quantityChanged > 0) "+${mov.quantityChanged}" else "${mov.quantityChanged}"
                            Text(
                                text = qtyText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (mov.quantityChanged > 0) Color(0xFF047857) else Color(0xFFDC2626)
                            )
                            Text("পূর্বের স্টক: ${mov.previousStock} ➔ নতুন: ${mov.newStock}", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                    }
                }
            }
        }
    }
}

// ================= ADD / EDIT MEDICINE DIALOG =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditMedicineDialog(
    editingMedicine: MedicineEntity?,
    allCompanies: List<CompanyEntity>,
    allGenerics: List<GenericEntity>,
    allCategories: List<CategoryEntity>,
    duplicateWarning: MedicineEntity?,
    pendingSave: MedicineEntity?,
    onGenerateBarcode: () -> String,
    onSave: (MedicineEntity, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(editingMedicine?.name ?: "") }
    var genericName by remember { mutableStateOf(editingMedicine?.genericName ?: "") }
    var brandName by remember { mutableStateOf(editingMedicine?.brandName ?: "") }
    var companyName by remember { mutableStateOf(editingMedicine?.companyName ?: "Beximco Pharmaceuticals") }
    var strength by remember { mutableStateOf(editingMedicine?.strength ?: "500mg") }
    var dosageForm by remember { mutableStateOf(editingMedicine?.dosageForm ?: "Tablet") }
    var categoryId by remember { mutableStateOf(editingMedicine?.categoryId ?: "CAT-001") }
    var barcode by remember { mutableStateOf(editingMedicine?.barcode ?: "") }
    var productCode by remember { mutableStateOf(editingMedicine?.productCode ?: "") }
    var purchasePrice by remember { mutableStateOf(editingMedicine?.unitCost?.toString() ?: "10.0") }
    var salePrice by remember { mutableStateOf(editingMedicine?.sellingPrice?.toString() ?: "15.0") }
    var minStock by remember { mutableStateOf(editingMedicine?.minimumStock?.toString() ?: "20") }
    var reorderQty by remember { mutableStateOf(editingMedicine?.reorderQuantity?.toString() ?: "50") }
    var showMoreInfo by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (editingMedicine != null) "✏️ ওষুধ সম্পাদনা করুন" else "💊 নতুন ওষুধ যোগ করুন",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F766E)
                )

                if (duplicateWarning != null && pendingSave != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("⚠️ এই ওষুধটি আগে থেকেই তালিকায় আছে!", fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                            Text("নাম: ${duplicateWarning.name} • কোম্পানি: ${duplicateWarning.companyName} • শক্তি: ${duplicateWarning.strength}", fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onSave(pendingSave, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("তারপরও যোগ করুন", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("বাতিল করুন", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("ওষুধের নাম *") },
                        modifier = Modifier.fillMaxWidth().testTag("medicine_name_input"),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = genericName,
                            onValueChange = { genericName = it },
                            label = { Text("জেনেরিক নাম") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = strength,
                            onValueChange = { strength = it },
                            label = { Text("শক্তি (e.g. 500mg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            label = { Text("কোম্পানি *") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = dosageForm,
                            onValueChange = { dosageForm = it },
                            label = { Text("ডোজ ফরম (Tablet/Syrup)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = purchasePrice,
                            onValueChange = { purchasePrice = it },
                            label = { Text("ক্রয়মূল্য (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = salePrice,
                            onValueChange = { salePrice = it },
                            label = { Text("বিক্রয়মূল্য (৳) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = barcode,
                            onValueChange = { barcode = it },
                            label = { Text("বারকোড") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Button(
                            onClick = { barcode = onGenerateBarcode() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("বারকোড তৈরি", fontSize = 11.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minStock,
                            onValueChange = { minStock = it },
                            label = { Text("কম স্টকের সীমা") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = reorderQty,
                            onValueChange = { reorderQty = it },
                            label = { Text("রিওর্ডার পরিমাণ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("বাতিল")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val pPrice = purchasePrice.toDoubleOrNull() ?: 0.0
                                val sPrice = salePrice.toDoubleOrNull() ?: 0.0
                                val mStock = minStock.toIntOrNull() ?: 10
                                val rQty = reorderQty.toIntOrNull() ?: 20

                                val medId = editingMedicine?.medicineId ?: "MED-${System.currentTimeMillis().toString().takeLast(6)}"
                                val med = MedicineEntity(
                                    medicineId = medId,
                                    name = name.ifBlank { "Unassigned Medicine" },
                                    genericName = genericName.ifBlank { "Paracetamol" },
                                    brandName = brandName.ifBlank { name },
                                    companyName = companyName.ifBlank { "Beximco Pharmaceuticals" },
                                    dosageForm = dosageForm,
                                    strength = strength,
                                    barcode = barcode,
                                    productCode = productCode.ifBlank { "PROD-${(100..999).random()}" },
                                    sellingPrice = sPrice,
                                    unitCost = pPrice,
                                    minimumStock = mStock,
                                    reorderQuantity = rQty
                                )
                                onSave(med, false)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            modifier = Modifier.testTag("save_medicine_confirm_button")
                        ) {
                            Text("সংরক্ষণ করুন")
                        }
                    }
                }
            }
        }
    }
}

// ================= ADD BATCH STOCK DIALOG =================
@Composable
private fun AddStockDialog(
    medicine: MedicineEntity,
    onAddStock: (medId: String, batchNum: String, expDate: String, expMillis: Long, pPrice: Double, sPrice: Double, qty: Int, isOpening: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var batchNumber by remember { mutableStateOf("BATCH-${(100..999).random()}") }
    var expiryDate by remember { mutableStateOf("12/2027") }
    var purchasePrice by remember { mutableStateOf(medicine.unitCost.toString()) }
    var salePrice by remember { mutableStateOf(medicine.sellingPrice.toString()) }
    var quantity by remember { mutableStateOf("100") }
    var isOpeningStock by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(0.9f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("📦 স্টক যোগ করুন (${medicine.name})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))

                OutlinedTextField(
                    value = batchNumber,
                    onValueChange = { batchNumber = it },
                    label = { Text("ব্যাচ নম্বর *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("মেয়াদ (MM/YYYY)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("পরিমাণ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = purchasePrice,
                        onValueChange = { purchasePrice = it },
                        label = { Text("ক্রয়মূল্য (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = salePrice,
                        onValueChange = { salePrice = it },
                        label = { Text("বিক্রয়মূল্য (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isOpeningStock, onCheckedChange = { isOpeningStock = it })
                    Text("এটি ওপেনিং স্টক হিসেবে রাখুন", fontSize = 13.sp)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("বাতিল") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val qtyInt = quantity.toIntOrNull() ?: 0
                            val pPrice = purchasePrice.toDoubleOrNull() ?: medicine.unitCost
                            val sPrice = salePrice.toDoubleOrNull() ?: medicine.sellingPrice
                            val expMillis = System.currentTimeMillis() + 500L * 86400000L
                            onAddStock(medicine.medicineId, batchNumber, expiryDate, expMillis, pPrice, sPrice, qtyInt, isOpeningStock)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
                    ) {
                        Text("স্টক যোগ করুন")
                    }
                }
            }
        }
    }
}

// ================= STOCK ADJUSTMENT DIALOG =================
@Composable
private fun StockAdjustmentDialog(
    medicine: MedicineEntity,
    batches: List<MedicineBatchEntity>,
    selectedBatch: MedicineBatchEntity?,
    onSelectBatch: (MedicineBatchEntity) -> Unit,
    onSubmit: (medId: String, batchId: String, newQty: Int, reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    var newQty by remember { mutableStateOf(selectedBatch?.stockQuantity?.toString() ?: "0") }
    var reason by remember { mutableStateOf("Physical count (গণনা কম/বেশি)") }

    val reasonOptions = listOf(
        "Physical count (গণনা কম/বেশি)",
        "Damage (ক্ষতিগ্রস্ত)",
        "Lost (হারানো)",
        "Expired (মেয়াদউত্তীর্ণ)",
        "Broken (ভাঙা)",
        "Correction (সংশোধন)"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(0.9f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("🔧 স্টক ঠিক করুন (${medicine.name})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))

                if (batches.isEmpty()) {
                    Text("কোনো ব্যাচ পাওয়া যায়নি। আগে স্টক যোগ করুন।", color = Color.Red)
                } else {
                    Text("ব্যাচ নির্বাচন করুন:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        batches.forEach { b ->
                            FilterChip(
                                selected = selectedBatch?.batchId == b.batchId,
                                onClick = {
                                    onSelectBatch(b)
                                    newQty = b.stockQuantity.toString()
                                },
                                label = { Text("${b.batchNumber} (স্টক: ${b.stockQuantity})", fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = newQty,
                        onValueChange = { newQty = it },
                        label = { Text("নতুন সঠিক স্টক পরিমাণ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("সমন্বয়ের কারণ:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        reasonOptions.forEach { r ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { reason = r }
                                    .padding(vertical = 2.dp)
                            ) {
                                RadioButton(selected = reason == r, onClick = { reason = r })
                                Text(r, fontSize = 13.sp)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("বাতিল") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val bId = selectedBatch?.batchId ?: ""
                            val qInt = newQty.toIntOrNull() ?: 0
                            if (bId.isNotBlank()) {
                                onSubmit(medicine.medicineId, bId, qInt, reason)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        enabled = selectedBatch != null
                    ) {
                        Text("ঠিক করুন")
                    }
                }
            }
        }
    }
}

// ================= MEDICINE DETAILS DIALOG =================
@Composable
private fun MedicineDetailsDialog(
    medicine: MedicineEntity,
    batches: List<MedicineBatchEntity>,
    movements: List<StockMovementEntity>,
    onDismiss: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📋 ${medicine.name} (${medicine.strength})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
                    IconButton(onClick = onDismiss) { Text("❌") }
                }

                Text("জেনেরিক: ${medicine.genericName} • কোম্পানি: ${medicine.companyName} • বারকোড: ${medicine.barcode}", fontSize = 12.sp, color = Color(0xFF64748B))

                Divider()

                Text("ব্যাচ তালিকা (${batches.size} টি ব্যাচ):", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                LazyColumn(modifier = Modifier.height(140.dp)) {
                    items(batches) { b ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${b.batchNumber} (মেয়াদ: ${b.expiryDate})", fontSize = 13.sp)
                            Text("স্টক: ${b.stockQuantity} | ক্রয়: ৳${b.purchaseCost} | বিক্রয়: ৳${b.salePrice}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Divider()

                Text("স্টক মুভমেন্ট ও অডিট হিস্ট্রি:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(movements) { mov ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("${mov.movementType} (${mov.reason})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(dateFormat.format(Date(mov.timestamp)), fontSize = 11.sp, color = Color(0xFF94A3B8))
                            }
                            Text(
                                text = "${mov.quantityChanged} (পূর্বের: ${mov.previousStock} ➔ ${mov.newStock})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (mov.quantityChanged > 0) Color(0xFF047857) else Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ================= EXCEL IMPORT DIALOG =================
@Composable
private fun ExcelImportDialog(
    state: InventoryUiState,
    onRawInputChanged: (String) -> Unit,
    onParse: () -> Unit,
    onExecuteImport: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("📥 Excel থেকে ১০,০০০+ ওষুধ ইম্পোর্ট করুন", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))

                when (state.excelImportStep) {
                    1 -> {
                        Text("Excel বা CSV ফাইলের ডেটা নিচের বক্সে পেস্ট করুন (কলাম: Medicine Name, Generic Name, Company, Strength, Dosage Form, Barcode, Purchase Price, Sale Price, Minimum Stock):", fontSize = 13.sp, color = Color(0xFF64748B))
                        OutlinedTextField(
                            value = state.excelRawInput,
                            onValueChange = onRawInputChanged,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            placeholder = { Text("Napa 500mg, Paracetamol, Beximco, 500mg, Tablet, 8801234567891, 10, 15, 20\nSeclo 20mg, Omeprazole, Square, 20mg, Capsule, 8801234567894, 45, 60, 20") }
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = onDismiss) { Text("বাতিল") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onParse,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
                            ) {
                                Text("প্রিভিউ ও যাচাই করুন")
                            }
                        }
                    }
                    2 -> {
                        val preview = state.excelPreview
                        if (preview != null) {
                            Text("প্রিভিউ ফলাফল:", fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("মোট সারি: ${preview.totalRows}", fontSize = 13.sp)
                                Text("সঠিক: ${preview.validRows}", fontSize = 13.sp, color = Color(0xFF047857))
                                Text("ভুল: ${preview.errorRows}", fontSize = 13.sp, color = Color(0xFFDC2626))
                            }
                            if (preview.validationErrors.isNotEmpty()) {
                                Text("ভুলসমূহ:", fontWeight = FontWeight.Bold, color = Color(0xFFDC2626), fontSize = 13.sp)
                                LazyColumn(modifier = Modifier.height(100.dp)) {
                                    items(preview.validationErrors) { err ->
                                        Text("Row ${err.rowNumber}: ${err.field} - ${err.message}", fontSize = 11.sp, color = Color(0xFFDC2626))
                                    }
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = onDismiss) { Text("বাতিল") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onExecuteImport,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                                enabled = (preview?.validRows ?: 0) > 0
                            ) {
                                Text("ইম্পোর্ট সম্পন্ন করুন (${preview?.validRows ?: 0} টি)")
                            }
                        }
                    }
                    3 -> {
                        Text("ইম্পোর্ট হচ্ছে... অনুগ্রহ করে অপেক্ষা করুন", fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = { if (state.excelImportTotalCount > 0) state.excelImportProgressCount.toFloat() / state.excelImportTotalCount.toFloat() else 0f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("${state.excelImportProgressCount} / ${state.excelImportTotalCount} টি ওষুধ যোগ হয়েছে", fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                    4 -> {
                        Text("✅ ১০,০০০+ ওষুধ সফলভাবে ডাটাবেজে যুক্ত করা হয়েছে!", fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("বন্ধ করুন")
                        }
                    }
                }
            }
        }
    }
}
