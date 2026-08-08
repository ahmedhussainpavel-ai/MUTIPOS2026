package com.example.ui.screens.supplier

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.data.entity.MedicineEntity
import com.example.data.entity.SupplierEntity
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.PurchaseCartItem
import com.example.ui.viewmodel.PurchaseUiState

@Composable
fun PurchaseEntryScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val purchaseState by viewModel.purchaseUiState.collectAsState()
    val supplierState by viewModel.supplierUiState.collectAsState()

    var showSupplierPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp)
    ) {
        // Header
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
                        text = "🛍️ নতুন ইনভয়েস ক্রয় (New Pharmacy Purchase)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "ওষুধ ক্রয়, ব্যাচ সৃষ্টি, মেয়াদোত্তীর্ণ তারিখ ও স্টক এন্ট্রি ফর্ম",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.confirmPurchase() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("confirm_purchase_top_button"),
                        enabled = !purchaseState.isSaving && purchaseState.cartItems.isNotEmpty()
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Confirm", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (purchaseState.isSaving) "সংরক্ষণ হচ্ছে..." else "ক্রয় নিশ্চিত করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Success / Validation Banners
        purchaseState.purchaseSuccessMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = msg,
                    color = Color(0xFF15803D),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        purchaseState.validationWarning?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = msg,
                    color = Color(0xFFB91C1C),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Invoice Header Details Row
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Supplier Picker Box
                Box(
                    modifier = Modifier
                        .weight(1.5f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF1F5F9))
                        .clickable { showSupplierPicker = true }
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "সরবরাহকারী (Supplier) *", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                            Text(
                                text = purchaseState.selectedSupplier?.supplierName ?: "সরবরাহকারী নির্বাচন করুন (Click)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (purchaseState.selectedSupplier != null) Color(0xFF0F172A) else Color(0xFF0284C7)
                            )
                            purchaseState.selectedSupplier?.let { s ->
                                Text(
                                    text = "${s.companyName} | বকেয়া: ৳${String.format("%.2f", s.currentPayable)}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Supplier", tint = Color(0xFF0284C7))
                    }
                }

                // Purchase Inv #
                OutlinedTextField(
                    value = purchaseState.purchaseInvoiceNo,
                    onValueChange = { viewModel.updatePurchaseSummary(purchaseState.invoiceDiscount, purchaseState.isDiscountPercent, purchaseState.taxRatePercent, purchaseState.roundOff, purchaseState.paidAmount, purchaseState.paymentMethod, purchaseState.referenceNo, purchaseState.notes) },
                    label = { Text("ক্রয় চালান # (Invoice No)") },
                    modifier = Modifier.weight(1f).testTag("purchase_no_input"),
                    singleLine = true
                )

                // Purchase Date
                OutlinedTextField(
                    value = purchaseState.purchaseDate,
                    onValueChange = {},
                    label = { Text("তারিখ (Date)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    readOnly = true
                )

                // Reference #
                OutlinedTextField(
                    value = purchaseState.referenceNo,
                    onValueChange = { viewModel.updatePurchaseSummary(purchaseState.invoiceDiscount, purchaseState.isDiscountPercent, purchaseState.taxRatePercent, purchaseState.roundOff, purchaseState.paidAmount, purchaseState.paymentMethod, it, purchaseState.notes) },
                    label = { Text("চালান মেমো / রেফারেন্স #") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Workspace Split: Cart Table (Left/Top) and Summary Footer (Bottom/Right)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LEFT COLUMN: Medicine Autocomplete Search & Purchase Cart Items Table
            Column(
                modifier = Modifier
                    .weight(0.72f)
                    .fillMaxHeight()
            ) {
                // Autocomplete Medicine Search Input
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        OutlinedTextField(
                            value = purchaseState.medicineSearchQuery,
                            onValueChange = { viewModel.onPurchaseMedicineSearch(it) },
                            placeholder = { Text("ওষুধ নির্বাচন করতে টাইপ করুন (নাম, জেনেটিক, বারকোড)...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            trailingIcon = {
                                if (purchaseState.medicineSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onPurchaseMedicineSearch("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("purchase_medicine_search_input"),
                            singleLine = true
                        )

                        // Search Results Dropdown List
                        if (purchaseState.searchedMedicines.isNotEmpty()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    Text("ওষুধ নির্বাচন করুন (এক ক্লিকে কার্টে যোগ হবে):", fontSize = 11.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    purchaseState.searchedMedicines.take(5).forEach { medicine ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.addMedicineToPurchaseCart(medicine) }
                                                .padding(vertical = 8.dp, horizontal = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(text = medicine.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Text(text = "${medicine.genericName} | ${medicine.companyName}", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(text = "ক্রয়মূল্য: ৳${medicine.unitCost}", fontSize = 12.sp, color = Color(0xFF0284C7))
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Button(
                                                    onClick = { viewModel.addMedicineToPurchaseCart(medicine) },
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text("+ যোগ করুন", fontSize = 12.sp)
                                                }
                                            }
                                        }
                                        Divider(color = Color(0xFFE2E8F0))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cart Table Container
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                                .padding(vertical = 8.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ওষুধ ও তথ্য", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ব্যাচ #", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("মেয়াদ (MM/YY)", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ক্রয় সংখ্যা", modifier = Modifier.weight(0.9f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ফ্রি সংখ্যা", modifier = Modifier.weight(0.9f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ক্রয়মূল্য (৳)", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("বিক্রয়মূল্য (৳)", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("সাবটোটাল (৳)", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("মুছুন", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (purchaseState.cartItems.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = "Empty", modifier = Modifier.size(48.dp), tint = Color.LightGray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("ক্রয়ের তালিকায় এখনো কোন ওষুধ যোগ করা হয়নি।", color = Color.Gray)
                                    Text("উপরের সার্চ বার থেকে ওষুধ অনুসন্ধান করে যোগ করুন।", fontSize = 12.sp, color = Color.LightGray)
                                }
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(purchaseState.cartItems) { index, item ->
                                    PurchaseCartItemRow(
                                        item = item,
                                        onUpdate = { batchNo, mfgDate, expDate, pQty, fQty, pPrice, sPrice ->
                                            viewModel.updatePurchaseCartItem(index, batchNo, mfgDate, expDate, pQty, fQty, pPrice, sPrice)
                                        },
                                        onRemove = { viewModel.removePurchaseCartItem(index) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: Purchase Calculation & Summary Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .weight(0.28f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "বিল হিসাব (Summary)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Divider()

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("সাবটোটাল (Subtotal):", fontSize = 13.sp, color = Color(0xFF475569))
                            Text("৳${String.format("%.2f", purchaseState.subTotal)}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }

                        // Invoice Discount Input
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = if (purchaseState.invoiceDiscount == 0.0) "" else purchaseState.invoiceDiscount.toString(),
                                onValueChange = {
                                    val disc = it.toDoubleOrNull() ?: 0.0
                                    viewModel.updatePurchaseSummary(disc, purchaseState.isDiscountPercent, purchaseState.taxRatePercent, purchaseState.roundOff, purchaseState.paidAmount, purchaseState.paymentMethod, purchaseState.referenceNo, purchaseState.notes)
                                },
                                label = { Text("ইনভয়েস ছাড় (Disc)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        // Tax Rate Input
                        OutlinedTextField(
                            value = if (purchaseState.taxRatePercent == 0.0) "" else purchaseState.taxRatePercent.toString(),
                            onValueChange = {
                                val t = it.toDoubleOrNull() ?: 0.0
                                viewModel.updatePurchaseSummary(purchaseState.invoiceDiscount, purchaseState.isDiscountPercent, t, purchaseState.roundOff, purchaseState.paidAmount, purchaseState.paymentMethod, purchaseState.referenceNo, purchaseState.notes)
                            },
                            label = { Text("ভ্যাট / ট্যাক্স (VAT %)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Divider()

                        // Net Total Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF0F9FF), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFF0284C7), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("সর্বমোট (Net Total):", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                                Text(
                                    "৳${String.format("%.2f", purchaseState.netTotal)}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0369A1)
                                )
                            }
                        }

                        // Paid Amount Input
                        OutlinedTextField(
                            value = if (purchaseState.paidAmount == 0.0) "" else purchaseState.paidAmount.toString(),
                            onValueChange = {
                                val paid = it.toDoubleOrNull() ?: 0.0
                                viewModel.updatePurchaseSummary(purchaseState.invoiceDiscount, purchaseState.isDiscountPercent, purchaseState.taxRatePercent, purchaseState.roundOff, paid, purchaseState.paymentMethod, purchaseState.referenceNo, purchaseState.notes)
                            },
                            label = { Text("নগদ পরিশোধ (Paid Amount ৳)") },
                            modifier = Modifier.fillMaxWidth().testTag("purchase_paid_amount_input"),
                            singleLine = true
                        )

                        // Payment Method Choice
                        Text("পেমেন্ট মাধ্যম:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("CASH" to "ক্যাশ", "BANK" to "ব্যাংক", "BKASH" to "বিকাশ", "NAGAD" to "নগদ").forEach { (mKey, mLabel) ->
                                FilterChip(
                                    selected = purchaseState.paymentMethod == mKey,
                                    onClick = {
                                        viewModel.updatePurchaseSummary(purchaseState.invoiceDiscount, purchaseState.isDiscountPercent, purchaseState.taxRatePercent, purchaseState.roundOff, purchaseState.paidAmount, mKey, purchaseState.referenceNo, purchaseState.notes)
                                    },
                                    label = { Text(mLabel, fontSize = 11.sp) }
                                )
                            }
                        }

                        // Due Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (purchaseState.dueAmount > 0) Color(0xFFFEF2F2) else Color(0xFFF0FDF4), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("বকেয়া (Due Amount):", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (purchaseState.dueAmount > 0) Color(0xFFB91C1C) else Color(0xFF15803D))
                                Text(
                                    "৳${String.format("%.2f", purchaseState.dueAmount)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (purchaseState.dueAmount > 0) Color(0xFFB91C1C) else Color(0xFF15803D)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = purchaseState.notes,
                            onValueChange = {
                                viewModel.updatePurchaseSummary(purchaseState.invoiceDiscount, purchaseState.isDiscountPercent, purchaseState.taxRatePercent, purchaseState.roundOff, purchaseState.paidAmount, purchaseState.paymentMethod, purchaseState.referenceNo, it)
                            },
                            label = { Text("নোট / বিবরণ (Notes)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = { viewModel.confirmPurchase() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("confirm_purchase_bottom_button"),
                        enabled = !purchaseState.isSaving && purchaseState.cartItems.isNotEmpty()
                    ) {
                        Text(if (purchaseState.isSaving) "সংরক্ষণ হচ্ছে..." else "ক্রয় নিশ্চিত করুন (Confirm)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Supplier Selector Modal Dialog
    if (showSupplierPicker) {
        AlertDialog(
            onDismissRequest = { showSupplierPicker = false },
            title = { Text("সরবরাহকারী নির্বাচন করুন") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (supplierState.suppliers.isEmpty()) {
                        Text("কোন সরবরাহকারী পাওয়া যায়নি। অনুগ্রহ করে আগে সরবরাহকারী তৈরি করুন।", color = Color.Gray)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(supplierState.suppliers) { s ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.onPurchaseSupplierSelected(s)
                                            showSupplierPicker = false
                                        }
                                        .padding(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(text = s.supplierName, fontWeight = FontWeight.Bold)
                                            Text(text = "${s.companyName} | ${s.phone}", fontSize = 12.sp, color = Color.Gray)
                                        }
                                        Text(text = "বকেয়া: ৳${s.currentPayable}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(onClick = { showSupplierPicker = false }) { Text("বন্ধ করুন") }
            }
        )
    }
}

@Composable
fun PurchaseCartItemRow(
    item: PurchaseCartItem,
    onUpdate: (batchNo: String, mfgDate: String, expDate: String, pQty: Int, fQty: Int, pPrice: Double, sPrice: Double) -> Unit,
    onRemove: () -> Unit
) {
    var batchNo by remember(item) { mutableStateOf(item.batchNumber) }
    var expDate by remember(item) { mutableStateOf(item.expiryDate) }
    var pQtyStr by remember(item) { mutableStateOf(item.purchasedQty.toString()) }
    var fQtyStr by remember(item) { mutableStateOf(item.freeQty.toString()) }
    var pPriceStr by remember(item) { mutableStateOf(item.purchasePrice.toString()) }
    var sPriceStr by remember(item) { mutableStateOf(item.salePrice.toString()) }

    fun triggerUpdate() {
        onUpdate(
            batchNo,
            item.manufacturingDate,
            expDate,
            pQtyStr.toIntOrNull() ?: 0,
            fQtyStr.toIntOrNull() ?: 0,
            pPriceStr.toDoubleOrNull() ?: 0.0,
            sPriceStr.toDoubleOrNull() ?: 0.0
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFAFAFA), RoundedCornerShape(6.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(2f)) {
            Text(text = item.medicine.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(text = item.medicine.genericName, fontSize = 11.sp, color = Color.Gray)
        }

        OutlinedTextField(
            value = batchNo,
            onValueChange = { batchNo = it; triggerUpdate() },
            modifier = Modifier.weight(1.2f).padding(horizontal = 2.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
        )

        OutlinedTextField(
            value = expDate,
            onValueChange = { expDate = it; triggerUpdate() },
            placeholder = { Text("MM/YYYY", fontSize = 10.sp) },
            modifier = Modifier.weight(1.2f).padding(horizontal = 2.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
        )

        OutlinedTextField(
            value = pQtyStr,
            onValueChange = { pQtyStr = it; triggerUpdate() },
            modifier = Modifier.weight(0.9f).padding(horizontal = 2.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
        )

        OutlinedTextField(
            value = fQtyStr,
            onValueChange = { fQtyStr = it; triggerUpdate() },
            modifier = Modifier.weight(0.9f).padding(horizontal = 2.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
        )

        OutlinedTextField(
            value = pPriceStr,
            onValueChange = { pPriceStr = it; triggerUpdate() },
            modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
        )

        OutlinedTextField(
            value = sPriceStr,
            onValueChange = { sPriceStr = it; triggerUpdate() },
            modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
        )

        Text(
            text = "৳${String.format("%.2f", item.totalAmount)}",
            modifier = Modifier.weight(1.1f),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color(0xFF0F172A)
        )

        IconButton(
            onClick = onRemove,
            modifier = Modifier.weight(0.5f)
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
        }
    }
}
