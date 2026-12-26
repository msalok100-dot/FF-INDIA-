package com.example.data

import android.content.Context

class PreferencesManager(context: Context) {
  private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun getLanguageCode(): String {
    val saved = prefs.getString(KEY_LANGUAGE, "hi") ?: "hi"
    return if (saved in setOf("en", "hi", "bn")) saved else "hi"
  }

  fun setLanguageCode(code: String) {
    if (code in setOf("en", "hi", "bn")) {
      prefs.edit().putString(KEY_LANGUAGE, code).apply()
    }
  }

  companion object {
    private const val PREFS_NAME = "ff_india_prefs"
    private const val KEY_LANGUAGE = "language_code"
  }
}
