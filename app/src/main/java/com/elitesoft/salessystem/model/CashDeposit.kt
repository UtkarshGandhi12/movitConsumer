package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class CashDeposit : Parcelable {
    var deposit_bank_name: String? = null
    var deposit_code: String? = null
    var deposit_date: String? = null
    var deposit_amount: String? = null
    var status: String? = null
    var data_mark: String? = null



    constructor() {}
    protected constructor(`in`: Parcel) {
        deposit_bank_name = `in`.readString()
        deposit_code = `in`.readString()
        deposit_date = `in`.readString()
        deposit_amount = `in`.readString()
        status = `in`.readString()
        data_mark = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(deposit_bank_name)
        dest.writeString(deposit_code)
        dest.writeString(deposit_date)
        dest.writeString(deposit_amount)
        dest.writeString(status)
        dest.writeString(data_mark)

    }

    companion object {
        val CREATOR: Parcelable.Creator<CashDeposit> = object : Parcelable.Creator<CashDeposit> {
            override fun createFromParcel(`in`: Parcel): CashDeposit {
                return CashDeposit(`in`)
            }

            override fun newArray(size: Int): Array<CashDeposit?> {
                return arrayOfNulls<CashDeposit>(size)
            }
        }
    }
}