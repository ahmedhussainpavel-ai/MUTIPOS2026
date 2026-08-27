package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.ui.viewmodel.NavigationTab

@Composable
fun NavigationDrawerContent(
    currentTab: NavigationTab,
    currentLanguage: Language,
    onTabSelected: (NavigationTab) -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(280.dp)
        ) {
            // Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldDark)
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "GENUS POS",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (currentLanguage == Language.BENGALI) "ফার্মেসী ম্যানেজমেন্ট সফটওয়্যার" else "Pharmacy Management System",
                        color = Color(0xFFA7F3D0),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFF0F766E),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (currentLanguage == Language.BENGALI) "ধাপ ৬: অর্থায়ন, খরচ, ক্যাশ বুক ও রিপোর্ট" else "Step 6: Finance, Expenses, Cash Book & Reports",
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Navigation Items List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(NavigationTab.values()) { tab ->
                    val isSelected = currentTab == tab
                    Surface(
                        onClick = {
                            onTabSelected(tab)
                            onCloseDrawer()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) EmeraldPrimary.copy(alpha = 0.15f) else Color.Transparent,
                        contentColor = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = tab.icon,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = if (currentLanguage == Language.BENGALI) tab.titleBn else tab.titleEn,
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            if (tab == NavigationTab.MONOREPO_ARCH || tab == NavigationTab.WEB_ADMIN) {
                                Spacer(modifier = Modifier.weight(1f))
                                Surface(
                                    color = Color(0xFFFEF3C7),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "NEW",
                                        color = Color(0xFF92400E),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "GENUS POS v1.0.0 (STEP 1)\nDesigned for Bangladesh Pharmacies",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
