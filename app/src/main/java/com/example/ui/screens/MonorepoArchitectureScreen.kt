package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.Language

@Composable
fun MonorepoArchitectureScreen(currentLanguage: Language) {
    val isBn = currentLanguage == Language.BENGALI

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = EmeraldDark),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🏗️ GENUS POS — STEP 1 Foundation Architecture",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBn) "বাংলাদেশের ফার্মেসী ব্যবসার জন্য কমার্শিয়াল-গ্রেড মাল্টি-প্ল্যাটফর্ম আর্কিটেকচার" else "Commercial-grade multi-platform architecture for Bangladesh Pharmacies",
                        color = Color(0xFFA7F3D0),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Section 1: Monorepo Folder Structure
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "১. প্রফেশনাল মোনোরেপো ফোল্ডার স্ট্রাকচার (Monorepo Tree)" else "1. Monorepo Folder Structure",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = EmeraldDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = Color(0xFF0F172A),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = """
apps/
  ├── desktop/      # Windows Tauri + React + Vite + SQLite Local POS
  ├── mobile/       # Android Capacitor / Kotlin Native Mobile App
  └── web/          # Cloud Web Admin Management Panel

services/
  └── api/          # Node.js + TypeScript + REST API Backend

packages/
  ├── ui/           # Shared UI Component Library (Bengali Components)
  ├── types/        # Shared DTO & License Data Interfaces
  ├── validation/   # Shared Zod/Schema Validation
  └── config/       # Environment & License Rules Config

database/
  ├── postgresql/   # Cloud Multi-tenant Central Schema (client_id isolated)
  └── sqlite_room/  # Local Offline SQLite & Room Schema for POS

docs/               # Technical & Step 1 Foundation Specs
scripts/            # Migration, Seed & License Generation Scripts
                            """.trimIndent(),
                            color = Color(0xFF38BDF8),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Section 2: Data & Synchronization Architecture Diagram
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "২. ডাটাবেজ ও সিঙ্ক্রোনাইজেশন ফ্লো (Offline-First Flow)" else "2. Database & Sync Architecture Flow",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = EmeraldDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    ArchBox("💻 Windows POS / 📱 Android POS", "Local SQLite / Room Engine (Offline Store)")
                    ArchArrow("↓   (Offline Sale / Barcode / Printing)")
                    ArchBox("🔄 Sync Engine", "Background Worker & Local Authorization Tokens")
                    ArchArrow("↓   (Rest API Sync over HTTPS)")
                    ArchBox("☁️ Cloud API", "Node.js + TypeScript REST Services")
                    ArchArrow("↓   (Isolated by unique client_id)")
                    ArchBox("🗄️ PostgreSQL", "Central Cloud Database (Multi-Tenant Isolation)")
                }
            }
        }

        // Section 3: Commercial License Enforcer Logic
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isBn) "৩. ডিভাইস ও সাবস্ক্রিপশন পলিসি (Licensing Policy)" else "3. Licensing & Device Rules",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = EmeraldDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    PolicyBullet("🖥️ Windows Limit", "সর্বোচ্চ ৫ PC (5 Windows Desktop Clients per Professional License)")
                    PolicyBullet("📱 Android Limit", "সর্বোচ্চ ১ Android Mobile Device per License")
                    PolicyBullet("⏳ Offline Grace Period", "ইন্টারনেট বন্ধ থাকলেও ৭ দিন পর্যন্ত ক্যাশ করা সাইনড টোকেন দিয়ে POS চলবে")
                    PolicyBullet("🛡️ Client Data Isolation", "প্রতিটি ফার্মেসীর জন্য স্বতন্ত্র unique client_id দিয়ে রিকুয়েস্ট ফিল্টার করা হয়")
                }
            }
        }
    }
}

@Composable
fun ArchBox(title: String, subtitle: String) {
    Surface(
        color = Color(0xFFF1F5F9),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(text = subtitle, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun ArchArrow(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
    }
}

@Composable
fun PolicyBullet(title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(text = "• ", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
        Column {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(text = desc, fontSize = 11.sp, color = Color.Gray)
        }
    }
}
