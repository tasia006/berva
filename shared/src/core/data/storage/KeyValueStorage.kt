package org.example.berva.core.data.storage

interface KeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}