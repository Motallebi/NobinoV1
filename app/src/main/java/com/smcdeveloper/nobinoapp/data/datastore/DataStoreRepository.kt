package com.smcdeveloper.nobinoapp.data.datastore

import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {

 //   abstract val IV: String

    suspend fun putString(key: String, value: String)
    suspend fun putInt(key: String, value: Int)
    suspend fun getString(key: String): String?
    suspend fun getInt(key: String): Int?
    suspend fun getBoolean(key: String): Boolean?
    suspend fun putBoolean(key: String,value:Boolean)
    suspend fun clearData()

    fun readIsProfileEnabledFlow(key:String): Flow<Boolean>
    fun getBooleanFlow(key:String):Flow<Boolean>
    fun getIntFlow(key:String):Flow<Int>
    fun getStringFlow(key:String):Flow<String>

}










