package com.elitesoft.salessystem.common

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.elitesoft.salessystem.model.UserData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPreferenceManager(val context: Context) {
    val mode: Int = Activity.MODE_PRIVATE
    val myPreference = "MyPreference"
    lateinit var mySharedPreference: SharedPreferences
    var mPreferenceManager: SharedPreferenceManager? = null
    lateinit var myEditor: SharedPreferences.Editor

    fun setString(key: String?, value: String?) {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        mySharedPreference.edit().putString(key, value).apply()
    }

    fun getString(key: String?): String? {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        return mySharedPreference.getString(key, "")
    }


    fun setFTokenId(userId: String?) {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        mySharedPreference.edit().putString(Constants.fId, userId).apply()
    }

    fun getFTokenId(): String? {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        return mySharedPreference.getString(Constants.fId, "")
    }

    fun setIsLogin(userId: String?) {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        mySharedPreference.edit().putString(Constants.isLogin, userId).apply()
    }

    fun getIsLogin(): String? {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        return mySharedPreference.getString(Constants.isLogin, "false")
    }

    fun setUserId(userId: String?) {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        mySharedPreference.edit().putString(Constants.userId, userId).apply()
    }

    fun getUserId(): String? {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        return mySharedPreference.getString(Constants.userId, "")
    }

    fun setUserInfo(userInfo: UserData?) {
        val gson = Gson()
        val type = object : TypeToken<UserData>() {
        }.type
        val strObject = gson.toJson(userInfo, type)
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        mySharedPreference.edit().putString(Constants.userData, strObject).apply()
    }

    fun getUserInfo(): UserData? {
        mySharedPreference = MyApplication.getInstance()!!.getSharedPreferences(myPreference, mode)
        val gson = Gson()
        val type = object : TypeToken<UserData>() {

        }.type
        return gson.fromJson(mySharedPreference.getString(Constants.userData, ""), type)
    }

}