package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class BankingReport : Parcelable {

    var deposit_bank_name: String? = null
    var deposit_code: String? = null
    var deposit_date: String? = null
    var status: String? = null
    var amount_outsatnding: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        deposit_bank_name = `in`.readString()
        deposit_code = `in`.readString()
        deposit_date = `in`.readString()
        status = `in`.readString()
        amount_outsatnding = `in`.readString()


    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(deposit_bank_name)
        dest.writeString(deposit_code)
        dest.writeString(deposit_date)
        dest.writeString(status)
        dest.writeString(amount_outsatnding)

    }

    companion object {
        val CREATOR: Parcelable.Creator<BankingReport> =
            object : Parcelable.Creator<BankingReport> {
                override fun createFromParcel(`in`: Parcel): BankingReport {
                    return BankingReport(`in`)
                }

                override fun newArray(size: Int): Array<BankingReport?> {
                    return arrayOfNulls<BankingReport>(size)
                }
            }
    }
}