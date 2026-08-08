package com.example.ui.screens.release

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.release.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemMaintenanceScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val isBn = viewModel.currentLanguage.collectAsState().value == Language.BENGALI
    val scope = rememberCoroutineScope()

    val backups by BackupRestoreManager.backupList.collectAsState()
    val backupStatus by BackupRestoreManager.lastBackupStatus.collectAsState()
    val hasPendingRecovery by CrashRecoveryEngine.hasPendingRecovery.collectAsState()
    val recoveredSession by CrashRecoveryEngine.recoveredSession.collectAsState()
    val isTesting by StressTestEngine.isTesting.collectAsState()
    val stressTestResult by StressTestEngine.lastResult.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Backup/Restore, 1: Auto-Update, 2: Crash Recovery & DB, 3: Stress Test & Version Info
    var statusNotification by remember { mutableStateOf<String?>(null) }
    var integrityReport by remember { mutableStateOf<IntegrityReport?>(null) }
    var isRunningDbCheck by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🛡️ ", fontSize = 22.sp)
                        Text(
                            text = if (isBn) "সিস্টেম রিলিজ, ব্যাকআপ ও মেইনটেন্যান্স" else "System Release & Maintenance",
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
            // Navigation Tabs
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                edgePadding = 0.dp,
                containerColor = CleanSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text(if (isBn) "💾 ব্যাকআপ ও রিস্টোর" else "Backup & Restore", fontSize = 12.sp) }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text(if (isBn) "🔄 অটো-আপডেট" else "Auto-Update", fontSize = 12.sp) }
                )
                Tab(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    text = { Text(if (isBn) "🚑 রিকভারি ও ডিবি হেলথ" else "Recovery & DB Health", fontSize = 12.sp) }
                )
                Tab(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    text = { Text(if (isBn) "⚡ পারফর্মেন্স টেস্ট ও সংস্করণ" else "Benchmark & Release Info", fontSize = 12.sp) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            statusNotification?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = msg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            when (activeTab) {
                0 -> {
                    // Backup & Restore
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = if (isBn) "স্বয়ংক্রিয় ও ম্যানুয়াল ব্যাকআপ" else "Automatic & Manual Data Backup",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanTealPrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = backupStatus,
                                        fontSize = 12.sp,
                                        color = CleanTextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Button(
                                            onClick = {
                                                val b = BackupRestoreManager.createBackup(isAuto = false)
                                                statusNotification = if (isBn) "ম্যানুয়াল ব্যাকআপ তৈরি হয়েছে: ${b.fileName}" else "Manual backup generated: ${b.fileName}"
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isBn) "এখনই ব্যাকআপ নিন" else "Create Backup Now", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = if (isBn) "সংরক্ষিত ব্যাকআপ তালিকা (সর্বশেষ ৩০টি অটো-রোটেটেড):" else "Saved Backups (Last 30 Auto-Rotated):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanTextPrimary
                            )
                        }

                        items(backups) { bak ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = bak.fileName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            if (bak.isAutoBackup) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFFE0F2F1), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("Auto", fontSize = 10.sp, color = CleanTealPrimary, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        Text(text = "তারিখ: ${bak.timestamp} | সাইজ: ${String.format("%.1f", bak.sizeKb)} KB | AES-256 Encrypted", fontSize = 11.sp, color = CleanTextSecondary)
                                    }

                                    Button(
                                        onClick = {
                                            val preview = BackupRestoreManager.getRestorePreview(bak)
                                            val msg = BackupRestoreManager.restoreFromBackup(bak)
                                            statusNotification = msg
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isBn) "রিস্টোর" else "Restore", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Auto-Update
                    val updateState by AutoUpdateManager.updateState.collectAsState()
                    val progress by AutoUpdateManager.downloadProgress.collectAsState()
                    val manifest = AutoUpdateManager.currentManifest

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.SystemUpdate, contentDescription = null, tint = CleanTealPrimary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isBn) "অটো-আপডেট ইঞ্জিন (Staged Release Channel)" else "Auto-Update Engine (Staged Rollout)",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(text = "বর্তমান ইনস্টলড ভার্সন: ${ReleaseConfig.currentVersion.version} (Build ${ReleaseConfig.currentVersion.buildNumber})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(text = "নতুন এভেইলএবল ভার্সন: ${manifest.latestVersion} (Build ${manifest.latestBuildNumber})", fontSize = 12.sp, color = CleanTealPrimary, fontWeight = FontWeight.Bold)

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(text = if (isBn) "রিলিজ নোটস:" else "Release Notes:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(text = if (isBn) manifest.releaseNotesBn else manifest.releaseNotesEn, fontSize = 11.sp, color = CleanTextSecondary)

                                    Spacer(modifier = Modifier.height(16.dp))

                                    if (updateState == UpdateState.DOWNLOADING) {
                                        LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "ডাউনলোড হচ্ছে... ${(progress * 100).toInt()}%", fontSize = 11.sp, color = CleanTextSecondary)
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                AutoUpdateManager.startDownload {
                                                    statusNotification = AutoUpdateManager.triggerInstallerRestart()
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Download, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isBn) "আপডেট ফাইল ইনস্টল করুন (48.5 MB)" else "Download & Install Update")
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // Crash Recovery & DB Diagnostics
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = if (hasPendingRecovery) Color(0xFFFFF3E0) else CleanSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (hasPendingRecovery) Color(0xFFFFB74D) else CleanOutline),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFFE65100))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isBn) "ক্র্যাশ রিকভারি ইঞ্জিন (Crash & Draft Recovery)" else "Crash & Draft Recovery Engine",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE65100)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (hasPendingRecovery) {
                                        Text(
                                            text = if (isBn) "অপ্রত্যাশিতভাবে সিস্টেম বন্ধ হওয়ার পূর্বে একটি অসম্পূর্ণ কার্ট ড্রাফট উদ্ধার করা হয়েছে!" else "Unsaved active cart draft recovered from sudden app shutdown!",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(text = "গ্রাহক: ${recoveredSession.customerName}", fontSize = 11.sp)
                                        Text(text = "আইটেম: ${recoveredSession.itemsSummary.joinToString(", ")}", fontSize = 11.sp, color = CleanTextSecondary)
                                        Text(text = "মোট পরিমাণ: ৳${recoveredSession.pendingTotal}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTealPrimary)

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    CrashRecoveryEngine.restoreSession()
                                                    statusNotification = if (isBn) "ড্রাফট বিক্রি সফলভাবে POS কার্টে লোড হয়েছে!" else "Recovered draft transaction loaded into active POS!"
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(if (isBn) "কার্টে উদ্ধার করুন" else "Restore to POS Cart", fontSize = 12.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { CrashRecoveryEngine.dismissRecovery() },
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(if (isBn) "বাতিল" else "Dismiss", fontSize = 12.sp)
                                            }
                                        }
                                    } else {
                                        Text(text = if (isBn) "কোনো পেন্ডিং বা ক্র্যাশকৃত অনিষ্পন্ন লেনদেন নেই। সিস্টেম সুরক্ষিত।" else "No pending crashed sessions found. System operating normally.", fontSize = 12.sp, color = CleanTextSecondary)
                                    }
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = CleanTealPrimary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isBn) "ডাটাবেস ইন্টিগ্রিটি ও ডায়াগনস্টিকস" else "Database Integrity Diagnostics",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                isRunningDbCheck = true
                                                integrityReport = DbIntegrityDiagnostics.runDiagnostics()
                                                isRunningDbCheck = false
                                            }
                                        },
                                        enabled = !isRunningDbCheck,
                                        colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        if (isRunningDbCheck) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                                        } else {
                                            Text(if (isBn) "ডায়াগনস্টিকস রান করুন" else "Run DB Health Diagnostics", fontSize = 12.sp)
                                        }
                                    }

                                    integrityReport?.let { report ->
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Divider()
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(text = "টেবিল সংখ্যা: ${report.tablesChecked} | ডাটাবেস সাইজ: ${report.totalDatabaseSizeMb} MB", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "ইন্ডেক্স স্ট্যাটাস: ${report.indexStatus}", fontSize = 11.sp, color = Color(0xFF2E7D32))
                                        Text(text = "ফরেন কী ভ্যালিডেশন: ${report.foreignKeyStatus}", fontSize = 11.sp, color = Color(0xFF2E7D32))
                                        if (report.warnings.isNotEmpty()) {
                                            Text(text = "পরামর্শ: ${report.warnings.first()}", fontSize = 11.sp, color = Color(0xFFE65100))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // Benchmark & Release Info
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = if (isBn) "কম্পার্শিয়াল পারফর্মেন্স ও স্ট্রেস টেস্ট (1,000,000+ Records Benchmark)" else "Commercial Performance Benchmark (1,000,000+ Records)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanTealPrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isBn) "১০,০০০+ মেডিসিন, ১০,০০,০০০ সেলস এবং ৫,০০,০০০ লেজার ডামি রেকর্ড সার্চ ও রিপোর্টিং স্পীড বেঞ্চমার্ক পরীক্ষা করুন।" else "Benchmark startup, instant search, invoice compilation & financial query speeds under extreme commercial data loads.",
                                        fontSize = 12.sp,
                                        color = CleanTextSecondary
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                StressTestEngine.runStressTest()
                                            }
                                        },
                                        enabled = !isTesting,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        if (isTesting) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Running Benchmark...", fontSize = 12.sp)
                                        } else {
                                            Icon(imageVector = Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (isBn) "বেঞ্চমার্ক টেস্ট রান করুন" else "Run Stress Benchmark", fontSize = 12.sp)
                                        }
                                    }

                                    stressTestResult?.let { res ->
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                                                .border(1.dp, Color(0xFFA5D6A7), RoundedCornerShape(8.dp))
                                                .padding(12.dp)
                                        ) {
                                            Column {
                                                Text(text = res.PassStatus, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2E7D32))
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(text = "• অ্যাপ স্টার্টআপ লেটেন্সি: ${res.StartupTimeMs} ms", fontSize = 11.sp)
                                                Text(text = "• ১০,০০০ মেডিসিন ইনস্ট্যান্ট সার্চ: ${res.InstantSearchLatencyMs} ms", fontSize = 11.sp)
                                                Text(text = "• ইনভয়েস জেনারেশন ও প্রিন্ট স্পুল: ${res.InvoiceGenerationSpeedMs} ms", fontSize = 11.sp)
                                                Text(text = "• ১০,০০,০০০ রেকর্ড প্রফিট লস রিপোর্ট: ${res.ReportExecutionSpeedMs} ms", fontSize = 11.sp)
                                            }
                                        }
                                    }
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
                                        text = if (isBn) "রিলিজ তথ্য (Release Metadata)" else "Release Metadata",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanTealPrimary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    val rel = ReleaseConfig.currentVersion
                                    Text(text = "ভার্সন: ${rel.version}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "বিল্ড নম্বর: ${rel.buildNumber}", fontSize = 12.sp)
                                    Text(text = "চ্যানেল: ${rel.releaseChannel}", fontSize = 12.sp, color = CleanTealPrimary)
                                    Text(text = "রিলিজ তারিখ: ${rel.buildDate}", fontSize = 12.sp)
                                    Text(text = "পাবলিশার: ${rel.publisher}", fontSize = 12.sp)
                                    Text(text = "টার্গেট প্ল্যাটফর্ম: ${rel.targetOs}", fontSize = 12.sp)
                                    Text(text = "ইনস্টলার ফরম্যাট: ${rel.installerFormat}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
