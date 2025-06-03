package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Survey : Parcelable {
    var surveyId: String? = null
    var name: String? = null
    var uniqueId: String? = null
    var customerId: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        surveyId = `in`.readString()
        name = `in`.readString()
        uniqueId = `in`.readString()
        customerId = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(surveyId)
        dest.writeString(name)
        dest.writeString(uniqueId)
        dest.writeString(customerId)

    }

    companion object {
        val CREATOR: Parcelable.Creator<Survey> = object : Parcelable.Creator<Survey> {
            override fun createFromParcel(`in`: Parcel): Survey {
                return Survey(`in`)
            }

            override fun newArray(size: Int): Array<Survey?> {
                return arrayOfNulls<Survey>(size)
            }
        }
    }
}