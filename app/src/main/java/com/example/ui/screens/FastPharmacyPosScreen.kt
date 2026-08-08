package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.*

@Composable
fun FastPharmacyPosScreen(
    posState: PosUiState,
    viewModel: GenusPosViewModel,
    isOnline: Boolean,
    offlineGraceDays: Int
) {
    val searchFocusRequester = remember { FocusRequester() }
    var showShortcutsHelp by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        searchFocusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. POS Top Bar
            PosTopBar(
                posState = posState,
                isOnline = isOnline,
                offlineGraceDays = offlineGraceDays,
                onNewSale = { viewModel.startNewSale() },
                onOpenHoldBills = { viewModel.openHoldBillsDialog() },
                onShowShortcuts = { showShortcutsHelp = true }
            )

            // Alert Banners (Barcode not found / Expired stock / General error)
            PosAlertBanners(
                posState = posState,
                onDismissBarcodeAlert = { viewModel.clearBarcodeAlert() },
                onDismissErrorMessage = { viewModel.clearErrorMessage() }
            )

            // 2. Search & Scanner Header Bar
            PosSearchHeader(
                posState = posState,
                searchFocusRequester = searchFocusRequester,
                onQueryChange = { viewModel.onSearchQueryChanged(it) },
                onSelectMedicine = { viewModel.addMedicineToCart(it) }
            )

            // 3. Desktop Dual Pane Layout (Cart & Fast Checkout Panel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Pane: Cart Table & Customer & Prescription Header
                Box(modifier = Modifier.weight(1.3f)) {
                    PosCartSection(
                        posState = posState,
                        viewModel = viewModel,
                        searchFocusRequester = searchFocusRequester
                    )
                }

                // Right Pane: Summary, Discounts, Payment Methods & Fast Actions
                Box(modifier = Modifier.weight(0.9f)) {
                    PosCheckoutSection(
                        posState = posState,
                        viewModel = viewModel
                    )
                }
            }
        }

        // ================= DIALOGS & MODALS =================
        if (posState.showCustomerDialog) {
            CustomerSelectionDialog(
                posState = posState,
                onSearchQuery = { viewModel.onCustomerSearchQueryChanged(it) },
                onSelectCustomer = { viewModel.selectCustomer(it) },
                onOpenNewCustomer = { viewModel.openNewCustomerDialog() },
                onDismiss = { viewModel.closeCustomerDialog() }
            )
        }

        if (posState.showNewCustomerDialog) {
            NewCustomerDialog(
                name = posState.newCustomerName,
                phone = posState.newCustomerPhone,
                onNameChange = { name -> viewModel.updateNewCustomerFields(name, posState.newCustomerPhone) },
                onPhoneChange = { phone -> viewModel.updateNewCustomerFields(posState.newCustomerName, phone) },
                onSave = { viewModel.createAndSelectNewCustomer() },
                onDismiss = { viewModel.closeNewCustomerDialog() }
            )
        }

        if (posState.showHoldBillsDialog) {
            HoldBillsDialog(
                heldBills = posState.heldBills,
                onResume = { viewModel.resumeHeldBill(it) },
                onDismiss = { viewModel.closeHoldBillsDialog() }
            )
        }

        if (posState.showPaymentModal) {
            PaymentModalDialog(
                posState = posState,
                viewModel = viewModel,
                onDismiss = { viewModel.closePaymentModal() }
            )
        }

        if (posState.showCompletedSaleDialog && posState.lastCompletedInvoice != null) {
            CompletedSaleReceiptDialog(
                completedInvoice = posState.lastCompletedInvoice,
                printerFormat = posState.printerFormat,
                onSelectFormat = { viewModel.setPrinterFormat(it) },
                onNewSale = { viewModel.startNewSale() },
                onDismiss = { viewModel.startNewSale() }
            )
        }

        if (showShortcutsHelp) {
            KeyboardShortcutsDialog(onDismiss = { showShortcutsHelp = false })
        }
    }
}

