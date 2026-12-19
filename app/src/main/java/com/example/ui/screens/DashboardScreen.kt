package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.DashboardStats
import com.example.ui.components.KdsCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.KdsBorder
import com.example.ui.theme.KdsDanger
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsGoldContainer
import com.example.ui.theme.KdsInfo
import com.example.ui.theme.KdsMuted
import com.example.ui.theme.KdsSuccess
import com.example.ui.theme.KdsSurface
import com.example.ui.theme.KdsSurfaceHigh
import com.example.ui.theme.KdsWarning
import com.example.util.FormatUtils

@Composable
fun DashboardScreen(
  stats: DashboardStats,
  onAddCustomer: () -> Unit,
  onOpenCustomers: (statusFilter: String) -> Unit,
  onExportCsv: () -> Unit,
  onPrintPdf: () -> Unit,
  onBackupJson: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = LocalAppStrings.current
  val animatedRatio by animateFloatAsState(
    targetValue = stats.collectionRatio,
    animationSpec = tween(durationMillis = 550),
    label = "collection_ratio",
  )

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Surface(
          shape = MaterialTheme.shapes.large,
          border = BorderStroke(1.dp, KdsGold.copy(alpha = 0.45f)),
          color = KdsSurface,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.linearGradient(
                  colors = listOf(KdsSurfaceHigh, KdsSurface, KdsGoldContainer.copy(alpha = 0.45f))
                )
              )
              .padding(18.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = s.collectionRateTitle,
                  style = MaterialTheme.typography.labelMedium,
                  color = KdsGold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                  text = FormatUtils.formatRupees(stats.paidAmount),
                  style = MaterialTheme.typography.displaySmall,
                  color = KdsSuccess,
                  maxLines = 1,
                )
                Text(
                  text = s.paidAmountLabel,
                  style = MaterialTheme.typography.bodySmall,
                  color = KdsMuted,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.PendingActions,
                    contentDescription = null,
                    tint = KdsWarning,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "${s.pendingShortPrefix}: ${FormatUtils.formatRupees(stats.pendingAmount)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = KdsWarning,
                  )
                }
              }

              Spacer(Modifier.width(12.dp))

              CollectionRingGauge(
                ratio = animatedRatio,
                centerLabel = s.paidLabelShort,
                modifier = Modifier.size(92.dp),
              )
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KpiStatCard(
            label = s.totalCustomers,
            value = stats.totalCustomers.toString(),
            accentColor = KdsGold,
            icon = Icons.Filled.Group,
            onClick = { onOpenCustomers("") },
            modifier = Modifier
              .weight(1f)
              .testTag("stat_total_card"),
          )
          KpiStatCard(
            label = s.paidCountLabel,
            value = stats.paidCount.toString(),
            accentColor = KdsSuccess,
            icon = Icons.Filled.CheckCircle,
            onClick = { onOpenCustomers("Paid") },
            modifier = Modifier
              .weight(1f)
              .testTag("stat_paid_card"),
          )
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          KpiStatCard(
            label = s.pendingCountLabel,
            value = stats.pendingCount.toString(),
            accentColor = KdsWarning,
            icon = Icons.Filled.AccountBalanceWallet,
            onClick = { onOpenCustomers("Pending") },
            modifier = Modifier
              .weight(1f)
              .testTag("stat_pending_card"),
          )
          KpiStatCard(
            label = s.disconnectedCountLabel,
            value = stats.disconnectedCount.toString(),
            accentColor = KdsDanger,
            icon = Icons.Filled.WifiOff,
            onClick = { onOpenCustomers("Disconnected") },
            modifier = Modifier
              .weight(1f)
              .testTag("stat_disc_card"),
          )
        }
      }

      item {
        KdsCard {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = s.dailySummaryTitle,
                style = MaterialTheme.typography.titleMedium,
                color = KdsGold,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.CalendarToday,
                  contentDescription = null,
                  tint = KdsMuted,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = stats.todayDate,
                  style = MaterialTheme.typography.labelMedium,
                  color = KdsMuted,
                )
              }
            }
            Spacer(Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SummaryPill(
                icon = Icons.Filled.Tv,
                label = s.cableTvShort,
                count = stats.cableCount.toString(),
                accent = KdsInfo,
                modifier = Modifier.weight(1f),
              )
              SummaryPill(
                icon = Icons.Filled.Router,
                label = s.internetShort,
                count = stats.internetCount.toString(),
                accent = KdsGold,
                modifier = Modifier.weight(1f),
              )
              SummaryPill(
                icon = Icons.Filled.ReceiptLong,
                label = s.receiptsShort,
                count = stats.receiptCount.toString(),
                accent = KdsSuccess,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        KdsCard {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = s.quickActionsTitle,
              style = MaterialTheme.typography.titleMedium,
              color = KdsGold,
            )
            Spacer(Modifier.height(12.dp))
            Button(
              onClick = onAddCustomer,
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("dashboard_add_customer_button"),
            ) {
              Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(
                text = s.addCustomerFull,
                style = MaterialTheme.typography.labelLarge,
              )
            }
            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onExportCsv,
                border = BorderStroke(1.dp, KdsBorder),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("dashboard_export_csv_button"),
              ) {
                Icon(Icons.Filled.FileDownload, contentDescription = null, tint = KdsInfo, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                  text = s.csvShort,
                  color = MaterialTheme.colorScheme.onSurface,
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                )
              }
              OutlinedButton(
                onClick = onPrintPdf,
                border = BorderStroke(1.dp, KdsBorder),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("dashboard_print_pdf_button"),
              ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = KdsDanger, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                  text = s.pdfShort,
                  color = MaterialTheme.colorScheme.onSurface,
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                )
              }
              OutlinedButton(
                onClick = onBackupJson,
                border = BorderStroke(1.dp, KdsGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("dashboard_backup_json_button"),
              ) {
                Icon(Icons.Filled.Backup, contentDescription = null, tint = KdsGold, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                  text = s.backupShort,
                  color = KdsGold,
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun CollectionRingGauge(
  ratio: Float,
  centerLabel: String,
  modifier: Modifier = Modifier,
) {
  val pct = (ratio * 100).toInt()
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokeWidth = 10.dp.toPx()
      val inset = strokeWidth / 2f
      val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
      drawArc(
        color = KdsBorder,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )
      if (ratio > 0f) {
        drawArc(
          brush = Brush.sweepGradient(listOf(KdsGold, KdsSuccess, KdsGold)),
          startAngle = -90f,
          sweepAngle = 360f * ratio,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "$pct%",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = centerLabel,
        style = MaterialTheme.typography.labelSmall,
        color = KdsMuted,
      )
    }
  }
}

@Composable
private fun KpiStatCard(
  label: String,
  value: String,
  accentColor: Color,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    color = MaterialTheme.colorScheme.surface,
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, KdsBorder),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = value,
          style = MaterialTheme.typography.headlineSmall,
          color = accentColor,
          maxLines = 1,
        )
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = KdsMuted,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SummaryPill(
  icon: ImageVector,
  label: String,
  count: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = KdsSurfaceHigh,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = count,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = KdsMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
