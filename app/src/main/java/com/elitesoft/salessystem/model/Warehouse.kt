package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Warehouse : Parcelable {

    var warehouseId: String? = null
    var name: String? = null
    var code: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        warehouseId = `in`.readString()
        name = `in`.readString()
        code = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(warehouseId)
        dest.writeString(name)
        dest.writeString(code)
    }

    companion object {
        val CREATOR: Parcelable.Creator<Warehouse> = object : Parcelable.Creator<Warehouse> {
            override fun createFromParcel(`in`: Parcel): Warehouse {
                return Warehouse(`in`)
            }

            override fun newArray(size: Int): Array<Warehouse?> {
                return arrayOfNulls<Warehouse>(size)
            }
        }
    }
}