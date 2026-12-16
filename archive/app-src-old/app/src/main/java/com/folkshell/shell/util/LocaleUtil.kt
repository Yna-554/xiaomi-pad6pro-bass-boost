package com.folkshell.shell.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * 语言切换。
 *
 * 语言偏好单独存在 SharedPreferences 里，因为 attachBaseContext 需要「同步」读到它；
 * 其余设置走 DataStore。切换语言后由调用方 recreate() 生效。
 */
object LocaleUtil {

    private const val PREFS = "folkshell_locale"
    private const val KEY = "language_tag"

    fun preferredTag(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)

    fun setPreferredTag(context: Context, tag: String?) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .apply { if (tag.isNullOrEmpty()) remove(KEY) else putString(KEY, tag) }
            .apply()
    }

    fun wrap(base: Context): Context {
        val tag = preferredTag(base) ?: return base
        val locale = toLocale(tag) ?: return base
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    private fun toLocale(tag: String): Locale? {
        if (tag.isBlank()) return null
        val parts = tag.split("-")
        return when (parts.size) {
            1 -> Locale(parts[0])
            2 -> Locale(parts[0], parts[1])
            else -> Locale(parts[0], parts[1], parts[2])
        }
    }
}
