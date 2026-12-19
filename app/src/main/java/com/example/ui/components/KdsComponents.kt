package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CustomerStatus
import com.example.data.ServiceType
import com.example.ui.theme.KdsBorder
import com.example.ui.theme.KdsDanger
import com.example.ui.theme.KdsDangerContainer
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsGoldContainer
import com.example.ui.theme.KdsHeaderDark
import com.example.ui.theme.KdsInfo
import com.example.ui.theme.KdsInfoContainer
import com.example.ui.theme.KdsMuted
import com.example.ui.theme.KdsSuccess
import com.example.ui.theme.KdsSuccessContainer
import com.example.ui.theme.KdsSurfaceHigh
import com.example.ui.theme.KdsWarning
import com.example.ui.theme.KdsWarningContainer

@Composable
fun KdsLogoBadge(
  logoPath: String?,
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  val bitmap = remember(logoPath) {
    logoPath?.let { path ->
      runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
    }
  }

  val clickMod = if (onClick != null) {
    Modifier.clickable(onClick = onClick)
  } else {
    Modifier
  }

  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(Color.Black)
      .border(2.dp, KdsGold, CircleShape)
      .then(clickMod),
    contentAlignment = Alignment.Center,
  ) {
    if (bitmap != null) {
      Image(
        bitmap = bitmap,
        contentDescription = stringResource(R.string.cd_brand_logo),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Image(
        painter = painterResource(id = R.drawable.kds_app_icon_fg_1797705220282),
        contentDescription = stringResource(R.string.cd_brand_logo),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}

@Composable
fun KdsHeaderBar(
  logoPath: String?,
  title: String = stringResource(R.string.brand_title),
  subtitle: String = stringResource(R.string.brand_subtitle),
  addLabel: String = "Add",
  onLogoClick: () -> Unit,
  onAddClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(
        Brush.linearGradient(
          colors = listOf(KdsHeaderDark, KdsSurfaceHigh)
        )
      )
      .statusBarsPadding()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onLogoClick)
          .padding(end = 6.dp)
          .testTag("header_account_button"),
      ) {
        KdsLogoBadge(
          logoPath = logoPath,
          size = 46.dp,
          onClick = onLogoClick,
          modifier = Modifier.testTag("header_logo_badge"),
        )
        Spacer(Modifier.width(12.dp))
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = KdsGold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = KdsMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Spacer(Modifier.width(8.dp))
      Button(
        onClick = onAddClick,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("header_add_customer_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
          text = addLabel,
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
    HorizontalDivider(thickness = 2.dp, color = KdsGold)
  }
}

@Composable
fun LanguageToggleBar(
  currentLanguage: com.example.ui.i18n.AppLanguage,
  onSelectLanguage: (com.example.ui.i18n.AppLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    com.example.ui.i18n.AppLanguage.entries.forEach { lang ->
      val selected = currentLanguage == lang
      Surface(
        onClick = { onSelectLanguage(lang) },
        shape = RoundedCornerShape(10.dp),
        color = if (selected) KdsGoldContainer else KdsSurfaceHigh,
        border = BorderStroke(1.dp, if (selected) KdsGold else KdsBorder),
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("lang_${lang.code}_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = lang.label,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) KdsGold else KdsMuted,
          )
        }
      }
    }
  }
}

@Composable
fun StatusBadge(
  status: String,
  modifier: Modifier = Modifier,
) {
  val (bg, fg) = when (status) {
    CustomerStatus.PAID -> KdsSuccessContainer to KdsSuccess
    CustomerStatus.DISCONNECTED -> KdsDangerContainer to KdsDanger
    else -> KdsWarningContainer to KdsWarning
  }
  Surface(
    color = bg,
    shape = RoundedCornerShape(50),
    border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(fg)
      )
      Text(
        text = status,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun ServiceBadge(
  service: String,
  modifier: Modifier = Modifier,
) {
  val (bg, fg) = if (service == ServiceType.INTERNET) {
    KdsGoldContainer to KdsGold
  } else {
    KdsInfoContainer to KdsInfo
  }
  Surface(
    color = bg,
    shape = RoundedCornerShape(50),
    border = BorderStroke(1.dp, fg.copy(alpha = 0.3f)),
    modifier = modifier,
  ) {
    Text(
      text = service,
      style = MaterialTheme.typography.labelMedium,
      color = fg,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun KdsCard(
  modifier: Modifier = Modifier,
  borderColor: Color = KdsBorder,
  content: @Composable () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier.fillMaxWidth(),
  ) {
    content()
  }
}

@Composable
fun KdsEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      color = KdsGoldContainer,
      shape = CircleShape,
      border = BorderStroke(1.dp, KdsGold.copy(alpha = 0.4f)),
      modifier = Modifier.size(64.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = KdsGold,
          modifier = Modifier.size(30.dp),
        )
      }
    }
    Spacer(Modifier.height(14.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = KdsMuted,
      textAlign = TextAlign.Center,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(Modifier.height(16.dp))
      Button(
        onClick = onAction,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("empty_state_action_button"),
      ) {
        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
