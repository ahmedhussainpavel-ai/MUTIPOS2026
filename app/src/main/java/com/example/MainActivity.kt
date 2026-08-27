package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.HeaderBar
import com.example.ui.components.NavigationDrawerContent
import com.example.ui.screens.*
import com.example.ui.screens.supplier.*
import com.example.ui.screens.customer.*
import com.example.ui.screens.finance.*
import com.example.ui.screens.hardware.*
import com.example.ui.screens.release.*
import com.example.ui.screens.audit.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GenusPosViewModel
import com.example.ui.viewmodel.Language
import com.example.ui.viewmodel.NavigationTab
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GenusPosTheme {
                val viewModel: GenusPosViewModel = viewModel()
                GenusPosApp(viewModel)
            }
        }
    }
}

@Composable
fun GenusPosApp(viewModel: GenusPosViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val currentTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val offlineGraceDays by viewModel.offlineGraceDaysRemaining.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val clientInfo by viewModel.clientInfo.collectAsStateWithLifecycle()
    val subscriptionInfo by viewModel.subscriptionInfo.collectAsStateWithLifecycle()
    val devicesList by viewModel.devicesList.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val dashboardMetrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val posState by viewModel.posUiState.collectAsStateWithLifecycle()

    // Observe status messages and display Snackbar
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearStatusMessage()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavigationDrawerContent(
                currentTab = currentTab,
                currentLanguage = currentLanguage,
                onTabSelected = { tab ->
                    viewModel.selectTab(tab)
                },
                onCloseDrawer = {
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                HeaderBar(
                    client = clientInfo,
                    currentUser = currentUser,
                    currentLanguage = currentLanguage,
                    isOnline = isOnline,
                    offlineGraceDays = offlineGraceDays,
                    onToggleOnline = { viewModel.toggleOnlineStatus() },
                    onLanguageChange = { lang -> viewModel.setLanguage(lang) },
                    onRoleSwitch = { role -> viewModel.switchRole(role) },
                    onMenuClick = {
                        scope.launch {
                            if (drawerState.isClosed) drawerState.open() else drawerState.close()
                        }
                    }
                )
            },
            bottomBar = {
                CleanBottomNavBar(
                    currentTab = currentTab,
                    currentLanguage = currentLanguage,
                    onTabSelect = { tab -> viewModel.selectTab(tab) }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    NavigationTab.SALES -> {
                        FastPharmacyPosScreen(
                            posState = posState,
                            viewModel = viewModel,
                            isOnline = isOnline,
                            offlineGraceDays = offlineGraceDays
                        )
                    }
                    NavigationTab.MEDICINES, NavigationTab.STOCK -> {
                        MedicineInventoryScreen(
                            viewModel = viewModel
                        )
                    }
                    NavigationTab.DASHBOARD -> {
                        DashboardScreen(
                            metrics = dashboardMetrics,
                            currentLanguage = currentLanguage,
                            auditLogs = auditLogs,
                            onQuickAction = { actionName ->
                                viewModel.triggerQuickAction(actionName)
                            }
                        )
                    }
                    NavigationTab.SETTINGS -> {
                        SettingsAndLicenseScreen(
                            client = clientInfo,
                            subscription = subscriptionInfo,
                            devices = devicesList,
                            currentLanguage = currentLanguage,
                            isOnline = isOnline,
                            offlineGraceDays = offlineGraceDays,
                            onActivateDevice = { name, platform ->
                                viewModel.activateNewDevice(name, platform)
                            },
                            onDeactivateDevice = { deviceId ->
                                viewModel.deactivateDevice(deviceId)
                            },
                            onToggleOnline = { viewModel.toggleOnlineStatus() }
                        )
                    }
                    NavigationTab.PURCHASE -> {
                        PurchaseEntryScreen(viewModel = viewModel)
                    }
                    NavigationTab.PURCHASE_LIST -> {
                        PurchaseHistoryScreen(viewModel = viewModel)
                    }
                    NavigationTab.SUPPLIERS -> {
                        SupplierManagementScreen(viewModel = viewModel)
                    }
                    NavigationTab.SUPPLIER_LEDGER -> {
                        SupplierLedgerScreen(viewModel = viewModel)
                    }
                    NavigationTab.PURCHASE_RETURN -> {
                        PurchaseReturnScreen(viewModel = viewModel)
                    }
                    NavigationTab.CUSTOMERS -> {
                        CustomerManagementScreen(viewModel = viewModel)
                    }
                    NavigationTab.DUE_LEDGER -> {
                        DueCollectionScreen(viewModel = viewModel)
                    }
                    NavigationTab.RETURN -> {
                        SalesReturnScreen(viewModel = viewModel)
                    }
                    NavigationTab.EXPENSES -> {
                        ExpenseScreen(viewModel = viewModel)
                    }
                    NavigationTab.CASH_BOOK -> {
                        CashBookScreen(viewModel = viewModel)
                    }
                    NavigationTab.REPORTS -> {
                        ReportsScreen(viewModel = viewModel)
                    }
                    NavigationTab.AUDIT_LOGS -> {
                        AuditLogViewerScreen(viewModel = viewModel)
                    }
                    NavigationTab.PRINTER_SETTINGS -> {
                        PrinterSettingsScreen(viewModel = viewModel)
                    }
                    NavigationTab.HARDWARE_TEST -> {
                        HardwareTestScreen(viewModel = viewModel)
                    }
                    NavigationTab.SYSTEM_MAINTENANCE -> {
                        SystemMaintenanceScreen(viewModel = viewModel)
                    }
                    NavigationTab.MONOREPO_ARCH -> {
                        MonorepoArchitectureScreen(currentLanguage = currentLanguage)
                    }
                    NavigationTab.WEB_ADMIN -> {
                        CloudAdminScreen(currentLanguage = currentLanguage, viewModel = viewModel)
                    }
                    else -> {
                        PlaceholderModuleScreen(
                            tab = currentTab,
                            currentLanguage = currentLanguage,
                            onQuickAction = {
                                viewModel.triggerQuickAction(currentTab.titleBn)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CleanBottomNavBar(
    currentTab: NavigationTab,
    currentLanguage: Language,
    onTabSelect: (NavigationTab) -> Unit
) {
    val isBn = currentLanguage == Language.BENGALI

    val navItems = listOf(
        Triple(NavigationTab.DASHBOARD, if (isBn) "হোম" else "Home", "🏠"),
        Triple(NavigationTab.SALES, if (isBn) "বিক্রি" else "Fast POS", "⚡"),
        Triple(NavigationTab.MEDICINES, if (isBn) "ওষুধ" else "Medicine", "💊"),
        Triple(NavigationTab.PURCHASE, if (isBn) "ক্রয়" else "Purchase", "🛍️"),
        Triple(NavigationTab.SETTINGS, if (isBn) "সেটিংস" else "Settings", "⚙️")
    )

    Surface(
        color = CleanSurface,
        border = BorderStroke(1.dp, CleanOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { (tab, label, iconStr) ->
                val isSelected = currentTab == tab
                val itemColor = if (isSelected) CleanTealPrimary else Color.Gray

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelect(tab) }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = iconStr, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = itemColor
                    )
                }
            }
        }
    }
}

