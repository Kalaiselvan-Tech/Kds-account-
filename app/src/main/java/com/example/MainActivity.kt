package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CustomerEntity
import com.example.ui.KdsTab
import com.example.ui.KdsViewModel
import com.example.ui.components.KdsHeaderBar
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.CustomerFormScreen
import com.example.ui.screens.CustomersScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PackagesScreen
import com.example.ui.screens.ReceiptsScreen
import com.example.ui.theme.KdsAccountTheme
import com.example.ui.theme.KdsBg
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsGoldContainer
import com.example.ui.theme.KdsMuted
import com.example.ui.theme.KdsSurface
import com.example.util.BackupExportEngine
import com.example.util.FormatUtils

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      KdsAccountTheme {
        KdsAccountApp()
      }
    }
  }
}

private data class NavItem(
  val tab: KdsTab,
  val label: (AppStrings) -> String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val NAV_ITEMS = listOf(
  NavItem(KdsTab.DASHBOARD, { it.navDashboard }, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
  NavItem(KdsTab.CUSTOMERS, { it.navCustomers }, Icons.Filled.Group, Icons.Outlined.Group, "nav_customers"),
  NavItem(KdsTab.PACKAGES, { it.navPackages }, Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_packages"),
  NavItem(KdsTab.RECEIPTS, { it.navReceipts }, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_receipts"),
  NavItem(KdsTab.BACKUP, { it.navBackup }, Icons.Filled.Backup, Icons.Outlined.Backup, "nav_backup"),
)

@Composable
private fun KdsAccountApp(
  viewModel: KdsViewModel = viewModel(),
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val appStrings = remember(uiState.language) { stringsFor(uiState.language) }
  val snackbarHostState = remember { SnackbarHostState() }

  var currentTab by remember { mutableStateOf(KdsTab.DASHBOARD) }
  var showCustomerForm by remember { mutableStateOf(false) }
  var showAccountProfile by remember { mutableStateOf(false) }
  var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }

  LaunchedEffect(Unit) {
    viewModel.events.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  val backupJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri -> uri?.let { viewModel.exportBackupJson(it) } }

  val restoreJsonLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri -> uri?.let { viewModel.importBackupJson(it) } }

  val exportCustomersCsvLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri -> uri?.let { viewModel.exportCustomersCsv(it) } }

  val exportReceiptsCsvLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri -> uri?.let { viewModel.exportReceiptsCsv(it) } }

  val importReceiptsCsvLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri -> uri?.let { viewModel.importReceiptsCsv(it) } }

  val exportPdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf")
  ) { uri -> uri?.let { viewModel.exportPdfReport(it) } }

  val pickLogoLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri -> uri?.let { viewModel.saveCustomLogo(it) } }

  CompositionLocalProvider(LocalAppStrings provides appStrings) {
    val s = LocalAppStrings.current

    if (!uiState.isAccountLoaded) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(KdsBg),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = KdsGold)
      }
      return@CompositionLocalProvider
    }

    val activeAccount = uiState.account
    if (activeAccount == null) {
      Scaffold(
        containerColor = KdsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
      ) { innerPadding ->
        AccountScreen(
          isSetupMode = true,
          existingAccount = null,
          logoPath = uiState.logoPath,
          currentLanguage = uiState.language,
          onSelectLanguage = viewModel::setLanguage,
          onSaveAccount = { bizName, owner, desc, phone, email ->
            viewModel.saveAccount(
              businessName = bizName,
              ownerName = owner,
              description = desc,
              phone = phone,
              email = email,
              onSaved = {
                currentTab = KdsTab.DASHBOARD
                showAccountProfile = false
                showCustomerForm = false
              },
            )
          },
          onPickLogo = {
            pickLogoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          onResetLogo = viewModel::resetLogo,
          onRestoreBackup = {
            restoreJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
          },
          modifier = Modifier.padding(innerPadding),
        )
      }
      return@CompositionLocalProvider
    }

    fun openAddCustomer() {
      showAccountProfile = false
      editingCustomer = null
      showCustomerForm = true
    }

    fun openEditCustomer(customer: CustomerEntity) {
      showAccountProfile = false
      editingCustomer = customer
      showCustomerForm = true
    }

    if (!showCustomerForm && !showAccountProfile && currentTab != KdsTab.DASHBOARD) {
      BackHandler { currentTab = KdsTab.DASHBOARD }
    }

    val headerSubtitle = buildString {
      if (activeAccount.ownerName.isNotBlank()) append(activeAccount.ownerName)
      if (activeAccount.phone.isNotBlank()) {
        if (isNotEmpty()) append(" • ")
        append(activeAccount.phone)
      }
      if (isEmpty()) {
        append(activeAccount.description.ifBlank { stringResource(R.string.brand_subtitle) })
      }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 600.dp

      Scaffold(
        containerColor = KdsBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
          KdsHeaderBar(
            logoPath = uiState.logoPath,
            title = activeAccount.businessName,
            subtitle = headerSubtitle,
            addLabel = s.addShort,
            onLogoClick = {
              showCustomerForm = false
              showAccountProfile = true
            },
            onAddClick = { openAddCustomer() },
          )
        },
        floatingActionButton = {
          if (!showCustomerForm && !showAccountProfile && (currentTab == KdsTab.CUSTOMERS || currentTab == KdsTab.DASHBOARD)) {
            FloatingActionButton(
              onClick = { openAddCustomer() },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier
                .padding(bottom = if (useNavRail) 0.dp else 4.dp)
                .testTag("fab_add_customer"),
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.cd_add_customer),
              )
            }
          }
        },
        bottomBar = {
          if (!useNavRail && !showCustomerForm && !showAccountProfile) {
            NavigationBar(
              containerColor = KdsSurface,
              tonalElevation = 0.dp,
              windowInsets = WindowInsets.navigationBars,
            ) {
              NAV_ITEMS.forEach { item ->
                val selected = currentTab == item.tab
                val itemLabel = item.label(s)
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentTab = item.tab },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = itemLabel,
                    )
                  },
                  label = {
                    Text(
                      text = itemLabel,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = KdsGold,
                    selectedTextColor = KdsGold,
                    indicatorColor = KdsGoldContainer,
                    unselectedIconColor = KdsMuted,
                    unselectedTextColor = KdsMuted,
                  ),
                  modifier = Modifier.testTag(item.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .then(if (useNavRail) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier),
        ) {
          if (useNavRail && !showCustomerForm && !showAccountProfile) {
            NavigationRail(
              containerColor = KdsSurface,
              modifier = Modifier.fillMaxHeight(),
            ) {
              Spacer(Modifier.height(12.dp))
              NAV_ITEMS.forEach { item ->
                val selected = currentTab == item.tab
                val itemLabel = item.label(s)
                NavigationRailItem(
                  selected = selected,
                  onClick = { currentTab = item.tab },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = itemLabel,
                    )
                  },
                  label = {
                    Text(
                      text = itemLabel,
                      maxLines = 1,
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = KdsGold,
                    selectedTextColor = KdsGold,
                    indicatorColor = KdsGoldContainer,
                    unselectedIconColor = KdsMuted,
                    unselectedTextColor = KdsMuted,
                  ),
                  modifier = Modifier.testTag(item.testTag),
                )
              }
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            when {
              showAccountProfile -> {
                AccountScreen(
                  isSetupMode = false,
                  existingAccount = activeAccount,
                  logoPath = uiState.logoPath,
                  currentLanguage = uiState.language,
                  onSelectLanguage = viewModel::setLanguage,
                  onSaveAccount = { bizName, owner, desc, phone, email ->
                    viewModel.saveAccount(
                      businessName = bizName,
                      ownerName = owner,
                      description = desc,
                      phone = phone,
                      email = email,
                      onSaved = { showAccountProfile = false },
                    )
                  },
                  onPickLogo = {
                    pickLogoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                  },
                  onResetLogo = viewModel::resetLogo,
                  onResetAccount = {
                    viewModel.clearAccount {
                      showAccountProfile = false
                    }
                  },
                  onBack = { showAccountProfile = false },
                )
              }

              showCustomerForm -> {
                CustomerFormScreen(
                  editingCustomer = editingCustomer,
                  packages = uiState.packages,
                  onSave = { editId, name, phone, village, service, boxNo, connNo, userId, userPass, vlanId, pkg, billDate, status, pendingMonths, payMode, notes, sendWhatsApp ->
                    viewModel.saveCustomer(
                      editingId = editId,
                      name = name,
                      phone = phone,
                      village = village,
                      service = service,
                      boxNo = boxNo,
                      connNo = connNo,
                      userId = userId,
                      userPass = userPass,
                      vlanId = vlanId,
                      selectedPackage = pkg,
                      billDate = billDate,
                      status = status,
                      pendingMonths = pendingMonths,
                      payMode = payMode,
                      notes = notes,
                      onSaved = { saved ->
                        showCustomerForm = false
                        editingCustomer = null
                        currentTab = KdsTab.CUSTOMERS
                        if (sendWhatsApp) {
                          viewModel.sendWhatsAppReceipt(context, saved)
                        }
                      },
                    )
                  },
                  onCancel = {
                    showCustomerForm = false
                    editingCustomer = null
                  },
                )
              }

              else -> {
                AnimatedContent(
                  targetState = currentTab,
                  transitionSpec = { fadeIn() togetherWith fadeOut() },
                  label = "tab_content",
                ) { tab ->
                  when (tab) {
                    KdsTab.DASHBOARD -> DashboardScreen(
                      stats = uiState.stats,
                      onAddCustomer = { openAddCustomer() },
                      onOpenCustomers = { statusFilter ->
                        viewModel.updateStatusFilter(statusFilter)
                        currentTab = KdsTab.CUSTOMERS
                      },
                      onExportCsv = {
                        exportCustomersCsvLauncher.launch("KDS_Customers_${FormatUtils.todayIsoDate()}.csv")
                      },
                      onPrintPdf = {
                        BackupExportEngine.launchPrintReport(context, uiState.customers, uiState.receipts, activeAccount)
                      },
                      onBackupJson = {
                        backupJsonLauncher.launch("KDS_Backup_${FormatUtils.todayIsoDate()}.json")
                      },
                    )

                    KdsTab.CUSTOMERS -> CustomersScreen(
                      totalCount = uiState.customers.size,
                      customers = uiState.filteredCustomers,
                      villages = uiState.villages,
                      filter = uiState.filter,
                      account = activeAccount,
                      language = uiState.language,
                      onQueryChange = viewModel::updateSearchQuery,
                      onVillageChange = viewModel::updateVillageFilter,
                      onServiceChange = viewModel::updateServiceFilter,
                      onStatusChange = viewModel::updateStatusFilter,
                      onClearFilters = viewModel::clearFilters,
                      onAddCustomer = { openAddCustomer() },
                      onEditCustomer = { openEditCustomer(it) },
                      onDeleteCustomer = viewModel::deleteCustomer,
                      onTogglePaid = viewModel::toggleCustomerPaidStatus,
                      onWhatsApp = { viewModel.sendWhatsAppReceipt(context, it) },
                      onCall = { customer ->
                        if (!BackupExportEngine.openDialer(context, customer.phone)) {
                          viewModel.notifyMessage(s.msgCallError)
                        }
                      },
                      onCopiedMessage = { viewModel.notifyMessage(it) },
                    )

                    KdsTab.PACKAGES -> PackagesScreen(
                      packages = uiState.packages,
                      onSavePackage = viewModel::savePackage,
                      onDeletePackage = viewModel::deletePackage,
                    )

                    KdsTab.RECEIPTS -> ReceiptsScreen(
                      receipts = uiState.receipts,
                      onExportReceiptsCsv = {
                        exportReceiptsCsvLauncher.launch("KDS_Receipts_${FormatUtils.todayIsoDate()}.csv")
                      },
                      onImportReceiptsCsv = {
                        importReceiptsCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                      },
                      onDeleteReceipt = viewModel::deleteReceipt,
                    )

                    KdsTab.BACKUP -> BackupScreen(
                      stats = uiState.stats,
                      logoPath = uiState.logoPath,
                      currentLanguage = uiState.language,
                      onSelectLanguage = viewModel::setLanguage,
                      onBackupJson = {
                        backupJsonLauncher.launch("KDS_Backup_${FormatUtils.todayIsoDate()}.json")
                      },
                      onShareJson = { viewModel.shareBackupJson(context) },
                      onRestoreJson = {
                        restoreJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                      },
                      onExportCustomersCsv = {
                        exportCustomersCsvLauncher.launch("KDS_Customers_${FormatUtils.todayIsoDate()}.csv")
                      },
                      onExportReceiptsCsv = {
                        exportReceiptsCsvLauncher.launch("KDS_Receipts_${FormatUtils.todayIsoDate()}.csv")
                      },
                      onSavePdf = {
                        exportPdfLauncher.launch("KDS_Report_${FormatUtils.todayIsoDate()}.pdf")
                      },
                      onSharePdf = { viewModel.sharePdfReport(context) },
                      onPrintPdf = {
                        BackupExportEngine.launchPrintReport(context, uiState.customers, uiState.receipts, activeAccount)
                      },
                      onPickLogo = {
                        pickLogoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                      },
                      onResetLogo = viewModel::resetLogo,
                      onClearAllData = viewModel::clearAllData,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
