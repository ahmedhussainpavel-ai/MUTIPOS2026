package com.example.ui.screens.supplier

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.PurchaseInvoiceEntity
import com.example.data.entity.PurchaseItemEntity
import com.example.ui.viewmodel.GenusPosViewModel

@Composable
fun PurchaseHistoryScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val historyState by viewModel.purchaseHistoryUiState.collectAsState()
    val supplierState by viewModel.supplierUiState.collectAsState()

    var showCancelDialog by remember { mutableStateOf(false) }
    var cancelReason by remember { mutableStateOf("") }
    var invoiceToCancelId by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp)
    ) {
        // Header & Filters Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📜 ক্রয়ের ইনভয়েস তালিকা (Purchase History & Invoices)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "সমস্ত সম্পন্ন ও বাতিলকৃত ক্রয় ইনভয়েসের তথ্য, বিস্তারিত ও প্রিন্ট কপি",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = historyState.searchQuery,
                        onValueChange = { viewModel.onPurchaseHistorySearch(it) },
                        placeholder = { Text("খুঁজুন (ইনভয়েস #, সরবরাহকারী, রিফ)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        modifier = Modifier.weight(1.5f).testTag("purchase_history_search_input"),
                        singleLine = true
                    )

                    // Supplier Filter
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Text("ফিল্টার:", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        FilterChip(
                            selected = historyState.paymentStatusFilter == "ALL",
                            onClick = { viewModel.onPurchaseHistoryFilterChanged(historyState.supplierFilter, "ALL") },
                            label = { Text("সব") }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FilterChip(
                            selected = historyState.paymentStatusFilter == "DUE",
                            onClick = { viewModel.onPurchaseHistoryFilterChanged(historyState.supplierFilter, "DUE") },
                            label = { Text("বকেয়া (Due)") }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FilterChip(
                            selected = historyState.paymentStatusFilter == "PAID",
                            onClick = { viewModel.onPurchaseHistoryFilterChanged(historyState.supplierFilter, "PAID") },
                            label = { Text("পরিশোধিত") }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Invoices List Table
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("চালান #", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("তারিখ", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("সরবরাহকারী", modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("সর্বমোট (৳)", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("পরিশোধ (৳)", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("বকেয়া (৳)", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("অবস্থা", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("অ্যাকশন", modifier = Modifier.weight(1.4f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (historyState.invoices.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("কোন ক্রয় ইনভয়েস পাওয়া যায়নি", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(historyState.invoices) { invoice ->
                            PurchaseInvoiceRowItem(
                                invoice = invoice,
                                onViewDetail = { viewModel.viewPurchaseInvoiceDetail(invoice) },
                                onCancelClick = {
                                    invoiceToCancelId = invoice.invoiceId
                                    showCancelDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Purchase Invoice Detail Modal
    if (historyState.showDetailModal && historyState.selectedInvoice != null) {
        PurchaseInvoiceDetailModal(
            invoice = historyState.selectedInvoice!!,
            items = historyState.selectedInvoiceItems,
            onDismiss = { viewModel.closePurchaseDetailModal() },
            onPrintPreview = { viewModel.showPurchasePrintPreview(true) }
        )
    }

    // Cancel Invoice Reason Modal
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("চালান বাতিল করুন (Cancel Purchase Invoice)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("সতর্কতা: এই চালান বাতিল করলে স্টক ও সরবরাহকারীর লেজার ব্যালেন্স স্বয়ংক্রিয়ভাবে রিভার্স হবে।", color = Color(0xFFDC2626), fontSize = 12.sp)
                    OutlinedTextField(
                        value = cancelReason,
                        onValueChange = { cancelReason = it },
                        label = { Text("বাতিলের কারণ (Reason) *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (cancelReason.isNotBlank()) {
                            viewModel.cancelPurchaseInvoice(invoiceToCancelId, cancelReason)
                            showCancelDialog = false
                            cancelReason = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("চালান বাতিল নিশ্চিত করুন")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCancelDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
fun PurchaseInvoiceRowItem(
    invoice: PurchaseInvoiceEntity,
    onViewDetail: () -> Unit,
    onCancelClick: () -> Unit
) {
    val isCancelled = invoice.status == "CANCELLED"
    val isDue = invoice.dueAmount > 0

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isCancelled) Color(0xFFFEF2F2) else Color(0xFFFAFAFA)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = invoice.purchaseNo, modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
            Text(text = invoice.purchaseDate, modifier = Modifier.weight(1f), fontSize = 12.sp, color = Color.Gray)
            Text(text = invoice.supplierName, modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Text(text = "৳${String.format("%.2f", invoice.netTotal)}", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(text = "৳${String.format("%.2f", invoice.paidAmount)}", modifier = Modifier.weight(1.1f), fontSize = 13.sp, color = Color(0xFF16A34A))
            Text(text = "৳${String.format("%.2f", invoice.dueAmount)}", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (isDue) Color(0xFFDC2626) else Color.DarkGray)

            Box(modifier = Modifier.weight(1f)) {
                val statusText = if (isCancelled) "বাতিল" else if (invoice.paymentStatus == "PAID") "পরিশোধিত" else "বকেয়া"
                val statusBg = if (isCancelled) Color(0xFFFEE2E2) else if (invoice.paymentStatus == "PAID") Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                val statusFg = if (isCancelled) Color(0xFF991B1B) else if (invoice.paymentStatus == "PAID") Color(0xFF166534) else Color(0xFF92400E)

                Text(
                    text = statusText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusFg,
                    modifier = Modifier.background(statusBg, RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Row(modifier = Modifier.weight(1.4f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = onViewDetail,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text("বিস্তারিত", fontSize = 11.sp)
                }

                if (!isCancelled) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("বাতিল", fontSize = 11.sp, color = Color(0xFFDC2626))
                    }
                }
            }
        }
    }
}

@Composable
fun PurchaseInvoiceDetailModal(
    invoice: PurchaseInvoiceEntity,
    items: List<PurchaseItemEntity>,
    onDismiss: () -> Unit,
    onPrintPreview: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("ক্রয় ইনভয়েস #${invoice.purchaseNo}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(if (invoice.status == "CANCELLED") "[বাতিলকৃত (CANCELLED)]" else "[সম্পন্ন]", color = if (invoice.status == "CANCELLED") Color.Red else Color.Green, fontSize = 13.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Header Info
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("সরবরাহকারী: ${invoice.supplierName}", fontWeight = FontWeight.Bold)
                        Text("তারিখ: ${invoice.purchaseDate} | রিফ: ${invoice.referenceNo.ifBlank { "N/A" }}", fontSize = 12.sp, color = Color.Gray)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("পেমেন্ট মাধ্যম: ${invoice.paymentMethod}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("বকেয়া: ৳${invoice.dueAmount}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                    }
                }

                Divider()

                Text("ক্রয়কৃত ওষুধের তালিকা (${items.size} টি आइटम):", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                // Items list
                LazyColumn(modifier = Modifier.height(200.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(items) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            modifier = Modifier.fillMaxWidth().padding(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(2f)) {
                                    Text(item.medicineName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("ব্যাচ: ${item.batchNumber} | মেয়াদ: ${item.expiryDate}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Text("পরিমাণ: ${item.purchasedQty} + ${item.freeQty} (ফ্রি)", fontSize = 12.sp, modifier = Modifier.weight(1.2f))
                                Text("৳${item.purchasePrice} x ${item.purchasedQty}", fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text("৳${item.totalAmount}", fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Divider()

                // Totals summary
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("সাবটোটাল:", fontSize = 12.sp)
                        Text("৳${invoice.subTotal}", fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ইনভয়েস ছাড়:", fontSize = 12.sp)
                        Text("-৳${invoice.invoiceDiscount}", fontSize = 12.sp, color = Color(0xFF16A34A))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ভ্যাট / ট্যাক্স:", fontSize = 12.sp)
                        Text("+৳${invoice.taxAmount}", fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("সর্বমোট (Net Total):", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("৳${invoice.netTotal}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0284C7))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("পরিশোধিত (Paid):", fontSize = 13.sp, color = Color(0xFF16A34A))
                        Text("৳${invoice.paidAmount}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("বন্ধ করুন") }
        }
    )
}
