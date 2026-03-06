package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Collection : Parcelable {
    var invoiceId: String? = null
    var invoiceNo: String? = null
    var invoiceAmt: String? = null
    var paidAmt: String? = null
    var remainingAmt: String? = null
    var collectionNo: String? = null
    var customerId: String? = null
    var chequeNo: String? = null
    var chequeDate: String? = null
    var invoiceDate: String? = null
    var bank: String? = null
    var collectionType: String? = null
    var collectionFrom: String? = null
    var mobileName: String? = null
    var mobileNumber: String? = null
    var image: String? = null
    var tripId: String? = null
    var latitude: String? = null
    var longitude: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        invoiceId = `in`.readString()
        invoiceNo = `in`.readString()
        invoiceAmt = `in`.readString()
        paidAmt = `in`.readString()
        remainingAmt = `in`.readString()
        collectionNo = `in`.readString()
        customerId = `in`.readString()
        chequeNo = `in`.readString()
        chequeDate = `in`.readString()
        bank = `in`.readString()
        collectionType = `in`.readString()
        collectionFrom = `in`.readString()
        invoiceDate = `in`.readString()
        mobileName = `in`.readString()
        mobileNumber = `in`.readString()
        image = `in`.readString()
        tripId = `in`.readString()
        latitude = `in`.readString()
        longitude = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(invoiceId)
        dest.writeString(invoiceNo)
        dest.writeString(invoiceAmt)
        dest.writeString(paidAmt)
        dest.writeString(remainingAmt)
        dest.writeString(collectionNo)
        dest.writeString(customerId)
        dest.writeString(chequeNo)
        dest.writeString(chequeDate)
        dest.writeString(bank)
        dest.writeString(collectionType)
        dest.writeString(collectionFrom)
        dest.writeString(invoiceDate)
        dest.writeString(image)
        dest.writeString(tripId)

        dest.writeString(latitude)
        dest.writeString(longitude)

    }

    companion object {
        val CREATOR: Parcelable.Creator<Collection> = object : Parcelable.Creator<Collection> {
            override fun createFromParcel(`in`: Parcel): Collection {
                return Collection(`in`)
            }

            override fun newArray(size: Int): Array<Collection?> {
                return arrayOfNulls<Collection>(size)
            }
        }
    }
}