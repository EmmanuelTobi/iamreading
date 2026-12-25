package org.exceptos.iamreading.utils

import com.russhwolf.settings.Settings
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PersistHandler(val settings: Settings = Settings()) {

    val json = Json { ignoreUnknownKeys = true }

    inline fun <reified T> save(key: String, value: T) =
        settings.putString(key, json.encodeToString(value))

    inline fun <reified T> load(key: String): T? =
        settings.getStringOrNull(key)?.let { runCatching { json.decodeFromString<T>(it) }.getOrNull() }

    fun remove(key: String) = settings.remove(key)
}
