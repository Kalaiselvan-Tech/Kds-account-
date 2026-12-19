package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.CustomerEntity
import com.example.data.CustomerStatus
import com.example.data.ServiceType
import com.example.ui.CustomerFilterState
import com.example.ui.components.KdsCard
import com.example.ui.components.KdsEmptyState
import com.example.ui.components.ServiceBadge
import com.example.ui.components.StatusBadge
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.KdsBg
import com.example.ui.theme.KdsBorder
import com.example.ui.theme.KdsDanger
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsGoldContainer
import com.example.ui.theme.KdsInfo
import com.example.ui.theme.KdsMuted
import com.example.ui.theme.KdsSuccess
import com.example.ui.theme.KdsSuccessContainer
import com.example.ui.theme.KdsSurfaceHigh
import com.example.ui.theme.KdsWarning
import com.example.ui.theme.KdsWhatsApp
import com.example.util.FormatUtils

@Composable
fun CustomersScreen(
  totalCount: Int,
  customers: List<CustomerEntity>,
  villages: List<String>,
  filter: CustomerFilterState,
  account: AccountEntity? = null,
  language: AppLanguage = AppLanguage.TAMIL,
  onQueryChange: (String) -> Unit,
  onVillageChange: (String) -> Unit,
  onServiceChange: (String) -> Unit,
  onStatusChange: (String) -> Unit,
  onClearFilters: () -> Unit,
  onAddCustomer: () -> Unit,
  onEditCustomer: (CustomerEntity) -> Unit,
  onDeleteCustomer: (CustomerEntity) -> Unit,
  onTogglePaid: (CustomerEntity) -> Unit,
  onWhatsApp: (CustomerEntity) -> Unit,
  onCall: (CustomerEntity) -> Unit,
  onCopiedMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = LocalAppStrings.current
  var deleteTarget by remember { mutableStateOf<CustomerEntity?>(null) }

  val hasActiveFilters = filter.query.isNotBlank() ||
    filter.village.isNotBlank() ||
    filter.service.isNotBlank() ||
    filter.status.isNotBlank()

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 820.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = filter.query,
          onValueChange = onQueryChange,
          placeholder = {
            Text(
              text = s.searchCustomersPlaceholder,
              style = MaterialTheme.typography.bodySmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = KdsGold) },
          trailingIcon = {
            if (filter.query.isNotEmpty()) {
              IconButton(onClick = { onQueryChange("") }) {
                Icon(
                  Icons.Filled.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = KdsMuted,
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = KdsGold,
            unfocusedBorderColor = KdsBorder,
            focusedContainerColor = KdsBg,
            unfocusedContainerColor = KdsBg,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("customers_search_input"),
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilterDropdownChip(
            label = filter.village.ifBlank { s.allVillages },
            isSelected = filter.village.isNotBlank(),
            options = listOf("" to s.allVillages) + villages.map { it to it },
            onSelect = onVillageChange,
            testTag = "filter_village_chip",
          )
          FilterDropdownChip(
            label = when (filter.service) {
              ServiceType.CABLE_TV -> s.cableTvShort
              ServiceType.INTERNET -> s.internetShort
              else -> s.allServices
            },
            isSelected = filter.service.isNotBlank(),
            options = listOf(
              "" to s.allServices,
              ServiceType.CABLE_TV to s.cableTvOption,
              ServiceType.INTERNET to s.internetOption,
            ),
            onSelect = onServiceChange,
            testTag = "filter_service_chip",
          )
          FilterDropdownChip(
            label = filter.status.ifBlank { s.allStatus },
            isSelected = filter.status.isNotBlank(),
            options = listOf(
              "" to s.allStatus,
              CustomerStatus.PAID to "Paid",
              CustomerStatus.PENDING to "Pending",
              CustomerStatus.DISCONNECTED to "Disconnected",
            ),
            onSelect = onStatusChange,
            testTag = "filter_status_chip",
          )
          if (hasActiveFilters) {
            Surface(
              onClick = onClearFilters,
              shape = RoundedCornerShape(10.dp),
              color = KdsSurfaceHigh,
              border = BorderStroke(1.dp, KdsBorder),
              modifier = Modifier
                .height(48.dp)
                .testTag("filter_clear_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.FilterListOff, contentDescription = null, tint = KdsMuted, modifier = Modifier.size(16.dp))
                Text(s.clear, style = MaterialTheme.typography.labelMedium, color = KdsMuted)
              }
            }
          }
        }

        Text(
          text = s.showingRecords(customers.size, totalCount),
          style = MaterialTheme.typography.labelMedium,
          color = KdsMuted,
        )
      }

      if (customers.isEmpty()) {
        KdsEmptyState(
          icon = if (hasActiveFilters) Icons.Filled.Search else Icons.Filled.Group,
          title = if (hasActiveFilters) s.emptyFilterTitle else s.emptyCustomersTitle,
          subtitle = if (hasActiveFilters) s.emptyFilterDesc else s.emptyCustomersDesc,
          actionLabel = if (hasActiveFilters) s.clearFiltersBtn else s.addCustomerFull,
          onAction = if (hasActiveFilters) onClearFilters else onAddCustomer,
        )
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(items = customers, key = { it.id }) { customer ->
            CustomerItemCard(
              customer = customer,
              account = account,
              language = language,
              onTogglePaid = { onTogglePaid(customer) },
              onWhatsApp = { onWhatsApp(customer) },
              onCall = { onCall(customer) },
              onEdit = { onEditCustomer(customer) },
              onDelete = { deleteTarget = customer },
              onCopiedMessage = onCopiedMessage,
            )
          }
        }
      }
    }
  }

  deleteTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text(s.deleteCustomerTitle) },
      text = { Text(s.deleteCustomerBody(target.name, target.village)) },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteCustomer(target)
            deleteTarget = null
          },
          modifier = Modifier.testTag("confirm_delete_customer_button"),
        ) {
          Text(s.delete, color = KdsDanger, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { deleteTarget = null }) {
          Text(s.cancel, color = KdsMuted)
        }
      },
    )
  }
}

