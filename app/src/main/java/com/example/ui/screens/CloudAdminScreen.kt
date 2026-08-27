package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AuditLogEntity
import com.example.data.license.*
import com.example.ui.screens.audit.ReadOnlyAuditLogCard
import com.example.ui.screens.audit.AuditLogDetailModal
import com.example.ui.screens.audit.ImmutabilityAssuranceBanner
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudAdminScreen(currentLanguage: Language, viewModel: GenusPosViewModel? = null) {
    val isBn = currentLanguage == Language.BENGALI
    var selectedTab by remember { mutableStateOf(0) }

    // Cloud Engine States
    var clientsList by remember { mutableStateOf(CloudLicenseServerEngine.clients.values.toList()) }
    var licensesList by remember { mutableStateOf(CloudLicenseServerEngine.licenses.values.toList()) }
    var devicesList by remember { mutableStateOf(CloudLicenseServerEngine.devices.values.toList()) }
    var auditLogsList by remember { mutableStateOf(CloudLicenseServerEngine.auditLogs.toList()) }

    fun refreshData() {
        clientsList = CloudLicenseServerEngine.clients.values.toList()
        licensesList = CloudLicenseServerEngine.licenses.values.toList()
        devicesList = CloudLicenseServerEngine.devices.values.toList()
        auditLogsList = CloudLicenseServerEngine.auditLogs.toList()
    }

    val totalClients = clientsList.size
    val activeLicenses = licensesList.count { it.status.equals("ACTIVE", ignoreCase = true) }
    val expiredLicenses = licensesList.count { it.status.equals("EXPIRED", ignoreCase = true) }
    val suspendedLicenses = licensesList.count { it.status.equals("SUSPENDED", ignoreCase = true) }
    val activeDevices = devicesList.count { it.status.equals("ACTIVE", ignoreCase = true) }
    val expiringSubscriptions = licensesList.count { 
        val days = (it.subscriptionEnd - System.currentTimeMillis()) / (24 * 3600 * 1000L)
        days in 1..30 
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "🌐 GENUS POS Cloud License Server",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isBn) "রিয়েল-টাইম ক্লায়েন্ট, লাইসেন্স ও ৫ Windows + ১ Android ডিভাইস লিমিট মনিটর" else "Real-time License Server (Max 5 Windows PC + 1 Android Device)",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )
                        }
                    }
                    IconButton(onClick = { refreshData() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                    }
                }
            }
        }

        // Navigation Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0; refreshData() }) {
                Text(if (isBn) "ড্যাশবোর্ড" else "Dashboard", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.SemiBold)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1; refreshData() }) {
                Text(if (isBn) "ক্লায়েন্টস ($totalClients)" else "Clients ($totalClients)", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.SemiBold)
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2; refreshData() }) {
                Text(if (isBn) "লাইসেন্স ও ডিভাইস" else "Licenses & Devices", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.SemiBold)
            }
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3; refreshData() }) {
                Text(if (isBn) "অডিট লগস" else "Audit Logs", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (selectedTab) {
            0 -> DashboardOverviewTab(
                isBn = isBn,
                totalClients = totalClients,
                activeLicenses = activeLicenses,
                expiredLicenses = expiredLicenses,
                suspendedLicenses = suspendedLicenses,
                activeDevices = activeDevices,
                expiringSubscriptions = expiringSubscriptions,
                onRefresh = { refreshData() }
            )
            1 -> ClientsManagementTab(
                isBn = isBn,
                clients = clientsList,
                licenses = licensesList,
                onRefresh = { refreshData() }
            )
            2 -> LicensesAndDevicesTab(
                isBn = isBn,
                licenses = licensesList,
                devices = devicesList,
                onRefresh = { refreshData() }
            )
            3 -> AuditLogsTab(
                isBn = isBn,
                logs = auditLogsList,
                viewModel = viewModel,
                onRefresh = { refreshData() }
            )
        }
    }
}

