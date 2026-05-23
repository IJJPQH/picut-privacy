package com.sy.lib_secretkey

import android.content.Context
import android.icu.lang.UCharacter.GraphemeClusterBreak.T
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

//    api "androidx.datastore:datastore-preferences:1.0.0"
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "data_store_secretkey")

suspend fun <T> Context.saveValueByKey(key: String, value: T) {
    dataStore.edit { settings ->
        when (value) {
            is Int -> settings[intPreferencesKey(key)] = value
            is Long -> settings[longPreferencesKey(key)] = value
            is Double -> settings[doublePreferencesKey(key)] = value
            is String -> settings[stringPreferencesKey(key)] = value
            is Boolean -> settings[booleanPreferencesKey(key)] = value
            is Float -> settings[floatPreferencesKey(key)] = value
            else -> Throwable(TypeCastException("only support Int|Float|Long|Double|String|Boolean|Float"))
        }
    }
}

inline fun <reified T> Context.getValueByKey(key: String, defaultValue: T): Flow<T> {
    return dataStore.data.map { preferences ->
        when (T::class.simpleName) {
            Int::class.simpleName -> preferences[intPreferencesKey(key)] ?: defaultValue
            Long::class.simpleName -> preferences[longPreferencesKey(key)] ?: defaultValue
            Double::class.simpleName -> preferences[doublePreferencesKey(key)] ?: defaultValue
            String::class.simpleName -> preferences[stringPreferencesKey(key)] ?: defaultValue
            Boolean::class.simpleName -> preferences[booleanPreferencesKey(key)] ?: defaultValue
            Float::class.simpleName -> preferences[floatPreferencesKey(key)] ?: defaultValue
            else -> Throwable(TypeCastException("only support Int|Float|Long|Double|String|Boolean|Float"))
        }
    }.map { it as T }
}


