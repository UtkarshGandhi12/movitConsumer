package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class PaymentCollection : Parcelable {

    var customer_code: String? = null
    var customer_name: String? = null
    var trading_name: String? = null
    var trading_center_code: String? = null
    var amount_outsatnding: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        customer_code = `in`.readString()
        customer_name = `in`.readString()
        trading_name = `in`.readString()
        trading_center_code = `in`.readString()
        amount_outsatnding = `in`.readString()


    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(customer_code)
        dest.writeString(customer_name)
        dest.writeString(trading_name)
        dest.writeString(trading_center_code)
        dest.writeString(amount_outsatnding)

    }

    companion object {
        val CREATOR: Parcelable.Creator<PaymentCollection> =
            object : Parcelable.Creator<PaymentCollection> {
                override fun createFromParcel(`in`: Parcel): PaymentCollection {
                    return PaymentCollection(`in`)
                }

                override fun newArray(size: Int): Array<PaymentCollection?> {
                    return arrayOfNulls<PaymentCollection>(size)
                }
            }
    }
}