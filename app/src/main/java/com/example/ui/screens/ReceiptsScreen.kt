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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ReceiptEntity
import com.example.ui.components.KdsCard
import com.example.ui.components.KdsEmptyState
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.KdsBg
import com.example.ui.theme.KdsBorder
import com.example.ui.theme.KdsDanger
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsInfo
import com.example.ui.theme.KdsInfoContainer
import com.example.ui.theme.KdsMuted
import com.example.ui.theme.KdsSuccess
import com.example.util.FormatUtils

@Composable
fun ReceiptsScreen(
  receipts: List<ReceiptEntity>,
  onExportReceiptsCsv: () -> Unit,
  onImportReceiptsCsv: () -> Unit,
  onDeleteReceipt: (ReceiptEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = LocalAppStrings.current
  var searchQuery by remember { mutableStateOf("") }
  var deleteTarget by remember { mutableStateOf<ReceiptEntity?>(null) }

  val filtered = remember(receipts, searchQuery) {
    val q = searchQuery.trim().lowercase()
    if (q.isEmpty()) receipts
    else receipts.filter { r ->
      r.name.lowercase().contains(q) ||
        r.phone.lowercase().contains(q) ||
        r.type.lowercase().contains(q) ||
        r.time.lowercase().contains(q)
    }
  }

  val totalAmount = remember(filtered) { filtered.sumOf { it.amount } }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 780.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = s.receiptsHeading,
            style = MaterialTheme.typography.titleMedium,
            color = KdsGold,
          )
          Text(
            text = s.receiptsSummary(filtered.size, FormatUtils.formatRupees(totalAmount)),
            style = MaterialTheme.typography.bodySmall,
            color = KdsMuted,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onExportReceiptsCsv,
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("export_receipts_csv_button"),
          ) {
            Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(s.btnExportCsv, style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
          OutlinedButton(
            onClick = onImportReceiptsCsv,
            border = BorderStroke(1.dp, KdsBorder),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("import_receipts_csv_button"),
          ) {
            Icon(Icons.Filled.FileUpload, contentDescription = null, tint = KdsInfo, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(s.btnImportCsv, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium, maxLines = 1)
          }
        }

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = {
            Text(
              text = s.searchReceiptsPlaceholder,
              style = MaterialTheme.typography.bodySmall,
            )
          },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = KdsGold) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_clear_search), tint = KdsMuted)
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
            .testTag("receipts_search_input"),
        )
      }

      if (filtered.isEmpty()) {
        KdsEmptyState(
          icon = Icons.Filled.ReceiptLong,
          title = s.emptyReceiptsTitle,
          subtitle = s.emptyReceiptsDesc,
        )
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(items = filtered, key = { it.id }) { receipt ->
            KdsCard(modifier = Modifier.testTag("receipt_item_card")) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = receipt.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(Modifier.height(2.dp))
                  Text(
                    text = "${receipt.phone}  •  ${receipt.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = KdsMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(Modifier.height(6.dp))
                  Surface(
                    color = KdsInfoContainer,
                    shape = RoundedCornerShape(50),
                  ) {
                    Text(
                      text = receipt.type,
                      style = MaterialTheme.typography.labelSmall,
                      color = KdsInfo,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
                Text(
                  text = FormatUtils.formatRupees(receipt.amount),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = KdsSuccess,
                  modifier = Modifier.padding(horizontal = 6.dp),
                )
                IconButton(
                  onClick = { deleteTarget = receipt },
                  modifier = Modifier.testTag("receipt_delete_button"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete receipt",
                    tint = KdsDanger,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  deleteTarget?.let { target ->
    AlertDialog(
      onDismissRequest = { deleteTarget = null },
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text(s.deleteReceiptTitle) },
      text = { Text(s.deleteReceiptBody(target.name, FormatUtils.formatRupees(target.amount))) },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteReceipt(target)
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
