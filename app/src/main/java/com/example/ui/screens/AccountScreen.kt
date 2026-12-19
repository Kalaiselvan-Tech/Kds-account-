package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountEntity
import com.example.ui.components.KdsCard
import com.example.ui.components.KdsLogoBadge
import com.example.ui.components.LanguageToggleBar
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.KdsBg
import com.example.ui.theme.KdsBorder
import com.example.ui.theme.KdsDanger
import com.example.ui.theme.KdsGold
import com.example.ui.theme.KdsHeaderDark
import com.example.ui.theme.KdsInfo
import com.example.ui.theme.KdsInfoContainer
import com.example.ui.theme.KdsMuted
import com.example.ui.theme.KdsOnGold
import com.example.ui.theme.KdsSurface
import com.example.ui.theme.KdsSurfaceHigh
import com.example.ui.theme.KdsWhatsApp

@Composable
fun AccountScreen(
  isSetupMode: Boolean,
  existingAccount: AccountEntity?,
  logoPath: String?,
  currentLanguage: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSaveAccount: (
    businessName: String,
    ownerName: String,
    description: String,
    phone: String,
    email: String,
  ) -> Unit,
  onPickLogo: () -> Unit,
  onResetLogo: () -> Unit,
  onRestoreBackup: (() -> Unit)? = null,
  onResetAccount: (() -> Unit)? = null,
  onBack: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  if (!isSetupMode && onBack != null) {
    BackHandler { onBack() }
  }
  val s = LocalAppStrings.current

  var businessName by remember(existingAccount?.updatedAt) {
    mutableStateOf(existingAccount?.businessName ?: "")
  }
  var ownerName by remember(existingAccount?.updatedAt) {
    mutableStateOf(existingAccount?.ownerName ?: "")
  }
  var description by remember(existingAccount?.updatedAt) {
    mutableStateOf(existingAccount?.description ?: "")
  }
  var phone by remember(existingAccount?.updatedAt) {
    mutableStateOf(existingAccount?.phone ?: "")
  }
  var email by remember(existingAccount?.updatedAt) {
    mutableStateOf(existingAccount?.email ?: "")
  }

  var bizError by remember { mutableStateOf(false) }
  var phoneError by remember { mutableStateOf(false) }
  var emailError by remember { mutableStateOf(false) }
  var showResetConfirm by remember { mutableStateOf(false) }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = KdsGold,
    unfocusedBorderColor = KdsBorder,
    focusedContainerColor = KdsBg,
    unfocusedContainerColor = KdsBg,
    focusedLabelColor = KdsGold,
    unfocusedLabelColor = KdsMuted,
  )

  fun isValidEmail(value: String): Boolean {
    val trimmed = value.trim()
    return trimmed.contains("@") && trimmed.contains(".") && trimmed.length >= 5
  }

  fun submit() {
    bizError = businessName.trim().isBlank()
    phoneError = phone.filter { it.isDigit() }.length < 6
    emailError = email.trim().isNotBlank() && !isValidEmail(email)
    if (bizError || phoneError || emailError) return
    onSaveAccount(
      businessName.trim(),
      ownerName.trim(),
      description.trim(),
      phone.trim(),
      email.trim(),
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        if (isSetupMode) {
          Brush.verticalGradient(colors = listOf(KdsHeaderDark, KdsBg, KdsBg))
        } else {
          Brush.verticalGradient(colors = listOf(KdsBg, KdsBg))
        }
      )
      .then(if (isSetupMode) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
      .imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Header
      item {
        if (!isSetupMode && onBack != null) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("account_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = KdsGold,
              )
            }
            Column {
              Text(
                text = s.accountEditTitle,
                style = MaterialTheme.typography.titleLarge,
                color = KdsGold,
              )
              Text(
                text = s.accountEditSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = KdsMuted,
              )
            }
          }
        } else {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp, bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(contentAlignment = Alignment.BottomEnd) {
              KdsLogoBadge(
                logoPath = logoPath,
                size = 82.dp,
                onClick = onPickLogo,
                modifier = Modifier.testTag("setup_logo_badge"),
              )
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .clip(CircleShape)
                  .background(KdsGold)
                  .border(2.dp, KdsBg, CircleShape)
                  .clickable { onPickLogo() },
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.CameraAlt,
                  contentDescription = "Upload logo",
                  tint = KdsOnGold,
                  modifier = Modifier.size(15.dp),
                )
              }
            }
            Spacer(Modifier.height(12.dp))
            Text(
              text = s.accountSetupTitle,
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = KdsGold,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = s.accountSetupSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = KdsMuted,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 12.dp),
            )
          }
        }
      }

      // Prominent Language Selector
      item {
        KdsCard(borderColor = KdsGold.copy(alpha = 0.35f)) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = null,
                tint = KdsGold,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = s.appLanguageLabel,
                style = MaterialTheme.typography.titleSmall,
                color = KdsGold,
              )
            }
            LanguageToggleBar(
              currentLanguage = currentLanguage,
              onSelectLanguage = onSelectLanguage,
            )
          }
        }
      }

      // Logo row in Edit mode
      if (!isSetupMode) {
        item {
          KdsCard {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(contentAlignment = Alignment.BottomEnd) {
                KdsLogoBadge(
                  logoPath = logoPath,
                  size = 64.dp,
                  onClick = onPickLogo,
                  modifier = Modifier.testTag("account_logo_badge"),
                )
                Box(
                  modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(KdsGold)
                    .border(2.dp, KdsSurface, CircleShape)
                    .clickable { onPickLogo() },
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Change logo",
                    tint = KdsOnGold,
                    modifier = Modifier.size(13.dp),
                  )
                }
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = s.accountLogoTitle,
                  style = MaterialTheme.typography.titleSmall,
                  color = KdsGold,
                )
                Text(
                  text = s.accountLogoHint,
                  style = MaterialTheme.typography.bodySmall,
                  color = KdsMuted,
                )
              }
              if (logoPath != null) {
                TextButton(
                  onClick = onResetLogo,
                  modifier = Modifier.testTag("account_reset_logo_button"),
                ) {
                  Text(s.defaultLabel, color = KdsMuted, style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      // Form Card
      item {
        KdsCard(borderColor = KdsGold.copy(alpha = 0.4f)) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.AccountCircle,
                contentDescription = null,
                tint = KdsGold,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = s.accountDetailsHeading,
                style = MaterialTheme.typography.titleMedium,
                color = KdsGold,
              )
            }

            OutlinedTextField(
              value = businessName,
              onValueChange = {
                businessName = it
                bizError = false
              },
              label = { Text(s.labelBusinessName) },
              placeholder = { Text(s.placeholderBusinessName) },
              leadingIcon = { Icon(Icons.Filled.Business, contentDescription = null, tint = KdsGold) },
              isError = bizError,
              supportingText = if (bizError) ({ Text(s.errBusinessNameRequired) }) else null,
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("account_business_name_input"),
            )

            OutlinedTextField(
              value = ownerName,
              onValueChange = { ownerName = it },
              label = { Text(s.labelOwnerName) },
              placeholder = { Text(s.placeholderOwnerName) },
              leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = KdsMuted) },
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("account_owner_name_input"),
            )

            OutlinedTextField(
              value = phone,
              onValueChange = {
                phone = it
                phoneError = false
              },
              label = { Text(s.labelAccountPhone) },
              placeholder = { Text("9876543210") },
              leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = KdsWhatsApp) },
              isError = phoneError,
              supportingText = if (phoneError) ({ Text(s.errAccountPhoneInvalid) }) else null,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("account_phone_input"),
            )

            OutlinedTextField(
              value = email,
              onValueChange = {
                email = it
                emailError = false
              },
              label = { Text(s.labelEmail) },
              placeholder = { Text("kumarcable@gmail.com") },
              leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = KdsInfo) },
              isError = emailError,
              supportingText = if (emailError) ({ Text(s.errEmailInvalid) }) else null,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              singleLine = true,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("account_email_input"),
            )

            OutlinedTextField(
              value = description,
              onValueChange = { description = it },
              label = { Text(s.labelDescription) },
              placeholder = { Text(s.placeholderDescription) },
              leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null, tint = KdsMuted) },
              minLines = 2,
              maxLines = 4,
              colors = fieldColors,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("account_description_input"),
            )
          }
        }
      }

      // Live Bill / Invoice Preview Card
      item {
        Surface(
          color = KdsSurfaceHigh,
          shape = MaterialTheme.shapes.medium,
          border = BorderStroke(1.dp, KdsBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = s.billPreviewTitle,
              style = MaterialTheme.typography.labelMedium,
              color = KdsGold,
            )
            HorizontalDivider(color = KdsBorder, modifier = Modifier.padding(vertical = 4.dp))
            Text(
              text = businessName.trim().ifBlank {
                if (currentLanguage == AppLanguage.ENGLISH) "Kumar Cable Connection" else "குமார் கேபிள் கனெக்ஷன்"
              },
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (description.isNotBlank()) {
              Text(description.trim(), style = MaterialTheme.typography.bodySmall, color = KdsMuted)
            }
            if (ownerName.isNotBlank()) {
              Text("${s.ownerPrefix}: ${ownerName.trim()}", style = MaterialTheme.typography.bodySmall, color = KdsMuted)
            }
            Text(
              text = "${s.contactFromPrefix}: ${phone.trim().ifBlank { "9876543210" }}",
              style = MaterialTheme.typography.bodySmall,
              color = KdsWhatsApp,
            )
            if (email.isNotBlank()) {
              Text("Email: ${email.trim()}", style = MaterialTheme.typography.bodySmall, color = KdsInfo)
            }
          }
        }
      }

      // WhatsApp info banner
      item {
        Surface(
          color = KdsInfoContainer,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, KdsInfo.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = KdsInfo,
              modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
            )
            Text(
              text = s.whatsAppInfoNote,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
            )
          }
        }
      }

      // Primary Action
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = { submit() },
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("save_account_button"),
          ) {
            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
              text = if (isSetupMode) s.btnCreateAccountAndEnter else s.btnSaveChanges,
              style = MaterialTheme.typography.labelLarge,
            )
          }

          if (isSetupMode && onRestoreBackup != null) {
            OutlinedButton(
              onClick = onRestoreBackup,
              border = BorderStroke(1.dp, KdsBorder),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("setup_restore_backup_button"),
            ) {
              Icon(Icons.Filled.Restore, contentDescription = null, tint = KdsGold, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(s.btnRestoreOldBackup, color = KdsGold)
            }
          }

          if (!isSetupMode && onResetAccount != null) {
            OutlinedButton(
              onClick = { showResetConfirm = true },
              border = BorderStroke(1.dp, KdsDanger.copy(alpha = 0.5f)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("account_reset_button"),
            ) {
              Icon(Icons.Filled.Logout, contentDescription = null, tint = KdsDanger, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(s.btnSwitchOrResetAccount, color = KdsDanger)
            }
          }
        }
      }

      item { Spacer(Modifier.height(24.dp)) }
    }
  }

  if (showResetConfirm && onResetAccount != null) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      containerColor = MaterialTheme.colorScheme.surface,
      title = { Text(s.resetAccountTitle) },
      text = { Text(s.resetAccountBody) },
      confirmButton = {
        TextButton(
          onClick = {
            showResetConfirm = false
            onResetAccount()
          },
          modifier = Modifier.testTag("confirm_reset_account_button"),
        ) {
          Text(s.confirmYes, color = KdsDanger, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) {
          Text(s.cancel, color = KdsMuted)
        }
      },
    )
  }
}
