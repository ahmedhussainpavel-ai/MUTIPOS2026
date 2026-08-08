package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import com.example.ui.viewmodel.SalesReturnDraftItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesReturnScreen(
    viewModel: GenusPosViewModel
) {
    val returnState by viewModel.salesReturnUiState.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isBn = currentLanguage == Language.BENGALI

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🔄", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isBn) "বিক্রি ফেরত (Sales Return)" else "Sales Return & Refund",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (isBn) "ইনভয়েস খুঁজে ওষুধ ফেরত ও স্টক পুনঃসংযোজন" else "Search invoice, select items to return & manage inventory",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8FAFC))
                .padding(16.dp)
        ) {
            // Invoice Search Section
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = returnState.searchInvoiceQuery,
                        onValueChange = { viewModel.onSalesReturnInvoiceSearchChanged(it) },
                        placeholder = { Text(if (isBn) "ইনভয়েস নম্বর বা আইডি লিখুন (যেমন: INV-2026-000125)..." else "Enter Invoice # (e.g., INV-2026-000125)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    Button(
                        onClick = { viewModel.searchSalesReturnInvoice() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBn) "ইনভয়েস খুঁজুন" else "Search Invoice", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (returnState.validationError != null) {
                Surface(
                    color = Color(0xFFFEE2E2),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFF991B1B))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = returnState.validationError!!, color = Color(0xFF991B1B), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            val selectedInvoice = returnState.selectedInvoice

            if (selectedInvoice != null) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Panel: Items Table with Qty & Restock selectors
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        // Invoice Header Card
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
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
                                    Text(text = "Invoice #: ${selectedInvoice.invoiceNumber}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = "Customer: ${selectedInvoice.customerName} (${selectedInvoice.customerPhone})",
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
                                    Text(text = sdf.format(Date(selectedInvoice.timestamp)), fontSize = 11.sp, color = Color.Gray)
                                    Text(
                                        text = "Total Paid: ৳${String.format(Locale.ENGLISH, "%,.2f", selectedInvoice.totalPayable)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = EmeraldDark
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (isBn) "ফেরতযোগ্য ওষুধের তালিকা (Select Items to Return):" else "Invoice Sold Items for Return:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val draftItems = returnState.returnItemMap.values.toList()

                        if (draftItems.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (isBn) "ফেরত নেওয়ার মতো কোনো ওষুধ বাকি নেই।" else "No items available to return.", color = Color.Gray)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(draftItems) { draft ->
                                    SalesReturnItemRow(
                                        draft = draft,
                                        isBn = isBn,
                                        onQtyChange = { q -> viewModel.updateSalesReturnItem(draft.saleItem.itemId, q) },
                                        onReasonChange = { r -> viewModel.updateSalesReturnItem(draft.saleItem.itemId, draft.returnQty, reason = r) },
                                        onRestockChange = { res -> viewModel.updateSalesReturnItem(draft.saleItem.itemId, draft.returnQty, isRestockable = res) }
                                    )
                                }
                            }
                        }
                    }

                    // Right Panel: Refund Summary & Confirmation Form
                    Column(
                        modifier = Modifier
                            .width(360.dp)
                            .fillMaxHeight()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (isBn) "রিফান্ড ও ফেরতের সারসংক্ষেপ" else "Refund & Return Summary",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = EmeraldDark
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val totalReturnAmt = returnState.returnItemMap.values.sumOf { it.returnQty * it.saleItem.unitSellingPrice }
                        val returnCount = returnState.returnItemMap.values.sumOf { it.returnQty }

                        Surface(
                            color = Color(0xFFFFFBEB),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = if (isBn) "মোট ফেরত আইটেম" else "Total Items", fontSize = 12.sp, color = Color.Gray)
                                    Text(text = "$returnCount টি", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = if (isBn) "মোট রিফান্ড পরিমাণ" else "Total Refund Amount", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "৳${String.format(Locale.ENGLISH, "%,.2f", totalReturnAmt)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color(0xFFB45309)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Refund Payment Method Selector
                        Text(text = if (isBn) "রিফান্ড প্রদানের মাধ্যম *" else "Refund Method *", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))

                        val methods = listOf(
                            Pair("CASH", if (isBn) "নগদ ফেরত" else "Cash Refund"),
                            Pair("BKASH", if (isBn) "bKash" else "bKash"),
                            Pair("CREDIT_NOTE", if (isBn) "ক্রেডিট নোট (বকেয়া সমন্বয়)" else "Credit Note"),
                            Pair("ADVANCE", if (isBn) "কাস্টমার অগ্রিম জমা" else "Advance Deposit")
                        )

                        methods.forEach { (code, label) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                RadioButton(
                                    selected = returnState.selectedRefundMethod == code,
                                    onClick = { viewModel.updateSalesReturnRefundMethod(code) }
                                )
                                Text(text = label, fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.executeSalesReturnTransaction() },
                            enabled = !returnState.isSaving && totalReturnAmt > 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "বিক্রি ফেরত নিশ্চিত করুন" else "Confirm Sales Return",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🔍", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isBn) "উপরে ইনভয়েস নম্বর টাইপ করে অনুসন্ধান করুন" else "Enter invoice number above to perform return",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }

    // Success Modal
    if (returnState.showSuccessDialog && returnState.completedReturnNo != null) {
        AlertDialog(
            onDismissRequest = { viewModel.closeSalesReturnSuccessDialog() },
            title = {
                Text(text = if (isBn) "✅ বিক্রি ফেরত সম্পন্ন হয়েছে!" else "Sales Return Successful!", fontWeight = FontWeight.Bold, color = EmeraldDark)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Return #: ${returnState.completedReturnNo}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = if (isBn) "স্টক পুনঃসংযোজন ও কাস্টমার লেজার সফলভাবে আপডেট করা হয়েছে।" else "Stock restoration and customer ledger updated successfully.", fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.closeSalesReturnSuccessDialog() },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text(if (isBn) "ঠিক আছে" else "OK")
                }
            }
        )
    }
}

@Composable
fun SalesReturnItemRow(
    draft: SalesReturnDraftItem,
    isBn: Boolean,
    onQtyChange: (Int) -> Unit,
    onReasonChange: (String) -> Unit,
    onRestockChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = draft.saleItem.medicineName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        text = "Batch: ${draft.saleItem.batchNumber} | Exp: ${draft.saleItem.expiryDate} | Unit Price: ৳${draft.saleItem.unitSellingPrice}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "Sold: ${draft.saleItem.quantity} | Max Returnable: ${draft.maxReturnableQty}",
                        fontSize = 11.sp,
                        color = Color(0xFF0369A1),
                        fontWeight = FontWeight.Bold
                    )
                }

                // Quantity Counter
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedIconButton(
                        onClick = { onQtyChange(draft.returnQty - 1) },
                        modifier = Modifier.size(32.dp),
                        enabled = draft.returnQty > 0
                    ) {
                        Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Text(
                        text = "${draft.returnQty}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    OutlinedIconButton(
                        onClick = { onQtyChange(draft.returnQty + 1) },
                        modifier = Modifier.size(32.dp),
                        enabled = draft.returnQty < draft.maxReturnableQty
                    ) {
                        Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            if (draft.returnQty > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reason Selection
                    var expandedReason by remember { mutableStateOf(false) }
                    val reasons = listOf("Customer changed mind", "Wrong medicine", "Damaged", "Expired", "Defective")

                    Box {
                        OutlinedButton(
                            onClick = { expandedReason = true },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(text = "Reason: ${draft.reason}", fontSize = 11.sp)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        }

                        DropdownMenu(
                            expanded = expandedReason,
                            onDismissRequest = { expandedReason = false }
                        ) {
                            reasons.forEach { r ->
                                DropdownMenuItem(
                                    text = { Text(r, fontSize = 12.sp) },
                                    onClick = {
                                        onReasonChange(r)
                                        expandedReason = false
                                        if (r == "Damaged" || r == "Expired") {
                                            onRestockChange(false)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Restock Checkbox
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = draft.isRestockable,
                            onCheckedChange = onRestockChange
                        )
                        Text(
                            text = if (draft.isRestockable) (if (isBn) "পুনরায় স্টকে যুক্ত হবে" else "Restock to Inventory")
                                   else (if (isBn) "কোয়ারেন্টাইনে পাঠানো হবে" else "Quarantine (No Restock)"),
                            fontSize = 11.sp,
                            color = if (draft.isRestockable) Color(0xFF059669) else Color(0xFFDC2626),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
