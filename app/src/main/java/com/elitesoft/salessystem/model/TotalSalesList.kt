package com.elitesoft.salessystem.model

import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.RequiresApi

open class TotalSalesList : Parcelable {
    var total:String?=null
    var total_vat:String?=null
    var total_discount: String? = null
    var net_total_amount: String? = null
    var route_id: String? = null
    var route_code: String? = null


    constructor() {}
    protected constructor(`in`: Parcel) {
        total = `in`.readString()
        total_vat = `in`.readString()
        total_discount = `in`.readString()
        net_total_amount = `in`.readString()
        route_id = `in`.readString()
        route_code = `in`.readString()



    }

    override fun describeContents(): Int {
        return 0
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(total)
        dest.writeString(total_vat)
        dest.writeString(total_discount)
        dest.writeString(net_total_amount)
        dest.writeString(route_id)
        dest.writeString(route_code)


    }

    companion object {
        val CREATOR: Parcelable.Creator<TotalSalesList> = object : Parcelable.Creator<TotalSalesList> {
            override fun createFromParcel(`in`: Parcel): TotalSalesList {
                return TotalSalesList(`in`)
            }

            override fun newArray(size: Int): Array<TotalSalesList?> {
                return arrayOfNulls<TotalSalesList>(size)
            }
        }
    }
}