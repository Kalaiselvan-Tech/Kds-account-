package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.AccountEntity
import com.example.data.CustomerEntity
import com.example.data.CustomerStatus
import com.example.data.PackageEntity
import com.example.data.PaymentMode
import com.example.data.ReceiptEntity
import com.example.data.ServiceType
import com.example.ui.i18n.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class KdsBackupPayload(
  val packages: List<PackageEntity>,
  val customers: List<CustomerEntity>,
  val receipts: List<ReceiptEntity>,
  val account: AccountEntity? = null,
)

object BackupExportEngine {

  fun buildBackupJson(
    packages: List<PackageEntity>,
    customers: List<CustomerEntity>,
    receipts: List<ReceiptEntity>,
    account: AccountEntity? = null,
  ): String {
    val root = JSONObject()
    root.put("app", "KDS Account Software v2")
    root.put("version", 2)
    root.put("exportedAt", FormatUtils.nowDisplayDateTime())

    if (account != null) {
      root.put(
        "account",
        JSONObject().apply {
          put("businessName", account.businessName)
          put("ownerName", account.ownerName)
          put("description", account.description)
          put("phone", account.phone)
          put("email", account.email)
          put("updatedAt", account.updatedAt)
        }
      )
    }

    val pkgArr = JSONArray()
    packages.forEach { p ->
      pkgArr.put(
        JSONObject().apply {
          put("id", p.id)
          put("name", p.name)
          put("service", p.service)
          put("price", p.price)
          put("days", p.days)
        }
      )
    }
    root.put("packages", pkgArr)

    val custArr = JSONArray()
    customers.forEach { c ->
      custArr.put(
        JSONObject().apply {
          put("id", c.id)
          put("name", c.name)
          put("phone", c.phone)
          put("village", c.village)
          put("service", c.service)
          put("boxNo", c.boxNo)
          put("connNo", c.connNo)
          put("userId", c.userId)
          put("userPass", c.userPass)
          put("vlanId", c.vlanId)
          put("packageId", c.packageId)
          put("packageName", c.packageName)
          put("amount", c.amount)
          put("billDate", c.billDate)
          put("status", c.status)
          put("pendingMonths", c.pendingMonths)
          put("payMode", c.payMode)
          put("notes", c.notes)
          put("updatedAt", c.updatedAt)
        }
      )
    }
    root.put("customers", custArr)

    val recArr = JSONArray()
    receipts.forEach { r ->
      recArr.put(
        JSONObject().apply {
          put("time", r.time)
          put("name", r.name)
          put("phone", r.phone)
          put("type", r.type)
          put("amount", r.amount)
          put("customerId", r.customerId)
          put("payMode", r.payMode)
          put("createdAt", r.createdAt)
        }
      )
    }
    root.put("receipts", recArr)

    return root.toString(2)
  }

