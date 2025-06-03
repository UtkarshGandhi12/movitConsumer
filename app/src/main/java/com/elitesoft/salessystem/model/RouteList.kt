package com.elitesoft.salessystem.model

import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.RequiresApi

open class RouteList : Parcelable {
    var routeId:String?=null
    var route_code:String?=null
    var route_name: String? = null
    var isSelected = false


    constructor() {}
    protected constructor(`in`: Parcel) {
        routeId = `in`.readString()
        route_code = `in`.readString()
        route_name = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(routeId)
        dest.writeString(route_code)
        dest.writeString(route_name)

    }

    companion object {
        val CREATOR: Parcelable.Creator<RouteList> = object : Parcelable.Creator<RouteList> {
            override fun createFromParcel(`in`: Parcel): RouteList {
                return RouteList(`in`)
            }

            override fun newArray(size: Int): Array<RouteList?> {
                return arrayOfNulls<RouteList>(size)
            }
        }
    }
}