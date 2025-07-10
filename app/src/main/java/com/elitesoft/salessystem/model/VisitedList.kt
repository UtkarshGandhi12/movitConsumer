package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class VisitedList() : Parcelable {
    var customerId: String? = null
    var customerCode: String? = null
     var routeId : String? = null
     var salesmanId : String? = null
     var regionId : String? = null
     var subRegionId : String? = null
     var checkInTime : String? = null
     var checkOutime : String? = null
     var shopOpen : String? = null
    var latitude: String? = null
    var longitude: String? = null
    var planVisit: String? = null
    var usedPass: String? = null
    var visitedOffId: String? = null
    var planId: String? = null
    var reason: String? = null
    var reasonId: String? = null

    constructor(parcel: Parcel) : this() {
        customerId = parcel.readString()
        customerCode = parcel.readString()
        routeId = parcel.readString()
        salesmanId = parcel.readString()
        regionId = parcel.readString()
        subRegionId = parcel.readString()
        checkInTime = parcel.readString()
        checkOutime = parcel.readString()
        shopOpen = parcel.readString()
        latitude = parcel.readString()
        longitude = parcel.readString()
        planVisit = parcel.readString()
        usedPass = parcel.readString()
        visitedOffId = parcel.readString()
        planId = parcel.readString()
        reason = parcel.readString()
        reasonId = parcel.readString()
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(customerId)
        parcel.writeString(customerCode)
        parcel.writeString(routeId)
        parcel.writeString(salesmanId)
        parcel.writeString(regionId)
        parcel.writeString(subRegionId)
        parcel.writeString(checkInTime)
        parcel.writeString(checkOutime)
        parcel.writeString(shopOpen)
        parcel.writeString(latitude)
        parcel.writeString(longitude)
        parcel.writeString(planVisit)
        parcel.writeString(usedPass)
        parcel.writeString(visitedOffId)
        parcel.writeString(planId)
        parcel.writeString(reason)
        parcel.writeString(reasonId)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<VisitedList> {
        override fun createFromParcel(parcel: Parcel): VisitedList {
            return VisitedList(parcel)
        }

        override fun newArray(size: Int): Array<VisitedList?> {
            return arrayOfNulls(size)
        }
    }

}