package com.example.composelearning.codeUtil

import android.content.Context
import android.content.SharedPreferences

class DataManager(cotext:Context){
    private val sharedPreferences:SharedPreferences = cotext.getSharedPreferences("chat",Context.MODE_PRIVATE);
    fun saveData(key:String,value:String){
       val editor =  sharedPreferences.edit()
        editor.putString(key,value);
        editor.apply()
    }
    fun getData(key:String): String? {
       return sharedPreferences.getString(key,"")
    }
}