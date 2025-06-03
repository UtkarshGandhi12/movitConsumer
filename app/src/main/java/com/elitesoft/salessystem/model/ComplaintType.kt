package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class ComplaintType : Parcelable {

    var complaint_type_id: String? = null
    var complaint_type_name: String? = null
    var complaint_type_code: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        complaint_type_id = `in`.readString()
        complaint_type_name = `in`.readString()
        complaint_type_code = `in`.readString()


    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(complaint_type_id)
        dest.writeString(complaint_type_name)
        dest.writeString(complaint_type_code)

    }

    companion object {
        val CREATOR: Parcelable.Creator<ComplaintType> = object : Parcelable.Creator<ComplaintType> {
            override fun createFromParcel(`in`: Parcel): ComplaintType {
                return ComplaintType(`in`)
            }

            override fun newArray(size: Int): Array<ComplaintType?> {
                return arrayOfNulls<ComplaintType>(size)
            }
        }
    }
}