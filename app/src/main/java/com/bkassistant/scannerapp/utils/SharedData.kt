package com.bkassistant.scannerapp.utils

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.google.gson.GsonBuilder

object SharedData {
    //Shared Preference field used to save and retrieve JSON string
    lateinit var preferences: SharedPreferences

    //Name of Shared Preference file
    private const val PREFERENCES_FILE_NAME = "BK-Assistant"

    /**
     * Call this first before retrieving or saving object.
     *
     * @param application Instance of application class
     */
    fun with(application: Application) {
        preferences = application.getSharedPreferences(
            PREFERENCES_FILE_NAME, Context.MODE_PRIVATE
        )
    }

    // For Strings
    fun saveString(key: String?, text: String?) {
        preferences.edit().putString(key, text).apply()
    }

    fun getString(key: String?): String? {
        return preferences.getString(key, null)
    }

    // For Boolean
    fun saveBool(key: String?, value: Boolean) {
        preferences.edit().putBoolean(key, value).apply()
    }

    fun getBool(key: String?): Boolean {
        return preferences.getBoolean(key, false)
    }

    fun clearSharedPreference() {
        preferences.edit().clear().apply()
    }

    fun removeString(key: String?) {
        preferences.edit().remove(key).apply()
    }

    fun saveInt(key: String?, value: Int) {
        preferences.edit().putInt(key, value).apply()
    }

    fun getInt(key: String?): Int {
        return preferences.getInt(key, 0)
    }

    fun saveLong(key: String?, value: Long) {
        preferences.edit().putLong(key, value).apply()
    }

    fun getLong(key: String?): Long {
        return preferences.getLong(key, 0)
    }

    fun <T> saveObject(key: String, `object`: T) {
        //Convert object to JSON String.
        val jsonString = GsonBuilder().create().toJson(`object`)
        //Save that String in SharedPreferences
        preferences.edit().putString(key, jsonString).apply()
    }

    inline fun <reified T> getObject(key: String): T? {
        //We read JSON String which was saved.
        val value = preferences.getString(key, null)
        //JSON String was found which means object can be read.
        //We convert this JSON String to model object. Parameter "c" (of
        //type Class < T >" is used to cast.
        return GsonBuilder().create().fromJson(value, T::class.java)
    }
}