  fun parseBackupJson(rawJson: String): KdsBackupPayload {
    val clean = rawJson.removePrefix("\uFEFF").trim()
    val root = JSONObject(clean)

    val packages = mutableListOf<PackageEntity>()
    val pkgArr = root.optJSONArray("packages") ?: JSONArray()
    for (i in 0 until pkgArr.length()) {
      val obj = pkgArr.optJSONObject(i) ?: continue
      val id = obj.optString("id").ifBlank { "pkg_imp_$i" }
      val name = obj.optString("name").trim()
      if (name.isBlank()) continue
      packages.add(
        PackageEntity(
          id = id,
          name = name,
          service = obj.optString("service", ServiceType.CABLE_TV).ifBlank { ServiceType.CABLE_TV },
          price = obj.optDouble("price", 0.0).coerceAtLeast(0.0),
          days = obj.optInt("days", 30).coerceAtLeast(1),
        )
      )
    }

    val customers = mutableListOf<CustomerEntity>()
    val custArr = root.optJSONArray("customers") ?: JSONArray()
    for (i in 0 until custArr.length()) {
      val obj = custArr.optJSONObject(i) ?: continue
      val id = obj.optString("id").ifBlank { "cust_imp_${System.currentTimeMillis()}_$i" }
      val name = obj.optString("name").trim()
      if (name.isBlank()) continue
      customers.add(
        CustomerEntity(
          id = id,
          name = name,
          phone = obj.optString("phone", ""),
          village = obj.optString("village", ""),
          service = obj.optString("service", ServiceType.CABLE_TV).ifBlank { ServiceType.CABLE_TV },
          boxNo = obj.optString("boxNo", ""),
          connNo = obj.optString("connNo", ""),
          userId = obj.optString("userId", ""),
          userPass = obj.optString("userPass", ""),
          vlanId = obj.optString("vlanId", ""),
          packageId = obj.optString("packageId", ""),
          packageName = obj.optString("packageName", ""),
          amount = obj.optDouble("amount", 0.0).coerceAtLeast(0.0),
          billDate = obj.optString("billDate", FormatUtils.todayIsoDate()),
          status = obj.optString("status", CustomerStatus.PENDING).ifBlank { CustomerStatus.PENDING },
          pendingMonths = obj.optInt("pendingMonths", 1).coerceAtLeast(0),
          payMode = obj.optString("payMode", PaymentMode.CASH).ifBlank { PaymentMode.CASH },
          notes = obj.optString("notes", ""),
          updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
        )
      )
    }

    val receipts = mutableListOf<ReceiptEntity>()
    val recArr = root.optJSONArray("receipts") ?: JSONArray()
    for (i in 0 until recArr.length()) {
      val obj = recArr.optJSONObject(i) ?: continue
      receipts.add(
        ReceiptEntity(
          time = obj.optString("time", FormatUtils.nowDisplayDateTime()),
          name = obj.optString("name", ""),
          phone = obj.optString("phone", ""),
          type = obj.optString("type", ""),
          amount = obj.optDouble("amount", 0.0).coerceAtLeast(0.0),
          customerId = obj.optString("customerId", ""),
          payMode = obj.optString("payMode", PaymentMode.CASH),
          createdAt = obj.optLong("createdAt", System.currentTimeMillis() - (recArr.length() - i) * 1000L),
        )
      )
    }

    val accountObj = root.optJSONObject("account")
    val account = accountObj?.let { obj ->
      val bizName = obj.optString("businessName").trim()
      val bizPhone = obj.optString("phone").trim()
      if (bizName.isNotBlank() && bizPhone.isNotBlank()) {
        AccountEntity(
          id = 1,
          businessName = bizName,
          ownerName = obj.optString("ownerName", "").trim(),
          description = obj.optString("description", "").trim(),
          phone = bizPhone,
          email = obj.optString("email", "").trim(),
          updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
        )
      } else null
    }

    return KdsBackupPayload(
      packages = packages,
      customers = customers,
      receipts = receipts,
      account = account,
    )
  }

  private fun csvCell(value: String): String {
    val escaped = value.replace("\"", "\"\"")
    return if (escaped.contains(',') || escaped.contains('"') || escaped.contains('\n')) {
      "\"$escaped\""
    } else {
      escaped
    }
  }

  fun buildCustomersCsv(customers: List<CustomerEntity>): String {
    val sb = StringBuilder("\uFEFF")
    sb.appendLine(
      "Name,Phone,Village,Service,Box No,Conn No,User ID,Password,VLAN ID,Package,Amount,Bill Date,Status,Pending Months,Total Due,Pay Mode,Notes"
    )
    customers.forEach { c ->
      sb.appendLine(
        listOf(
          c.name,
          c.phone,
          c.village,
          c.service,
          c.boxNo,
          c.connNo,
          c.userId,
          c.userPass,
          c.vlanId,
          c.packageName,
          FormatUtils.formatPlainNumber(c.amount),
          c.billDate,
          c.status,
          c.pendingMonths.toString(),
          FormatUtils.formatPlainNumber(c.totalDue),
          c.payMode,
          c.notes,
        ).joinToString(",") { csvCell(it) }
      )
    }
    return sb.toString()
  }

  /**
   * Matches the attached KDS_Receipts CSV header exactly:
   * Time,Name,Phone,Type,Amount
   */
  fun buildReceiptsCsv(receipts: List<ReceiptEntity>): String {
    val sb = StringBuilder("\uFEFF")
    sb.appendLine("Time,Name,Phone,Type,Amount")
    receipts.forEach { r ->
      sb.appendLine(
        listOf(
          r.time,
          r.name,
          r.phone,
          r.type,
          FormatUtils.formatPlainNumber(r.amount),
        ).joinToString(",") { csvCell(it) }
      )
    }
    return sb.toString()
  }