@Composable
fun DashboardOverviewTab(
    isBn: Boolean,
    totalClients: Int,
    activeLicenses: Int,
    expiredLicenses: Int,
    suspendedLicenses: Int,
    activeDevices: Int,
    expiringSubscriptions: Int,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (isBn) "সার্ভার সামারি ও ম্যাট্রিক্স" else "Server Summary Metrics",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = if (isBn) "মোট ক্লায়েন্ট" else "Total Clients",
                    value = "$totalClients",
                    color = Color(0xFF0284C7),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = if (isBn) "সক্রিয় লাইসেন্স" else "Active Licenses",
                    value = "$activeLicenses",
                    color = Color(0xFF16A34A),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = if (isBn) "মেয়াদোত্তীর্ণ" else "Expired",
                    value = "$expiredLicenses",
                    color = Color(0xFFDC2626),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = if (isBn) "স্থগিত লাইসেন্স" else "Suspended",
                    value = "$suspendedLicenses",
                    color = Color(0xFFD97706),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = if (isBn) "সক্রিয় ডিভাইস (Max 6/Lic)" else "Active Devices",
                    value = "$activeDevices",
                    color = Color(0xFF7C3AED),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = if (isBn) "মেয়াদ শেষের পথে (৩০ দিন)" else "Expiring Soon",
                    value = "$expiringSubscriptions",
                    color = Color(0xFFCA8A04),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "অনুমোদিত ডিভাইস পলিসি (Commercial Rule)" else "Device Limit Policy",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = EmeraldDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• প্রতি ১টি লাইসেন্সে সর্বোচ্চ ৫টি Windows PC যুক্ত হতে পারবে।\n• প্রতি ১টি লাইসেন্সে সর্বোচ্চ ১টি Android ডিভাইস যুক্ত হতে পারবে।\n• সর্বোচ্চ মোট ডিভাইস সীমা = ৬টি।\n• ৭ দিন অফলাইন গ্রেস পিরিয়ড সুবিধা থাকবে।",
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 12.sp, color = color, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsManagementTab(
    isBn: Boolean,
    clients: List<CloudClientRecord>,
    licenses: List<CloudLicenseRecord>,
    onRefresh: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var pharmacyName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var selectedPlan by remember { mutableStateOf(SubscriptionPlan.YEARLY) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "নিবন্ধিত ফার্মেসী ক্লায়েন্ট তালিকা" else "Registered Pharmacy Clients",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isBn) "নতুন ক্লায়েন্ট" else "Add Client")
                }
            }
        }

        items(clients) { client ->
            val lic = licenses.find { it.clientId == client.id }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = client.pharmacyName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(text = "Client ID: ${client.id} (${client.clientCode})", fontSize = 12.sp, color = Color.Gray)
                        }
                        Surface(
                            color = if (client.status == "ACTIVE") Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = client.status,
                                color = if (client.status == "ACTIVE") EmeraldDark else Color.Red,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "মালিক: ${client.ownerName} | মোবাইল: ${client.phone}", fontSize = 12.sp)
                    Text(text = "ঠিকানা: ${client.address} | ইমেইল: ${client.email}", fontSize = 12.sp, color = Color.Gray)
                    if (lic != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "লাইসেন্স কী: ${lic.licenseKey} (প্ল্যান: ${lic.plan.name})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldDark
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (isBn) "নতুন ক্লায়েন্ট নিবন্ধিত করুন" else "Register New Client") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pharmacyName,
                        onValueChange = { pharmacyName = it },
                        label = { Text("ফার্মেসীর নাম") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text("মালিকের নাম") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("মোবাইল নম্বর") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("ইমেইল") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("ঠিকানা") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pharmacyName.isNotBlank() && phone.isNotBlank()) {
                            val res = CloudLicenseServerEngine.handleCreateClient(pharmacyName, ownerName, phone, email, address)
                            if (res.data != null) {
                                CloudLicenseServerEngine.handleCreateLicense(res.data.id, selectedPlan)
                            }
                            onRefresh()
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text(if (isBn) "সংরক্ষণ ও লাইসেন্স তৈরি" else "Save & Create License")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
fun LicensesAndDevicesTab(
    isBn: Boolean,
    licenses: List<CloudLicenseRecord>,
    devices: List<CloudDeviceRecord>,
    onRefresh: () -> Unit
) {
    val df = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (isBn) "ক্লাউড লাইসেন্স ও নিবন্ধিত ডিভাইস" else "Cloud Licenses & Devices",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        items(licenses) { lic ->
            val licDevices = devices.filter { it.licenseId == lic.id || it.clientId == lic.clientId }
            val winCount = licDevices.count { it.deviceType == "WINDOWS" && it.status == "ACTIVE" }
            val androidCount = licDevices.count { it.deviceType == "ANDROID" && it.status == "ACTIVE" }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = lic.licenseKey, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmeraldDark)
                            Text(text = "Client ID: ${lic.clientId} | Plan: ${lic.plan.name}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Surface(
                            color = when (lic.status) {
                                "ACTIVE" -> Color(0xFFD1FAE5)
                                "SUSPENDED" -> Color(0xFFFEF3C7)
                                else -> Color(0xFFFEE2E2)
                            },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = lic.status,
                                color = when (lic.status) {
                                    "ACTIVE" -> EmeraldDark
                                    "SUSPENDED" -> Color(0xFFB45309)
                                    else -> Color.Red
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "মেয়াদোত্তীর্ণের তারিখ: ${df.format(Date(lic.subscriptionEnd))}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "অনুমোদিত ডিভাইস: Windows PC: $winCount/5 | Android: $androidCount/1 (সর্বোচ্চ মোট ৬টি)",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (lic.status == "ACTIVE") {
                            OutlinedButton(
                                onClick = {
                                    CloudLicenseServerEngine.handleSuspendLicense(lic.licenseKey)
                                    onRefresh()
                                }
                            ) {
                                Text("স্থগিত (Suspend)")
                            }
                        } else {
                            Button(
                                onClick = {
                                    CloudLicenseServerEngine.handleReactivateLicense(lic.licenseKey)
                                    onRefresh()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                            ) {
                                Text("সক্রিয় (Reactivate)")
                            }
                        }

                        Button(
                            onClick = {
                                CloudLicenseServerEngine.handleRenewSubscription(lic.licenseKey, SubscriptionPlan.YEARLY)
                                onRefresh()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Text("১ বছর রিনিউ")
                        }
                    }

                    if (licDevices.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "সংযুক্ত ডিভাইসসমূহ:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                        licDevices.forEach { dev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${dev.deviceName} (${dev.deviceType})",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "ID: ${dev.id} | Fingerprint: ${dev.hardwareFingerprint}",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }

                                if (dev.status == "ACTIVE") {
                                    TextButton(
                                        onClick = {
                                            CloudLicenseServerEngine.handleDeactivateDevice(lic.licenseKey, dev.id)
                                            onRefresh()
                                        }
                                    ) {
                                        Text("ডিঅ্যাক্টিভেট", color = Color.Red, fontSize = 11.sp)
                                    }
                                } else {
                                    Text("নিষ্ক্রিয়", fontSize = 11.sp, color = Color.Gray)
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
fun AuditLogsTab(
    isBn: Boolean,
    logs: List<CloudAuditLogRecord>,
    viewModel: GenusPosViewModel? = null,
    onRefresh: () -> Unit
) {
    val df = remember { SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()) }
    var selectedLogMode by remember { mutableStateOf(0) } // 0 = Room DB Financial/Inventory, 1 = Cloud Server
    var selectedDetailLog by remember { mutableStateOf<AuditLogEntity?>(null) }
    var auditSearchQuery by remember { mutableStateOf("") }

    val auditUiState = viewModel?.auditLogUiState?.collectAsState()?.value
    val dbLogs = auditUiState?.filteredLogs ?: emptyList()

    val filteredCloudLogs = remember(logs, auditSearchQuery) {
        if (auditSearchQuery.isBlank()) logs
        else logs.filter {
            it.action.contains(auditSearchQuery, ignoreCase = true) ||
            it.actor.contains(auditSearchQuery, ignoreCase = true) ||
            it.clientId.contains(auditSearchQuery, ignoreCase = true) ||
            it.metadata.contains(auditSearchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ImmutabilityAssuranceBanner(isBn = isBn)
        }

        item {
            TabRow(
                selectedTabIndex = selectedLogMode,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = EmeraldPrimary
            ) {
                Tab(
                    selected = selectedLogMode == 0,
                    onClick = { selectedLogMode = 0 },
                    text = {
                        Text(
                            text = if (isBn) "আর্থিক ও স্টক অডিট ট্রেইল (Local Room DB: ${dbLogs.size})" else "Financial & Inventory Audit (${dbLogs.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                )
                Tab(
                    selected = selectedLogMode == 1,
                    onClick = { selectedLogMode = 1 },
                    text = {
                        Text(
                            text = if (isBn) "ক্লাউড লাইসেন্স ও সিকিউরিটি লগ (${filteredCloudLogs.size})" else "Cloud Server Security (${filteredCloudLogs.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }

        item {
            OutlinedTextField(
                value = auditSearchQuery,
                onValueChange = {
                    auditSearchQuery = it
                    viewModel?.setAuditSearchQuery(it)
                },
                placeholder = {
                    Text(
                        text = if (isBn) "লগ বা ট্রানজ্যাকশন সার্চ করুন..." else "Search logs & transactions...",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = EmeraldPrimary)
                },
                trailingIcon = {
                    if (auditSearchQuery.isNotBlank()) {
                        IconButton(onClick = {
                            auditSearchQuery = ""
                            viewModel?.setAuditSearchQuery("")
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (selectedLogMode == 0) {
            // Room DB Financial & Inventory Logs
            if (dbLogs.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isBn) "কোনো অডিট রেকর্ড পাওয়া যায়নি।" else "No audit records found.",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(dbLogs, key = { it.id }) { log ->
                    ReadOnlyAuditLogCard(
                        log = log,
                        isBn = isBn,
                        dateFormat = df,
                        onInspect = { selectedDetailLog = log }
                    )
                }
            }
        } else {
            // Cloud Server Logs
            if (filteredCloudLogs.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isBn) "কোনো ক্লাউড রেকর্ড নেই।" else "No cloud records found.",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(filteredCloudLogs) { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = log.action,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (log.action.startsWith("FAILED")) Color.Red else EmeraldDark
                                )
                                Text(text = df.format(Date(log.timestamp)), fontSize = 11.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Actor: ${log.actor} | Client: ${log.clientId} | License: ${log.licenseId}",
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                            if (log.metadata.isNotBlank()) {
                                Text(text = "Details: ${log.metadata}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDetailLog?.let { log ->
        AuditLogDetailModal(
            log = log,
            isBn = isBn,
            dateFormat = df,
            onDismiss = { selectedDetailLog = null }
        )
    }
}
