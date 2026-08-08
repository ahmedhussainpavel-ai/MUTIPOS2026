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
import com.example.data.entity.PurchaseItemEntity
import com.example.ui.viewmodel.GenusPosViewModel

@Composable
fun PurchaseReturnScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val returnState by viewModel.purchaseReturnUiState.collectAsState()
    val historyState by viewModel.purchaseHistoryUiState.collectAsState()

    var showInvoicePicker by remember { mutableStateOf(false) }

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
                        text = "↩️ ক্ৰয় ফেরত (Purchase Return & Supplier Credit Memo)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "মেয়াদোত্তীর্ণ বা ড্যামেজ ওষুধ ফেরত দিয়ে সরবরাহকারীর লেজার এডজাস্টমেন্ট",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Button(
                    onClick = { viewModel.confirmPurchaseReturn() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !returnState.isSaving && returnState.selectedInvoice != null,
                    modifier = Modifier.testTag("confirm_purchase_return_button")
                ) {
                    Icon(Icons.Default.AssignmentReturn, contentDescription = "Return", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (returnState.isSaving) "সংরক্ষণ হচ্ছে..." else "ক্রয় ফেরত নিশ্চিত করুন", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Banners
        returnState.successMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text(text = msg, color = Color(0xFF15803D), fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
            }
        }

        returnState.errorMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text(text = msg, color = Color(0xFFB91C1C), fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
            }
        }

        // Invoice Picker Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "মূল ইনভয়েস নির্বাচন করুন (Select Invoice) *", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(
                        text = returnState.selectedInvoice?.let { "চালান #${it.purchaseNo} • ${it.supplierName} (${it.purchaseDate})" } ?: "ইনভয়েস বা চালান নির্বাচন করতে এখানে ক্লিক করুন",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (returnState.selectedInvoice != null) Color(0xFF0F172A) else Color(0xFF0284C7)
                    )
                }

                Button(
                    onClick = { showInvoicePicker = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = "Pick Invoice", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ইনভয়েস খুঁজুন")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Return Items Workspace Split (Left: Return Form Table, Right: Summary & Notes)
        Row(
            modifier = Modifier.fillMaxSize().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LEFT: Return Items Table
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.weight(0.72f).fillMaxHeight()
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text("ফেরতযোগ্য ওষুধের তালিকা (Select Return Quantities):", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    if (returnState.selectedInvoice == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("প্রথমে একটি ক্রয় ইনভয়েস নির্বাচন করুন", color = Color.Gray)
                        }
                    } else if (returnState.invoiceItems.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("এই ইনভয়েসে ফেরত দেওয়ার মত কোনো আইটেম নেই", color = Color.Gray)
                        }
                    } else {
                        // Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                                .padding(vertical = 8.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ওষুধের নাম", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ব্যাচ #", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ক্রয় সংখ্যা", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ফেরত সংখ্যা", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("একক মূল্য (৳)", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ফেরত টাকা (৳)", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("কারণ (Reason)", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(returnState.invoiceItems) { item ->
                                ReturnItemRow(
                                    item = item,
                                    returnState = returnState,
                                    onQtyChanged = { qty -> viewModel.updateReturnQtyForItem(item.medicineId, item.batchNumber, qty) },
                                    onReasonChanged = { reason -> viewModel.updateReturnReasonForItem(item.medicineId, item.batchNumber, reason) }
                                )
                            }
                        }
                    }
                }
            }

            // RIGHT: Summary & Return Calculation Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.weight(0.28f).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("ফেরত সামারি (Return Summary)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Divider()

                        returnState.selectedInvoice?.let { inv ->
                            Text("সরবরাহকারী: ${inv.supplierName}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("চালান নং: #${inv.purchaseNo}", fontSize = 12.sp, color = Color.Gray)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Total Return Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFEF2F2), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFDC2626), RoundedCornerShape(8.dp))
                                .padding(14.dp)
                        ) {
                            Column {
                                Text("মোট ফেরত মূল্য (Total Return):", fontSize = 12.sp, color = Color(0xFF991B1B), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "৳${String.format("%.2f", returnState.totalReturnAmount)}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDC2626)
                                )
                                Text("এই টাকা সরবরাহকারীর লেজারে ডেবিট (আদায়কৃতি) হিসেবে জমা হবে।", fontSize = 11.sp, color = Color(0xFF7F1D1D))
                            }
                        }

                        OutlinedTextField(
                            value = returnState.notes,
                            onValueChange = { viewModel.updateReturnNotes(it) },
                            label = { Text("ফেরত মেমো নোট (Notes)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = { viewModel.confirmPurchaseReturn() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("confirm_purchase_return_bottom_button"),
                        enabled = !returnState.isSaving && returnState.selectedInvoice != null
                    ) {
                        Text(if (returnState.isSaving) "সংরক্ষণ হচ্ছে..." else "ক্রয় ফেরত নিশ্চিত করুন", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Invoice Picker Modal
    if (showInvoicePicker) {
        AlertDialog(
            onDismissRequest = { showInvoicePicker = false },
            title = { Text("ক্রয় ইনভয়েস নির্বাচন করুন") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (historyState.invoices.isEmpty()) {
                        Text("কোন ক্রয় ইনভয়েস পাওয়া যায়নি", color = Color.Gray)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(historyState.invoices.filter { it.status == "CONFIRMED" }) { inv ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectInvoiceForReturn(inv)
                                            showInvoicePicker = false
                                        }
                                        .padding(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("চালান #${inv.purchaseNo}", fontWeight = FontWeight.Bold)
                                            Text("${inv.supplierName} • ${inv.purchaseDate}", fontSize = 12.sp, color = Color.Gray)
                                        }
                                        Text("৳${inv.netTotal}", fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(onClick = { showInvoicePicker = false }) { Text("বন্ধ করুন") }
            }
        )
    }
}

@Composable
fun ReturnItemRow(
    item: PurchaseItemEntity,
    returnState: com.example.ui.viewmodel.PurchaseReturnUiState,
    onQtyChanged: (Int) -> Unit,
    onReasonChanged: (String) -> Unit
) {
    val key = "${item.medicineId}_${item.batchNumber}"
    val currentQty = returnState.returnItemQtys[key] ?: 0
    val currentReason = returnState.returnReasons[key] ?: "মেয়াদোত্তীর্ণ / ড্যামেজ"

    val subtotal = currentQty * item.purchasePrice

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFAFAFA), RoundedCornerShape(6.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(2f)) {
            Text(item.medicineName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("মেয়াদ: ${item.expiryDate}", fontSize = 11.sp, color = Color.Gray)
        }

        Text(item.batchNumber, modifier = Modifier.weight(1.2f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text("${item.purchasedQty}", modifier = Modifier.weight(1f), fontSize = 12.sp)

        OutlinedTextField(
            value = if (currentQty == 0) "" else currentQty.toString(),
            onValueChange = { onQtyChanged(it.toIntOrNull() ?: 0) },
            placeholder = { Text("0", fontSize = 11.sp) },
            modifier = Modifier.weight(1.2f).padding(horizontal = 2.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
        )

        Text("৳${item.purchasePrice}", modifier = Modifier.weight(1f), fontSize = 12.sp)
        Text("৳${String.format("%.2f", subtotal)}", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFDC2626))

        OutlinedTextField(
            value = currentReason,
            onValueChange = onReasonChanged,
            modifier = Modifier.weight(1.5f).padding(horizontal = 2.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
        )
    }
}