  fun parseReceiptsCsv(rawCsv: String): List<ReceiptEntity> {
    val lines = rawCsv.removePrefix("\uFEFF").lines().map { it.trim() }.filter { it.isNotBlank() }
    if (lines.isEmpty()) return emptyList()

    val startIndex = if (lines.first().lowercase().startsWith("time,")) 1 else 0
    val results = mutableListOf<ReceiptEntity>()
    for (idx in startIndex until lines.size) {
      val cols = splitCsvLine(lines[idx])
      if (cols.size < 5) continue
      val amount = cols[4].replace("₹", "").replace(",", "").trim().toDoubleOrNull() ?: 0.0
      results.add(
        ReceiptEntity(
          time = cols[0].trim().ifBlank { FormatUtils.nowDisplayDateTime() },
          name = cols[1].trim(),
          phone = cols[2].trim(),
          type = cols[3].trim(),
          amount = amount,
          createdAt = System.currentTimeMillis() - idx * 100L,
        )
      )
    }
    return results
  }

  private fun splitCsvLine(line: String): List<String> {
    val out = mutableListOf<String>()
    val cur = StringBuilder()
    var inQuotes = false
    var i = 0
    while (i < line.length) {
      val ch = line[i]
      when {
        ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
          cur.append('"')
          i++
        }
        ch == '"' -> inQuotes = !inQuotes
        ch == ',' && !inQuotes -> {
          out.add(cur.toString())
          cur.clear()
        }
        else -> cur.append(ch)
      }
      i++
    }
    out.add(cur.toString())
    return out
  }

  fun writePdfReport(
    customers: List<CustomerEntity>,
    receipts: List<ReceiptEntity>,
    outputStream: OutputStream,
    account: AccountEntity? = null,
  ) {
    val doc = PdfDocument()
    val pageWidth = 595 // A4 width in pt
    val pageHeight = 842 // A4 height in pt
    val margin = 36f

    val businessTitle = account?.businessName?.takeIf { it.isNotBlank() } ?: "KDS ACCOUNT SOFTWARE"
    val businessSubLine = buildString {
      if (account?.ownerName?.isNotBlank() == true) append(account.ownerName)
      if (account?.phone?.isNotBlank() == true) {
        if (isNotEmpty()) append(" • ")
        append("Ph: ${account.phone}")
      }
      if (account?.email?.isNotBlank() == true) {
        if (isNotEmpty()) append(" • ")
        append(account.email)
      }
      if (isNotEmpty()) append(" • ")
      append("Report: ${FormatUtils.todayIsoDate()}")
    }
    val businessDesc = account?.description?.takeIf { it.isNotBlank() }

    val bgHeaderPaint = Paint().apply { color = Color.rgb(15, 18, 26) }
    val goldAccentPaint = Paint().apply { color = Color.rgb(245, 185, 33) }
    val cardPaint = Paint().apply { color = Color.rgb(245, 247, 250) }
    val borderPaint = Paint().apply {
      color = Color.rgb(210, 214, 222)
      style = Paint.Style.STROKE
      strokeWidth = 1f
    }
    val titlePaint = Paint().apply {
      color = Color.rgb(245, 185, 33)
      textSize = 18f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      isAntiAlias = true
    }
    val subTitlePaint = Paint().apply {
      color = Color.rgb(220, 224, 232)
      textSize = 9.5f
      isAntiAlias = true
    }
    val sectionPaint = Paint().apply {
      color = Color.rgb(20, 24, 32)
      textSize = 12f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      isAntiAlias = true
    }
    val bodyPaint = Paint().apply {
      color = Color.rgb(30, 35, 45)
      textSize = 9.5f
      isAntiAlias = true
    }
    val mutedPaint = Paint().apply {
      color = Color.rgb(100, 108, 122)
      textSize = 8.5f
      isAntiAlias = true
    }
    val paidPaint = Paint().apply {
      color = Color.rgb(22, 163, 74)
      textSize = 9.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      isAntiAlias = true
    }
    val pendingPaint = Paint().apply {
      color = Color.rgb(217, 119, 6)
      textSize = 9.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      isAntiAlias = true
    }
    val discPaint = Paint().apply {
      color = Color.rgb(220, 38, 38)
      textSize = 9.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      isAntiAlias = true
    }

    var pageNumber = 1
    var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
    var canvas: Canvas = page.canvas

    val firstHeaderHeight = if (businessDesc != null) 88f else 76f
    fun drawHeaderBanner(c: Canvas, isContinuation: Boolean) {
      val h = if (isContinuation) 52f else firstHeaderHeight
      c.drawRect(0f, 0f, pageWidth.toFloat(), h, bgHeaderPaint)
      c.drawRect(0f, h - 3f, pageWidth.toFloat(), h, goldAccentPaint)
      c.drawText(businessTitle.take(36), margin, if (isContinuation) 32f else 33f, titlePaint)
      if (!isContinuation) {
        c.drawText(businessSubLine.take(86), margin, 52f, subTitlePaint)
        if (businessDesc != null) {
          c.drawText(businessDesc.take(86), margin, 68f, subTitlePaint)
        }
      } else {
        c.drawText("Page $pageNumber", pageWidth - margin - 42f, 32f, subTitlePaint)
      }
    }

    fun drawTableHeader(c: Canvas, yPos: Float): Float {
      c.drawRect(margin, yPos, pageWidth - margin, yPos + 22f, bgHeaderPaint)
      val thPaint = Paint().apply {
        color = Color.rgb(245, 185, 33)
        textSize = 8.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
      c.drawText("Name / Village", margin + 6f, yPos + 14f, thPaint)
      c.drawText("Service / ID", margin + 150f, yPos + 14f, thPaint)
      c.drawText("Phone", margin + 270f, yPos + 14f, thPaint)
      c.drawText("Package", margin + 348f, yPos + 14f, thPaint)
      c.drawText("Amount", margin + 432f, yPos + 14f, thPaint)
      c.drawText("Status", margin + 480f, yPos + 14f, thPaint)
      return yPos + 22f
    }

    drawHeaderBanner(canvas, isContinuation = false)

    val paidList = customers.filter { it.status == CustomerStatus.PAID }
    val pendingList = customers.filter { it.status == CustomerStatus.PENDING }
    val discList = customers.filter { it.status == CustomerStatus.DISCONNECTED }
    val paidTotal = paidList.sumOf { it.amount }
    val pendingTotal = pendingList.sumOf { it.totalDue }
    val cableCount = customers.count { it.service == ServiceType.CABLE_TV }
    val netCount = customers.count { it.service == ServiceType.INTERNET }

    var y = firstHeaderHeight + 18f
    canvas.drawRoundRect(margin, y, pageWidth - margin, y + 66f, 8f, 8f, cardPaint)
    canvas.drawRoundRect(margin, y, pageWidth - margin, y + 66f, 8f, 8f, borderPaint)

    val colW = (pageWidth - margin * 2) / 4f
    val summaryItems = listOf(
      "Total Customers" to "${customers.size}",
      "Paid (${paidList.size})" to FormatUtils.formatRupees(paidTotal),
      "Pending (${pendingList.size})" to FormatUtils.formatRupees(pendingTotal),
      "Disconnected" to "${discList.size}",
    )
    summaryItems.forEachIndexed { i, (label, value) ->
      val x = margin + 10f + i * colW
      canvas.drawText(label, x, y + 22f, mutedPaint)
      val valPaint = when (i) {
        1 -> paidPaint
        2 -> pendingPaint
        3 -> discPaint
        else -> sectionPaint
      }
      canvas.drawText(value, x, y + 42f, valPaint)
    }
    canvas.drawText(
      "Cable TV: $cableCount   |   Internet: $netCount   |   Saved Receipts: ${receipts.size}   |   Folder: KDS Details/${FormatUtils.currentMonthFolder()}",
      margin + 10f,
      y + 57f,
      mutedPaint,
    )

    y += 88f
    canvas.drawText("Customer Ledger (${customers.size})", margin, y, sectionPaint)
    y += 10f
    y = drawTableHeader(canvas, y)

    if (customers.isEmpty()) {
      canvas.drawText("No customer records found.", margin + 6f, y + 20f, mutedPaint)
    } else {
      customers.forEachIndexed { idx, cust ->
        if (y > pageHeight - 54f) {
          doc.finishPage(page)
          pageNumber++
          page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
          canvas = page.canvas
          drawHeaderBanner(canvas, isContinuation = true)
          y = 70f
          y = drawTableHeader(canvas, y)
        }
        val rowHeight = 32f
        if (idx % 2 == 1) {
          canvas.drawRect(margin, y, pageWidth - margin, y + rowHeight, cardPaint)
        }
        canvas.drawLine(margin, y + rowHeight, pageWidth - margin, y + rowHeight, borderPaint)

        val idDetail = if (cust.service == ServiceType.CABLE_TV) {
          cust.boxNo.ifBlank { "-" }
        } else {
          cust.userId.ifBlank { cust.connNo.ifBlank { "-" } }
        }
        canvas.drawText(cust.name.take(22), margin + 6f, y + 13f, bodyPaint)
        canvas.drawText(cust.village.take(22), margin + 6f, y + 25f, mutedPaint)
        canvas.drawText(cust.service, margin + 150f, y + 13f, bodyPaint)
        canvas.drawText(idDetail.take(18), margin + 150f, y + 25f, mutedPaint)
        canvas.drawText(cust.phone.take(13), margin + 270f, y + 18f, bodyPaint)
        canvas.drawText(cust.packageName.take(15), margin + 348f, y + 18f, bodyPaint)
        canvas.drawText(FormatUtils.formatRupees(cust.totalDue), margin + 432f, y + 18f, bodyPaint)
        val stPaint = when (cust.status) {
          CustomerStatus.PAID -> paidPaint
          CustomerStatus.DISCONNECTED -> discPaint
          else -> pendingPaint
        }
        canvas.drawText(cust.status.take(7), margin + 480f, y + 18f, stPaint)
        y += rowHeight
      }
    }

    doc.finishPage(page)
    outputStream.use { out ->
      doc.writeTo(out)
    }
    doc.close()
  }

  fun launchPrintReport(
    context: Context,
    customers: List<CustomerEntity>,
    receipts: List<ReceiptEntity>,
    account: AccountEntity? = null,
  ) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val jobName = "KDS_Report_${FormatUtils.todayIsoDate()}"
    printManager.print(
      jobName,
      object : PrintDocumentAdapter() {
        override fun onLayout(
          oldAttributes: PrintAttributes?,
          newAttributes: PrintAttributes?,
          cancellationSignal: CancellationSignal?,
          callback: LayoutResultCallback?,
          extras: Bundle?,
        ) {
          if (cancellationSignal?.isCanceled == true) {
            callback?.onLayoutCancelled()
            return
          }
          val info = PrintDocumentInfo.Builder("$jobName.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .build()
          callback?.onLayoutFinished(info, true)
        }

        override fun onWrite(
          pages: Array<out PageRange>?,
          destination: ParcelFileDescriptor?,
          cancellationSignal: CancellationSignal?,
          callback: WriteResultCallback?,
        ) {
          try {
            val fd = destination ?: run {
              callback?.onWriteFailed("Missing destination")
              return
            }
            FileOutputStream(fd.fileDescriptor).use { out ->
              writePdfReport(customers, receipts, out, account)
            }
            callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
          } catch (e: Exception) {
            callback?.onWriteFailed(e.message)
          }
        }
      },
      PrintAttributes.Builder()
        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
        .build(),
    )
  }

  fun writeTempExportAndShare(
    context: Context,
    fileName: String,
    mimeType: String,
    writer: (OutputStream) -> Unit,
  ) {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val outFile = File(dir, fileName)
    outFile.outputStream().use(writer)
    val uri: Uri = FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      outFile,
    )
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = mimeType
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, fileName))
  }

  fun openWhatsAppReceipt(
    context: Context,
    customer: CustomerEntity,
    account: AccountEntity? = null,
    language: AppLanguage = AppLanguage.TAMIL,
  ): Boolean {
    val phone = FormatUtils.normalizeWhatsAppPhone(customer.phone)
    val encodedMsg = URLEncoder.encode(
      FormatUtils.buildWhatsAppMessage(customer, account, language),
      StandardCharsets.UTF_8.name(),
    )
    val uri = Uri.parse("https://wa.me/$phone?text=$encodedMsg")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching {
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  fun openDialer(context: Context, phone: String): Boolean {
    val uri = Uri.parse("tel:${phone.trim()}")
    val intent = Intent(Intent.ACTION_DIAL, uri).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching {
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }
}
