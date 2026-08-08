package com.example.ui.screens.supplier

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.PurchaseInvoiceEntity
import com.example.data.entity.PurchaseReturnEntity
import com.example.data.entity.SupplierEntity
import com.example.data.entity.SupplierLedgerEntity
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.SupplierUiState
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SupplierManagementScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val supplierState by viewModel.supplierUiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp)
    ) {
        // Top Header
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🏢 সরবরাহকারী ব্যবস্থাপনা (Supplier Master)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "বাংলাদেশ ফার্মেসী এডিশন • সাপ্লায়ার তথ্য, পেমেন্ট ও লেজার ট্র্যাকিং",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Button(
                    onClick = { viewModel.showAddSupplierModal(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_supplier_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Supplier", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("নতুন সরবরাহকারী যোগ করুন", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status Banner
        supplierState.statusMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = msg, color = Color(0xFF1D4ED8), fontWeight = FontWeight.Medium)
                }
            }
        }

        // Main Layout: Split 2 columns (Left: Supplier List & Search, Right: Supplier Detailed Profile)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LEFT COLUMN: Supplier List & Search
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = supplierState.searchQuery,
                        onValueChange = { viewModel.onSupplierSearchQueryChanged(it) },
                        placeholder = { Text("খুঁজুন (নাম, কোম্পানি, ফোন)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("supplier_search_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "মোট সরবরাহকারী: ${supplierState.suppliers.size} জন",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (supplierState.suppliers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("কোন সরবরাহকারী পাওয়া যায়নি", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(supplierState.suppliers) { supplier ->
                                val isSelected = supplierState.selectedSupplier?.supplierId == supplier.supplierId
                                SupplierCardItem(
                                    supplier = supplier,
                                    isSelected = isSelected,
                                    onClick = { viewModel.selectSupplier(supplier) }
                                )
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: Supplier Profile Detail
            val selectedSupplier = supplierState.selectedSupplier
            if (selectedSupplier != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight()
                ) {
                    SupplierDetailProfileView(
                        supplier = selectedSupplier,
                        supplierState = supplierState,
                        viewModel = viewModel
                    )
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("সরবরাহকারী নির্বাচন করুন বা নতুন সরবরাহকারী যোগ করুন", color = Color.Gray)
                    }
                }
            }
        }
    }

    // Modals
    if (supplierState.showAddSupplierModal) {
        AddEditSupplierModal(
            existingSupplier = supplierState.editingSupplier,
            onDismiss = { viewModel.showAddSupplierModal(false) },
            onSave = { name, company, contact, phone, altPhone, email, address, opBal, balType, creditLim, terms, notes ->
                viewModel.saveSupplier(name, company, contact, phone, altPhone, email, address, opBal, balType, creditLim, terms, notes)
            }
        )
    }

    if (supplierState.showPaymentModal) {
        SupplierPaymentModal(
            supplier = supplierState.selectedSupplier,
            isAdvance = supplierState.isAdvancePayment,
            amount = supplierState.paymentAmount,
            method = supplierState.paymentMethod,
            ref = supplierState.paymentRef,
            notes = supplierState.paymentNotes,
            onAmountChange = { viewModel.updatePaymentAmountInput(it) },
            onMethodChange = { viewModel.updatePaymentMethodInput(it) },
            onRefChange = { viewModel.updatePaymentRefInput(it) },
            onNotesChange = { viewModel.updatePaymentNotesInput(it) },
            onDismiss = { viewModel.showSupplierPaymentModal(false) },
            onConfirm = { viewModel.recordSupplierPayment() }
        )
    }
}

@Composable
fun SupplierCardItem(
    supplier: SupplierEntity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isPayable = supplier.currentPayable > 0
    val isAdvance = supplier.currentPayable < 0
    val payableColor = if (isPayable) Color(0xFFDC2626) else if (isAdvance) Color(0xFF16A34A) else Color(0xFF64748B)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFF0F9FF) else Color(0xFFFAFAFA)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFF0284C7) else Color(0xFFE2E8F0),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = supplier.supplierName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                if (supplier.companyName.isNotBlank()) {
                    Text(
                        text = supplier.companyName,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Default.Phone, contentDescription = "Phone", modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = supplier.phone.ifBlank { "N/A" }, fontSize = 12.sp, color = Color.DarkGray)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isPayable) "দেওয়া বাকী (Payable)" else if (isAdvance) "অ্যাডভান্স (Advance)" else "পরিশোধিত",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = payableColor
                )
                Text(
                    text = "৳${String.format("%.2f", kotlin.math.abs(supplier.currentPayable))}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = payableColor
                )
            }
        }
    }
}

