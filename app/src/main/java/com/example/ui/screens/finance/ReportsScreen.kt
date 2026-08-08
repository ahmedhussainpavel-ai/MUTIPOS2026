package com.example.ui.screens.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.*
import com.example.data.repository.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val reportState by viewModel.reportsUiState.collectAsState()
    val isBn = viewModel.currentLanguage.collectAsState().value == Language.BENGALI

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📊 ", fontSize = 22.sp)
                        Text(
                            text = if (isBn) "আর্থিক ও ব্যবসায়িক রিপোর্ট" else "Financial & Business Reports",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextPrimary
                        )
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
            // Date Filter Section
            Card(
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isBn) "সময়সীমা নির্বাচন করুন (Select Date Range):" else "Select Date Range:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DateRangeFilter.values()) { filter ->
                            FilterChip(
                                selected = reportState.dateRangeFilter == filter,
                                onClick = { viewModel.setReportDateRange(filter) },
                                label = { Text(if (isBn) filter.titleBn else filter.titleEn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CleanTealPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Report Tabs Row
            ScrollableTabRow(
                selectedTabIndex = ReportTab.values().indexOf(reportState.selectedReportTab),
                edgePadding = 0.dp,
                containerColor = CleanSurface,
                contentColor = CleanTealPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                ReportTab.values().forEach { tab ->
                    Tab(
                        selected = reportState.selectedReportTab == tab,
                        onClick = { viewModel.selectReportTab(tab) },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tab.icon, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBn) tab.titleBn else tab.titleEn,
                                    fontSize = 12.sp,
                                    fontWeight = if (reportState.selectedReportTab == tab) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Content Area
            if (reportState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CleanTealPrimary)
                }
            } else {
                Box(modifier = Modifier.weight(1f)) {
                    when (reportState.selectedReportTab) {
                        ReportTab.PROFIT_LOSS -> ProfitAndLossView(reportState.profitLossReport, isBn)
                        ReportTab.SALES -> SalesReportView(reportState.salesReport, isBn)
                        ReportTab.PURCHASE -> PurchaseReportView(reportState.purchaseReport, isBn)
                        ReportTab.INVENTORY -> InventoryReportView(reportState.inventoryReport, isBn)
                        ReportTab.CUSTOMER -> CustomerReportView(reportState.customerReport, isBn)
                        ReportTab.SUPPLIER -> SupplierReportView(reportState.supplierReport, isBn)
                        ReportTab.EXPENSE -> ExpenseReportView(reportState.expenseReport, isBn)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfitAndLossView(pl: ProfitAndLossReport, isBn: Boolean) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (pl.netProfit >= 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (pl.netProfit >= 0) Color(0xFFA5D6A7) else Color(0xFFFFCDD2)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBn) "মোট নিট লাভ / ক্ষতি (Net Profit / Loss)" else "Net Profit / Loss",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = CleanTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "৳ ${String.format("%.2f", pl.netProfit)}",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (pl.netProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "লাভ-ক্ষতির বিস্তারিত হিসাব (P&L Calculation)" else "P&L Detailed Breakdown",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTealPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ReportDetailRow("মোট বিক্রয় (Gross Sales Revenue)", pl.totalSalesRevenue, Color(0xFF2E7D32))
                    ReportDetailRow("বাদ: বিক্রয় ফেরত (Sales Return)", -pl.totalSalesReturnAmount, Color(0xFFC62828))
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ReportDetailRow("নিট বিক্রয় রেভিনিউ (Net Revenue)", pl.netSalesRevenue, CleanTextPrimary, isBold = true)

                    Spacer(modifier = Modifier.height(12.dp))

                    ReportDetailRow("বিক্রিত পণ্যের ক্রয়মূল্য (Gross COGS)", pl.grossCOGS, Color(0xFFC62828))
                    ReportDetailRow("বাদ: ফেরতের কস্ট (Return COGS Credit)", -pl.returnCOGS, Color(0xFF2E7D32))
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ReportDetailRow("নিট কস্ট অব গুডস সোল্ড (Net COGS)", pl.netCOGS, CleanTextPrimary, isBold = true)

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                    ReportDetailRow("গ্রস প্রফিট (Gross Profit = Net Rev - Net COGS)", pl.grossProfit, Color(0xFF1565C0), isBold = true)
                    ReportDetailRow("বাদ: মোট অপারেটিং খরচ (Total Expenses)", -pl.totalExpenses, Color(0xFFC62828))
                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    ReportDetailRow(
                        "চূড়ান্ত নিট লাভ (Net Profit)",
                        pl.netProfit,
                        if (pl.netProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828),
                        isBold = true,
                        fontSize = 16
                    )
                }
            }
        }
    }
}

@Composable
fun SalesReportView(sales: SalesReportData, isBn: Boolean) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ReportSummaryCard("মোট ইনভয়েস", "${sales.totalInvoices} টি", CleanTealPrimary, Modifier.weight(1f))
                ReportSummaryCard("মোট বিক্রয়", "৳ ${String.format("%.2f", sales.netSales)}", Color(0xFF2E7D32), Modifier.weight(1f))
                ReportSummaryCard("বাকি বিক্রয়", "৳ ${String.format("%.2f", sales.dueAmount)}", Color(0xFFC62828), Modifier.weight(1f))
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "পেমেন্ট মাধ্যম অনুযায়ী কালেকশন", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    ReportDetailRow("নগদ ক্যাশ (Cash Collected)", sales.cashCollected, Color(0xFF2E7D32))
                    ReportDetailRow("বিকাশ/নগদ/এমএফএস (mFS)", sales.bkashNagadCollected, Color(0xFF0288D1))
                    ReportDetailRow("কার্ড/ব্যাংক (Card/Bank)", sales.cardBankCollected, Color(0xFF7B1FA2))
                }
            }
        }
    }
}

