package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountEntity
import com.example.data.CustomerEntity
import com.example.data.CustomerStatus
import com.example.data.KdsDatabase
import com.example.data.KdsRepository
import com.example.data.LogoPreferences
import com.example.data.PackageEntity
import com.example.data.ReceiptEntity
import com.example.data.ServiceType
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.util.BackupExportEngine
import com.example.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.UUID

enum class KdsTab {
  DASHBOARD,
  CUSTOMERS,
  PACKAGES,
  RECEIPTS,
  BACKUP,
}

data class DashboardStats(
  val totalCustomers: Int = 0,
  val paidCount: Int = 0,
  val pendingCount: Int = 0,
  val disconnectedCount: Int = 0,
  val paidAmount: Double = 0.0,
  val pendingAmount: Double = 0.0,
  val cableCount: Int = 0,
  val internetCount: Int = 0,
  val receiptCount: Int = 0,
  val todayDate: String = FormatUtils.todayIsoDate(),
) {
  val collectionRatio: Float
    get() {
      val total = paidAmount + pendingAmount
      return if (total <= 0.0) 0f else (paidAmount / total).toFloat().coerceIn(0f, 1f)
    }
}

data class CustomerFilterState(
  val query: String = "",
  val village: String = "",
  val service: String = "",
  val status: String = "",
)

data class KdsUiState(
  val isAccountLoaded: Boolean = false,
  val account: AccountEntity? = null,
  val language: AppLanguage = AppLanguage.TAMIL,
  val packages: List<PackageEntity> = emptyList(),
  val customers: List<CustomerEntity> = emptyList(),
  val filteredCustomers: List<CustomerEntity> = emptyList(),
  val receipts: List<ReceiptEntity> = emptyList(),
  val villages: List<String> = emptyList(),
  val filter: CustomerFilterState = CustomerFilterState(),
  val stats: DashboardStats = DashboardStats(),
  val logoPath: String? = null,
)

class KdsViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: KdsRepository
  private val logoPrefs = LogoPreferences(application)

  private val _filter = MutableStateFlow(CustomerFilterState())
  private val _logoPath = MutableStateFlow(logoPrefs.getLogoPath())
  private val _language = MutableStateFlow(AppLanguage.fromCode(logoPrefs.getLanguageCode()))
  private val _events = MutableSharedFlow<String>()
  val events = _events.asSharedFlow()

  private fun s() = stringsFor(_language.value)

  init {
    val db = KdsDatabase.getInstance(application)
    repository = KdsRepository(db.kdsDao())
    viewModelScope.launch {
      repository.ensureDefaultPackages()
    }
  }

  private val metaFlow = combine(repository.account, _logoPath, _language) { account, logo, lang ->
    Triple(account, logo, lang)
  }

  val uiState: StateFlow<KdsUiState> = combine(
    repository.packages,
    repository.customers,
    repository.receipts,
    _filter,
    metaFlow,
  ) { packages, customers, receipts, filter, (account, logoPath, language) ->
    val villages = customers.map { it.village.trim() }
      .filter { it.isNotBlank() }
      .distinct()
      .sorted()

    val q = filter.query.trim().lowercase()
    val filtered = customers.filter { c ->
      val matchesQuery = q.isEmpty() ||
        c.name.lowercase().contains(q) ||
        c.village.lowercase().contains(q) ||
        c.phone.lowercase().contains(q) ||
        c.boxNo.lowercase().contains(q) ||
        c.connNo.lowercase().contains(q) ||
        c.vlanId.lowercase().contains(q) ||
        c.userId.lowercase().contains(q) ||
        c.packageName.lowercase().contains(q)
      val matchesVillage = filter.village.isBlank() || c.village.equals(filter.village, ignoreCase = true)
      val matchesService = filter.service.isBlank() || c.service == filter.service
      val matchesStatus = filter.status.isBlank() || c.status == filter.status
      matchesQuery && matchesVillage && matchesService && matchesStatus
    }

    val paidCustomers = customers.filter { it.status == CustomerStatus.PAID }
    val pendingCustomers = customers.filter { it.status == CustomerStatus.PENDING }
    val discCustomers = customers.filter { it.status == CustomerStatus.DISCONNECTED }

    KdsUiState(
      isAccountLoaded = true,
      account = account,
      language = language,
      packages = packages,
      customers = customers,
      filteredCustomers = filtered,
      receipts = receipts,
      villages = villages,
      filter = filter,
      stats = DashboardStats(
        totalCustomers = customers.size,
        paidCount = paidCustomers.size,
        pendingCount = pendingCustomers.size,
        disconnectedCount = discCustomers.size,
        paidAmount = paidCustomers.sumOf { it.amount },
        pendingAmount = pendingCustomers.sumOf { it.totalDue },
        cableCount = customers.count { it.service == ServiceType.CABLE_TV },
        internetCount = customers.count { it.service == ServiceType.INTERNET },
        receiptCount = receipts.size,
        todayDate = FormatUtils.todayIsoDate(),
      ),
      logoPath = logoPath,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = KdsUiState(isAccountLoaded = false, language = _language.value),
  )

  fun setLanguage(language: AppLanguage) {
    if (_language.value == language) return
    logoPrefs.saveLanguageCode(language.code)
    _language.value = language
    notifyMessage(stringsFor(language).msgLanguageChanged)
  }

  fun saveAccount(
    businessName: String,
    ownerName: String,
    description: String,
    phone: String,
    email: String,
    onSaved: () -> Unit = {},
  ) {
    viewModelScope.launch {
      val account = AccountEntity(
        id = 1,
        businessName = businessName.trim(),
        ownerName = ownerName.trim(),
        description = description.trim(),
        phone = phone.trim(),
        email = email.trim(),
        updatedAt = System.currentTimeMillis(),
      )
      repository.saveAccount(account)
      emitMessage(s().msgAccountSaved)
      onSaved()
    }
  }

  fun clearAccount(onCleared: () -> Unit = {}) {
    viewModelScope.launch {
      repository.clearAccount()
      emitMessage(s().msgAccountCleared)
      onCleared()
    }
  }

  fun updateSearchQuery(query: String) {
    _filter.value = _filter.value.copy(query = query)
  }

  fun updateVillageFilter(village: String) {
    _filter.value = _filter.value.copy(village = village)
  }

  fun updateServiceFilter(service: String) {
    _filter.value = _filter.value.copy(service = service)
  }

  fun updateStatusFilter(status: String) {
    _filter.value = _filter.value.copy(status = status)
  }

  fun clearFilters() {
    _filter.value = CustomerFilterState()
  }

  fun saveCustomer(
    editingId: String?,
    name: String,
    phone: String,
    village: String,
    service: String,
    boxNo: String,
    connNo: String,
    userId: String,
    userPass: String,
    vlanId: String,
    selectedPackage: PackageEntity?,
    billDate: String,
    status: String,
    pendingMonths: Int,
    payMode: String,
    notes: String,
    onSaved: (CustomerEntity) -> Unit = {},
  ) {
    viewModelScope.launch {
      val customer = CustomerEntity(
        id = editingId ?: "cust_${UUID.randomUUID().toString().take(8)}",
        name = name.trim(),
        phone = phone.trim(),
        village = village.trim(),
        service = service,
        boxNo = if (service == ServiceType.CABLE_TV) boxNo.trim() else "",
        connNo = if (service == ServiceType.INTERNET) connNo.trim() else "",
        userId = if (service == ServiceType.INTERNET) userId.trim() else "",
        userPass = if (service == ServiceType.INTERNET) userPass.trim() else "",
        vlanId = if (service == ServiceType.INTERNET) vlanId.trim() else "",
        packageId = selectedPackage?.id ?: "",
        packageName = selectedPackage?.name ?: "",
        amount = selectedPackage?.price ?: 0.0,
        billDate = billDate.ifBlank { FormatUtils.todayIsoDate() },
        status = status,
        pendingMonths = pendingMonths.coerceAtLeast(0),
        payMode = payMode,
        notes = notes.trim(),
        updatedAt = System.currentTimeMillis(),
      )
      repository.saveCustomer(customer)
      emitMessage(if (editingId == null) s().msgCustomerAdded else s().msgCustomerUpdated)
      onSaved(customer)
    }
  }

  fun deleteCustomer(customer: CustomerEntity) {
    viewModelScope.launch {
      repository.deleteCustomer(customer.id)
      emitMessage(s().msgCustomerDeleted(customer.name))
    }
  }

  fun toggleCustomerPaidStatus(customer: CustomerEntity) {
    viewModelScope.launch {
      val nextStatus = if (customer.status == CustomerStatus.PAID) {
        CustomerStatus.PENDING
      } else {
        CustomerStatus.PAID
      }
      val nextPendingMonths = if (nextStatus == CustomerStatus.PAID) 0 else customer.pendingMonths.coerceAtLeast(1)
      val updated = customer.copy(
        status = nextStatus,
        pendingMonths = nextPendingMonths,
        billDate = FormatUtils.todayIsoDate(),
        updatedAt = System.currentTimeMillis(),
      )
      repository.saveCustomer(updated)
      if (nextStatus == CustomerStatus.PAID) {
        repository.logReceipt(
          ReceiptEntity(
            time = FormatUtils.nowDisplayDateTime(),
            name = updated.name,
            phone = updated.phone,
            type = "${updated.service} • Paid (${updated.payMode})",
            amount = updated.amount,
            customerId = updated.id,
            payMode = updated.payMode,
          )
        )
      }
      emitMessage(s().msgStatusUpdated(updated.name, nextStatus))
    }
  }

  fun sendWhatsAppReceipt(context: Context, customer: CustomerEntity) {
    viewModelScope.launch {
      repository.logReceipt(
        ReceiptEntity(
          time = FormatUtils.nowDisplayDateTime(),
          name = customer.name,
          phone = customer.phone,
          type = FormatUtils.receiptTypeLabel(customer),
          amount = customer.totalDue,
          customerId = customer.id,
          payMode = customer.payMode,
        )
      )
      val launched = BackupExportEngine.openWhatsAppReceipt(
        context = context,
        customer = customer,
        account = uiState.value.account,
        language = _language.value,
      )
      if (!launched) {
        emitMessage(s().msgWhatsAppMissing)
      }
    }
  }

  fun savePackage(
    editingId: String?,
    name: String,
    service: String,
    price: Double,
    days: Int,
  ) {
    viewModelScope.launch {
      val pkg = PackageEntity(
        id = editingId ?: "pkg_${UUID.randomUUID().toString().take(8)}",
        name = name.trim(),
        service = service,
        price = price.coerceAtLeast(0.0),
        days = days.coerceAtLeast(1),
      )
      repository.savePackage(pkg)
      emitMessage(s().msgPackageSaved(pkg.name))
    }
  }

  fun deletePackage(pkg: PackageEntity) {
    viewModelScope.launch {
      repository.deletePackage(pkg.id)
      emitMessage(s().msgPackageDeleted(pkg.name))
    }
  }

  fun deleteReceipt(receipt: ReceiptEntity) {
    viewModelScope.launch {
      repository.deleteReceipt(receipt.id)
      emitMessage(s().msgReceiptDeleted)
    }
  }

  fun exportBackupJson(uri: Uri) {
    viewModelScope.launch {
      val state = uiState.value
      val ok = withContext(Dispatchers.IO) {
        runCatching {
          val json = BackupExportEngine.buildBackupJson(state.packages, state.customers, state.receipts, state.account)
          getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
            out.write(json.toByteArray(StandardCharsets.UTF_8))
          } ?: error("Cannot open output stream")
        }.isSuccess
      }
      emitMessage(if (ok) s().msgJsonSaved else s().msgJsonSaveError)
    }
  }

  fun importBackupJson(uri: Uri) {
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO) {
        runCatching {
          val text = getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes().toString(StandardCharsets.UTF_8)
          } ?: error("Cannot read file")
          val payload = BackupExportEngine.parseBackupJson(text)
          repository.restoreBackup(payload.packages, payload.customers, payload.receipts, payload.account)
          payload
        }
      }
      result.fold(
        onSuccess = { payload ->
          emitMessage(s().msgJsonRestored(payload.customers.size, payload.packages.size))
        },
        onFailure = { emitMessage(s().msgJsonInvalid) },
      )
    }
  }

  fun exportCustomersCsv(uri: Uri) {
    viewModelScope.launch {
      val customers = uiState.value.customers
      val ok = withContext(Dispatchers.IO) {
        runCatching {
          val csv = BackupExportEngine.buildCustomersCsv(customers)
          getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
            out.write(csv.toByteArray(StandardCharsets.UTF_8))
          } ?: error("Cannot open output stream")
        }.isSuccess
      }
      emitMessage(if (ok) s().msgCsvSaved else s().msgCsvSaveError)
    }
  }

  fun exportReceiptsCsv(uri: Uri) {
    viewModelScope.launch {
      val receipts = uiState.value.receipts
      val ok = withContext(Dispatchers.IO) {
        runCatching {
          val csv = BackupExportEngine.buildReceiptsCsv(receipts)
          getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
            out.write(csv.toByteArray(StandardCharsets.UTF_8))
          } ?: error("Cannot open output stream")
        }.isSuccess
      }
      emitMessage(if (ok) s().msgReceiptsCsvSaved else s().msgCsvSaveError)
    }
  }

  fun importReceiptsCsv(uri: Uri) {
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO) {
        runCatching {
          val text = getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes().toString(StandardCharsets.UTF_8)
          } ?: error("Cannot read CSV")
          val parsed = BackupExportEngine.parseReceiptsCsv(text)
          if (parsed.isNotEmpty()) repository.importReceipts(parsed)
          parsed.size
        }
      }
      result.fold(
        onSuccess = { count ->
          emitMessage(if (count > 0) s().msgReceiptsCsvImported(count) else s().msgReceiptsCsvEmpty)
        },
        onFailure = { emitMessage(s().msgReceiptsCsvError) },
      )
    }
  }

  fun exportPdfReport(uri: Uri) {
    viewModelScope.launch {
      val state = uiState.value
      val ok = withContext(Dispatchers.IO) {
        runCatching {
          getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
            BackupExportEngine.writePdfReport(state.customers, state.receipts, out, state.account)
          } ?: error("Cannot open PDF stream")
        }.isSuccess
      }
      emitMessage(if (ok) s().msgPdfSaved else s().msgPdfSaveError)
    }
  }

  fun saveCustomLogo(uri: Uri) {
    viewModelScope.launch {
      val savedPath = logoPrefs.saveLogoFromUri(uri)
      if (savedPath != null) {
        _logoPath.value = savedPath
        emitMessage(s().msgLogoUpdated)
      } else {
        emitMessage(s().msgLogoError)
      }
    }
  }

  fun resetLogo() {
    logoPrefs.clearLogo()
    _logoPath.value = null
    notifyMessage(s().msgLogoReset)
  }

  fun clearAllData() {
    viewModelScope.launch {
      repository.clearAllAndResetDefaults()
      emitMessage(s().msgAllDataCleared)
    }
  }

  fun shareBackupJson(context: Context) {
    val state = uiState.value
    viewModelScope.launch {
      val result = withContext(Dispatchers.IO) {
        runCatching {
          val json = BackupExportEngine.buildBackupJson(state.packages, state.customers, state.receipts, state.account)
          json.toByteArray(StandardCharsets.UTF_8)
        }
      }
      result.onSuccess { bytes ->
        runCatching {
          BackupExportEngine.writeTempExportAndShare(
            context = context,
            fileName = "KDS_Backup_${FormatUtils.todayIsoDate()}.json",
            mimeType = "application/json",
          ) { it.write(bytes) }
        }.onFailure { notifyMessage(s().msgShareError) }
      }
    }
  }

  fun sharePdfReport(context: Context) {
    val state = uiState.value
    viewModelScope.launch {
      val ok = withContext(Dispatchers.IO) {
        runCatching {
          val dir = File(context.cacheDir, "exports").apply { mkdirs() }
          val outFile = File(dir, "KDS_Report_${FormatUtils.todayIsoDate()}.pdf")
          outFile.outputStream().use { out ->
            BackupExportEngine.writePdfReport(state.customers, state.receipts, out, state.account)
          }
          outFile
        }
      }
      ok.fold(
        onSuccess = { outFile ->
          runCatching {
            val uri = FileProvider.getUriForFile(
              context,
              "${context.packageName}.fileprovider",
              outFile,
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
              type = "application/pdf"
              putExtra(Intent.EXTRA_STREAM, uri)
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, outFile.name))
          }.onFailure { notifyMessage(s().msgPdfShareError) }
        },
        onFailure = { notifyMessage(s().msgPdfCreateError) },
      )
    }
  }

  fun notifyMessage(msg: String) {
    viewModelScope.launch { emitMessage(msg) }
  }

  private suspend fun emitMessage(msg: String) {
    _events.emit(msg)
  }
}