@Composable
private fun FilterDropdownChip(
  label: String,
  isSelected: Boolean,
  options: List<Pair<String, String>>,
  onSelect: (String) -> Unit,
  testTag: String,
) {
  var expanded by remember { mutableStateOf(false) }
  Box {
    Surface(
      onClick = { expanded = true },
      shape = RoundedCornerShape(10.dp),
      color = if (isSelected) KdsGoldContainer else MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, if (isSelected) KdsGold else KdsBorder),
      modifier = Modifier
        .height(48.dp)
        .testTag(testTag),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = if (isSelected) KdsGold else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
        )
        Spacer(Modifier.width(2.dp))
        Icon(
          imageVector = Icons.Filled.ArrowDropDown,
          contentDescription = null,
          tint = if (isSelected) KdsGold else KdsMuted,
          modifier = Modifier.size(18.dp),
        )
      }
    }
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      containerColor = KdsSurfaceHigh,
    ) {
      options.forEach { (value, display) ->
        DropdownMenuItem(
          text = { Text(display, style = MaterialTheme.typography.bodyMedium) },
          onClick = {
            expanded = false
            onSelect(value)
          },
        )
      }
    }
  }
}

@Composable
private fun CustomerItemCard(
  customer: CustomerEntity,
  account: AccountEntity?,
  language: AppLanguage,
  onTogglePaid: () -> Unit,
  onWhatsApp: () -> Unit,
  onCall: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onCopiedMessage: (String) -> Unit,
) {
  val s = LocalAppStrings.current
  var showPassword by remember { mutableStateOf(false) }
  val clipboard = LocalClipboardManager.current

  val hasNetDetails = customer.service == ServiceType.INTERNET && (
    customer.connNo.isNotBlank() ||
      customer.userId.isNotBlank() ||
      customer.userPass.isNotBlank() ||
      customer.vlanId.isNotBlank()
    )

  KdsCard(
    borderColor = when (customer.status) {
      CustomerStatus.PAID -> KdsSuccess.copy(alpha = 0.28f)
      CustomerStatus.DISCONNECTED -> KdsDanger.copy(alpha = 0.35f)
      else -> KdsBorder
    },
    modifier = Modifier.testTag("customer_item_card"),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = customer.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.height(3.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = KdsMuted,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = customer.village.ifBlank { "-" },
              style = MaterialTheme.typography.bodySmall,
              color = KdsMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text("•", color = KdsMuted, style = MaterialTheme.typography.bodySmall)
            Icon(
              imageVector = Icons.Filled.Phone,
              contentDescription = null,
              tint = KdsMuted,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = customer.phone,
              style = MaterialTheme.typography.bodySmall,
              color = KdsMuted,
              maxLines = 1,
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = FormatUtils.formatRupees(customer.totalDue),
            style = MaterialTheme.typography.titleLarge,
            color = when (customer.status) {
              CustomerStatus.PAID -> KdsSuccess
              CustomerStatus.DISCONNECTED -> KdsDanger
              else -> KdsGold
            },
          )
          if (customer.status == CustomerStatus.PENDING && customer.pendingMonths > 1) {
            Text(
              text = "${customer.pendingMonths} ${s.monthsSuffix}",
              style = MaterialTheme.typography.labelSmall,
              color = KdsWarning,
            )
          } else {
            Text(
              text = customer.payMode,
              style = MaterialTheme.typography.labelSmall,
              color = KdsMuted,
            )
          }
        }
      }

      Spacer(Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ServiceBadge(service = customer.service)
        StatusBadge(status = customer.status)
        if (customer.packageName.isNotBlank()) {
          Surface(
            color = KdsSurfaceHigh,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = customer.packageName,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
        Spacer(Modifier.weight(1f))
        if (customer.billDate.isNotBlank()) {
          Text(
            text = customer.billDate,
            style = MaterialTheme.typography.labelSmall,
            color = KdsMuted,
          )
        }
      }

      if (customer.service == ServiceType.CABLE_TV && customer.boxNo.isNotBlank()) {
        Spacer(Modifier.height(8.dp))
        Surface(
          color = KdsBg,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, KdsBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Box No: ${customer.boxNo}",
            style = MaterialTheme.typography.bodySmall,
            color = KdsInfo,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      } else if (hasNetDetails) {
        Spacer(Modifier.height(8.dp))
        Surface(
          color = KdsBg,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, KdsBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 10.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              val line1 = listOfNotNull(
                customer.connNo.takeIf { it.isNotBlank() }?.let { "Conn: $it" },
                customer.vlanId.takeIf { it.isNotBlank() }?.let { "VLAN: $it" },
              ).joinToString("  •  ")
              if (line1.isNotBlank()) {
                Text(line1, style = MaterialTheme.typography.bodySmall, color = KdsGold)
              }
              val line2 = listOfNotNull(
                customer.userId.takeIf { it.isNotBlank() }?.let { "ID: $it" },
                customer.userPass.takeIf { it.isNotBlank() }?.let {
                  "Pass: ${if (showPassword) it else "••••••"}"
                },
              ).joinToString("  •  ")
              if (line2.isNotBlank()) {
                Text(line2, style = MaterialTheme.typography.bodySmall, color = KdsMuted)
              }
            }
            if (customer.userPass.isNotBlank()) {
              IconButton(onClick = { showPassword = !showPassword }) {
                Icon(
                  imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription = "Toggle password",
                  tint = KdsMuted,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            IconButton(
              onClick = {
                clipboard.setText(
                  AnnotatedString(FormatUtils.buildCredentialsText(customer, account, language))
                )
                onCopiedMessage(s.credentialsCopied)
              },
            ) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_credentials),
                tint = KdsGold,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      if (customer.notes.isNotBlank()) {
        Spacer(Modifier.height(6.dp))
        Text(
          text = "${s.notePrefix}: ${customer.notes}",
          style = MaterialTheme.typography.bodySmall,
          color = KdsMuted,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(Modifier.height(10.dp))
      HorizontalDivider(color = KdsBorder)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        val isPaid = customer.status == CustomerStatus.PAID
        Surface(
          onClick = onTogglePaid,
          shape = RoundedCornerShape(8.dp),
          color = if (isPaid) KdsSurfaceHigh else KdsSuccessContainer,
          border = BorderStroke(1.dp, if (isPaid) KdsWarning.copy(alpha = 0.5f) else KdsSuccess),
          modifier = Modifier
            .height(48.dp)
            .testTag("customer_toggle_paid_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = stringResource(R.string.cd_toggle_paid),
              tint = if (isPaid) KdsWarning else KdsSuccess,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (isPaid) s.markPending else s.markPaid,
              style = MaterialTheme.typography.labelMedium,
              color = if (isPaid) KdsWarning else KdsSuccess,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onWhatsApp,
            modifier = Modifier.testTag("customer_whatsapp_button"),
          ) {
            Icon(
              painter = painterResource(id = R.drawable.ic_whatsapp),
              contentDescription = stringResource(R.string.cd_whatsapp_receipt),
              tint = KdsWhatsApp,
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = onCall,
            modifier = Modifier.testTag("customer_call_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Call,
              contentDescription = stringResource(R.string.cd_call_customer),
              tint = KdsInfo,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("customer_edit_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Edit,
              contentDescription = stringResource(R.string.cd_edit_customer),
              tint = KdsGold,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("customer_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Delete,
              contentDescription = stringResource(R.string.cd_delete_customer),
              tint = KdsDanger,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}