@Composable
fun PurchaseReportView(purchase: PurchaseReportData, isBn: Boolean) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ReportSummaryCard("মোট ক্রয় চালান", "${purchase.totalPurchases} টি", CleanTealPrimary, Modifier.weight(1f))
                ReportSummaryCard("মোট বিল", "৳ ${String.format("%.2f", purchase.grossAmount)}", Color(0xFF1565C0), Modifier.weight(1f))
                ReportSummaryCard("বাকি পরিশোধ", "৳ ${String.format("%.2f", purchase.dueAmount)}", Color(0xFFC62828), Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun InventoryReportView(inv: InventoryReportData, isBn: Boolean) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    ReportSummaryCard("মোট আইটেম", "${inv.totalMedicineItems} টি", CleanTealPrimary, Modifier.weight(1f))
                    ReportSummaryCard("মোট স্টক পিস", "${inv.totalStockQuantity} টি", Color(0xFF2E7D32), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    ReportSummaryCard("স্টক ভ্যালু (ক্রয়মূল্যে)", "৳ ${String.format("%.2f", inv.totalValueAtCost)}", Color(0xFF1565C0), Modifier.weight(1f))
                    ReportSummaryCard("স্টক ভ্যালু (বিক্রয়মূল্যে)", "৳ ${String.format("%.2f", inv.totalValueAtSale)}", Color(0xFF2E7D32), Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun CustomerReportView(cust: CustomerReportData, isBn: Boolean) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ReportSummaryCard("মোট কাস্টমার বকেয়া (Receivables)", "৳ ${String.format("%.2f", cust.totalReceivables)}", Color(0xFFC62828), Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun SupplierReportView(supp: SupplierReportData, isBn: Boolean) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ReportSummaryCard("মোট সাপ্লায়ার পাওনা (Payables)", "৳ ${String.format("%.2f", supp.totalPayables)}", Color(0xFFC62828), Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun ExpenseReportView(exp: ExpenseReportData, isBn: Boolean) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ReportSummaryCard("মোট খরচ (Total Expenses)", "৳ ${String.format("%.2f", exp.totalExpenseAmount)}", Color(0xFFC62828), Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun ReportSummaryCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CleanSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 11.sp, color = CleanTextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun ReportDetailRow(label: String, amount: Double, color: Color, isBold: Boolean = false, fontSize: Int = 13) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = fontSize.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = CleanTextPrimary
        )
        Text(
            text = "৳ ${String.format("%.2f", amount)}",
            fontSize = fontSize.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = color
        )
    }
}
