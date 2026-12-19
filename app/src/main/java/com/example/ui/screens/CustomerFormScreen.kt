package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomerEntity
import com.example.data.CustomerStatus
import com.example.data.PackageEntity
import com.example.data.PaymentMode
import com.example.data.ServiceType
import com.example.ui.components.KdsCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.KdsBg
import com.example.ui.theme.KdsBorder
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsGoldContainer
import com.example.ui.theme.KdsMuted
import com.example.ui.theme.KdsSurfaceHigh
import com.example.ui.theme.KdsWhatsApp
import com.example.util.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormScreen(
  editingCustomer: CustomerEntity?,
  packages: List<PackageEntity>,
  onSave: (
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
    sendWhatsAppAfter: Boolean,
  ) -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onCancel() }
  val s = LocalAppStrings.current

  var name by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.name ?: "") }
  var phone by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.phone ?: "") }
  var village by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.village ?: "") }
  var service by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.service ?: ServiceType.CABLE_TV) }
  var boxNo by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.boxNo ?: "") }
  var connNo by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.connNo ?: "") }
  var userId by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.userId ?: "") }
  var userPass by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.userPass ?: "") }
  var vlanId by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.vlanId ?: "") }
  var selectedPackageId by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.packageId ?: "") }
  var billDate by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.billDate?.ifBlank { FormatUtils.todayIsoDate() } ?: FormatUtils.todayIsoDate()) }
  var status by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.status ?: CustomerStatus.PENDING) }
  var pendingMonths by remember(editingCustomer?.id) { mutableIntStateOf(editingCustomer?.pendingMonths ?: 1) }
  var payMode by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.payMode ?: PaymentMode.CASH) }
  var notes by remember(editingCustomer?.id) { mutableStateOf(editingCustomer?.notes ?: "") }

  var nameError by remember { mutableStateOf(false) }
  var phoneError by remember { mutableStateOf(false) }
  var villageError by remember { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }
  var pkgDropdownExpanded by remember { mutableStateOf(false) }

  val servicePackages = remember(packages, service) {
    packages.filter { it.service == service }
  }
  val selectedPackage = remember(servicePackages, selectedPackageId) {
    servicePackages.firstOrNull { it.id == selectedPackageId } ?: servicePackages.firstOrNull()
  }

  LaunchedEffect(service, servicePackages) {
    if (servicePackages.isNotEmpty() && servicePackages.none { it.id == selectedPackageId }) {
      selectedPackageId = servicePackages.first().id
    }
  }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = KdsGold,
    unfocusedBorderColor = KdsBorder,
    focusedContainerColor = KdsBg,
    unfocusedContainerColor = KdsBg,
    focusedLabelColor = KdsGold,
    unfocusedLabelColor = KdsMuted,
  )

  fun submit(sendWhatsApp: Boolean) {
    nameError = name.isBlank()
    phoneError = phone.filter { it.isDigit() }.length < 6
    villageError = village.isBlank()
    if (nameError || phoneError || villageError) return

    onSave(
      editingCustomer?.id,
      name,
      phone,
      village,
      service,
      boxNo,
      connNo,
      userId,
      userPass,
      vlanId,
      selectedPackage,
      billDate,
      status,
      pendingMonths,
      payMode,
      notes,
      sendWhatsApp,
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onCancel,
            modifier = Modifier.testTag("form_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = KdsGold,
            )
          }
          Text(
            text = if (editingCustomer == null) s.formAddTitle else s.formEditTitle,
            style = MaterialTheme.typography.titleLarge,
            color = KdsGold,
          )
        }
      }

      item {
        KdsCard {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedTextField(
              value = name,
              onValueChange = {
                name = it
                nameError = false
              },
              label = { Text(s.labelName) },
              isError = nameError,
              supportingText = if (nameError) ({ Text(s.errNameRequired) }) else null,
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("customer_name_input"),
            )

            OutlinedTextField(
              value = phone,
              onValueChange = {
                phone = it
                phoneError = false
              },
              label = { Text(s.labelPhone) },
              isError = phoneError,
              supportingText = if (phoneError) ({ Text(s.errPhoneInvalid) }) else null,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("customer_phone_input"),
            )

            OutlinedTextField(
              value = village,
              onValueChange = {
                village = it
                villageError = false
              },
              label = { Text(s.labelVillage) },
              isError = villageError,
              supportingText = if (villageError) ({ Text(s.errVillageRequired) }) else null,
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("customer_village_input"),
            )

            Text(
              text = s.labelService,
              style = MaterialTheme.typography.labelMedium,
              color = KdsMuted,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ServiceType.ALL.forEach { svc ->
                val active = service == svc
                Surface(
                  onClick = { service = svc },
                  shape = RoundedCornerShape(10.dp),
                  color = if (active) KdsGoldContainer else KdsBg,
                  border = BorderStroke(1.dp, if (active) KdsGold else KdsBorder),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("service_${svc.lowercase().replace(" ", "_")}_option"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = if (svc == ServiceType.CABLE_TV) s.cableTvShort else s.internetShort,
                      style = MaterialTheme.typography.labelLarge,
                      color = if (active) KdsGold else KdsMuted,
                    )
                  }
                }
              }
            }

            AnimatedVisibility(visible = service == ServiceType.CABLE_TV) {
              OutlinedTextField(
                value = boxNo,
                onValueChange = { boxNo = it },
                label = { Text(s.labelBoxNo) },
                placeholder = { Text("STB-12345") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("customer_box_no_input"),
              )
            }

            AnimatedVisibility(visible = service == ServiceType.INTERNET) {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                  value = connNo,
                  onValueChange = { connNo = it },
                  label = { Text(s.labelConnNo) },
                  placeholder = { Text("04151-XXXXXX") },
                  singleLine = true,
                  colors = fieldColors,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_conn_no_input"),
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    label = { Text(s.labelUserId) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("customer_user_id_input"),
                  )
                  OutlinedTextField(
                    value = userPass,
                    onValueChange = { userPass = it },
                    label = { Text(s.labelPassword) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("customer_password_input"),
                  )
                }
                OutlinedTextField(
                  value = vlanId,
                  onValueChange = { vlanId = it },
                  label = { Text(s.labelVlanId) },
                  placeholder = { Text("VLAN 100") },
                  singleLine = true,
                  colors = fieldColors,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_vlan_id_input"),
                )
              }
            }

            ExposedDropdownMenuBox(
              expanded = pkgDropdownExpanded,
              onExpandedChange = { pkgDropdownExpanded = !pkgDropdownExpanded },
            ) {
              OutlinedTextField(
                value = selectedPackage?.let { "${it.name} (${FormatUtils.formatRupees(it.price)})" }
                  ?: s.noPackageAvailable,
                onValueChange = {},
                readOnly = true,
                label = { Text(s.labelPackage) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pkgDropdownExpanded) },
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                  .testTag("customer_package_dropdown"),
              )
              ExposedDropdownMenu(
                expanded = pkgDropdownExpanded,
                onDismissRequest = { pkgDropdownExpanded = false },
                containerColor = KdsSurfaceHigh,
              ) {
                servicePackages.forEach { pkg ->
                  DropdownMenuItem(
                    text = {
                      Text("${pkg.name} — ${FormatUtils.formatRupees(pkg.price)} (${pkg.days}d)")
                    },
                    onClick = {
                      selectedPackageId = pkg.id
                      pkgDropdownExpanded = false
                    },
                  )
                }
              }
            }

            OutlinedTextField(
              value = billDate,
              onValueChange = {},
              readOnly = true,
              label = { Text(s.labelBillDate) },
              trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                  Icon(
                    Icons.Filled.CalendarToday,
                    contentDescription = stringResource(R.string.cd_pick_date),
                    tint = KdsGold,
                  )
                }
              },
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true }
                .testTag("customer_bill_date_input"),
            )

            Text(
              text = s.labelStatus,
              style = MaterialTheme.typography.labelMedium,
              color = KdsMuted,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CustomerStatus.ALL.forEach { st ->
                val active = status == st
                Surface(
                  onClick = {
                    status = st
                    if (st == CustomerStatus.PAID) pendingMonths = 0
                    else if (st == CustomerStatus.PENDING && pendingMonths == 0) pendingMonths = 1
                  },
                  shape = RoundedCornerShape(10.dp),
                  color = if (active) KdsGoldContainer else KdsBg,
                  border = BorderStroke(1.dp, if (active) KdsGold else KdsBorder),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("status_${st.lowercase()}_option"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = st,
                      style = MaterialTheme.typography.labelMedium,
                      color = if (active) KdsGold else KdsMuted,
                      maxLines = 1,
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = s.labelPendingMonths,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                selectedPackage?.let { pkg ->
                  val total = if (status == CustomerStatus.PENDING) pkg.price * pendingMonths.coerceAtLeast(1) else pkg.price
                  Text(
                    text = "${s.totalPrefix}: ${FormatUtils.formatRupees(total)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = KdsGold,
                  )
                }
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Surface(
                  color = KdsSurfaceHigh,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, KdsBorder),
                ) {
                  IconButton(
                    onClick = { pendingMonths = (pendingMonths - 1).coerceAtLeast(0) },
                    modifier = Modifier.testTag("pending_months_minus"),
                  ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease months", tint = KdsGold)
                  }
                }
                Text(
                  text = pendingMonths.toString(),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  modifier = Modifier.padding(horizontal = 12.dp),
                )
                Surface(
                  color = KdsSurfaceHigh,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, KdsBorder),
                ) {
                  IconButton(
                    onClick = { pendingMonths = (pendingMonths + 1).coerceAtMost(36) },
                    modifier = Modifier.testTag("pending_months_plus"),
                  ) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase months", tint = KdsGold)
                  }
                }
              }
            }

            Text(
              text = s.labelPayMode,
              style = MaterialTheme.typography.labelMedium,
              color = KdsMuted,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              PaymentMode.ALL.forEach { mode ->
                val active = payMode == mode
                Surface(
                  onClick = { payMode = mode },
                  shape = RoundedCornerShape(10.dp),
                  color = if (active) KdsGoldContainer else KdsBg,
                  border = BorderStroke(1.dp, if (active) KdsGold else KdsBorder),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = mode,
                      style = MaterialTheme.typography.labelMedium,
                      color = if (active) KdsGold else KdsMuted,
                    )
                  }
                }
              }
            }

            OutlinedTextField(
              value = notes,
              onValueChange = { notes = it },
              label = { Text(s.labelNotes) },
              minLines = 2,
              maxLines = 4,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("customer_notes_input"),
            )
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = { submit(sendWhatsApp = false) },
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("save_customer_button"),
          ) {
            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(s.save, style = MaterialTheme.typography.labelLarge)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { submit(sendWhatsApp = true) },
              border = BorderStroke(1.dp, KdsWhatsApp),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("save_and_whatsapp_button"),
            ) {
              Icon(
                painter = painterResource(id = R.drawable.ic_whatsapp),
                contentDescription = null,
                tint = KdsWhatsApp,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(s.saveAndWhatsApp, color = KdsWhatsApp, style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
              onClick = onCancel,
              border = BorderStroke(1.dp, KdsBorder),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .height(48.dp)
                .testTag("cancel_customer_button"),
            ) {
              Text(s.cancel, color = KdsMuted)
            }
          }
        }
      }

      item { Spacer(Modifier.height(24.dp)) }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState()
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
              }
              billDate = sdf.format(Date(millis))
            }
            showDatePicker = false
          }
        ) {
          Text(s.ok, color = KdsGold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(s.cancel, color = KdsMuted)
        }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }
}
