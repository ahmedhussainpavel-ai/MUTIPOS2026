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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.SupplierLedgerEntity
import com.example.ui.viewmodel.GenusPosViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SupplierLedgerScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val supplierState by viewModel.supplierUiState.collectAsState()

    val totalPayable = supplierState.suppliers.filter { it.currentPayable > 0 }.sumOf { it.currentPayable }
    val totalAdvance = supplierState.suppliers.filter { it.currentPayable < 0 }.sumOf { kotlin.math.abs(it.currentPayable) }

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
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "📗 কেন্দ্রীয় সরবরাহকারী লেজার ও বকেয়া রিপোর্ট (Supplier Ledger & Due Report)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "সমস্ত সরবরাহকারীর ক্রয়, পেমেন্ট ও ডেবিক/ক্রেডিট লেজার লেনদেনের ট্র্যাকিং",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Summary Widgets Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LedgerSummaryCard(
                        title = "মোট সরবরাহকারী",
                        value = "${supplierState.suppliers.size} জন",
                        color = Color(0xFF0284C7),
                        modifier = Modifier.weight(1f)
                    )
                    LedgerSummaryCard(
                        title = "মোট বাকী (Total Payable)",
                        value = "৳${String.format("%.2f", totalPayable)}",
                        color = Color(0xFFDC2626),
                        modifier = Modifier.weight(1f)
                    )
                    LedgerSummaryCard(
                        title = "মোট অ্যাডভান্স (Total Advance)",
                        value = "৳${String.format("%.2f", totalAdvance)}",
                        color = Color(0xFF16A34A),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ledger Table
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    text = "সর্বশেষ লেজার ট্রানজেকশনসমূহ (${supplierState.allLedgerEntries.size} টি এন্ট্রি):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("তারিখ ও সময়", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("সরবরাহকারী", modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("লেনদেনের ধরন", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("রিফ / মেমো #", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("ক্রেডিট (ক্রয় +)", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("ডেবিট (পরিশোধ -)", modifier = Modifier.weight(1.1f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("ব্যালেন্স (৳)", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (supplierState.allLedgerEntries.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("কোন লেজার লেনদেন পাওয়া যায়নি", color = Color.Gray)
                    }
                } else {
                    val sdf = remember { SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()) }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(supplierState.allLedgerEntries) { entry ->
                            GlobalLedgerRow(entry = entry, sdf = sdf)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LedgerSummaryCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        modifier = modifier.border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 18.sp, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GlobalLedgerRow(entry: SupplierLedgerEntity, sdf: SimpleDateFormat) {
    val isCredit = entry.creditAmount > 0

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = sdf.format(Date(entry.timestamp)), modifier = Modifier.weight(1.3f), fontSize = 11.sp, color = Color.Gray)
            Text(text = entry.supplierName, modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Bold, fontSize = 13.sp)

            Box(modifier = Modifier.weight(1.3f)) {
                Text(
                    text = entry.transactionType,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                    modifier = Modifier.background(Color(0xFFE0F2FE), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Text(text = entry.referenceNo.ifBlank { "N/A" }, modifier = Modifier.weight(1.2f), fontSize = 12.sp, color = Color.DarkGray)
            Text(
                text = if (isCredit) "+৳${String.format("%.2f", entry.creditAmount)}" else "-",
                modifier = Modifier.weight(1.1f),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isCredit) Color(0xFFDC2626) else Color.Gray
            )
            Text(
                text = if (!isCredit && entry.debitAmount > 0) "-৳${String.format("%.2f", entry.debitAmount)}" else "-",
                modifier = Modifier.weight(1.1f),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (!isCredit && entry.debitAmount > 0) Color(0xFF16A34A) else Color.Gray
            )
            Text(
                text = "৳${String.format("%.2f", entry.balanceAfter)}",
                modifier = Modifier.weight(1.2f),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF0F172A)
            )
        }
    }
}
