package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class LogoPreferences(private val context: Context) {
  private val prefs = context.getSharedPreferences("kds_prefs", Context.MODE_PRIVATE)
  private val logoKey = "custom_logo_path"
  private val languageKey = "app_language_code"

  fun getLogoPath(): String? {
    val path = prefs.getString(logoKey, null) ?: return null
    return if (File(path).exists()) path else null
  }

  fun getLanguageCode(): String = prefs.getString(languageKey, "ta") ?: "ta"

  fun saveLanguageCode(code: String) {
    prefs.edit().putString(languageKey, code).apply()
  }

  suspend fun saveLogoFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
    try {
      val destFile = File(context.filesDir, "kds_custom_logo.img")
      context.contentResolver.openInputStream(uri)?.use { input ->
        destFile.outputStream().use { output ->
          input.copyTo(output)
        }
      } ?: return@withContext null
      prefs.edit().putString(logoKey, destFile.absolutePath).apply()
      destFile.absolutePath
    } catch (_: Exception) {
      null
    }
  }

  fun clearLogo() {
    getLogoPath()?.let { runCatching { File(it).delete() } }
    prefs.edit().remove(logoKey).apply()
  }
}
