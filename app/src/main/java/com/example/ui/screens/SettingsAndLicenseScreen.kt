package com.example.ui.screens

import androidx.compose.foundation.background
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
import com.example.data.entity.ClientEntity
import com.example.data.entity.DeviceEntity
import com.example.data.entity.SubscriptionEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.Language

@Composable
fun SettingsAndLicenseScreen(
    client: ClientEntity?,
    subscription: SubscriptionEntity?,
    devices: List<DeviceEntity>,
    currentLanguage: Language,
    isOnline: Boolean,
    offlineGraceDays: Int,
    onActivateDevice: (String, String) -> Unit,
    onDeactivateDevice: (String) -> Unit,
    onToggleOnline: () -> Unit
) {
    val isBn = currentLanguage == Language.BENGALI

    var showAddDeviceDialog by remember { mutableStateOf(false) }
    var newDeviceName by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("Windows") }

    val activeWindowsCount = devices.count { it.platform.equals("Windows", ignoreCase = true) && it.activationStatus == "Active" }
    val activeAndroidCount = devices.count { it.platform.equals("Android", ignoreCase = true) && it.activationStatus == "Active" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Title
        item {
            Text(
                text = if (isBn) "লাইসেন্স, ডিভাইস ও সাবস্ক্রিপশন সেটিংস" else "License, Device & Subscription",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // 1. Client Account & License Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isBn) "ফার্মেসী ক্লায়েন্ট তথ্য (Client Account)" else "Client Account Info",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = EmeraldDark
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val (badgeBg, badgeText, badgeColor) = when ((client?.status ?: "ACTIVE").uppercase()) {
                                "ACTIVE" -> Triple(Color(0xFFD1FAE5), "🟢 সক্রিয়", EmeraldDark)
                                "EXPIRING_SOON" -> Triple(Color(0xFFFEF3C7), "🟡 মেয়াদ শেষের পথে", Color(0xFFB45309))
                                "EXPIRED" -> Triple(Color(0xFFFEE2E2), "🔴 মেয়াদ শেষ", Color(0xFFB91C1C))
                                else -> Triple(Color(0xFFF1F5F9), "⚫ স্থগিত", Color(0xFF475569))
                            }
                            Surface(
                                color = badgeBg,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    color = badgeColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))

                    DetailRow(if (isBn) "লাইসেন্স" else "License ID", subscription?.subscriptionId ?: "LIC-BD-88219")
                    DetailRow(if (isBn) "লাইসেন্স নম্বর" else "License Key", client?.licenseKey ?: "GENUS-BD-7K4P-X92M-8QTR")
                    DetailRow(if (isBn) "ব্যবসা প্রতিষ্ঠানের নাম" else "Business Name", client?.companyName ?: "মেসার্স আল-মদীনা ফার্মেসী")
                    DetailRow(if (isBn) "মালিকের নাম" else "Owner Name", client?.ownerName ?: "মোহাম্মদ রফিকুল ইসলাম")
                    DetailRow(if (isBn) "ড্রাগ লাইসেন্স নং" else "Drug License No", client?.pharmacyLicenseNumber ?: "DGDA-DHK-2025-08129")
                    DetailRow(if (isBn) "মেয়াদ" else "Expiry Date", subscription?.expiryDate ?: "2026-12-31")
                    DetailRow(if (isBn) "সক্রিয় ডিভাইস (Windows PC)" else "Active Windows PC", "$activeWindowsCount / 5")
                    DetailRow(if (isBn) "সক্রিয় ডিভাইস (Android)" else "Active Android", "$activeAndroidCount / 1")
                }
            }
        }

        // 2. Subscription & Offline Grace Period Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "সাবস্ক্রিপশন ও ৭-দিনের অফলাইন গ্রেস পিরিয়ড" else "Subscription & 7-Day Offline Grace Period",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isOnline) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isOnline) {
                                    if (isBn) "ক্লাউড স্ট্যাটাস: অনলাইন (অনটাইম সিঙ্ক)" else "Cloud Status: Online"
                                } else {
                                    if (isBn) "ক্লাউড স্ট্যাটাস: অফলাইন ($offlineGraceDays দিন গ্রেস পিরিয়ড বাকি)" else "Cloud Status: Offline (${offlineGraceDays}d left)"
                                },
                                fontWeight = FontWeight.Bold,
                                color = if (isOnline) EmeraldDark else Color(0xFF991B1B),
                                fontSize = 13.sp
                            )
                            Text(
                                text = if (isBn) "স্থানীয় সাইন করা JWT টোকেন দ্বারা অফলাইন সেলস নিরাপদ" else "Signed cached local authorization token active",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Button(
                            onClick = onToggleOnline,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOnline) Color(0xFF065F46) else Color(0xFFB91C1C)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isOnline) (if (isBn) "অফলাইন করুন" else "Set Offline") else (if (isBn) "অনলাইন করুন" else "Set Online"),
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    DetailRow(if (isBn) "প্ল্যান টাইপ" else "Plan", subscription?.planId ?: "Professional Plan")
                    DetailRow(if (isBn) "মেয়াদ উত্তীর্ণের তারিখ" else "Expiry Date", subscription?.expiryDate ?: "2026-12-31")
                    DetailRow(if (isBn) "অটো রিনিউয়াল" else "Auto Renew", if (subscription?.autoRenew == true) "সক্রিয় (Active)" else "নিষ্ক্রিয়")
                    DetailRow(if (isBn) "গ্রেস পিরিয়ড সীমা" else "Grace Period", "৭ দিন (7 Days Cached Token)")
                }
            }
        }

        // 3. Device Activation Enforcement Card (5 PC + 1 Mobile)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isBn) "ডিভাইস অ্যাক্টিভেশন ম্যানেজমেন্ট" else "Device Activation Limits",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBn) "প্রফেশনাল লাইসেন্স সীমা: ৫ PC + ১ Android Mobile" else "Professional Limit: 5 PC + 1 Android Mobile",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Button(
                            onClick = { showAddDeviceDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isBn) "+ নতুন ডিভাইস" else "+ Add Device",
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress Meters for Limits
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Windows PC Limit: $activeWindowsCount / 5 Active",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        LinearProgressIndicator(
                            progress = activeWindowsCount / 5f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = if (activeWindowsCount >= 5) RoseWarning else EmeraldPrimary,
                            trackColor = Color(0xFFE2E8F0)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Android Mobile Limit: $activeAndroidCount / 1 Active",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        LinearProgressIndicator(
                            progress = activeAndroidCount / 1f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = if (activeAndroidCount >= 1) RoseWarning else EmeraldPrimary,
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isBn) "নিবন্ধিত ডিভাইসের তালিকা:" else "Registered Devices:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // List of Active Registered Devices
        items(devices) { device ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = if (device.platform.equals("Windows", ignoreCase = true)) Color(0xFFE0F2FE) else Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (device.platform.equals("Windows", ignoreCase = true)) "💻 PC" else "📱 MOB",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }

                        Column {
                            Text(
                                text = device.deviceName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "ID: ${device.deviceId} | Platform: ${device.platform}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    if (device.activationStatus == "Active") {
                        OutlinedButton(
                            onClick = { onDeactivateDevice(device.deviceId) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseWarning),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(
                                text = if (isBn) "ডি-অ্যাক্টিভেট" else "Deactivate",
                                fontSize = 11.sp
                            )
                        }
                    } else {
                        Surface(
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = if (isBn) "নিষ্ক্রিয়" else "Deactivated",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog for Activating New Device
    if (showAddDeviceDialog) {
        AlertDialog(
            onDismissRequest = { showAddDeviceDialog = false },
            title = {
                Text(
                    text = if (isBn) "নতুন ডিভাইস অ্যাক্টিভেট করুন" else "Activate New Device",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isBn) "ডিভাইসের নাম এবং প্ল্যাটফর্ম নির্বাচন করুন:" else "Select platform & device name:",
                        fontSize = 12.sp
                    )

                    OutlinedTextField(
                        value = newDeviceName,
                        onValueChange = { newDeviceName = it },
                        label = { Text(if (isBn) "ডিভাইসের নাম (যেমন: Counter-04 PC)" else "Device Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = selectedPlatform == "Windows",
                            onClick = { selectedPlatform = "Windows" },
                            label = { Text("💻 Windows (Max 5)") }
                        )
                        FilterChip(
                            selected = selectedPlatform == "Android",
                            onClick = { selectedPlatform = "Android" },
                            label = { Text("📱 Android (Max 1)") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onActivateDevice(newDeviceName, selectedPlatform)
                        newDeviceName = ""
                        showAddDeviceDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text(if (isBn) "অ্যাক্টিভেট করুন" else "Activate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDeviceDialog = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
