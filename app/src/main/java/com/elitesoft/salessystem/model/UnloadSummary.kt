package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class UnloadSummary() : Parcelable {


    var routeId: String? = null
    var regionId: String? = null
    var subregionId: String? = null
    var totalTodayCustomer: String? = null
    var visitedCustomer: String? = null
    var closeCustomer: String? = null
    var soldCustomer: String? = null
    var unplannedCustomer: String? = null
    var planCustomer: String? = null
    var unvisitedCustomer: String? = null

    constructor(parcel: Parcel) : this() {
        routeId = parcel.readString()
        regionId = parcel.readString()
        subregionId = parcel.readString()
        totalTodayCustomer = parcel.readString()
        visitedCustomer = parcel.readString()
        closeCustomer = parcel.readString()
        soldCustomer = parcel.readString()
        unplannedCustomer = parcel.readString()
        planCustomer = parcel.readString()
        unvisitedCustomer = parcel.readString()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(routeId)
        parcel.writeString(regionId)
        parcel.writeString(subregionId)
        parcel.writeString(totalTodayCustomer)
        parcel.writeString(visitedCustomer)
        parcel.writeString(closeCustomer)
        parcel.writeString(soldCustomer)
        parcel.writeString(unplannedCustomer)
        parcel.writeString(planCustomer)
        parcel.writeString(unvisitedCustomer)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<UnloadSummary> {
        override fun createFromParcel(parcel: Parcel): UnloadSummary {
            return UnloadSummary(parcel)
        }

        override fun newArray(size: Int): Array<UnloadSummary?> {
            return arrayOfNulls(size)
        }
    }


}