package com.bkassistant.scannerapp

import android.content.Context
import android.content.SharedPreferences

class AppClass {
    companion object {
        fun getPopup(sharedPreferences: SharedPreferences?): Boolean {
            return sharedPreferences?.getBoolean("poupup", true)!!
        }

        fun setPopup(sharedPreferences: SharedPreferences, position: Boolean) {

            sharedPreferences?.edit()?.putBoolean("poupup", position)?.apply()
        }
    }



}