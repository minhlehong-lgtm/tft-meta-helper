package com.tfthelper.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tfthelper.app.model.SavedCustomComp
import com.tfthelper.app.model.TftDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

private val Context.tftDataStore by preferencesDataStore(name = "tft_helper_prefs")

class TftRepository(private val context: Context) {

    companion object {
        private const val REMOTE_META_URL =
            "https://raw.githubusercontent.com/minhlehong-lgtm/tft-meta-helper/main/data/tft_data.json"
        private const val CURRENT_DATA_VERSION = "set19_opgg_v7"
        private val KEY_CACHED_DB = stringPreferencesKey("cached_db_json")
        private val KEY_CACHE_VERSION = stringPreferencesKey("cached_db_version")
        private val KEY_SAVED_COMPS = stringPreferencesKey("saved_comps_json")
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun loadDatabase(): TftDatabase = withContext(Dispatchers.IO) {
        val prefs = context.tftDataStore.data.first()
        val cachedVersion = prefs[KEY_CACHE_VERSION]
        val cachedRaw = prefs[KEY_CACHED_DB]
        if (cachedVersion == CURRENT_DATA_VERSION && !cachedRaw.isNullOrBlank()) {
            runCatching { json.decodeFromString<TftDatabase>(cachedRaw) }.getOrNull()?.let {
                return@withContext it
            }
        }
        val bundledRaw = context.assets
            .open("tft_data.json")
            .bufferedReader()
            .use { it.readText() }
        json.decodeFromString<TftDatabase>(bundledRaw)
    }

    suspend fun refreshFromRemote(): Result<TftDatabase> = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(REMOTE_META_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                requestMethod = "GET"
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                error("HTTP $code khi tải dữ liệu mới")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val parsed = json.decodeFromString<TftDatabase>(body)
            context.tftDataStore.edit { prefs ->
                prefs[KEY_CACHED_DB] = body
                prefs[KEY_CACHE_VERSION] = CURRENT_DATA_VERSION
            }
            parsed
        }
    }

    suspend fun loadSavedComps(): List<SavedCustomComp> = withContext(Dispatchers.IO) {
        val prefs = context.tftDataStore.data.first()
        val raw = prefs[KEY_SAVED_COMPS] ?: return@withContext emptyList()
        runCatching { json.decodeFromString<List<SavedCustomComp>>(raw) }
            .getOrDefault(emptyList())
    }

    suspend fun persistSavedComps(comps: List<SavedCustomComp>) = withContext(Dispatchers.IO) {
        val encoded = json.encodeToString(comps)
        context.tftDataStore.edit { prefs ->
            prefs[KEY_SAVED_COMPS] = encoded
        }
    }
}
