package com.ismartcoding.plain.platform

import android.content.Context
import com.ismartcoding.plain.appContext

private const val PREFS_NAME = "plain_fork_prefs"
private const val KEY_DYNAMIC_COLOR = "dynamic_color"

actual fun readDynamicColorPreference(): Boolean =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_DYNAMIC_COLOR, false)

actual fun writeDynamicColorPreference(enabled: Boolean) {
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_DYNAMIC_COLOR, enabled)
        .apply()
}
