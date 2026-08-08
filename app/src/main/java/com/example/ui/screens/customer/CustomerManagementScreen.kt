package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CustomerEntity
import com.example.data.entity.CustomerLedgerEntity
import com.example.data.entity.InvoiceEntity
import com.example.data.entity.SalesReturnEntity
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.CustomerUiState
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerManagementScreen(
    viewModel: GenusPosViewModel
) {
    val customerUiState by viewModel.customerUiState.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isBn = currentLanguage == Language.BENGALI

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "👤", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isBn) "কাস্টমার ম্যানেজমেন্ট" else "Customer Management",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (isBn) "কাস্টমার তালিকা, লেজার ও প্রফাইল" else "Customer Directory, Ledger & Profile",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                },
                actions = {
                    Button(
                        onClick = { viewModel.openAddCustomerModal() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isBn) "+ নতুন কাস্টমার" else "+ New Customer", fontSize = 13.sp)
                    }
                }
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8FAFC))
        ) {
            // Left Column: Customer Directory & Search List
            Column(
                modifier = Modifier
                    .width(360.dp)
                    .fillMaxHeight()
                    .border(1.dp, Color(0xFFE2E8F0))
                    .background(Color.White)
                    .padding(12.dp)
            ) {
                OutlinedTextField(
                    value = customerUiState.searchQuery,
                    onValueChange = { viewModel.onCustomerMasterSearchQueryChanged(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(if (isBn) "কাস্টমারের নাম / ফোন খুঁজুন..." else "Search name / phone...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (customerUiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onCustomerMasterSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, contentDescription = null)
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                val totalCount = customerUiState.customers.size
                val totalDue = customerUiState.customers.sumOf { it.dueBalance }

                Surface(
                    color = Color(0xFFEFF6FF),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = if (isBn) "মোট কাস্টমার" else "Total Customers", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "$totalCount জন", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = if (isBn) "মোট পাওনা (Due)" else "Total Due Receivable", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = "৳${String.format(Locale.ENGLISH, "%,.2f", totalDue)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (totalDue > 0) Color(0xFFDC2626) else Color(0xFF059669)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(customerUiState.customers) { customer ->
                        val isSelected = customerUiState.selectedCustomer?.customerId == customer.customerId
                        CustomerCardItem(
                            customer = customer,
                            isSelected = isSelected,
                            isBn = isBn,
                            onClick = { viewModel.selectCustomerForProfile(customer) }
                        )
                    }
                }
            }

            // Right Column: Customer Details & Profile Tabs
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp)
            ) {
                val selectedCustomer = customerUiState.selectedCustomer
                if (selectedCustomer != null) {
                    CustomerProfileDetailView(
                        customer = selectedCustomer,
                        uiState = customerUiState,
                        isBn = isBn,
                        onTabSelected = { viewModel.selectCustomerProfileTab(it) },
                        onEdit = { viewModel.openAddCustomerModal(selectedCustomer) },
                        onDeactivate = { viewModel.deactivateCustomer(selectedCustomer.customerId) }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "👤", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isBn) "বামপাশের তালিকা থেকে কাস্টমার নির্বাচন করুন" else "Select a customer from the left list",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal to Add/Edit Customer
    if (customerUiState.showAddEditModal) {
        AddEditCustomerDialog(
            editingCustomer = customerUiState.editingCustomer,
            validationError = customerUiState.validationError,
            isSaving = customerUiState.isSaving,
            isBn = isBn,
            onDismiss = { viewModel.closeAddCustomerModal() },
            onSave = { viewModel.saveCustomerMaster(it) }
        )
    }
}

@Composable
fun CustomerCardItem(
    customer: CustomerEntity,
    isSelected: Boolean,
    isBn: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) EmeraldPrimary.copy(alpha = 0.12f) else Color.White,
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldPrimary) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isSelected) EmeraldDark else Color(0xFFE0F2FE), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = customer.name.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else Color(0xFF0369A1),
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customer.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "📱 ${customer.phone}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                if (customer.customerType.isNotBlank()) {
                    Text(
                        text = "🏷️ ${customer.customerType}",
                        fontSize = 10.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (customer.dueBalance > 0) {
                    Text(
                        text = "৳${String.format(Locale.ENGLISH, "%,.2f", customer.dueBalance)}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626),
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (isBn) "বকেয়া" else "Due",
                        fontSize = 10.sp,
                        color = Color(0xFFDC2626)
                    )
                } else if (customer.advanceBalance > 0) {
                    Text(
                        text = "৳${String.format(Locale.ENGLISH, "%,.2f", customer.advanceBalance)}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF059669),
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (isBn) "অগ্রিম" else "Advance",
                        fontSize = 10.sp,
                        color = Color(0xFF059669)
                    )
                } else {
                    Text(
                        text = "৳0.00",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = if (isBn) "পরিশোধিত" else "Clear",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun CustomerProfileDetailView(
    customer: CustomerEntity,
    uiState: CustomerUiState,
    isBn: Boolean,
    onTabSelected: (Int) -> Unit,
    onEdit: () -> Unit,
    onDeactivate: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(EmeraldDark, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = customer.name.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = customer.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = if (customer.isActive) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = if (customer.isActive) (if (isBn) "সক্রিয়" else "Active") else (if (isBn) "নিষ্ক্রিয়" else "Inactive"),
                                    color = if (customer.isActive) Color(0xFF065F46) else Color(0xFF991B1B),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "ID: ${customer.customerId} | 📱 ${customer.phone} | ✉️ ${customer.email.ifBlank { "N/A" }}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "📍 ${customer.address.ifBlank { if (isBn) "ঠিকানা নেই" else "No address" }}",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isBn) "এডিট" else "Edit")
                    }
                    if (customer.isActive && customer.customerId != "CUST-WALKIN") {
                        OutlinedButton(
                            onClick = onDeactivate,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isBn) "নিষ্ক্রিয় করুন" else "Deactivate", fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stat Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBadge(
                    label = if (isBn) "বর্তমান বাকি" else "Due Balance",
                    value = "৳${String.format(Locale.ENGLISH, "%,.2f", customer.dueBalance)}",
                    bgColor = Color(0xFFFEF2F2),
                    textColor = Color(0xFFDC2626),
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    label = if (isBn) "অগ্রিম জমা" else "Advance Balance",
                    value = "৳${String.format(Locale.ENGLISH, "%,.2f", customer.advanceBalance)}",
                    bgColor = Color(0xFFECFDF5),
                    textColor = Color(0xFF059669),
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    label = if (isBn) "ক্রেডিট সীমা" else "Credit Limit",
                    value = if (customer.creditLimit > 0) "৳${String.format(Locale.ENGLISH, "%,.2f", customer.creditLimit)}" else (if (isBn) "সীমাহীন" else "Unlimited"),
                    bgColor = Color(0xFFF1F5F9),
                    textColor = Color(0xFF334155),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tab navigation (0: Sales Invoices, 1: Ledger, 2: Sales Returns, 3: Details)
            val tabs = listOf(
                if (isBn) "বিক্রির ইনভয়েস (${uiState.customerInvoices.size})" else "Sales Invoices (${uiState.customerInvoices.size})",
                if (isBn) "লেজার লেনদেন (${uiState.customerLedgers.size})" else "Ledger History (${uiState.customerLedgers.size})",
                if (isBn) "বিক্রি ফেরত (${uiState.customerReturns.size})" else "Sales Returns (${uiState.customerReturns.size})",
                if (isBn) "প্রোফাইল তথ্য" else "Profile Details"
            )

            TabRow(selectedTabIndex = uiState.selectedProfileTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.selectedProfileTab == index,
                        onClick = { onTabSelected(index) },
                        text = { Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tab Content
            when (uiState.selectedProfileTab) {
                0 -> CustomerInvoicesTabContent(invoices = uiState.customerInvoices, isBn = isBn)
                1 -> CustomerLedgerTabContent(ledgers = uiState.customerLedgers, isBn = isBn)
                2 -> CustomerReturnsTabContent(returns = uiState.customerReturns, isBn = isBn)
                3 -> CustomerDetailsTabContent(customer = customer, isBn = isBn)
            }
        }
    }
}

@Composable
fun StatBadge(
    label: String,
    value: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, fontSize = 11.sp, color = Color.Gray)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}

@Composable
fun CustomerInvoicesTabContent(invoices: List<InvoiceEntity>, isBn: Boolean) {
    if (invoices.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(if (isBn) "কোনো ইনভয়েস পাওয়া যায়নি।" else "No invoices found.", color = Color.Gray)
        }
    } else {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(invoices) { inv ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Invoice: ${inv.invoiceNumber}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = sdf.format(Date(inv.timestamp)), fontSize = 11.sp, color = Color.Gray)
                            Text(text = "Payment: ${inv.paymentMethod}", fontSize = 11.sp, color = Color(0xFF475569))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "৳${String.format(Locale.ENGLISH, "%,.2f", inv.totalPayable)}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            if (inv.dueAmount > 0) {
                                Text(text = "Due: ৳${String.format(Locale.ENGLISH, "%,.2f", inv.dueAmount)}", color = Color(0xFFDC2626), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text(text = "Paid", color = Color(0xFF059669), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerLedgerTabContent(ledgers: List<CustomerLedgerEntity>, isBn: Boolean) {
    if (ledgers.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(if (isBn) "কোনো লেজার লেনদেন রেকর্ড করা নেই।" else "No ledger transactions recorded.", color = Color.Gray)
        }
    } else {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ledgers) { leg ->
                val isDebit = leg.type == "SALE" || (leg.type == "OPENING_BALANCE" && leg.debit > 0)
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDebit) Color(0xFFFEF2F2) else Color(0xFFECFDF5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isDebit) "🔴 ${leg.type}" else "🟢 ${leg.type}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isDebit) Color(0xFF991B1B) else Color(0xFF065F46)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                if (leg.referenceNo.isNotBlank()) {
                                    Text(text = "Ref: ${leg.referenceNo}", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                            Text(text = sdf.format(Date(leg.createdAt)), fontSize = 11.sp, color = Color.Gray)
                            if (leg.notes.isNotBlank()) {
                                Text(text = leg.notes, fontSize = 11.sp, color = Color(0xFF475569))
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val amount = if (leg.debit > 0) leg.debit else leg.credit
                            Text(
                                text = "${if (isDebit) "+" else "-"}৳${String.format(Locale.ENGLISH, "%,.2f", amount)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isDebit) Color(0xFFDC2626) else Color(0xFF059669)
                            )
                            Text(
                                text = "Bal: ৳${String.format(Locale.ENGLISH, "%,.2f", leg.balanceAfter)}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerReturnsTabContent(returns: List<SalesReturnEntity>, isBn: Boolean) {
    if (returns.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(if (isBn) "কোনো বিক্রি ফেরত নেই।" else "No sales returns recorded.", color = Color.Gray)
        }
    } else {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(returns) { ret ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Return #: ${ret.returnNo}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Original Inv: ${ret.originalInvoiceId}", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "Method: ${ret.refundMethod}", fontSize = 11.sp, color = Color(0xFFB45309))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "৳${String.format(Locale.ENGLISH, "%,.2f", ret.totalReturnAmount)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFFB45309)
                            )
                            Text(text = ret.refundStatus, fontSize = 10.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerDetailsTabContent(customer: CustomerEntity, isBn: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DetailRow(label = if (isBn) "কাস্টমার আইডি" else "Customer ID", value = customer.customerId)
        DetailRow(label = if (isBn) "পূর্ণ নাম" else "Full Name", value = customer.name)
        DetailRow(label = if (isBn) "মোবাইল নম্বর" else "Mobile Number", value = customer.phone)
        DetailRow(label = if (isBn) "ইমেইল ঠিকানা" else "Email Address", value = customer.email.ifBlank { "N/A" })
        DetailRow(label = if (isBn) "ঠিকানা" else "Address", value = customer.address.ifBlank { "N/A" })
        DetailRow(label = if (isBn) "কাস্টমার টাইপ" else "Customer Type", value = customer.customerType.ifBlank { "Regular" })
        DetailRow(label = if (isBn) "প্রারম্ভিক ব্যালেন্স" else "Opening Balance", value = "৳${customer.openingBalance} (${customer.balanceType})")
        DetailRow(label = if (isBn) "নোট / বিবরণ" else "Notes", value = customer.notes.ifBlank { "N/A" })
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray, fontSize = 13.sp)
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
    }
}

@Composable
fun AddEditCustomerDialog(
    editingCustomer: CustomerEntity?,
    validationError: String?,
    isSaving: Boolean,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onSave: (CustomerEntity) -> Unit
) {
    var name by remember { mutableStateOf(editingCustomer?.name ?: "") }
    var phone by remember { mutableStateOf(editingCustomer?.phone ?: "") }
    var email by remember { mutableStateOf(editingCustomer?.email ?: "") }
    var address by remember { mutableStateOf(editingCustomer?.address ?: "") }
    var customerType by remember { mutableStateOf(editingCustomer?.customerType ?: "Regular") }
    var creditLimitStr by remember { mutableStateOf(if (editingCustomer != null && editingCustomer.creditLimit > 0) editingCustomer.creditLimit.toString() else "0") }
    var openingBalanceStr by remember { mutableStateOf(if (editingCustomer != null && editingCustomer.openingBalance > 0) editingCustomer.openingBalance.toString() else "0") }
    var balanceType by remember { mutableStateOf(editingCustomer?.balanceType ?: "RECEIVABLE") }
    var notes by remember { mutableStateOf(editingCustomer?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingCustomer != null) (if (isBn) "কাস্টমার সম্পাদনা" else "Edit Customer")
                       else (if (isBn) "নতুন কাস্টমার যোগ করুন" else "Add New Customer"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (validationError != null) {
                    Text(text = validationError, color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (isBn) "কাস্টমারের নাম *" else "Customer Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(if (isBn) "মোবাইল নম্বর *" else "Mobile Phone *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(if (isBn) "ইমেইল" else "Email") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = customerType,
                        onValueChange = { customerType = it },
                        label = { Text(if (isBn) "টাইপ (Regular/Wholesale)" else "Customer Type") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(if (isBn) "ঠিকানা" else "Address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = creditLimitStr,
                        onValueChange = { creditLimitStr = it },
                        label = { Text(if (isBn) "ক্রেডিট সীমা (৳)" else "Credit Limit (৳)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    if (editingCustomer == null) {
                        OutlinedTextField(
                            value = openingBalanceStr,
                            onValueChange = { openingBalanceStr = it },
                            label = { Text(if (isBn) "প্রারম্ভিক বকেয়া (৳)" else "Opening Balance (৳)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isBn) "নোট / মন্তব্য" else "Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val custId = editingCustomer?.customerId ?: "CUST-${System.currentTimeMillis().toString().takeLast(6)}"
                    val creditLim = creditLimitStr.toDoubleOrNull() ?: 0.0
                    val openBal = openingBalanceStr.toDoubleOrNull() ?: 0.0
                    val entity = CustomerEntity(
                        customerId = custId,
                        name = name.trim(),
                        phone = phone.trim(),
                        email = email.trim(),
                        address = address.trim(),
                        customerType = customerType.trim(),
                        creditLimit = creditLim,
                        openingBalance = openBal,
                        dueBalance = if (editingCustomer == null && openBal > 0) openBal else (editingCustomer?.dueBalance ?: 0.0),
                        balanceType = balanceType,
                        notes = notes.trim(),
                        isActive = editingCustomer?.isActive ?: true,
                        createdAt = editingCustomer?.createdAt ?: System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    onSave(entity)
                },
                enabled = !isSaving && name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text(if (isBn) "সংরক্ষণ করুন" else "Save Customer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বাতিল" else "Cancel")
            }
        }
    )
}
