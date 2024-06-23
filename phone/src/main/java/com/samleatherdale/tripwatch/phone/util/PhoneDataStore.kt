package com.samleatherdale.tripwatch.phone.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "TripWatchPhone")
val PREF_KEY_LAUNCHED_VERSION_CODE = intPreferencesKey("launched_version_code")

suspend fun DataStore<Preferences>.getLaunchedVersionCode(): Int? =
    this.data.map {
        it[PREF_KEY_LAUNCHED_VERSION_CODE]
    }.first()

suspend fun DataStore<Preferences>.setLaunchedVersionCode(versionCode: Int) =
    this.edit {
        it[PREF_KEY_LAUNCHED_VERSION_CODE] = versionCode
    }