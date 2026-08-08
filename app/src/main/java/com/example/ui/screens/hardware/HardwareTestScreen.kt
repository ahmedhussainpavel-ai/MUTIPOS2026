package com.example.ui.screens.hardware

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hardware.HardwareManager
import com.example.hardware.KeyboardShortcutRegistry
import com.example.ui.theme.*
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HardwareTestScreen(
    viewModel: GenusPosViewModel,
    modifier: Modifier = Modifier
) {
    val isBn = viewModel.currentLanguage.collectAsState().value == Language.BENGALI
    val scope = rememberCoroutineScope()
    val lastScanCode by HardwareManager.lastScanCode.collectAsState()
    val hardwareStatus by HardwareManager.lastHardwareStatus.collectAsState()

    var testBarcodeResult by remember { mutableStateOf("") }
    var actionStatusMessage by remember { mutableStateOf<String?>(null) }
    var isOperating by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        HardwareManager.startBarcodeListening { scannedCode ->
            testBarcodeResult = scannedCode
        }
        onDispose {
            HardwareManager.stopBarcodeListening()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🛠️ ", fontSize = 22.sp)
                        Text(
                            text = if (isBn) "হার্ডওয়্যার টেস্ট ডায়াগনস্টিকস" else "Hardware Diagnostics & Testing",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanTealPrimary.copy(alpha = 0.1f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CleanTealPrimary.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isBn) "বর্তমান হার্ডওয়্যার স্ট্যাটাস" else "System Hardware Status",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = hardwareStatus,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTealPrimary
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Print, contentDescription = null, tint = CleanTealPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "১. থার্মাল ও এ৪ প্রিন্টার টেস্ট" else "1. Thermal / A4 Printer Test",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (isBn) "৫০মিমি / ৮০মিমি থার্মাল পেপার অথবা A4 সাইজ ইনভয়েস প্রিন্ট টেস্ট করুন।" else "Run diagnostic test print on ESC/POS thermal or A4 page.",
                            fontSize = 12.sp,
                            color = CleanTextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                scope.launch {
                                    isOperating = true
                                    val res = HardwareManager.testPrint()
                                    isOperating = false
                                    actionStatusMessage = if (isBn) res.messageBn else res.messageEn
                                }
                            },
                            enabled = !isOperating,
                            colors = ButtonDefaults.buttonColors(containerColor = CleanTealPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = if (isBn) "টেস্ট প্রিন্ট পাঠান" else "Send Test Print")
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
                            Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null, tint = Color(0xFF0288D1))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "২. ইউএসবি বারকোড স্ক্যানার টেস্ট" else "2. USB Barcode Scanner Test",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (isBn) "বারকোড স্ক্যানার দিয়ে যেকোনো ঔষধের গায়ে থাকা স্ক্যান করুন:" else "Scan any barcode using handheld USB barcode scanner:",
                            fontSize = 12.sp,
                            color = CleanTextSecondary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                                .border(1.dp, CleanOutline, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = if (testBarcodeResult.isNotBlank()) "Scanned: $testBarcodeResult" else (if (isBn) "বারকোড স্ক্যান করার জন্য অপেক্ষা করা হচ্ছে..." else "Waiting for scanner input..."),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (testBarcodeResult.isNotBlank()) Color(0xFF2E7D32) else Color.Gray
                            )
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
                            Icon(imageVector = Icons.Default.Build, contentDescription = null, tint = Color(0xFFE65100))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "৩. ক্যাশ ড্রয়ার পালস টেস্ট" else "3. Cash Drawer Pulse Test",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                scope.launch {
                                    isOperating = true
                                    val res = HardwareManager.openCashDrawer()
                                    isOperating = false
                                    actionStatusMessage = if (isBn) res.messageBn else res.messageEn
                                }
                            },
                            enabled = !isOperating,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = if (isBn) "ক্যাশ ড্রয়ার সিগন্যাল ট্রিগার করুন" else "Trigger Cash Drawer Pulse")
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
                            Icon(imageVector = Icons.Default.Keyboard, contentDescription = null, tint = Color(0xFF7B1FA2))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "৪. ডেসকটপ কীবোর্ড শর্টকাট তালিকা" else "4. Desktop POS Keyboard Shortcuts",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        KeyboardShortcutRegistry.defaultShortcuts.forEach { sc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFEDE7F6), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(text = sc.keyLabel, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF7B1FA2))
                                }
                                Text(
                                    text = if (isBn) sc.descriptionBn else sc.descriptionEn,
                                    fontSize = 12.sp,
                                    color = CleanTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
