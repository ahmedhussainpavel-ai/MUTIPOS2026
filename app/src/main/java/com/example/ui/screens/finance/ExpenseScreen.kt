package com.example.ui.screens.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ExpenseCategoryEntity
import com.example.data.entity.ExpenseEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.GenusPosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val expenseState by viewModel.expenseUiState.collectAsState()
    val isBn = viewModel.currentLanguage.collectAsState().value == com.example.ui.viewmodel.Language.BENGALI

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "💰 ", fontSize = 22.sp)
                        Text(
                            text = if (isBn) "খরচ ব্যবস্থাপনা (Expense Management)" else "Expense Management",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextPrimary
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { viewModel.openAddExpenseCategoryModal(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = CleanSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = "+ " + if (isBn) "ক্যাটাগরি" else "Category", color = CleanTextPrimary, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.openAddExpenseModal(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isBn) "নতুন খরচ" else "New Expense", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CleanSurface)
            )
        },
        containerColor = CleanBackground,
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Summary Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                shape = RoundedCornerShape(12.dp),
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
                            text = if (isBn) "মোট মোট খরচ (Total Expense)" else "Total Expense Amount",
                            fontSize = 12.sp,
                            color = CleanTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "৳ ${String.format("%.2f", expenseState.totalExpenseAmount)}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isBn) "মোট এন্ট্রি সংখ্যা" else "Total Entries",
                            fontSize = 12.sp,
                            color = CleanTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${expenseState.expenses.size} টি",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Filter Chips
            Text(
                text = if (isBn) "ক্যাটাগরি অনুযায়ী ফিল্টার:" else "Filter by Category:",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CleanTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = expenseState.selectedCategoryFilter == "ALL",
                        onClick = { viewModel.onExpenseCategoryFilterSelected("ALL") },
                        label = { Text(if (isBn) "সব খরচ (${expenseState.expenses.size})" else "All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CleanTealPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                items(expenseState.categories) { cat ->
                    FilterChip(
                        selected = expenseState.selectedCategoryFilter == cat.categoryId,
                        onClick = { viewModel.onExpenseCategoryFilterSelected(cat.categoryId) },
                        label = { Text(cat.categoryName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CleanTealPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Expenses List
            if (expenseState.expenses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBn) "কোনো খরচের রেকর্ড পাওয়া যায়নি" else "No expense records found",
                        color = CleanTextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(expenseState.expenses, key = { it.expenseId }) { expense ->
                        ExpenseItemRow(
                            expense = expense,
                            isBn = isBn,
                            onDelete = { viewModel.deleteExpense(expense.expenseId) }
                        )
                    }
                }
            }
        }
    }

    // Modal for Adding Category
    if (expenseState.showAddCategoryModal) {
        AlertDialog(
            onDismissRequest = { viewModel.openAddExpenseCategoryModal(false) },
            title = {
                Text(
                    text = if (isBn) "নতুন খরচ ক্যাটাগরি" else "Add Expense Category",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = expenseState.categoryNameInput,
                        onValueChange = { viewModel.onExpenseCategoryNameChanged(it) },
                        label = { Text(if (isBn) "ক্যাটাগরির নাম *" else "Category Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = expenseState.categoryDescInput,
                        onValueChange = { viewModel.onExpenseCategoryDescChanged(it) },
                        label = { Text(if (isBn) "বিবরণ (ঐচ্ছিক)" else "Description (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (expenseState.validationError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = expenseState.validationError!!, color = Color.Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.addExpenseCategory() },
                    colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary)
                ) {
                    Text(if (isBn) "সংরক্ষণ করুন" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.openAddExpenseCategoryModal(false) }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }

    // Modal for Adding Expense
    if (expenseState.showAddExpenseModal) {
        AlertDialog(
            onDismissRequest = { viewModel.openAddExpenseModal(false) },
            title = {
                Text(
                    text = if (isBn) "নতুন খরচ এন্ট্রি" else "Record New Expense",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = expenseState.expenseTitleInput,
                        onValueChange = { viewModel.onExpenseTitleChanged(it) },
                        label = { Text(if (isBn) "খরচের শিরোনাম/বিবরণ *" else "Title/Description *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = expenseState.expenseAmountInput,
                        onValueChange = { viewModel.onExpenseAmountChanged(it) },
                        label = { Text(if (isBn) "টাকার পরিমাণ (৳) *" else "Amount (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Category Selector
                    Text(
                        text = if (isBn) "ক্যাটাগরি নির্বাচন করুন:" else "Select Category:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    var catExpanded by remember { mutableStateOf(false) }
                    val selectedCategoryName = expenseState.categories.find { it.categoryId == expenseState.selectedCategoryId }?.categoryName ?: (if (isBn) "ক্যাটাগরি নির্বাচন করুন" else "Select Category")

                    ExposedDropdownMenuBox(
                        expanded = catExpanded,
                        onExpandedChange = { catExpanded = !catExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryName,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = catExpanded,
                            onDismissRequest = { catExpanded = false }
                        ) {
                            expenseState.categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.categoryName) },
                                    onClick = {
                                        viewModel.onExpenseCategorySelected(cat.categoryId)
                                        catExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Payment Method Options
                    Text(
                        text = if (isBn) "পরিশোধ পদ্ধতি:" else "Payment Method:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("CASH", "BKASH", "BANK").forEach { method ->
                            FilterChip(
                                selected = expenseState.paymentMethodInput == method,
                                onClick = { viewModel.onExpensePaymentMethodChanged(method) },
                                label = { Text(method) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = expenseState.refNoInput,
                        onValueChange = { viewModel.onExpenseRefNoChanged(it) },
                        label = { Text(if (isBn) "রেফারেন্স / ভাউচার নং" else "Ref / Voucher No") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (expenseState.validationError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = expenseState.validationError!!, color = Color.Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.submitExpense() },
                    enabled = !expenseState.isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary)
                ) {
                    if (expenseState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                    } else {
                        Text(if (isBn) "খরচ রেকর্ড করুন" else "Save Expense")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.openAddExpenseModal(false) }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun ExpenseItemRow(
    expense: ExpenseEntity,
    isBn: Boolean,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CleanSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(CleanTealPrimary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = expense.categoryName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTealPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = expense.expenseNo,
                        fontSize = 11.sp,
                        color = CleanTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = expense.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextPrimary
                )

                if (expense.referenceNo.isNotBlank()) {
                    Text(
                        text = "Ref: ${expense.referenceNo}",
                        fontSize = 11.sp,
                        color = CleanTextSecondary
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "৳ ${String.format("%.2f", expense.amount)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${expense.paymentMethod} • ${expense.expenseDate}",
                    fontSize = 10.sp,
                    color = CleanTextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
