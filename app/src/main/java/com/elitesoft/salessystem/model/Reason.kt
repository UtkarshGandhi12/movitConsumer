package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Reason : Parcelable {
    var reasonId: String? = null
    var reason: String? = null

    var invoiceAmt: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        reasonId = `in`.readString()
        reason = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(reasonId)
        dest.writeString(reason)

    }

    companion object {
        val CREATOR: Parcelable.Creator<Reason> = object : Parcelable.Creator<Reason> {
            override fun createFromParcel(`in`: Parcel): Reason {
                return Reason(`in`)
            }

            override fun newArray(size: Int): Array<Reason?> {
                return arrayOfNulls<Reason>(size)
            }
        }
    }
}