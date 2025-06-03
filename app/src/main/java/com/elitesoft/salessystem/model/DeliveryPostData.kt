package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class DeliveryPostData : Parcelable {
    var orderNo: String? = null
    var orderDate: String? = null
    var image1: String? = null
    var image2: String? = null
    var image3: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        orderNo = `in`.readString()
        orderDate = `in`.readString()
        image1 = `in`.readString()
        image2 = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(orderNo)
        dest.writeString(orderDate)
        dest.writeString(image1)
        dest.writeString(image2)

    }

    companion object {
        val CREATOR: Parcelable.Creator<DeliveryPostData> = object : Parcelable.Creator<DeliveryPostData> {
            override fun createFromParcel(`in`: Parcel): DeliveryPostData {
                return DeliveryPostData(`in`)
            }

            override fun newArray(size: Int): Array<DeliveryPostData?> {
                return arrayOfNulls<DeliveryPostData>(size)
            }
        }
    }
}