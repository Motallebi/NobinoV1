package com.smcdeveloper.nobinoapp.data.datastore

import android.content.Context

import android.util.Log
import androidx.compose.runtime.key
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.smcdeveloper.nobinoapp.util.AES
import com.smcdeveloper.nobinoapp.util.Constants.DATASTORE_NAME
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

private val Context.datastore: DataStore<Preferences> by preferencesDataStore(name = DATASTORE_NAME)

class DataStoreRepositoryImpl @Inject constructor(

    private val context: Context
) : DataStoreRepository {
    override suspend fun putString(key: String, value: String) {
        // val encrypted = AES.encryptAES(value , KEY , IV)
        // Log.e("3636" , encrypted)
        val preferencesKey = stringPreferencesKey(key)
        context.datastore.edit { preferences ->
            preferences[preferencesKey] = value
        }
    }

    override suspend fun putInt(key: String, value: Int) {
        val preferencesKey = intPreferencesKey(key)
        context.datastore.edit { preferences ->
            preferences[preferencesKey] = value
        }
    }


    override suspend fun getString(key: String): String? {


        return try {

            val preferencesKey = stringPreferencesKey(key)
            val prefrences = context.datastore.data.first()
            prefrences[preferencesKey]


        } catch (e: Exception) {
            e.printStackTrace()
            null

        }


    }


    /* override suspend fun getString(key: String): String? {
        return try {
            val preferencesKey = stringPreferencesKey(key)
            val preferences = context.datastore.data.first()
            preferences[preferencesKey]?.let { AES.decryptAES(it, KEY , IV) }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }*/

    override suspend fun getInt(key: String): Int? {
        return try {
            val preferencesKey = intPreferencesKey(key)
            val preferences = context.datastore.data.first()
            preferences[preferencesKey]
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun getBoolean(key: String): Boolean? {


        return try {
            val preferencesKey = booleanPreferencesKey(key)
            val preferences = context.datastore.data.first()
            preferences[preferencesKey]
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }


    }

    override suspend fun putBoolean(key: String, value: Boolean){

        val preferencesKey = booleanPreferencesKey(key)
        context.datastore.edit { preferences ->
            preferences[preferencesKey] = value
        }


    }

    override suspend fun clearData() {
        context.datastore.edit {
             it.clear()


        }

    }

    override fun readIsProfileEnabledFlow(key:String): Flow<Boolean> {

        val preferencesKey = booleanPreferencesKey(key)
        return context.datastore.data
            .catch { exception ->
                // Handle read errors, for example, if the file is corrupted.
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                // Read the value from preferences. If it's not there, default to `false`.
                preferences[preferencesKey] ?: false
            }





    }

    override fun getBooleanFlow(key:String): Flow<Boolean> {
        val preferencesKey = booleanPreferencesKey(key)
        return context.datastore.data
            .catch { exception ->
                // Handle read errors, for example, if the file is corrupted.
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                // Read the value from preferences. If it's not there, default to `false`.
                preferences[preferencesKey] ?: false
            }




        }

    override fun getIntFlow(key: String): Flow<Int> {
        val preferencesKey = intPreferencesKey(key)
        return context.datastore.data
            .catch { exception ->
                // Handle read errors, for example, if the file is corrupted.
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                // Read the value from preferences. If it's not there, default to `false`.
                preferences[preferencesKey] ?: 0
            }


    }

    override fun getStringFlow(key: String): Flow<String> {

        val preferencesKey = stringPreferencesKey(key)
        return context.datastore.data
            .catch { exception ->
                // Handle read errors, for example, if the file is corrupted.
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                // Read the value from preferences. If it's not there, default to `false`.
                preferences[preferencesKey] ?: ""
            }






    }


}

