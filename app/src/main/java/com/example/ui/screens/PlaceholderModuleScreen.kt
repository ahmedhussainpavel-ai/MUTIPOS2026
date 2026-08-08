package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.Language
import com.example.ui.viewmodel.NavigationTab

@Composable
fun PlaceholderModuleScreen(
    tab: NavigationTab,
    currentLanguage: Language,
    onQuickAction: () -> Unit
) {
    val isBn = currentLanguage == Language.BENGALI

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = tab.icon,
                    fontSize = 48.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isBn) "${tab.titleBn} মডিউল ফাউন্ডেশন প্রস্তুত" else "${tab.titleEn} Module Foundation Ready",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = Color(0xFFD1FAE5),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "GENUS POS STEP 1 READY",
                        color = EmeraldDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isBn) {
                        "ধাপ ১-এ বেস আর্কিটেকচার, লাইসেন্স ম্যানেজমেন্ট, ৫ PC + ১ মোবাইল ডিভাইস সিঙ্ক এবং লোকাল রুম ডাটাবেজ সাকসেসফুলি সেটআপ করা হয়েছে। আগামী ধাপ ২-এ ${tab.titleBn} মডিউলের বিস্তারিত এন্ট্রি, ইনভেন্টরি ফিল্টারিং ও প্রিন্টিং ইঞ্জিন সম্পূর্ণ যুক্ত হবে।"
                    } else {
                        "Step 1 Base Architecture, Multi-tenant licensing, 5 PC + 1 Mobile sync, and local Room database are fully configured. Full CRUD operations for ${tab.titleEn} will be connected in Step 2."
                    },
                    fontSize = 13.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onQuickAction,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (isBn) "টেস্ট অ্যাকশন ট্রাই করুন" else "Test Quick Action",
                        color = Color.White
                    )
                }
            }
        }
    }
}
