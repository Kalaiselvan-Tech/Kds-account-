package com.example.util

import com.example.data.AccountEntity
import com.example.data.CustomerEntity
import com.example.data.CustomerStatus
import com.example.data.ServiceType
import com.example.ui.i18n.AppLanguage
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

object FormatUtils {
  private val indiaLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()

  fun formatRupees(amount: Double): String {
    val nf = NumberFormat.getIntegerInstance(indiaLocale)
    return "₹${nf.format(amount.roundToLong())}"
  }

  fun formatPlainNumber(amount: Double): String {
    return if (amount % 1.0 == 0.0) amount.toLong().toString() else String.format(Locale.US, "%.2f", amount)
  }

  fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  fun currentMonthFolder(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

  fun nowDisplayDateTime(): String =
    SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(Date())

  fun normalizeWhatsAppPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
      digits.length == 10 -> "91$digits"
      digits.length == 11 && digits.startsWith("0") -> "91${digits.substring(1)}"
      else -> digits
    }
  }

  fun buildWhatsAppMessage(
    customer: CustomerEntity,
    account: AccountEntity? = null,
    language: AppLanguage = AppLanguage.TAMIL,
  ): String {
    val isEn = language == AppLanguage.ENGLISH
    val statusHeader = when (customer.status) {
      CustomerStatus.PAID -> if (isEn) "PAID RECEIPT" else "கட்டண ரசீது / PAID RECEIPT"
      CustomerStatus.DISCONNECTED -> if (isEn) "CONNECTION NOTICE" else "இணைப்பு அறிவிப்பு / NOTICE"
      else -> if (isEn) "PAYMENT REMINDER" else "நிலுவை நினைவூட்டல் / REMINDER"
    }

    val businessTitle = account?.businessName?.takeIf { it.isNotBlank() } ?: "KDS ACCOUNT"

    val sb = StringBuilder()
    sb.appendLine("*$businessTitle*")
    account?.description?.takeIf { it.isNotBlank() }?.let { sb.appendLine(it) }
    account?.ownerName?.takeIf { it.isNotBlank() }?.let {
      sb.appendLine(if (isEn) "Owner: $it" else "உரிமையாளர்: $it")
    }
    account?.phone?.takeIf { it.isNotBlank() }?.let {
      sb.appendLine(if (isEn) "Contact / From: $it" else "தொடர்புக்கு / From: $it")
    }
    account?.email?.takeIf { it.isNotBlank() }?.let { sb.appendLine("Email: $it") }
    sb.appendLine("--------------------------------")
    sb.appendLine(statusHeader)
    sb.appendLine("--------------------------------")
    sb.appendLine(if (isEn) "Name: ${customer.name}" else "பெயர்: ${customer.name}")
    if (customer.village.isNotBlank()) {
      sb.appendLine(if (isEn) "Village: ${customer.village}" else "ஊர்: ${customer.village}")
    }
    sb.appendLine(if (isEn) "Service: ${customer.service}" else "சேவை: ${customer.service}")
    if (customer.service == ServiceType.CABLE_TV) {
      if (customer.boxNo.isNotBlank()) sb.appendLine("Box No: ${customer.boxNo}")
    } else {
      if (customer.connNo.isNotBlank()) sb.appendLine("Conn No: ${customer.connNo}")
      if (customer.userId.isNotBlank()) sb.appendLine("User ID: ${customer.userId}")
      if (customer.vlanId.isNotBlank()) sb.appendLine("VLAN: ${customer.vlanId}")
    }
    if (customer.packageName.isNotBlank()) {
      sb.appendLine(if (isEn) "Package: ${customer.packageName}" else "பேக்கேஜ்: ${customer.packageName}")
    }
    val dueAmount = customer.totalDue
    sb.appendLine(if (isEn) "Amount: ${formatRupees(dueAmount)}" else "தொகை: ${formatRupees(dueAmount)}")
    if (customer.status == CustomerStatus.PENDING && customer.pendingMonths > 1) {
      sb.appendLine(
        if (isEn) "Pending Months: ${customer.pendingMonths}" else "நிலுவை மாதங்கள்: ${customer.pendingMonths}"
      )
    }
    sb.appendLine(if (isEn) "Mode: ${customer.payMode}" else "கட்டண முறை: ${customer.payMode}")
    sb.appendLine(
      if (isEn) "Bill Date: ${customer.billDate.ifBlank { todayIsoDate() }}"
      else "பில் தேதி: ${customer.billDate.ifBlank { todayIsoDate() }}"
    )
    sb.appendLine(if (isEn) "Status: ${customer.status}" else "நிலை: ${customer.status}")
    sb.appendLine("--------------------------------")
    if (customer.status == CustomerStatus.PAID) {
      sb.appendLine(if (isEn) "Thank you for your payment!" else "தங்கள் கட்டணத்திற்கு மிக்க நன்றி!")
    } else {
      sb.appendLine(
        if (isEn) "Please pay at your earliest convenience."
        else "தயவுசெய்து விரைவில் கட்டணத்தைச் செலுத்தவும்."
      )
    }
    account?.phone?.takeIf { it.isNotBlank() }?.let {
      sb.appendLine("— $businessTitle ($it)")
    }
    return sb.toString()
  }

  fun buildCredentialsText(
    customer: CustomerEntity,
    account: AccountEntity? = null,
    language: AppLanguage = AppLanguage.TAMIL,
  ): String {
    val businessTitle = account?.businessName?.takeIf { it.isNotBlank() } ?: "KDS"
    return buildString {
      appendLine("$businessTitle - Internet Details (${customer.name})")
      if (customer.connNo.isNotBlank()) appendLine("Conn No: ${customer.connNo}")
      if (customer.userId.isNotBlank()) appendLine("User ID: ${customer.userId}")
      if (customer.userPass.isNotBlank()) appendLine("Password: ${customer.userPass}")
      if (customer.vlanId.isNotBlank()) appendLine("VLAN ID: ${customer.vlanId}")
      account?.phone?.takeIf { it.isNotBlank() }?.let {
        appendLine(if (language == AppLanguage.ENGLISH) "Support: $it" else "தொடர்பு: $it")
      }
    }.trim()
  }

  fun receiptTypeLabel(customer: CustomerEntity): String {
    return "${customer.service} • ${customer.status}"
  }
}
