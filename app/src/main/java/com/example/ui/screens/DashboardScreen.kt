package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AuditLogEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.DashboardMetrics
import com.example.ui.viewmodel.Language

data class DashboardQuickAction(
    val titleBn: String,
    val titleEn: String,
    val icon: String,
    val tabName: String
)

@Composable
fun DashboardScreen(
    metrics: DashboardMetrics,
    currentLanguage: Language,
    auditLogs: List<AuditLogEntity>,
    onQuickAction: (String) -> Unit
) {
    val isBn = currentLanguage == Language.BENGALI

    val quickActions = listOf(
        DashboardQuickAction("নতুন বিক্রি", "New Sale", "⚡", "SALES"),
        DashboardQuickAction("নতুন ক্রয়", "New Purchase", "🛍️", "PURCHASE"),
        DashboardQuickAction("ওষুধ যুক্তকরণ", "Add Medicine", "💊", "MEDICINES"),
        DashboardQuickAction("স্টক সমন্বয়", "Stock Adjustment", "📦", "STOCK"),
        DashboardQuickAction("বাকি আদায়", "Collect Due", "💳", "DUE_LEDGER"),
        DashboardQuickAction("বিক্রি ফেরত", "Sales Return", "🔄", "RETURN"),
        DashboardQuickAction("ক্রয় ফেরত", "Purchase Return", "↩️", "PURCHASE_RETURN"),
        DashboardQuickAction("খরচ এন্ট্রি", "Add Expense", "💰", "EXPENSES")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Pharmacy Banner & Today's Sales
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CleanTealPrimary),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "GENUS PHARMACY POS",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (isBn) "আজকের কাউন্টার বিক্রি" else "Today's Counter Sales",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "🏥",
                                fontSize = 18.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isBn) metrics.todaySalesBn else metrics.todaySalesEn,
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isBn) "মোট ক্রয়: ${metrics.todayPurchaseBn}" else "Today's Purchase: ${metrics.todayPurchaseEn}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = if (isBn) "আজকের প্রফিট: ${metrics.todayProfitBn}" else "Profit: ${metrics.todayProfitEn}",
                                    color = Color(0xFFA7F3D0),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Primary Hero Action Button
        item {
            GenusButton(
                text = if (isBn) "⚡ দ্রততম পজ কাউন্টার (Fast POS)" else "⚡ Launch Fast POS Counter",
                onClick = { onQuickAction("SALES") },
                type = GenusButtonType.PRIMARY,
                fullWidth = true,
                height = 56.dp
            )
        }

        // Top Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GenusMetricCard(
                        title = if (isBn) "আজকের লাভ" else "Today's Profit",
                        value = if (isBn) metrics.todayProfitBn else metrics.todayProfitEn,
                        icon = "📈",
                        badgeText = "+12.5%",
                        badgeColor = CleanSuccessContainer,
                        badgeTextColor = CleanSuccessText,
                        accentColor = CleanSuccess,
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickAction("REPORTS") }
                    )
                    GenusMetricCard(
                        title = if (isBn) "কম স্টক ওষুধ" else "Low Stock Items",
                        value = if (isBn) metrics.lowStockCountBn else metrics.lowStockCountEn,
                        icon = "⚠️",
                        badgeText = "অ্যাকশন প্রয়োজন",
                        badgeColor = CleanWarningContainer,
                        badgeTextColor = CleanWarningText,
                        accentColor = CleanWarning,
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickAction("STOCK") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GenusMetricCard(
                        title = if (isBn) "কাস্টমার বাকি" else "Customer Due",
                        value = if (isBn) metrics.customerDueBn else metrics.customerDueEn,
                        icon = "💳",
                        badgeText = "বাকি আদায়",
                        badgeColor = CleanBlueContainer,
                        badgeTextColor = CleanBlueText,
                        accentColor = CleanBlueText,
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickAction("DUE_LEDGER") }
                    )
                    GenusMetricCard(
                        title = if (isBn) "কোম্পানির বাকি" else "Supplier Due",
                        value = if (isBn) metrics.supplierDueBn else metrics.supplierDueEn,
                        icon = "🏢",
                        badgeText = "সাপ্লায়ার",
                        badgeColor = CleanTealContainer,
                        badgeTextColor = CleanTealPrimary,
                        accentColor = CleanTealPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onQuickAction("SUPPLIER_LEDGER") }
                    )
                }
            }
        }

        // Expiring Soon Alert Banner
        item {
            Surface(
                onClick = { onQuickAction("MEDICINES") },
                color = CleanOrangeContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CleanOrangeBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "⏳", fontSize = 26.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "মেয়াদোত্তীর্ণ হতে যাওয়া ওষুধ (${metrics.expiringCountBn})" else "Expiring Soon (${metrics.expiringCountEn})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanOrangeText
                        )
                        Text(
                            text = if (isBn) "FEFO অনুযায়ী দ্রুত বিক্রি বা রিটার্ন নিশ্চিত করুন।" else "Items expiring soon. Take action under Medicine Master.",
                            fontSize = 11.sp,
                            color = CleanOrangeText.copy(alpha = 0.9f)
                        )
                    }
                    Text(text = "→", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = CleanOrangeText)
                }
            }
        }

        // Quick Actions Section Title
        item {
            GenusSectionHeader(
                title = if (isBn) "কুইক এক্সেস মেনু" else "Quick Actions",
                subtitle = if (isBn) "সচরাচর ব্যবহৃত মূল কাজসমূহ" else "Fast shortcuts to pharmacy tasks"
            )
        }

        // 8 Quick Action Items Grid (2 rows x 4 items)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                quickActions.chunked(4).forEach { rowActions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowActions.forEach { action ->
                            Surface(
                                onClick = { onQuickAction(action.tabName) },
                                color = CleanSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, CleanOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(84.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(6.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(CleanTealContainer)
                                    ) {
                                        Text(text = action.icon, fontSize = 18.sp)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (isBn) action.titleBn else action.titleEn,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanTextDark,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity / Audit Log
        item {
            GenusSectionHeader(
                title = if (isBn) "সাম্প্রতিক সিঙ্ক ও ট্রানজেকশন লগ" else "Recent System Activity",
                subtitle = "Room SQLite Storage"
            )
        }

        if (auditLogs.isEmpty()) {
            item {
                GenusCard {
                    Text(
                        text = if (isBn) "কোনো সাম্প্রতিক লগ রেকর্ড নেই" else "No recent audit log records",
                        color = CleanTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(auditLogs.take(5)) { log ->
                GenusCard(
                    backgroundColor = CleanSurface,
                    borderColor = CleanOutline
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GenusStatusBadge(
                            text = "LOG",
                            type = StatusBadgeType.INFO
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.action,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = CleanTextDark
                            )
                            Text(
                                text = log.details,
                                fontSize = 11.sp,
                                color = CleanTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