@Composable
fun SupplierDetailProfileView(
    supplier: SupplierEntity,
    supplierState: SupplierUiState,
    viewModel: GenusPosViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Supplier Header Info & Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = supplier.supplierName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "${supplier.companyName} • যোগাযোগ: ${supplier.contactPerson.ifBlank { "N/A" }}",
                    fontSize = 13.sp,
                    color = Color(0xFF475569)
                )
                Text(
                    text = "📍 ঠিকানা: ${supplier.address.ifBlank { "N/A" }} | 📞 ${supplier.phone}",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.showAddSupplierModal(true, supplier) },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("সম্পাদনা")
                }

                Button(
                    onClick = { viewModel.showSupplierPaymentModal(true, isAdvance = false) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.Payment, contentDescription = "Pay", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("পেমেন্ট পরিশোধ")
                }

                Button(
                    onClick = { viewModel.showSupplierPaymentModal(true, isAdvance = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Advance", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("অ্যাডভান্স পেমেন্ট")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Balance Overview Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isPayable = supplier.currentPayable > 0
            val balanceColor = if (isPayable) Color(0xFFDC2626) else Color(0xFF16A34A)

            BalanceMiniCard(
                title = "বর্তমান বকেয়া (Current Payable)",
                value = "৳${String.format("%.2f", supplier.currentPayable)}",
                color = balanceColor,
                modifier = Modifier.weight(1f)
            )
            BalanceMiniCard(
                title = "ক্রেডিট লিমিট (Credit Limit)",
                value = "৳${String.format("%.2f", supplier.creditLimit)}",
                color = Color(0xFF0284C7),
                modifier = Modifier.weight(1f)
            )
            BalanceMiniCard(
                title = "পেমেন্ট শর্ত (Terms)",
                value = supplier.paymentTerms.ifBlank { "NET 30" },
                color = Color(0xFF475569),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            val tabs = listOf(
                "PURCHASES" to "ক্রয় ইতিহাস (${supplierState.supplierPurchases.size})",
                "LEDGER" to "লেজার স্টেটমেন্ট (${supplierState.supplierLedger.size})",
                "RETURNS" to "ক্রয় ফেরত (${supplierState.supplierReturns.size})"
            )

            tabs.forEach { (tabKey, tabLabel) ->
                val isSelected = supplierState.profileTab == tabKey
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) Color.White else Color.Transparent)
                        .clickable { viewModel.onSupplierProfileTabChanged(tabKey) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tabLabel,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color(0xFF0284C7) else Color(0xFF64748B)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Content Display
        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            when (supplierState.profileTab) {
                "PURCHASES" -> SupplierPurchasesTab(purchases = supplierState.supplierPurchases)
                "LEDGER" -> SupplierLedgerTab(ledgerEntries = supplierState.supplierLedger)
                "RETURNS" -> SupplierReturnsTab(returns = supplierState.supplierReturns)
            }
        }
    }
}

@Composable
fun BalanceMiniCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        modifier = modifier
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 16.sp, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SupplierPurchasesTab(purchases: List<PurchaseInvoiceEntity>) {
    if (purchases.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("এই সরবরাহকারীর কোন ক্রয় ইনভয়েস নেই", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(purchases) { purchase ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "চালান #${purchase.purchaseNo}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "তারিখ: ${purchase.purchaseDate} | রিফ: ${purchase.referenceNo.ifBlank { "N/A" }}", fontSize = 12.sp, color = Color.Gray)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "মোট: ৳${String.format("%.2f", purchase.netTotal)}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "পরিশোধ: ৳${String.format("%.2f", purchase.paidAmount)} | বাকি: ৳${String.format("%.2f", purchase.dueAmount)}",
                                fontSize = 12.sp,
                                color = if (purchase.dueAmount > 0) Color(0xFFDC2626) else Color(0xFF16A34A)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupplierLedgerTab(ledgerEntries: List<SupplierLedgerEntity>) {
    val sdf = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    if (ledgerEntries.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("কোন লেজার এন্ট্রি পাওয়া যায়নি", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ledgerEntries) { entry ->
                val isCredit = entry.creditAmount > 0
                val amountColor = if (isCredit) Color(0xFFDC2626) else Color(0xFF16A34A)

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = entry.transactionType,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = sdf.format(Date(entry.timestamp)),
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = "নোট: ${entry.notes} (রিফ: ${entry.referenceNo.ifBlank { "N/A" }})",
                                fontSize = 12.sp,
                                color = Color(0xFF475569)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isCredit) "+৳${String.format("%.2f", entry.creditAmount)} (Payable)" else "-৳${String.format("%.2f", entry.debitAmount)} (Paid)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = amountColor
                            )
                            Text(
                                text = "ব্যালেন্স: ৳${String.format("%.2f", entry.balanceAfter)}",
                                fontSize = 12.sp,
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupplierReturnsTab(returns: List<PurchaseReturnEntity>) {
    if (returns.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("কোন ক্রয় ফেরত রেকর্ড পাওয়া যায়নি", color = Color.Gray)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(returns) { ret ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "ফেরত মেমো #${ret.returnNo}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "তারিখ: ${ret.returnDate} | নোট: ${ret.notes}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Text(
                            text = "-৳${String.format("%.2f", ret.totalReturnAmount)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF16A34A)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditSupplierModal(
    existingSupplier: SupplierEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, company: String, contact: String, phone: String, altPhone: String, email: String, address: String, opBal: Double, balType: String, creditLim: Double, terms: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf(existingSupplier?.supplierName ?: "") }
    var companyName by remember { mutableStateOf(existingSupplier?.companyName ?: "") }
    var contactPerson by remember { mutableStateOf(existingSupplier?.contactPerson ?: "") }
    var phone by remember { mutableStateOf(existingSupplier?.phone ?: "") }
    var altPhone by remember { mutableStateOf(existingSupplier?.alternativePhone ?: "") }
    var email by remember { mutableStateOf(existingSupplier?.email ?: "") }
    var address by remember { mutableStateOf(existingSupplier?.address ?: "") }
    var openingBalance by remember { mutableStateOf(existingSupplier?.openingBalance?.toString() ?: "0") }
    var balanceType by remember { mutableStateOf(existingSupplier?.balanceType ?: "PAYABLE") }
    var creditLimit by remember { mutableStateOf(existingSupplier?.creditLimit?.toString() ?: "50000") }
    var paymentTerms by remember { mutableStateOf(existingSupplier?.paymentTerms ?: "NET 30") }
    var notes by remember { mutableStateOf(existingSupplier?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingSupplier == null) "নতুন সরবরাহকারী যোগ করুন" else "সরবরাহকারী সম্পাদনা") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("সরবরাহকারী নাম (Supplier Name) *") },
                    modifier = Modifier.fillMaxWidth().testTag("supplier_name_input"),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("কোম্পানির নাম (Company)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = contactPerson,
                        onValueChange = { contactPerson = it },
                        label = { Text("যোগাযোগ ব্যক্তি (Contact Person)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("মোবাইল নম্বর (Phone) *") },
                        modifier = Modifier.weight(1f).testTag("supplier_phone_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = altPhone,
                        onValueChange = { altPhone = it },
                        label = { Text("বিকল্প ফোন (Alt Phone)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("ঠিকানা (Address)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (existingSupplier == null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = openingBalance,
                            onValueChange = { openingBalance = it },
                            label = { Text("প্রারম্ভিক ব্যালেন্স (Opening Bal)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = balanceType == "PAYABLE",
                                onClick = { balanceType = "PAYABLE" },
                                label = { Text("বকেয়া (Payable)") }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            FilterChip(
                                selected = balanceType == "ADVANCE",
                                onClick = { balanceType = "ADVANCE" },
                                label = { Text("অ্যাডভান্স (Advance)") }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = creditLimit,
                        onValueChange = { creditLimit = it },
                        label = { Text("ক্রেডিট সীমা (Credit Limit ৳)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = paymentTerms,
                        onValueChange = { paymentTerms = it },
                        label = { Text("পেমেন্ট শর্ত (e.g. NET 15, NET 30)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("নোট / বিবরণ (Notes)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name, companyName, contactPerson, phone, altPhone, email, address,
                        openingBalance.toDoubleOrNull() ?: 0.0, balanceType,
                        creditLimit.toDoubleOrNull() ?: 0.0, paymentTerms, notes
                    )
                },
                modifier = Modifier.testTag("save_supplier_button")
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
fun SupplierPaymentModal(
    supplier: SupplierEntity?,
    isAdvance: Boolean,
    amount: String,
    method: String,
    ref: String,
    notes: String,
    onAmountChange: (String) -> Unit,
    onMethodChange: (String) -> Unit,
    onRefChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    if (supplier == null) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isAdvance) "অ্যাডভান্স পেমেন্ট: ${supplier.supplierName}" else "পেমেন্ট পরিশোধ: ${supplier.supplierName}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "বর্তমান বকেয়া (Payable Balance): ৳${String.format("%.2f", supplier.currentPayable)}",
                    fontWeight = FontWeight.Bold,
                    color = if (supplier.currentPayable > 0) Color(0xFFDC2626) else Color(0xFF16A34A)
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = { Text(if (isAdvance) "অ্যাডভান্স টাকার পরিমাণ (৳) *" else "পরিশোধের পরিমাণ (৳) *") },
                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input"),
                    singleLine = true
                )

                Text("পেমেন্ট মাধ্যম (Payment Method):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("CASH" to "ক্যাশ", "BANK" to "ব্যাংক", "BKASH" to "বিকাশ", "NAGAD" to "নগদ").forEach { (mKey, mLabel) ->
                        FilterChip(
                            selected = method == mKey,
                            onClick = { onMethodChange(mKey) },
                            label = { Text(mLabel) }
                        )
                    }
                }

                OutlinedTextField(
                    value = ref,
                    onValueChange = onRefChange,
                    label = { Text("রেফারেন্স / চেক / ট্রানজেকশন নম্বর") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = onNotesChange,
                    label = { Text("নোট / বিবরণ") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = if (isAdvance) Color(0xFFD97706) else Color(0xFF16A34A)),
                modifier = Modifier.testTag("confirm_supplier_payment_button")
            ) {
                Text("পেমেন্ট নিশ্চিত করুন")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}
