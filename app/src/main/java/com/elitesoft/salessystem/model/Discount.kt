package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Discount : Parcelable {

    var discount_type: String? = null
    var lower_range: String? = null
    var upper_range: String? = null
    var discount_value: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        discount_type = `in`.readString()
        lower_range = `in`.readString()
        upper_range = `in`.readString()
        discount_value = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(discount_type)
        dest.writeString(lower_range)
        dest.writeString(upper_range)
        dest.writeString(discount_value)
    }

    companion object {
        val CREATOR: Parcelable.Creator<Discount> = object : Parcelable.Creator<Discount> {
            override fun createFromParcel(`in`: Parcel): Discount {
                return Discount(`in`)
            }

            override fun newArray(size: Int): Array<Discount?> {
                return arrayOfNulls<Discount>(size)
            }
        }
    }
}