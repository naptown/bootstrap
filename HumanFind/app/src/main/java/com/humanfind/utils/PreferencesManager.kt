package com.humanfind.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "humanfind_prefs")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_HUNTER_API = stringPreferencesKey("hunter_api_key")
        val KEY_NUMVERIFY_API = stringPreferencesKey("numverify_api_key")
    }

    suspend fun getHunterApiKey(): String =
        context.dataStore.data.map { it[KEY_HUNTER_API] ?: "" }.first()

    suspend fun getNumverifyApiKey(): String =
        context.dataStore.data.map { it[KEY_NUMVERIFY_API] ?: "" }.first()

    suspend fun saveHunterApiKey(key: String) {
        context.dataStore.edit { it[KEY_HUNTER_API] = key }
    }

    suspend fun saveNumverifyApiKey(key: String) {
        context.dataStore.edit { it[KEY_NUMVERIFY_API] = key }
    }
}
