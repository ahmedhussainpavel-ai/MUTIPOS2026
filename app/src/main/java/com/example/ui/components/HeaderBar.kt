package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.ClientEntity
import com.example.data.entity.UserEntity
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.Language

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderBar(
    client: ClientEntity?,
    currentUser: UserEntity,
    currentLanguage: Language,
    isOnline: Boolean,
    offlineGraceDays: Int,
    onToggleOnline: () -> Unit,
    onLanguageChange: (Language) -> Unit,
    onRoleSwitch: (String) -> Unit,
    onMenuClick: () -> Unit
) {
    var showRoleMenu by remember { mutableStateOf(false) }

    Surface(
        color = EmeraldDark,
        tonalElevation = 4.dp,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "মেনু",
                            tint = Color.White
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "GENUS POS",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = EmeraldPrimary,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "STEP 1",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = client?.companyName ?: "মেসার্স আল-মদীনা ফার্মেসী",
                            color = Color(0xFFA7F3D0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Online / Offline Status Badge
                    Surface(
                        onClick = onToggleOnline,
                        color = if (isOnline) Color(0xFF065F46) else Color(0xFF991B1B),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.clip(RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        color = if (isOnline) Color(0xFF34D399) else Color(0xFFF87171),
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isOnline) {
                                    if (currentLanguage == Language.BENGALI) "অনলাইন" else "Online"
                                } else {
                                    if (currentLanguage == Language.BENGALI) "অফলাইন ($offlineGraceDays দিন)" else "Offline (${offlineGraceDays}d)"
                                },
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Role Badge / Switcher
                    Box {
                        Surface(
                            onClick = { showRoleMenu = true },
                            color = Color(0xFF0F766E),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "User Role",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when (currentUser.role) {
                                        "Pharmacy Owner/Admin" -> if (currentLanguage == Language.BENGALI) "মালিক" else "Owner"
                                        "Manager" -> if (currentLanguage == Language.BENGALI) "ম্যানেজার" else "Manager"
                                        "Cashier" -> if (currentLanguage == Language.BENGALI) "ক্যাশিয়ার" else "Cashier"
                                        "Staff" -> if (currentLanguage == Language.BENGALI) "স্টাফ" else "Staff"
                                        "Super Admin" -> "Admin"
                                        else -> currentUser.role
                                    },
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showRoleMenu,
                            onDismissRequest = { showRoleMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("রোল পরিবর্তন করুন:") },
                                onClick = {},
                                enabled = false
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("👨‍💼 ফার্মেসী মালিক (Owner/Admin)") },
                                onClick = {
                                    onRoleSwitch("Pharmacy Owner/Admin")
                                    showRoleMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("📋 ম্যানেজার (Manager)") },
                                onClick = {
                                    onRoleSwitch("Manager")
                                    showRoleMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🛒 ক্যাশিয়ার (Cashier)") },
                                onClick = {
                                    onRoleSwitch("Cashier")
                                    showRoleMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🧑‍⚕️ স্টাফ (Staff)") },
                                onClick = {
                                    onRoleSwitch("Staff")
                                    showRoleMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🛡️ GENUS সুপার এডমিন (Super Admin)") },
                                onClick = {
                                    onRoleSwitch("Super Admin")
                                    showRoleMenu = false
                                }
                            )
                        }
                    }

                    // Language Selector Button
                    TextButton(
                        onClick = {
                            onLanguageChange(
                                if (currentLanguage == Language.BENGALI) Language.ENGLISH else Language.BENGALI
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            text = if (currentLanguage == Language.BENGALI) "EN" else "বাংলা",
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Client ID Sub-header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF022C22))
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ক্লায়েন্ট ID: ${client?.clientId ?: "GP-CLIENT-88219"} | লাইসেন্স: PRO-5PC-1MOB",
                    color = Color(0xFF6EE7B7),
                    fontSize = 11.sp
                )
                Text(
                    text = "ব্যবহারকারী: ${currentUser.name}",
                    color = Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
