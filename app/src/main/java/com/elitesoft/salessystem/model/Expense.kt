package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Expense : Parcelable {
    var expenseNo: String? = null
    var expenseType: String? = null
    var expenseTypeId: String? = null
    var date: String? = null
    var amount: String? = null
    var currency: String? = null
    var comment: String? = null
    var image1: String? = null
    var image2: String? = null
    var image3: String? = null
    var route: String? = null
    var tripId: String? = null


    constructor() {}
    protected constructor(`in`: Parcel) {
        expenseNo = `in`.readString()
        expenseType = `in`.readString()
        expenseTypeId = `in`.readString()
        date = `in`.readString()
        amount = `in`.readString()
        currency = `in`.readString()
        comment = `in`.readString()
        image1 = `in`.readString()
        image2 = `in`.readString()
        image3 = `in`.readString()
        route = `in`.readString()
        tripId = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(expenseNo)
        dest.writeString(expenseType)
        dest.writeString(expenseTypeId)
        dest.writeString(date)
        dest.writeString(amount)
        dest.writeString(currency)
        dest.writeString(comment)
        dest.writeString(image1)
        dest.writeString(image2)
        dest.writeString(image3)
        dest.writeString(route)
        dest.writeString(tripId)

    }

    companion object {
        val CREATOR: Parcelable.Creator<Expense> = object : Parcelable.Creator<Expense> {
            override fun createFromParcel(`in`: Parcel): Expense {
                return Expense(`in`)
            }

            override fun newArray(size: Int): Array<Expense?> {
                return arrayOfNulls<Expense>(size)
            }
        }
    }
}