package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PackageEntity
import com.example.data.ServiceType
import com.example.ui.components.KdsCard
import com.example.ui.components.KdsEmptyState
import com.example.ui.components.ServiceBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.KdsBg
import com.example.ui.theme.KdsBorder
import com.example.ui.theme.KdsDanger
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsGoldContainer
import com.example.ui.theme.KdsMuted
import com.example.util.FormatUtils

@Composable
fun PackagesScreen(
  packages: List<PackageEntity>,
  onSavePackage: (editingId: String?, name: String, service: String, price: Double, days: Int) -> Unit,
  onDeletePackage: (PackageEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = LocalAppStrings.current
  var editingId by remember { mutableStateOf<String?>(null) }
  var name by remember { mutableStateOf("") }
  var service by remember { mutableStateOf(ServiceType.CABLE_TV) }
  var price by remember { mutableStateOf("") }
  var days by remember { mutableStateOf("30") }
  var nameError by remember { mutableStateOf(false) }
  var priceError by remember { mutableStateOf(false) }
  var deleteTarget by remember { mutableStateOf<PackageEntity?>(null) }

  fun resetForm() {
    editingId = null
    name = ""
    service = ServiceType.CABLE_TV
    price = ""
    days = "30"
    nameError = false
    priceError = false
  }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = KdsGold,
    unfocusedBorderColor = KdsBorder,
    focusedContainerColor = KdsBg,
    unfocusedContainerColor = KdsBg,
    focusedLabelColor = KdsGold,
    unfocusedLabelColor = KdsMuted,
  )

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        KdsCard(borderColor = if (editingId != null) KdsGold else KdsBorder) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = if (editingId == null) s.packagesHeading else s.packageEditHeading,
              style = MaterialTheme.typography.titleMedium,
              color = KdsGold,
            )

            OutlinedTextField(
              value = name,
              onValueChange = {
                name = it
                nameError = false
              },
              label = { Text(s.labelPkgName) },
              placeholder = { Text("Basic Cable / 50 Mbps") },
              isError = nameError,
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("package_name_input"),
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
                    .height(48.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = svc,
                      style = MaterialTheme.typography.labelLarge,
                      color = if (active) KdsGold else KdsMuted,
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = price,
                onValueChange = {
                  price = it.filter { ch -> ch.isDigit() || ch == '.' }
                  priceError = false
                },
                label = { Text(s.labelPkgPrice) },
                isError = priceError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("package_price_input"),
              )
              OutlinedTextField(
                value = days,
                onValueChange = { days = it.filter { ch -> ch.isDigit() } },
                label = { Text(s.labelPkgDays) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("package_days_input"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  val parsedPrice = price.toDoubleOrNull()
                  nameError = name.isBlank()
                  priceError = parsedPrice == null || parsedPrice <= 0.0
                  if (nameError || priceError) return@Button
                  onSavePackage(
                    editingId,
                    name,
                    service,
                    parsedPrice ?: 0.0,
                    days.toIntOrNull()?.coerceAtLeast(1) ?: 30,
                  )
                  resetForm()
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("save_package_button"),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                  text = if (editingId == null) s.btnAddPackage else s.update,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
              if (editingId != null) {
                OutlinedButton(
                  onClick = { resetForm() },
                  border = BorderStroke(1.dp, KdsBorder),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.height(48.dp),
                ) {
                  Text(s.cancel, color = KdsMuted)
                }
              }
            }
          }
        }
      }

      item {
        Text(
          text = s.totalPackagesCount(packages.size),
          style = MaterialTheme.typography.labelMedium,
          color = KdsMuted,
        )
      }

      if (packages.isEmpty()) {
        item {
          KdsEmptyState(
            icon = Icons.Filled.Inventory2,
            title = s.emptyPackagesTitle,
            subtitle = s.emptyPackagesDesc,
          )
        }
      } else {
        items(items = packages, key = { it.id }) { pkg ->
          KdsCard(modifier = Modifier.testTag("package_item_card")) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = pkg.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  ServiceBadge(service = pkg.service)
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Schedule,
                      contentDescription = null,
                      tint = KdsMuted,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = "${pkg.days} ${s.daysSuffix}",
                      style = MaterialTheme.typography.bodySmall,
                      color = KdsMuted,
                    )
                  }
                }
              }

              Text(
                text = FormatUtils.formatRupees(pkg.price),
                style = MaterialTheme.typography.titleLarge,
                color = KdsGold,
                modifier = Modifier.padding(end = 4.dp),
              )

              IconButton(
                onClick = {
                  editingId = pkg.id
                  name = pkg.name
                  service = pkg.service
                  price = FormatUtils.formatPlainNumber(pkg.price)
                  days = pkg.days.toString()
                },
                modifier = Modifier.testTag("package_edit_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Edit,
                  contentDescription = stringResource(R.string.cd_edit_package),
                  tint = KdsGold,
                  modifier = Modifier.size(20.dp),
                )
              }

              IconButton(
                onClick = { deleteTarget = pkg },
                modifier = Modifier.testTag("package_delete_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.Delete,
                  contentDescription = stringResource(R.string.cd_delete_package),
                  tint = KdsDanger,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(84.dp)) }
    }
  }

  deleteTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text(s.deletePkgTitle) },
      text = { Text(s.deletePkgBody(target.name, FormatUtils.formatRupees(target.price))) },
      confirmButton = {
        TextButton(
          onClick = {
            onDeletePackage(target)
            deleteTarget = null
          },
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