@Composable
fun PosTopBar(
    posState: PosUiState,
    isOnline: Boolean,
    offlineGraceDays: Int,
    onNewSale: () -> Unit,
    onOpenHoldBills: () -> Unit,
    onShowShortcuts: () -> Unit
) {
    Surface(
        color = CleanSurface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, CleanOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Title & Subtitle
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = CleanTealContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "⚡ POS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTealPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Column {
                    Text(
                        text = "Fast Pharmacy POS Sales",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextDark
                    )
                    Text(
                        text = "Invoice: ${posState.invoiceNumber} • Cashier: ${posState.cashierName} (${posState.currentShift})",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            // Right: Status Badges & Quick Action Buttons
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Online/Offline Status Indicator
                Surface(
                    color = if (isOnline) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isOnline) Color(0xFFA5D6A7) else Color(0xFFFFCC80))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(if (isOnline) Color(0xFF2E7D32) else Color(0xFFE65100), CircleShape)
                        )
                        Text(
                            text = if (isOnline) "ONLINE" else "OFFLINE ($offlineGraceDays Days Grace)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOnline) Color(0xFF1B5E20) else Color(0xFFE65100)
                        )
                    }
                }

                // Hold Bills Badge Button
                FilledTonalButton(
                    onClick = onOpenHoldBills,
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = CleanOrangeContainer),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "⏸️ Hold Bills (${posState.heldBills.size}) [F6]",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanOrangeText
                    )
                }

                // New Sale Button
                OutlinedButton(
                    onClick = onNewSale,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CleanTealPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "➕ New Sale [F2]",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTealPrimary
                    )
                }

                // Shortcuts Guide Button
                IconButton(onClick = onShowShortcuts) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Shortcuts",
                        tint = CleanTealPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun PosAlertBanners(
    posState: PosUiState,
    onDismissBarcodeAlert: () -> Unit,
    onDismissErrorMessage: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (posState.barcodeNotFoundAlert != null) {
            Surface(
                color = CleanWarningContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = posState.barcodeNotFoundAlert,
                        color = CleanWarningText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    TextButton(onClick = onDismissBarcodeAlert) {
                        Text("বন্ধ করুন", color = CleanWarningText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (posState.expiredStockAlert != null) {
            Surface(
                color = Color(0xFFFFEBEE),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = posState.expiredStockAlert,
                        color = Color(0xFFC62828),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (posState.errorMessage != null) {
            Surface(
                color = CleanOrangeContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = posState.errorMessage,
                        color = CleanOrangeText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    TextButton(onClick = onDismissErrorMessage) {
                        Text("ঠিক আছে", color = CleanOrangeText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PosSearchHeader(
    posState: PosUiState,
    searchFocusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onSelectMedicine: (MedicineEntity) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column {
            OutlinedTextField(
                value = posState.searchQuery,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(searchFocusRequester),
                placeholder = {
                    Text("🔍 ওষুধের নাম, জেনেরিক, কোম্পানি বা বারকোড স্ক্যান করুন... [F3]", fontSize = 14.sp)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = CleanTealPrimary
                    )
                },
                trailingIcon = {
                    if (posState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanTealPrimary,
                    unfocusedBorderColor = CleanOutline,
                    focusedContainerColor = CleanSurface,
                    unfocusedContainerColor = CleanSurface
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Dynamic Live Search Results Overlay Dropdown
            if (posState.searchResults.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = CleanSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CleanOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                    ) {
                        LazyColumn {
                            items(posState.searchResults) { item ->
                                MedicineSearchResultRow(
                                    medicineWithStock = item,
                                    onClick = { onSelectMedicine(item.medicine) }
                                )
                                HorizontalDivider(color = CleanOutline.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MedicineSearchResultRow(
    medicineWithStock: MedicineWithStock,
    onClick: () -> Unit
) {
    val med = medicineWithStock.medicine
    val stock = medicineWithStock.totalValidStock
    val batch = medicineWithStock.earliestBatch
    val isExpiredOnly = medicineWithStock.isExpiredOnly

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = stock > 0, onClick = onClick)
            .background(if (stock > 0) CleanSurface else Color(0xFFFAFAFA))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = med.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (stock > 0) CleanTextDark else Color.Gray
                )
                Surface(
                    color = CleanTealContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = med.strength,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = CleanTealPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                if (med.isPrescriptionRequired) {
                    Surface(
                        color = Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Rx Required",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Text(
                text = "${med.genericName} • ${med.companyName}",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // FEFO Expiry & Stock Badge
            Column(horizontalAlignment = Alignment.End) {
                if (stock > 0) {
                    Text(
                        text = "মজুদ: $stock টি",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = CleanTealPrimary
                    )
                    if (batch != null) {
                        Text(
                            text = "FEFO Expiry: ${batch.expiryDate} (${batch.batchNumber})",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                    }
                } else if (isExpiredOnly) {
                    Surface(
                        color = CleanWarningContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "🔴 মেয়াউত্তীর্ণ (বিক্রি নিষিদ্ধ)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanWarningText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Text(
                        text = "স্টক আউট",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )
                }
            }

            Text(
                text = "৳${med.sellingPrice.toInt()}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = CleanTextDark
            )
        }
    }
}

@Composable
fun PosCartSection(
    posState: PosUiState,
    viewModel: GenusPosViewModel,
    searchFocusRequester: FocusRequester
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = CleanSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CleanOutline)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Customer Header & Change Customer Button
            Surface(
                color = CleanBackground,
                border = BorderStroke(0.dp, Color.Transparent)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "👤 কাস্টমার:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextDark
                        )
                        Surface(
                            color = CleanTealContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = posState.selectedCustomer.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanTealPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (posState.selectedCustomer.dueBalance > 0) {
                            Surface(
                                color = CleanOrangeContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "পূর্বের বাকি: ৳${posState.selectedCustomer.dueBalance.toInt()}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanOrangeText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.openCustomerDialog() },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("পরিবর্তন [F4]", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = { viewModel.togglePrescriptionDetails() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Prescription",
                                tint = if (posState.showPrescriptionDetails) CleanTealPrimary else Color.Gray
                            )
                        }
                    }
                }
            }

            // Prescription Details Expandable Section
            AnimatedVisibility(visible = posState.showPrescriptionDetails) {
                Surface(
                    color = Color(0xFFF0FDF4),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = posState.prescriptionDoctor,
                            onValueChange = { doctor -> viewModel.updatePrescriptionFields(doctor, posState.prescriptionNotes) },
                            label = { Text("ডাক্তারের নাম (Prescription Doctor)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = posState.prescriptionNotes,
                            onValueChange = { notes -> viewModel.updatePrescriptionFields(posState.prescriptionDoctor, notes) },
                            label = { Text("রোগীর ডায়াগনোসিস / নোটস", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            }

            // Cart Table Header
            Surface(
                color = CleanTealPrimary.copy(alpha = 0.06f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#", widthWeight = 0.08f, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("ওষুধের নাম (Generic & Strength)", widthWeight = 0.40f, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("ব্যাচ (FEFO)", widthWeight = 0.18f, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("পরিমাণ", widthWeight = 0.16f, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Text("মূল্য", widthWeight = 0.12f, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.End)
                    Text("", widthWeight = 0.06f)
                }
            }

            HorizontalDivider(color = CleanOutline)

            // Cart Items List
            if (posState.cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🛒", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "কার্ট খালি! ওষুধ সার্চ করে যোগ করুন।",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(posState.cartItems.size) { index ->
                        val item = posState.cartItems[index]
                        CartItemRow(
                            index = index + 1,
                            item = item,
                            onQuantityChange = { newQty -> viewModel.updateCartItemQuantity(item.medicine.medicineId, newQty) },
                            onRemove = { viewModel.removeCartItem(item.medicine.medicineId) }
                        )
                        HorizontalDivider(color = CleanOutline.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    index: Int,
    item: CartItem,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Index
        Text(text = "$index", widthWeight = 0.08f, fontSize = 12.sp, color = Color.Gray)

        // Medicine & Generic
        Column(modifier = Modifier.weight(0.40f)) {
            Text(
                text = "${item.medicine.name} ${item.medicine.strength}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = CleanTextDark
            )
            Text(
                text = item.medicine.genericName,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }

        // FEFO Batch Badge
        Column(modifier = Modifier.weight(0.18f)) {
            val primaryAlloc = item.batchAllocations.firstOrNull()
            if (primaryAlloc != null) {
                Surface(
                    color = CleanTealContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "${primaryAlloc.batchNumber}\nExp: ${primaryAlloc.expiryDate}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = CleanTealPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Quantity Control (+ / - / type)
        Row(
            modifier = Modifier.weight(0.16f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .size(26.dp)
                    .clickable { onQuantityChange(item.quantity - 1) },
                shape = CircleShape,
                color = CleanOutline.copy(alpha = 0.5f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("-", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Text(
                text = "${item.quantity}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Surface(
                modifier = Modifier
                    .size(26.dp)
                    .clickable { onQuantityChange(item.quantity + 1) },
                shape = CircleShape,
                color = CleanTealContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CleanTealPrimary)
                }
            }
        }

        // Unit & Total Price
        Column(
            modifier = Modifier.weight(0.12f),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "৳${item.totalPrice.toInt()}",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = CleanTealPrimary
            )
            Text(
                text = "@৳${item.unitSellingPrice.toInt()}",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }

        // Remove Action
        Box(
            modifier = Modifier.weight(0.06f),
            contentAlignment = Alignment.CenterEnd
        ) {
            IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = Color.Red.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PosCheckoutSection(
    posState: PosUiState,
    viewModel: GenusPosViewModel
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Order Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CleanSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CleanOutline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("সাবটোটাল (Subtotal):", fontSize = 13.sp, color = Color.Gray)
                    Text("৳${posState.subtotal.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                // Discount Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ছাড় (Discount):", fontSize = 13.sp, color = Color.Gray)
                        // Discount Type Toggle
                        Surface(
                            modifier = Modifier.clickable {
                                val nextType = if (posState.discountType == DiscountType.AMOUNT) DiscountType.PERCENT else DiscountType.AMOUNT
                                viewModel.setDiscount(posState.discountInput, nextType)
                            },
                            color = CleanTealContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (posState.discountType == DiscountType.AMOUNT) "৳" else "%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanTealPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = posState.discountInput,
                        onValueChange = { input -> viewModel.setDiscount(input, posState.discountType) },
                        modifier = Modifier.width(90.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CleanTealPrimary)
                    )
                }

                if (posState.isTaxEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("ভ্যাট/ট্যাক্স (${posState.taxRatePercent}%):", fontSize = 13.sp, color = Color.Gray)
                        Text("৳${posState.taxAmount.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = CleanOutline)

                // Large Payable Amount Box
                Surface(
                    color = CleanTealPrimary,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "সর্বমোট দেয় (Total Payable)",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "৳ ${posState.totalPayable.toInt()}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Payment Methods & Quick Cash Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CleanSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CleanOutline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("পেমেন্ট মেথড (Payment Method)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CleanTextDark)

                // Grid of Payment Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PosPaymentMethod.values().take(4).forEach { method ->
                        PaymentMethodChip(
                            method = method,
                            isSelected = posState.paymentMethod == method,
                            onClick = { viewModel.onPaymentMethodSelected(method) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PosPaymentMethod.values().drop(4).forEach { method ->
                        PaymentMethodChip(
                            method = method,
                            isSelected = posState.paymentMethod == method,
                            onClick = { viewModel.onPaymentMethodSelected(method) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Received & Change Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = posState.cashReceivedInput,
                        onValueChange = { viewModel.onCashReceivedInputChanged(it) },
                        label = { Text("গৃহীত নগদ (Received)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    Surface(
                        color = CleanTealContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("ফেরত (Change)", fontSize = 11.sp, color = CleanTealPrimary)
                            Text(
                                text = "৳${posState.cashChange.toInt()}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanTealPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Large Action Buttons Bar (Hold / Pay & Print / Clear)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.holdCurrentBill() },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CleanOrangeBorder)
            ) {
                Text("⏸️ Hold Sale\n[F5]", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanOrangeText, textAlign = TextAlign.Center)
            }

            Button(
                onClick = { viewModel.completeSale() },
                modifier = Modifier
                    .weight(2f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                enabled = !posState.isProcessingSale && posState.cartItems.isNotEmpty()
            ) {
                Text(
                    text = if (posState.isProcessingSale) "প্রসেসিং..." else "💳 Pay & Print [F8]",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun PaymentMethodChip(
    method: PosPaymentMethod,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = if (isSelected) CleanTealPrimary else CleanBackground,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (isSelected) CleanTealPrimary else CleanOutline)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(method.iconStr, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = method.titleBn,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else CleanTextDark
            )
        }
    }
}

// ================= MODALS & DIALOGS =================

@Composable
fun CustomerSelectionDialog(
    posState: PosUiState,
    onSearchQuery: (String) -> Unit,
    onSelectCustomer: (CustomerEntity) -> Unit,
    onOpenNewCustomer: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 450.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CleanSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("👤 কাস্টমার নির্বাচন করুন", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                OutlinedTextField(
                    value = posState.customerSearchQuery,
                    onValueChange = onSearchQuery,
                    placeholder = { Text("নাম বা ফোন নম্বর দিয়ে খুঁজুন...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = onOpenNewCustomer,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("➕ নতুন কাস্টমার যোগ করুন")
                }

                HorizontalDivider(color = CleanOutline)

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(posState.customerSearchResults) { cust ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCustomer(cust) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(cust.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(cust.phone, fontSize = 12.sp, color = Color.Gray)
                            }

                            if (cust.dueBalance > 0) {
                                Text(
                                    text = "বাকি: ৳${cust.dueBalance.toInt()}",
                                    color = CleanOrangeText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        HorizontalDivider(color = CleanOutline.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun NewCustomerDialog(
    name: String,
    phone: String,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(0.85f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CleanSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("👤 নতুন কাস্টমার রেজিস্ট্রেশন", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    label = { Text("কাস্টমারের নাম *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    label = { Text("মোবাইল নম্বর *") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("বাতিল") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary)
                    ) {
                        Text("সংরক্ষণ করুন")
                    }
                }
            }
        }
    }
}

@Composable
fun HoldBillsDialog(
    heldBills: List<HoldBillEntity>,
    onResume: (HoldBillEntity) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 450.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CleanSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⏸️ Hold করা সেলের তালিকা (${heldBills.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                if (heldBills.isEmpty()) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text("কোনো Hold বিল নেই।", color = Color.Gray)
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(heldBills) { bill ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                border = BorderStroke(1.dp, CleanOutline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(bill.holdNumber, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CleanTealPrimary)
                                        Text("কাস্টমার: ${bill.customerName}", fontSize = 12.sp)
                                    }

                                    Button(
                                        onClick = { onResume(bill) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("▶️ চালু করুন")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentModalDialog(
    posState: PosUiState,
    viewModel: GenusPosViewModel,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(0.85f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CleanSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💳 পেমেন্ট কনফার্মেশন (Payment Checkout)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Surface(
                    color = CleanTealContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("মোট পরিশোধযোগ্য (Total Payable):", fontWeight = FontWeight.Bold)
                        Text("৳${posState.totalPayable.toInt()}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = CleanTealPrimary)
                    }
                }

                OutlinedTextField(
                    value = posState.cashReceivedInput,
                    onValueChange = { viewModel.onCashReceivedInputChanged(it) },
                    label = { Text("গৃহীত নগদ পরিমাণ (Cash Received)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("কাস্টমারকে ফেরত (Change):", fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text("৳${posState.cashChange.toInt()}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CleanTealPrimary)
                }

                Button(
                    onClick = { viewModel.completeSale() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !posState.isProcessingSale
                ) {
                    Text("✅ সম্পন্ন করুন ও প্রিন্ট দিন [F8]", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
fun CompletedSaleReceiptDialog(
    completedInvoice: InvoiceWithDetails,
    printerFormat: PrinterFormat,
    onSelectFormat: (PrinterFormat) -> Unit,
    onNewSale: () -> Unit,
    onDismiss: () -> Unit
) {
    val inv = completedInvoice.invoice
    val items = completedInvoice.items

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 600.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CleanSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Format Selector Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📄 মেমো প্রিন্ট প্রিভিউ", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PrinterFormat.values().forEach { fmt ->
                            FilterChip(
                                selected = printerFormat == fmt,
                                onClick = { onSelectFormat(fmt) },
                                label = { Text(fmt.label, fontSize = 10.sp) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = CleanOutline, modifier = Modifier.padding(vertical = 8.dp))

                // Thermal Receipt Mock Body
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFEFA)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            Text("মেসার্স আল-মদীনা ফার্মেসী", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("ধানমন্ডি ২৭, ঢাকা-১২০৯ • ফোন: 01711-987654", fontSize = 11.sp, color = Color.Gray)
                            Text("--------------------------------------------------", color = Color.Gray)
                            Text("চালান/ইনভয়েস: ${inv.invoiceId}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("তারিখ: 2026-08-04  ক্যাশিয়ার: ${inv.cashierName}", fontSize = 11.sp)
                            Text("কাস্টমার: ${inv.customerName} (${inv.customerPhone})", fontSize = 11.sp)
                            Text("--------------------------------------------------", color = Color.Gray)
                        }

                        items(items) { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${item.medicineName} (x${item.quantity})", fontSize = 11.sp)
                                Text("৳${item.total.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        item {
                            Text("--------------------------------------------------", color = Color.Gray)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("সাবটোটাল:", fontSize = 11.sp)
                                Text("৳${inv.subtotal.toInt()}", fontSize = 11.sp)
                            }
                            if (inv.discountAmount > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("ছাড়:", fontSize = 11.sp)
                                    Text("-৳${inv.discountAmount.toInt()}", fontSize = 11.sp)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("মোট পরিশোধিত:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("৳${inv.totalPayable.toInt()}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Text("--------------------------------------------------", color = Color.Gray)
                            Text("সুস্থ থাকুন! ধন্যবাদ আবার আসবেন।", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onNewSale,
                        colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("🖨️ প্রিন্ট দিন ও নতুন বিক্রি [F9]")
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardShortcutsDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(0.85f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CleanSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⌨️ কিবোর্ড শর্টকাট গাইড (Keyboard Shortcuts)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider(color = CleanOutline)

                val shortcuts = listOf(
                    "F2" to "নতুন বিক্রি শুরু করুন (New Sale / Clear Cart)",
                    "F3" to "ওষুধ সার্চ ফোকাস করুন (Search Focus)",
                    "F4" to "কাস্টমার পরিবর্তন করুন (Select Customer)",
                    "F5" to "কার্ট Hold করে রাখুন (Hold Sale)",
                    "F6" to "Hold সেলের তালিকা খুলুন (Resume Hold Bills)",
                    "F8" to "পেমেন্ট সম্পূর্ণ করুন (Complete & Checkout)",
                    "F9" to "মেমো প্রিন্ট দিন (Print Receipt)",
                    "Esc" to "খোলা ডায়ালগ বন্ধ করুন (Close Modal)"
                )

                shortcuts.forEach { (key, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = CleanTealContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                key,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = CleanTealPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(desc, fontSize = 13.sp, color = CleanTextDark)
                    }
                }
            }
        }
    }
}

// Helper Extension for Row Weight Text
@Composable
fun RowScope.Text(
    text: String,
    widthWeight: Float,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.sp,
    color: Color = Color.Unspecified,
    textAlign: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = Modifier.weight(widthWeight),
        fontWeight = fontWeight,
        fontSize = fontSize,
        color = color,
        textAlign = textAlign,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}
