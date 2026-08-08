package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AuditLogEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.DashboardMetrics
import com.example.ui.viewmodel.Language

data class QuickActionItem(
    val titleBn: String,
    val titleEn: String,
    val iconStr: String,
    val containerColor: Color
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
        QuickActionItem("স্টক চেক", "Stock Check", "📦", Color(0xFFE1E3E1)),
        QuickActionItem("বাকি আদায়", "Collect Due", "💳", Color(0xFFE1E3E1)),
        QuickActionItem("নতুন ওষুধ", "New Medicine", "💊", Color(0xFFE1E3E1)),
        QuickActionItem("নতুন কাস্টমার", "New Customer", "👤", Color(0xFFE1E3E1))
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CleanBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Total Sales Header Banner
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
                                text = "GENUS POS",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (isBn) "আজকের মোট বিক্রি" else "Today's Total Sales",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "👤", fontSize = 16.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isBn) metrics.todaySalesBn else metrics.todaySalesEn,
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isBn) "মোট ক্রয়: ${metrics.todayPurchaseBn}" else "Total Purchase: ${metrics.todayPurchaseEn}",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Primary Action: Start New Sale
        item {
            Button(
                onClick = { onQuickAction(if (isBn) "নতুন বিক্রি" else "New Sale") },
                colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "🛒",
                                fontSize = 18.sp,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                        Text(
                            text = if (isBn) "নতুন বিক্রি শুরু করুন" else "Start New Sale",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "→",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Grid Metric Cards (Today's Profit & Low Stock)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Today's Profit Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanSurface),
                    border = BorderStroke(1.dp, CleanOutline),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(CleanBlueContainer, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "৳",
                                color = CleanBlueText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column {
                            Text(
                                text = if (isBn) "আজকের লাভ" else "TODAY'S PROFIT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = if (isBn) metrics.todayProfitBn else metrics.todayProfitEn,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanTealPrimary
                            )
                        }
                    }
                }

                // Low Stock Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanSurface),
                    border = BorderStroke(1.dp, CleanOutline),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(CleanWarningContainer, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "⚠️", fontSize = 14.sp)
                        }
                        Column {
                            Text(
                                text = if (isBn) "কম স্টক" else "LOW STOCK",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = if (isBn) metrics.lowStockCountBn else metrics.lowStockCountEn,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanWarning
                            )
                        }
                    }
                }
            }
        }

        // Secondary Metric Summary Row (Customer Due & Supplier Due)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCardClean(
                    title = if (isBn) "কাস্টমারের বাকি" else "Customer Due",
                    value = if (isBn) metrics.customerDueBn else metrics.customerDueEn,
                    icon = "💳",
                    textColor = Color(0xFFBA1A1A),
                    modifier = Modifier.weight(1f)
                )
                MetricCardClean(
                    title = if (isBn) "কোম্পানির বাকি" else "Supplier Due",
                    value = if (isBn) metrics.supplierDueBn else metrics.supplierDueEn,
                    icon = "🏢",
                    textColor = Color(0xFF1D4ED8),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Expiring Soon Alert Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CleanOrangeContainer),
                border = BorderStroke(1.dp, CleanOrangeBorder),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "⏳", fontSize = 24.sp)
                    Column {
                        Text(
                            text = if (isBn) "মেয়াদোত্তীর্ণ হতে যাচ্ছে (${metrics.expiringCountBn})" else "Expiring Soon (${metrics.expiringCountEn})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanOrangeText
                        )
                        Text(
                            text = if (isBn) "ওষুধের মেয়াদ আগামী ৭ দিনের মধ্যে শেষ হবে।" else "Items expiring within 7 days.",
                            fontSize = 12.sp,
                            color = CleanOrangeText.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Quick Action Grid Buttons
        item {
            Text(
                text = if (isBn) "অন্যান্য কাজ" else "Other Actions",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CleanTextDark
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                quickActions.forEach { action ->
                    Surface(
                        onClick = { onQuickAction(if (isBn) action.titleBn else action.titleEn) },
                        color = CleanOutline,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(76.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(6.dp)
                        ) {
                            Text(text = action.iconStr, fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isBn) action.titleBn else action.titleEn,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanTextDark
                            )
                        }
                    }
                }
            }
        }

        // Recent System Logs Feed
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "সাম্প্রতিক সিঙ্ক ও অ্যাক্টিভিটি লগ" else "Recent System Logs",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextDark
                )
                Text(
                    text = "Room SQLite",
                    fontSize = 11.sp,
                    color = CleanTealPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (auditLogs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanSurface),
                    border = BorderStroke(1.dp, CleanOutline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isBn) "কোনো সাম্প্রতিক লগ নেই" else "No recent audit logs",
                        modifier = Modifier.padding(16.dp),
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(auditLogs.take(5)) { log ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanSurface),
                    border = BorderStroke(1.dp, CleanOutline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CleanTealContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "LOG",
                                color = CleanTealDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.action,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = CleanTextDark
                            )
                            Text(
                                text = log.details,
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCardClean(
    title: String,
    value: String,
    icon: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CleanSurface),
        border = BorderStroke(1.dp, CleanOutline),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray
                )
                Text(text = icon, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

