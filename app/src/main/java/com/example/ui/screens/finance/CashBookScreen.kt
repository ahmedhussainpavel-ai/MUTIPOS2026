package com.example.ui.screens.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CashTransactionEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.GenusPosViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashBookScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val cashState by viewModel.cashBookUiState.collectAsState()
    val isBn = viewModel.currentLanguage.collectAsState().value == com.example.ui.viewmodel.Language.BENGALI

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📖 ", fontSize = 22.sp)
                        Text(
                            text = if (isBn) "ক্যাশ বুক (Daily Cash Book)" else "Cash Book",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextPrimary
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { viewModel.openCashBookModal(true, "CASH_IN") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isBn) "ক্যাশ ইন" else "Cash In", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.openCashBookModal(true, "CASH_OUT") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isBn) "ক্যাশ আউট" else "Cash Out", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
            // Cash Balance Summary Cards
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Current Balance Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanTealPrimary.copy(alpha = 0.1f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanTealPrimary.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isBn) "বর্তমান ক্যাশ ব্যালেন্স" else "Cash Balance",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = CleanTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "৳ ${String.format("%.2f", cashState.currentBalance)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTealPrimary
                        )
                    }
                }

                // Total Cash In Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA5D6A7)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isBn) "মোট ক্যাশ ইন (In)" else "Total Cash In",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "৳ ${String.format("%.2f", cashState.totalCashIn)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }

                // Total Cash Out Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isBn) "মোট ক্যাশ আউট (Out)" else "Total Cash Out",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFC62828)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "৳ ${String.format("%.2f", cashState.totalCashOut)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Options
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isBn) "ফিল্টার:" else "Filter:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextSecondary
                )

                FilterChip(
                    selected = cashState.filterType == "ALL",
                    onClick = { viewModel.onCashBookFilterChanged("ALL") },
                    label = { Text(if (isBn) "সব লেনদেন" else "All") }
                )

                FilterChip(
                    selected = cashState.filterType == "CASH_IN",
                    onClick = { viewModel.onCashBookFilterChanged("CASH_IN") },
                    label = { Text(if (isBn) "শুধুমাত্র ক্যাশ ইন" else "Cash In Only") }
                )

                FilterChip(
                    selected = cashState.filterType == "CASH_OUT",
                    onClick = { viewModel.onCashBookFilterChanged("CASH_OUT") },
                    label = { Text(if (isBn) "শুধুমাত্র ক্যাশ আউট" else "Cash Out Only") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Transaction History List
            if (cashState.transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBn) "কোনো ক্যাশ লেনদেন রেকর্ড পাওয়া যায়নি" else "No cash transaction records found",
                        color = CleanTextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(cashState.transactions, key = { it.transactionId }) { tx ->
                        CashTransactionRow(tx = tx, isBn = isBn)
                    }
                }
            }
        }
    }

    // Modal for Manual Cash In / Out
    if (cashState.showEntryModal) {
        val isCashIn = cashState.entryType == "CASH_IN"
        AlertDialog(
            onDismissRequest = { viewModel.openCashBookModal(false) },
            title = {
                Text(
                    text = if (isCashIn) (if (isBn) "ম্যানুয়াল ক্যাশ ইন এন্ট্রি" else "Manual Cash In Entry")
                    else (if (isBn) "ম্যানুয়াল ক্যাশ আউট এন্ট্রি" else "Manual Cash Out Entry"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isCashIn) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = cashState.amountInput,
                        onValueChange = { viewModel.onCashBookAmountChanged(it) },
                        label = { Text(if (isBn) "টাকার পরিমাণ (৳) *" else "Amount (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = cashState.descriptionInput,
                        onValueChange = { viewModel.onCashBookDescChanged(it) },
                        label = { Text(if (isBn) "বিবরণ / কারণ *" else "Description / Reason *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = cashState.refNoInput,
                        onValueChange = { viewModel.onCashBookRefNoChanged(it) },
                        label = { Text(if (isBn) "রেফারেন্স / স্লিপ নম্বর" else "Ref / Voucher No") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (cashState.validationError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = cashState.validationError!!, color = Color.Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.submitCashBookEntry() },
                    enabled = !cashState.isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCashIn) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                ) {
                    if (cashState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                    } else {
                        Text(if (isBn) "সংরক্ষণ করুন" else "Submit")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.openCashBookModal(false) }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun CashTransactionRow(tx: CashTransactionEntity, isBn: Boolean) {
    val isCashIn = tx.transactionType == "CASH_IN"
    val formattedDate = remember(tx.timestamp) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date(tx.timestamp))
    }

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
                            .background(
                                if (isCashIn) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isCashIn) "CASH IN" else "CASH OUT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCashIn) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = tx.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTealPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = tx.description,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CleanTextPrimary
                )

                Text(
                    text = "$formattedDate • ${tx.cashierName}",
                    fontSize = 10.sp,
                    color = CleanTextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (isCashIn) "+ ৳ " else "- ৳ ") + String.format("%.2f", tx.amount),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCashIn) Color(0xFF2E7D32) else Color(0xFFC62828)
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "ব্যালেন্স: ৳ ${String.format("%.2f", tx.balanceAfter)}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = CleanTextSecondary
                )
            }
        }
    }
}
