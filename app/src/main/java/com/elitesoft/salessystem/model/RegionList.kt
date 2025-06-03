package com.elitesoft.salessystem.model

import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.RequiresApi

open class RegionList : Parcelable {
    var region_id:String?=null
    var region_code:String?=null
    var region_name: String? = null


    constructor() {}
    protected constructor(`in`: Parcel) {
        region_code = `in`.readString()
        region_name = `in`.readString()
        region_id=`in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(region_code)
        dest.writeString(region_name)
        dest.writeString(region_id)

    }

    companion object {
        val CREATOR: Parcelable.Creator<RegionList> = object : Parcelable.Creator<RegionList> {
            override fun createFromParcel(`in`: Parcel): RegionList {
                return RegionList(`in`)
            }

            override fun newArray(size: Int): Array<RegionList?> {
                return arrayOfNulls<RegionList>(size)
            }
        }
    }
}