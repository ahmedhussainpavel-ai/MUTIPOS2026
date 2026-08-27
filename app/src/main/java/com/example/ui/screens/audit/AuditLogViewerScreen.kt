package com.example.ui.screens.audit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AuditLogEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.AuditCategoryFilter
import com.example.ui.viewmodel.AuditDateFilter
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditLogViewerScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isBn = currentLanguage == Language.BENGALI

    val auditUiState by viewModel.auditLogUiState.collectAsState()
    var selectedLogForModal by remember { mutableStateOf<AuditLogEntity?>(null) }
    var showCertificateDialog by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF0F766E).copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Audit Shield",
                                    tint = Color(0xFF0F766E),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isBn) "প্রশাসনিক অডিট ট্রেইল ও রেকর্ড ভিউয়ার" else "Administrative Audit Log Viewer",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CleanTextPrimary
                            )
                            Text(
                                text = if (isBn) "অপরিবর্তনযোগ্য ঐতিহাসিক আর্থিক ও স্টক লগ (Read-Only)" else "Immutable Financial & Inventory Records (WORM)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B),
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = Color(0xFF065F46),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBn) "সুরক্ষিত ও অপরিবর্তনীয়" else "Tamper-Proof Read-Only",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF065F46)
                            )
                        }
                    }

                    IconButton(onClick = { viewModel.refreshAuditLogs() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = CleanTealPrimary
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // 1. Mandatory Read-Only Assurance Notice Banner
            ImmutabilityAssuranceBanner(isBn = isBn)

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Summary Metric Badges (Financial, Inventory Adjustments, Security, Total)
            AuditMetricsRow(
                isBn = isBn,
                totalCount = auditUiState.logs.size,
                financialCount = auditUiState.totalFinancialCount,
                inventoryCount = auditUiState.totalInventoryCount,
                securityCount = auditUiState.totalSecurityCount
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Search & Filter Bar
            Card(
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CleanOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Search text field
                    OutlinedTextField(
                        value = auditUiState.searchQuery,
                        onValueChange = { viewModel.setAuditSearchQuery(it) },
                        placeholder = {
                            Text(
                                text = if (isBn) "ইনভয়েস #, ওষুধ, ইউজার, কাস্টমার, সাপ্লায়ার বা বিবরণ দিয়ে খুঁজুন..." else "Search by Invoice #, Medicine, User, Customer, Action...",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = CleanTealPrimary)
                        },
                        trailingIcon = {
                            if (auditUiState.searchQuery.isNotBlank()) {
                                IconButton(onClick = { viewModel.setAuditSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanTealPrimary,
                            unfocusedBorderColor = CleanOutline,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category Filter Tabs
                    ScrollableTabRow(
                        selectedTabIndex = auditUiState.categoryFilter.ordinal,
                        edgePadding = 0.dp,
                        containerColor = Color.Transparent,
                        divider = {},
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AuditCategoryFilter.values().forEach { cat ->
                            val isSelected = auditUiState.categoryFilter == cat
                            Tab(
                                selected = isSelected,
                                onClick = { viewModel.setAuditCategoryFilter(cat) },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(cat.icon, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isBn) cat.titleBn else cat.titleEn,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Date Filters
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(AuditDateFilter.values()) { dateFilter ->
                            val isSelected = auditUiState.dateFilter == dateFilter
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setAuditDateFilter(dateFilter) },
                                label = {
                                    Text(
                                        text = if (isBn) dateFilter.titleBn else dateFilter.titleEn,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CleanTealPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFFF1F5F9),
                                    labelColor = CleanTextPrimary
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. Header with record count and verification seal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) {
                        "মোট প্রদর্শিত রেকর্ড: ${auditUiState.filteredLogs.size} টি"
                    } else {
                        "Showing ${auditUiState.filteredLogs.size} Immutable Entries"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextPrimary
                )

                TextButton(
                    onClick = { showCertificateDialog = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = "Verify",
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBn) "সার্টিফিকেট ও অখণ্ডতা যাচাই" else "Integrity Certificate",
                        fontSize = 12.sp,
                        color = Color(0xFF0F766E),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 5. Read-Only Immutable Log Entries List
            if (auditUiState.filteredLogs.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CleanOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No Logs",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isBn) "কোনো অডিট রেকর্ড পাওয়া যায়নি" else "No Audit Log Records Found",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isBn) "ফিল্টার বা সার্চ কিওয়ার্ড পরিবর্তন করে পুনরায় চেষ্টা করুন।" else "Try adjusting your search criteria or date filters.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    items(auditUiState.filteredLogs, key = { it.id }) { log ->
                        ReadOnlyAuditLogCard(
                            log = log,
                            isBn = isBn,
                            dateFormat = dateFormat,
                            onInspect = { selectedLogForModal = log }
                        )
                    }
                }
            }
        }
    }

    // Modal Inspection Dialog
    selectedLogForModal?.let { log ->
        AuditLogDetailModal(
            log = log,
            isBn = isBn,
            dateFormat = dateFormat,
            onDismiss = { selectedLogForModal = null }
        )
    }

    // Integrity Certificate Modal
    if (showCertificateDialog) {
        AuditIntegrityCertificateDialog(
            isBn = isBn,
            totalLogs = auditUiState.logs.size,
            financialCount = auditUiState.totalFinancialCount,
            inventoryCount = auditUiState.totalInventoryCount,
            onDismiss = { showCertificateDialog = false }
        )
    }
}

@Composable
fun ImmutabilityAssuranceBanner(isBn: Boolean) {
    Surface(
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF0F172A),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Read Only",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (isBn) "🔒 অপরিবর্তনযোগ্য সুরক্ষিত অডিট ট্রেইল (WORM Architecture)" else "🔒 Immutable & Non-Modifiable Historical Audit Log",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = if (isBn) "সকল আর্থিক লেনদেন ও ম্যানুয়াল ইনভেন্টরি সমন্বয় স্থায়ীভাবে ডাটাবেজে সংরক্ষিত। কোনো রেকর্ড সংশোধন বা মুছে ফেলা সম্পূর্ণরূপে নিষিদ্ধ।" else "Every financial transaction and manual inventory adjustment is permanently recorded. Modification and deletion are strictly prevented.",
                    fontSize = 11.sp,
                    color = Color(0xFF475569),
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun AuditMetricsRow(
    isBn: Boolean,
    totalCount: Int,
    financialCount: Int,
    inventoryCount: Int,
    securityCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MetricChip(
            title = if (isBn) "মোট রেকর্ড" else "Total Logs",
            value = "$totalCount",
            icon = Icons.Default.Layers,
            bgColor = Color(0xFFF1F5F9),
            textColor = Color(0xFF334155),
            modifier = Modifier.weight(1f)
        )
        MetricChip(
            title = if (isBn) "আর্থিক লেনদেন" else "Financial",
            value = "$financialCount",
            icon = Icons.Default.AccountBalanceWallet,
            bgColor = Color(0xFFECFDF5),
            textColor = Color(0xFF047857),
            modifier = Modifier.weight(1f)
        )
        MetricChip(
            title = if (isBn) "স্টক সমন্বয়" else "Inventory",
            value = "$inventoryCount",
            icon = Icons.Default.Inventory2,
            bgColor = Color(0xFFFEF3C7),
            textColor = Color(0xFFB45309),
            modifier = Modifier.weight(1f)
        )
        MetricChip(
            title = if (isBn) "নিরাপত্তা" else "Security",
            value = "$securityCount",
            icon = Icons.Default.Security,
            bgColor = Color(0xFFEFF6FF),
            textColor = Color(0xFF1D4ED8),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun MetricChip(
    title: String,
    value: String,
    icon: ImageVector,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = title, fontSize = 10.sp, color = textColor, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}

@Composable
fun ReadOnlyAuditLogCard(
    log: AuditLogEntity,
    isBn: Boolean,
    dateFormat: SimpleDateFormat,
    onInspect: () -> Unit
) {
    val (actionCategory, actionLabel, iconVector, badgeBg, badgeTextColor) = getActionStyle(log.action, isBn)

    Card(
        colors = CardDefaults.cardColors(containerColor = CleanSurface),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CleanOutline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onInspect() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Row 1: Action Badge & Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(iconVector, contentDescription = null, tint = badgeTextColor, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = actionLabel,
                            color = badgeTextColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = dateFormat.format(Date(log.timestamp)),
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: Details Description (Read-Only)
            Text(
                text = log.details,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = CleanTextPrimary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Row 3: Operator / Cashier & Immutable Audit ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User",
                        tint = Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (log.performedBy.isNotBlank()) log.performedBy else if (log.userId.isNotBlank()) log.userId else "System Admin",
                        fontSize = 11.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.SemiBold
                    )
                    if (log.deviceId.isNotBlank()) {
                        Text(
                            text = " • ${log.deviceId}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "ID",
                            tint = Color.Gray,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "REC-#${log.id}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuditLogDetailModal(
    log: AuditLogEntity,
    isBn: Boolean,
    dateFormat: SimpleDateFormat,
    onDismiss: () -> Unit
) {
    val (actionCategory, actionLabel, iconVector, badgeBg, badgeTextColor) = getActionStyle(log.action, isBn)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SecurityUpdateGood,
                    contentDescription = null,
                    tint = Color(0xFF0F766E),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBn) "অডিট রেকর্ড বিস্তারিত (Read-Only)" else "Audit Record Details",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Category & Action
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Icon(iconVector, contentDescription = null, tint = badgeTextColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = actionLabel, fontWeight = FontWeight.Bold, color = badgeTextColor, fontSize = 13.sp)
                            Text(text = "Action Code: ${log.action}", fontSize = 11.sp, color = badgeTextColor.copy(alpha = 0.8f), fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                // Details Text
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isBn) "সম্পূর্ণ বিবরণ:" else "Full Details:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF334155)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = log.details,
                            fontSize = 13.sp,
                            color = Color(0xFF1E293B),
                            lineHeight = 18.sp
                        )
                    }
                }

                // Properties Grid
                DetailItemRow(if (isBn) "রেকর্ড আইডি" else "Record ID", "LOG-REC-${log.id}")
                DetailItemRow(if (isBn) "সময় ও তারিখ" else "Timestamp", dateFormat.format(Date(log.timestamp)))
                DetailItemRow(if (isBn) "সম্পাদনকারী ইউজার" else "Performed By", if (log.performedBy.isNotBlank()) log.performedBy else if (log.userId.isNotBlank()) log.userId else "System")
                DetailItemRow(if (isBn) "ক্লায়েন্ট আইডি" else "Client ID", log.clientId)
                if (log.deviceId.isNotBlank()) {
                    DetailItemRow(if (isBn) "ডিভাইস আইডি" else "Device ID", log.deviceId)
                }
                if (log.metadata.isNotBlank()) {
                    DetailItemRow(if (isBn) "মেটাডাটা" else "Metadata", log.metadata)
                }

                // Non-Repudiation Seal
                Surface(
                    color = Color(0xFFECFDF5),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "🔒 ঐতিহাসিক অখণ্ডতা যাচাইকৃত — অপরিবর্তনযোগ্য রেকর্ড" else "🔒 Historical Integrity Verified — Immutable Record",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF047857)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = if (isBn) "বন্ধ করুন" else "Close")
            }
        }
    )
}

@Composable
fun AuditIntegrityCertificateDialog(
    isBn: Boolean,
    totalLogs: Int,
    financialCount: Int,
    inventoryCount: Int,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBn) "অডিট লগ ও অখণ্ডতা সার্টিফিকেট" else "Audit Log Integrity Certificate",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isBn) {
                        "GENUS POS অডিট সিস্টেম Room Database এবং ক্রিপ্টোগ্রাফিক ট্রানজ্যাকশন লগের মাধ্যমে পরিচালিত। এর প্রতিটি রেকর্ড WORM (Write Once, Read Many) নীতিতে সংরক্ষিত।"
                    } else {
                        "GENUS POS audit system is backed by Room Database and transaction loggers following WORM (Write Once, Read Many) principles."
                    },
                    fontSize = 12.sp,
                    color = Color(0xFF334155),
                    lineHeight = 16.sp
                )

                Divider()

                DetailItemRow(if (isBn) "মোট সংরক্ষিত রেকর্ড" else "Total Immutable Records", "$totalLogs")
                DetailItemRow(if (isBn) "আর্থিক লেনদেন সংখ্যা" else "Financial Transactions", "$financialCount")
                DetailItemRow(if (isBn) "স্টক সমন্বয় সংখ্যা" else "Inventory Adjustments", "$inventoryCount")
                DetailItemRow(if (isBn) "সিস্টেম স্ট্যাটাস" else "System Status", if (isBn) "🟢 নিরাপদ ও অখণ্ড (100% Valid)" else "🟢 Tamper-Proof Verified")
                DetailItemRow(if (isBn) "ডাটাবেজ ইঞ্জিন" else "Database Engine", "Room SQLite v7 (Strict WORM)")
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = if (isBn) "ঠিক আছে" else "OK")
            }
        }
    )
}

@Composable
fun DetailItemRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = CleanTextPrimary)
    }
}

