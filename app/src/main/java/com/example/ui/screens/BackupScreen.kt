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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.DashboardStats
import com.example.ui.components.KdsCard
import com.example.ui.components.KdsLogoBadge
import com.example.ui.components.LanguageToggleBar
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.KdsBg
import com.example.ui.theme.KdsBorder
import com.example.ui.theme.KdsDanger
import com.example.ui.theme.KdsDangerContainer
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsInfo
import com.example.ui.theme.KdsMuted
import com.example.util.FormatUtils

@Composable
fun BackupScreen(
  stats: DashboardStats,
  logoPath: String?,
  currentLanguage: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
  onBackupJson: () -> Unit,
  onShareJson: () -> Unit,
  onRestoreJson: () -> Unit,
  onExportCustomersCsv: () -> Unit,
  onExportReceiptsCsv: () -> Unit,
  onSavePdf: () -> Unit,
  onSharePdf: () -> Unit,
  onPrintPdf: () -> Unit,
  onPickLogo: () -> Unit,
  onResetLogo: () -> Unit,
  onClearAllData: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = LocalAppStrings.current
  var showResetDialog1 by remember { mutableStateOf(false) }
  var showResetDialog2 by remember { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Language Selector Card
      item {
        KdsCard(borderColor = KdsGold.copy(alpha = 0.45f)) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = null,
                tint = KdsGold,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = s.languageCardTitle,
                style = MaterialTheme.typography.titleMedium,
                color = KdsGold,
              )
            }
            Text(
              text = s.languageCardDesc,
              style = MaterialTheme.typography.bodySmall,
              color = KdsMuted,
            )
            LanguageToggleBar(
              currentLanguage = currentLanguage,
              onSelectLanguage = onSelectLanguage,
            )
          }
        }
      }

      // Folder Structure & Offline Backup Info Card
      item {
        KdsCard {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = s.backupHeading,
              style = MaterialTheme.typography.titleMedium,
              color = KdsGold,
            )

            Surface(
              color = KdsBg,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, KdsGold.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                FolderInfoRow(folder = "KDS Database/", desc = s.folderDbDesc)
                FolderInfoRow(folder = "KDS Details/${FormatUtils.currentMonthFolder()}/", desc = s.folderDetailsDesc)
                FolderInfoRow(folder = "Downloads/", desc = s.folderDownloadsDesc)
              }
            }

            Text(
              text = s.currentDataSummary(stats.totalCustomers, stats.receiptCount),
              style = MaterialTheme.typography.bodySmall,
              color = KdsMuted,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = onBackupJson,
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("backup_save_json_button"),
              ) {
                Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.btnBackupJson, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }

              OutlinedButton(
                onClick = onRestoreJson,
                border = BorderStroke(1.dp, KdsGold.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("backup_restore_json_button"),
              ) {
                Icon(Icons.Filled.Restore, contentDescription = null, tint = KdsGold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.btnRestoreJson, color = KdsGold, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
            }

            OutlinedButton(
              onClick = onShareJson,
              border = BorderStroke(1.dp, KdsBorder),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("backup_share_json_button"),
            ) {
              Icon(Icons.Filled.Share, contentDescription = null, tint = KdsInfo, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(s.btnShareJson, color = MaterialTheme.colorScheme.onSurface)
            }
          }
        }
      }

      // CSV & PDF Exports
      item {
        KdsCard {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = s.exportsHeading,
              style = MaterialTheme.typography.titleMedium,
              color = KdsGold,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onExportCustomersCsv,
                border = BorderStroke(1.dp, KdsInfo.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("export_customers_csv_button"),
              ) {
                Icon(Icons.Filled.TableChart, contentDescription = null, tint = KdsInfo, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.btnCustomersCsv, color = KdsInfo, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }

              OutlinedButton(
                onClick = onExportReceiptsCsv,
                border = BorderStroke(1.dp, KdsBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("backup_export_receipts_csv_button"),
              ) {
                Icon(Icons.Filled.TableChart, contentDescription = null, tint = KdsGold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.btnReceiptsCsv, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onSavePdf,
                border = BorderStroke(1.dp, KdsDanger.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("save_pdf_report_button"),
              ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = KdsDanger, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.btnSavePdf, color = KdsDanger, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }

              OutlinedButton(
                onClick = onPrintPdf,
                border = BorderStroke(1.dp, KdsBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("print_pdf_report_button"),
              ) {
                Icon(Icons.Filled.Print, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.btnPrintPdf, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
            }

            OutlinedButton(
              onClick = onSharePdf,
              border = BorderStroke(1.dp, KdsBorder),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("share_pdf_report_button"),
            ) {
              Icon(Icons.Filled.Share, contentDescription = null, tint = KdsDanger, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(s.btnSharePdf, color = MaterialTheme.colorScheme.onSurface)
            }
          }
        }
      }

      // Company Logo Card
      item {
        KdsCard {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = s.logoSectionTitle,
              style = MaterialTheme.typography.titleMedium,
              color = KdsGold,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              KdsLogoBadge(
                logoPath = logoPath,
                size = 64.dp,
                onClick = onPickLogo,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (logoPath != null) s.customLogoSelected else s.defaultLogoActive,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = s.logoPickerHint,
                  style = MaterialTheme.typography.bodySmall,
                  color = KdsMuted,
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = onPickLogo,
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("upload_logo_button"),
              ) {
                Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.btnUploadLogo, style = MaterialTheme.typography.labelMedium, maxLines = 1)
              }
              if (logoPath != null) {
                OutlinedButton(
                  onClick = onResetLogo,
                  border = BorderStroke(1.dp, KdsBorder),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .height(48.dp)
                    .testTag("reset_logo_button"),
                ) {
                  Text(s.btnResetLogo, color = KdsMuted, style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      // Danger Zone Card
      item {
        KdsCard(borderColor = KdsDanger.copy(alpha = 0.45f)) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.Warning, contentDescription = null, tint = KdsDanger, modifier = Modifier.size(20.dp))
              Text(
                text = s.dangerZoneTitle,
                style = MaterialTheme.typography.titleMedium,
                color = KdsDanger,
              )
            }
            Text(
              text = s.dangerZoneDesc,
              style = MaterialTheme.typography.bodySmall,
              color = KdsMuted,
            )
            Button(
              onClick = { showResetDialog1 = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = KdsDangerContainer,
                contentColor = KdsDanger,
              ),
              border = BorderStroke(1.dp, KdsDanger),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("clear_all_data_button"),
            ) {
              Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(s.btnClearAll, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      item { Spacer(Modifier.height(84.dp)) }
    }
  }

  if (showResetDialog1) {
    AlertDialog(
      onDismissRequest = { showResetDialog1 = false },
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text(s.resetDataTitle1) },
      text = { Text(s.resetDataBody1(stats.totalCustomers, stats.receiptCount)) },
      confirmButton = {
        TextButton(
          onClick = {
            showResetDialog1 = false
            showResetDialog2 = true
          },
        ) {
          Text(s.confirmContinue, color = KdsDanger, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog1 = false }) {
          Text(s.cancel, color = KdsMuted)
        }
      },
    )
  }

  if (showResetDialog2) {
    AlertDialog(
      onDismissRequest = { showResetDialog2 = false },
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text(s.resetDataTitle2) },
      text = { Text(s.resetDataBody2) },
      confirmButton = {
        TextButton(
          onClick = {
            showResetDialog2 = false
            onClearAllData()
          },
          modifier = Modifier.testTag("confirm_clear_all_button"),
        ) {
          Text(s.confirmClearAll, color = KdsDanger, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog2 = false }) {
          Text(s.cancel, color = KdsMuted)
        }
      },
    )
  }
}

@Composable
private fun FolderInfoRow(folder: String, desc: String) {
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = Icons.Filled.FolderOpen,
      contentDescription = null,
      tint = KdsGold,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(16.dp),
    )
    Text(
      text = buildAnnotatedString {
        withStyle(SpanStyle(color = KdsGold, fontWeight = FontWeight.Bold)) {
          append(folder)
        }
        append(" — ")
        withStyle(SpanStyle(color = KdsMuted)) {
          append(desc)
        }
      },
      style = MaterialTheme.typography.bodySmall,
    )
  }
}
