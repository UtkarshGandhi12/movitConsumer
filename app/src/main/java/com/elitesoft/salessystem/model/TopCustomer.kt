package com.elitesoft.salessystem.model

import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.RequiresApi

open class TopCustomer : Parcelable {
    var customer_code:String?=null
    var customer_name:String?=null
    var region_code: String? = null
    var region_name: String? = null
    var route_code: String? = null
    var route_name: String? = null
    var total_sale: String? = null


    constructor() {}
    protected constructor(`in`: Parcel) {
        customer_code = `in`.readString()
        customer_name = `in`.readString()
        region_code = `in`.readString()
        region_name = `in`.readString()
        route_code = `in`.readString()
        route_name = `in`.readString()
        total_sale = `in`.readString()



    }

    override fun describeContents(): Int {
        return 0
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(customer_code)
        dest.writeString(customer_name)
        dest.writeString(region_code)
        dest.writeString(region_name)
        dest.writeString(route_code)
        dest.writeString(route_name)
        dest.writeString(total_sale)


    }

    companion object {
        val CREATOR: Parcelable.Creator<TopCustomer> = object : Parcelable.Creator<TopCustomer> {
            override fun createFromParcel(`in`: Parcel): TopCustomer {
                return TopCustomer(`in`)
            }

            override fun newArray(size: Int): Array<TopCustomer?> {
                return arrayOfNulls<TopCustomer>(size)
            }
        }
    }
}