package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CustomerEntity
import com.example.data.entity.CustomerLedgerEntity
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.CustomerReceiptData
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DueCollectionScreen(
    viewModel: GenusPosViewModel
) {
    val dueState by viewModel.dueCollectionUiState.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isBn = currentLanguage == Language.BENGALI

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "💳", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isBn) "কাস্টমার বকেয়া আদায়" else "Customer Due Collection",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (isBn) "কাস্টমার থেকে বকেয়া ও অগ্রিম জমার রসিদ তৈরি" else "Collect customer dues and generate receipt",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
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
            // Left Panel: Customer Selection & Payment Entry Form
            Column(
                modifier = Modifier
                    .width(420.dp)
                    .fillMaxHeight()
                    .border(1.dp, Color(0xFFE2E8F0))
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Text(
                    text = if (isBn) "১. কাস্টমার নির্বাচন করুন" else "1. Select Customer",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = EmeraldDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                var expandedDropdown by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expandedDropdown,
                    onExpandedChange = { expandedDropdown = !expandedDropdown }
                ) {
                    OutlinedTextField(
                        value = dueState.selectedCustomer?.let { "${it.name} (${it.phone}) - Due: ৳${it.dueBalance}" } ?: (if (isBn) "কাস্টমার নির্বাচন করুন..." else "Select Customer..."),
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        dueState.customers.filter { it.customerId != "CUST-WALKIN" }.forEach { customer ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "${customer.name} (${customer.phone})")
                                        Text(
                                            text = "৳${customer.dueBalance}",
                                            fontWeight = FontWeight.Bold,
                                            color = if (customer.dueBalance > 0) Color(0xFFDC2626) else Color(0xFF059669)
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.selectDueCollectionCustomer(customer)
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val customer = dueState.selectedCustomer
                if (customer != null) {
                    // Customer Balance Overview Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = customer.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(text = "📱 ${customer.phone}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Surface(
                                    color = if (customer.dueBalance > 0) Color(0xFFFEE2E2) else Color(0xFFD1FAE5),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (customer.dueBalance > 0) "বকেয়া আছে" else "পরিশোধিত",
                                        color = if (customer.dueBalance > 0) Color(0xFF991B1B) else Color(0xFF065F46),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = Color(0xFFDBEAFE))
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = if (isBn) "বর্তমান বকেয়া" else "Current Due", fontSize = 11.sp, color = Color.Gray)
                                    Text(
                                        text = "৳${String.format(Locale.ENGLISH, "%,.2f", customer.dueBalance)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFFDC2626)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = if (isBn) "অগ্রিম জমা" else "Advance Balance", fontSize = 11.sp, color = Color.Gray)
                                    Text(
                                        text = "৳${String.format(Locale.ENGLISH, "%,.2f", customer.advanceBalance)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF059669)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isBn) "২. জমার বিবরণ প্রবেশ করান" else "2. Enter Payment Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = EmeraldDark
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (dueState.validationError != null) {
                        Surface(
                            color = Color(0xFFFEE2E2),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = dueState.validationError!!,
                                color = Color(0xFF991B1B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Payment Amount Input
                    OutlinedTextField(
                        value = dueState.paymentAmount,
                        onValueChange = { viewModel.onDuePaymentAmountChanged(it) },
                        label = { Text(if (isBn) "আদায়ের পরিমাণ (৳) *" else "Collection Amount (৳) *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        leadingIcon = { Text(text = "৳", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(start = 12.dp)) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Payment Method selector
                    Text(text = if (isBn) "পেমেন্ট মাধ্যম *" else "Payment Method *", fontSize = 12.sp, color = Color.Gray)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("CASH", "BKASH", "NAGAD", "CARD", "BANK").forEach { method ->
                            val isSelected = dueState.paymentMethod == method
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onDuePaymentMethodChanged(method) },
                                label = { Text(text = method, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = dueState.referenceNo,
                        onValueChange = { viewModel.onDuePaymentReferenceChanged(it) },
                        label = { Text(if (isBn) "রেফারেন্স / ট্রানজেকশন আইডি" else "Reference / TxID") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = dueState.notes,
                        onValueChange = { viewModel.onDuePaymentNotesChanged(it) },
                        label = { Text(if (isBn) "নোট / বিবরণ" else "Notes / Memo") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.recordDuePayment() },
                        enabled = !dueState.isSaving && dueState.paymentAmount.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "বকেয়া আদায়ের রসিদ সংরক্ষণ করুন" else "Record Collection & Print Receipt",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isBn) "বকেয়া আদায়ের জন্য উপর থেকে কাস্টমার নির্বাচন করুন।" else "Select a customer above to collect due.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Right Panel: Transaction History / Ledger for Selected Customer
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBn) "কাস্টমার লেজার বিবরণী (Ledger History)" else "Customer Ledger Statement",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (dueState.selectedCustomer != null) {
                        Text(
                            text = "Customer: ${dueState.selectedCustomer?.name}",
                            fontSize = 12.sp,
                            color = EmeraldDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val ledgers = dueState.customerLedgers
                if (ledgers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isBn) "কোনো লেজার লেনদেন পাওয়া যায়নি।" else "No ledger transactions found.",
                            color = Color.Gray
                        )
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ledgers) { leg ->
                                CustomerLedgerRowCard(leg = leg, isBn = isBn)
                            }
                        }
                    }
                }
            }
        }
    }

    // Receipt Modal Dialog
    if (dueState.showReceiptDialog && dueState.lastReceipt != null) {
        CustomerReceiptDialog(
            receipt = dueState.lastReceipt!!,
            isBn = isBn,
            onDismiss = { viewModel.closeDueReceiptDialog() }
        )
    }
}

@Composable
fun CustomerLedgerRowCard(leg: CustomerLedgerEntity, isBn: Boolean) {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    val isDebit = leg.type == "SALE" || (leg.type == "OPENING_BALANCE" && leg.debit > 0)

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isDebit) Color(0xFFFEF2F2) else Color(0xFFECFDF5),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isDebit) Color(0xFFFCA5A5) else Color(0xFFA7F3D0)),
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
                        Surface(color = Color.White, shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = leg.referenceNo,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                color = Color.Gray
                            )
                        }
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
                    fontSize = 15.sp,
                    color = if (isDebit) Color(0xFFDC2626) else Color(0xFF059669)
                )
                Text(
                    text = "Bal: ৳${String.format(Locale.ENGLISH, "%,.2f", leg.balanceAfter)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun CustomerReceiptDialog(
    receipt: CustomerReceiptData,
    isBn: Boolean,
    onDismiss: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(text = "GENUS POS PHARMACY", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmeraldDark)
                Text(text = if (isBn) "বকেয়া জমার রসিদ (Payment Receipt)" else "Payment Receipt", fontSize = 12.sp, color = Color.Gray)
                Text(text = "Receipt #: ${receipt.receiptNo}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReceiptRow(label = if (isBn) "তারিখ ও সময়" else "Date & Time", value = sdf.format(Date(receipt.timestamp)))
                ReceiptRow(label = if (isBn) "কাস্টমারের নাম" else "Customer Name", value = receipt.customerName)
                ReceiptRow(label = if (isBn) "মোবাইল" else "Phone", value = receipt.phone)
                ReceiptRow(label = if (isBn) "ক্যাশিয়ার" else "Cashier", value = receipt.cashierName)
                ReceiptRow(label = if (isBn) "পেমেন্ট মাধ্যম" else "Payment Method", value = receipt.paymentMethod)
                if (receipt.referenceNo.isNotBlank()) {
                    ReceiptRow(label = if (isBn) "রেফারেন্স নম্বর" else "Reference No", value = receipt.referenceNo)
                }

                Divider(color = Color(0xFFE2E8F0))

                ReceiptRow(
                    label = if (isBn) "পূর্বের বকেয়া" else "Previous Due",
                    value = "৳${String.format(Locale.ENGLISH, "%,.2f", receipt.previousDue)}"
                )
                ReceiptRow(
                    label = if (isBn) "পরিশোধিত অর্থ" else "Amount Paid",
                    value = "৳${String.format(Locale.ENGLISH, "%,.2f", receipt.amountPaid)}",
                    valueColor = Color(0xFF059669),
                    isBold = true
                )
                ReceiptRow(
                    label = if (isBn) "অবশিষ্ট বকেয়া" else "Remaining Due",
                    value = "৳${String.format(Locale.ENGLISH, "%,.2f", receipt.remainingDue)}",
                    valueColor = Color(0xFFDC2626),
                    isBold = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isBn) "রসিদ প্রিন্ট করুন" else "Print Receipt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বন্ধ করুন" else "Close")
            }
        }
    )
}

@Composable
fun ReceiptRow(
    label: String,
    value: String,
    valueColor: Color = Color(0xFF1E293B),
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = valueColor
        )
    }
}
