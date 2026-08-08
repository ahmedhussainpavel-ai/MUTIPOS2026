package com.example.ui.screens.hardware

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hardware.HardwareManager
import com.example.hardware.PaperWidth
import com.example.hardware.PrinterConfig
import com.example.ui.theme.*
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrinterSettingsScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val isBn = viewModel.currentLanguage.collectAsState().value == Language.BENGALI
    val currentConfig by HardwareManager.config.collectAsState()
    val scope = rememberCoroutineScope()

    var printerNameInput by remember(currentConfig) { mutableStateOf(currentConfig.printerName) }
    var selectedPaperWidth by remember(currentConfig) { mutableStateOf(currentConfig.paperWidth) }
    var autoPrintOnSale by remember(currentConfig) { mutableStateOf(currentConfig.autoPrintOnSale) }
    var autoOpenDrawer by remember(currentConfig) { mutableStateOf(currentConfig.autoOpenDrawer) }
    var copiesCount by remember(currentConfig) { mutableStateOf(currentConfig.copies.toString()) }
    var isBluetooth by remember(currentConfig) { mutableStateOf(currentConfig.isBluetooth) }
    var deviceAddress by remember(currentConfig) { mutableStateOf(currentConfig.deviceAddress) }

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isTesting by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🖨️ ", fontSize = 22.sp)
                        Text(
                            text = if (isBn) "প্রিন্টার ও হার্ডওয়্যার সেটিংস" else "Printer & Hardware Settings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextPrimary
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val newCfg = PrinterConfig(
                                printerName = printerNameInput,
                                paperWidth = selectedPaperWidth,
                                autoPrintOnSale = autoPrintOnSale,
                                autoOpenDrawer = autoOpenDrawer,
                                copies = copiesCount.toIntOrNull() ?: 1,
                                isBluetooth = isBluetooth,
                                deviceAddress = deviceAddress
                            )
                            HardwareManager.updateConfig(newCfg)
                            statusMessage = if (isBn) "সেটিংস সফলভাবে সংরক্ষিত হয়েছে" else "Settings saved successfully"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isBn) "সংরক্ষণ করুন" else "Save Settings", fontSize = 13.sp)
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
            statusMessage?.let { msg ->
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

            Card(
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "১. প্রিন্টার পরিচিতি ও কানেকশন" else "1. Printer Connection Info",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTealPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = printerNameInput,
                        onValueChange = { printerNameInput = it },
                        label = { Text(if (isBn) "প্রিন্টারের নাম (POS Printer Name)" else "Printer Device Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(text = if (isBn) "ব্লুটুথ / নেটওয়ার্ক কানেকশন" else "Bluetooth / Network Mode", fontWeight = FontWeight.SemiBold)
                            Text(text = if (isBn) "মোবাইল/এন্ড্রয়েড বা নেটওয়ার্ক প্রিন্টারের জন্য" else "For Android BT or Thermal LAN IP", fontSize = 11.sp, color = CleanTextSecondary)
                        }
                        Switch(
                            checked = isBluetooth,
                            onCheckedChange = { isBluetooth = it }
                        )
                    }

                    if (isBluetooth) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = deviceAddress,
                            onValueChange = { deviceAddress = it },
                            label = { Text(if (isBn) "ব্লুটুথ MAC ঠিকানা বা IP (e.g. 00:11:22:33:44:55)" else "Bluetooth MAC or IP Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "২. পেপার সাইজ ও প্রিন্টিং ফরম্যাট" else "2. Paper Size & Formatting",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTealPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = if (isBn) "কাগজের প্রস্থ (Paper Width):" else "Select Paper Width:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaperWidth.values().forEach { pw ->
                            FilterChip(
                                selected = selectedPaperWidth == pw,
                                onClick = { selectedPaperWidth = pw },
                                label = { Text(pw.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = copiesCount,
                        onValueChange = { copiesCount = it },
                        label = { Text(if (isBn) "প্রিন্ট কপি সংখ্যা (Default Copies)" else "Number of Copies") },
                        modifier = Modifier.fillMaxWidth(0.5f),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CleanOutline),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "৩. অটোমেশন সেটিংস" else "3. POS Automation Settings",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTealPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = if (isBn) "বিক্রির সাথে সাথে অটো প্রিন্ট" else "Auto Print Receipt on Sale Checkout", fontWeight = FontWeight.Medium)
                        Switch(
                            checked = autoPrintOnSale,
                            onCheckedChange = { autoPrintOnSale = it }
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = if (isBn) "বিক্রি শেষে অটো ক্যাশ ড্রয়ার খুলুন" else "Auto Open Cash Drawer on Sale", fontWeight = FontWeight.Medium)
                        Switch(
                            checked = autoOpenDrawer,
                            onCheckedChange = { autoOpenDrawer = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    scope.launch {
                        isTesting = true
                        val res = HardwareManager.testPrint()
                        isTesting = false
                        statusMessage = if (isBn) res.messageBn else res.messageEn
                    }
                },
                enabled = !isTesting,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isTesting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                } else {
                    Icon(imageVector = Icons.Default.Print, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBn) "টেস্ট পেপার প্রিন্ট দিন (Diagnostic Test Print)" else "Run Diagnostic Test Print",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
