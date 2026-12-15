package org.example.berva.core.data.storage

import android.content.Context
import androidx.core.content.edit

class SharedPrefsKeyValueStorage(context: Context) : KeyValueStorage {
    private val prefs = context.getSharedPreferences("berva_settings", Context.MODE_PRIVATE)

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) = prefs.edit { putString(key, value) }
}