package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.Language

@Composable
fun CloudAdminScreen(currentLanguage: Language) {
    val isBn = currentLanguage == Language.BENGALI

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🌐 GENUS POS Web Admin / Cloud Panel",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBn) "কোম্পানি এডমিনিস্ট্রেটরদের জন্য কেন্দ্রীয় ক্লায়েন্ট, লাইসেন্স ও ডিভাইস মনিটরিং পোর্টাল" else "Central client, license & device management portal for GENUS company admins",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Section 1: Client Overview Table Simulation
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "ফার্মেসী ক্লায়েন্ট অ্যাকাউন্টস (Clients Overview)" else "Pharmacy Clients Overview",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ClientRowSim(
                        name = "মেসার্স আল-মদীনা ফার্মেসী",
                        clientId = "GP-CLIENT-88219",
                        plan = "Professional (5 PC + 1 Mob)",
                        devices = "3/5 PC | 1/1 Mob",
                        status = "Active"
                    )
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ClientRowSim(
                        name = "বিসমিল্লাহ মেডিকেল হল",
                        clientId = "GP-CLIENT-99104",
                        plan = "Professional (5 PC + 1 Mob)",
                        devices = "5/5 PC | 1/1 Mob",
                        status = "Active"
                    )
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    ClientRowSim(
                        name = "সেবা ফার্মেসী অ্যান্ড সার্জিক্যাল",
                        clientId = "GP-CLIENT-77312",
                        plan = "Basic (2 PC)",
                        devices = "2/2 PC | 0/1 Mob",
                        status = "Grace Period"
                    )
                }
            }
        }

        // Section 2: Quick License Generator
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "নতুন ক্লায়েন্ট লাইসেন্স জেনারেটর" else "Generate New Client License",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = "মেসার্স গ্রীন লাইফ ফার্মেসী",
                        onValueChange = {},
                        label = { Text(if (isBn) "ফার্মেসীর নাম" else "Pharmacy Name") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = "01812-345678",
                        onValueChange = {},
                        label = { Text(if (isBn) "মোবাইল নম্বর" else "Phone") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isBn) "লাইসেন্স কী জেনারেট করুন (GNS-PRO-2026-XXXX)" else "Generate License Key")
                    }
                }
            }
        }
    }
}

@Composable
fun ClientRowSim(name: String, clientId: String, plan: String, devices: String, status: String) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(text = "Client ID: $clientId", fontSize = 11.sp, color = Color.Gray)
            }
            Surface(
                color = if (status == "Active") Color(0xFFD1FAE5) else Color(0xFFFEF3C7),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = status,
                    color = if (status == "Active") Color(0xFF047857) else Color(0xFFB45309),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Plan: $plan", fontSize = 11.sp, color = Color.DarkGray)
            Text(text = "Active Devices: $devices", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = EmeraldDark)
        }
    }
}
