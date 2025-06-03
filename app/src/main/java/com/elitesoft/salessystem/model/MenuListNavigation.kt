package com.elitesoft.salessystem.model

import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.RequiresApi

open class MenuListNavigation : Parcelable {
    var name:String?=null
    var icon:Int?=null


    constructor() {}
    protected constructor(`in`: Parcel) {
        name = `in`.readString()
        icon = `in`.readInt()

    }

    override fun describeContents(): Int {
        return 0
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(name)
        icon?.let { dest.writeInt(it) }
    }

    companion object {
        val CREATOR: Parcelable.Creator<MenuListNavigation> = object : Parcelable.Creator<MenuListNavigation> {
            override fun createFromParcel(`in`: Parcel): MenuListNavigation {
                return MenuListNavigation(`in`)
            }

            override fun newArray(size: Int): Array<MenuListNavigation?> {
                return arrayOfNulls<MenuListNavigation>(size)
            }
        }
    }
}