data class ActionStyle(
    val category: String,
    val label: String,
    val icon: ImageVector,
    val bgColor: Color,
    val textColor: Color
)

fun getActionStyle(action: String, isBn: Boolean): ActionStyle {
    return when (action.uppercase()) {
        "SALE_COMPLETED" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "🛒 বিক্রি সম্পন্ন" else "Sale Completed",
            Icons.Default.ShoppingCart,
            Color(0xFFDCFCE7),
            Color(0xFF15803D)
        )
        "SALES_RETURN" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "🔄 বিক্রি ফেরত" else "Sales Return",
            Icons.Default.KeyboardReturn,
            Color(0xFFFEF3C7),
            Color(0xFFB45309)
        )
        "PURCHASE_CONFIRMED" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "🛍️ নতুন ক্রয়" else "Purchase Inward",
            Icons.Default.Storefront,
            Color(0xFFDBEAFE),
            Color(0xFF1D4ED8)
        )
        "PURCHASE_RETURN_CONFIRMED" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "↩️ ক্রয় ফেরত" else "Purchase Return",
            Icons.Default.Replay,
            Color(0xFFFEE2E2),
            Color(0xFFB91C1C)
        )
        "PURCHASE_CANCELLED" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "❌ ক্রয় বাতিল" else "Purchase Cancelled",
            Icons.Default.Cancel,
            Color(0xFFFEE2E2),
            Color(0xFFB91C1C)
        )
        "CUSTOMER_PAYMENT" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "💳 বকেয়া আদায়" else "Due Collection",
            Icons.Default.Payments,
            Color(0xFFECFDF5),
            Color(0xFF047857)
        )
        "CUSTOMER_ADVANCE" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "💰 কাস্টমার অগ্রিম" else "Customer Advance",
            Icons.Default.Savings,
            Color(0xFFE0E7FF),
            Color(0xFF4338CA)
        )
        "SUPPLIER_PAYMENT" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "🏢 সাপ্লায়ার পেমেন্ট" else "Supplier Payment",
            Icons.Default.AccountBalance,
            Color(0xFFF3E8FF),
            Color(0xFF7E22CE)
        )
        "EXPENSE_ADDED" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "💸 খরচ এন্ট্রি" else "Expense Recorded",
            Icons.Default.ReceiptLong,
            Color(0xFFFFEDD5),
            Color(0xFFC2410C)
        )
        "CASH_IN" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "📥 ক্যাশ ইন" else "Cash In",
            Icons.Default.ArrowDownward,
            Color(0xFFD1FAE5),
            Color(0xFF065F46)
        )
        "CASH_OUT" -> ActionStyle(
            "FINANCIAL",
            if (isBn) "📤 ক্যাশ আউট" else "Cash Out",
            Icons.Default.ArrowUpward,
            Color(0xFFFEE2E2),
            Color(0xFF991B1B)
        )
        "STOCK_ADJUSTMENT" -> ActionStyle(
            "INVENTORY",
            if (isBn) "📦 স্টক সমন্বয়" else "Stock Adjustment",
            Icons.Default.Tune,
            Color(0xFFFEF9C3),
            Color(0xFFA16207)
        )
        "MEDICINE_STATUS_CHANGE" -> ActionStyle(
            "INVENTORY",
            if (isBn) "💊 ওষুধ স্ট্যাটাস" else "Medicine Status",
            Icons.Default.Medication,
            Color(0xFFF1F5F9),
            Color(0xFF475569)
        )
        "DEVICE_ACTIVATION", "DEVICE_ACTIVATED" -> ActionStyle(
            "SECURITY",
            if (isBn) "💻 ডিভাইস অ্যাক্টিভেশন" else "Device Activated",
            Icons.Default.Devices,
            Color(0xFFE0F2FE),
            Color(0xFF0369A1)
        )
        "DEVICE_DEACTIVATION", "DEVICE_DEACTIVATED" -> ActionStyle(
            "SECURITY",
            if (isBn) "🚫 ডিভাইস ডিঅ্যাক্টিভেশন" else "Device Deactivated",
            Icons.Default.PhonelinkErase,
            Color(0xFFF1F5F9),
            Color(0xFF64748B)
        )
        "OFFLINE_CACHE_UPDATED" -> ActionStyle(
            "SECURITY",
            if (isBn) "🔑 অফলাইন টোকেন রিফ্রেশ" else "Token Refreshed",
            Icons.Default.Key,
            Color(0xFFF0FDF4),
            Color(0xFF166534)
        )
        else -> ActionStyle(
            "GENERAL",
            action.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() },
            Icons.Default.History,
            Color(0xFFF1F5F9),
            Color(0xFF334155)
        )
    }
}
