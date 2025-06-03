package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Item : Parcelable {
    var itemId: String? = null
    var itemCode: String? = null
    var itemName: String? = null
    var itemUOMId: String? = null
    var itemUOMName: String? = null
    var itemBatch: String? = null
    var itemPrice: String? = null
    var itemQty: String? = null
    var itemTotalQty: String? = null
    var itemCatId: String? = null
    var itemDisplayUnitId: String? = null
    var itemDisplayUnitName: String? = null
    var itemDisplayUPC: String? = null
    var itemUOMUPC: String? = null
    var itemIsReSale: String? = null
    var approveQty: String? = null
    var total: String? = null
    var samplePermission: String? = null
    var itemCurrentPrice: String? = null
    var cust_segment: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        itemId = `in`.readString()
        itemCode = `in`.readString()
        itemName = `in`.readString()
        itemUOMId = `in`.readString()
        itemUOMName = `in`.readString()
        itemBatch = `in`.readString()
        itemPrice = `in`.readString()
        itemQty = `in`.readString()
        itemCatId = `in`.readString()
        itemDisplayUnitId = `in`.readString()
        itemDisplayUnitName = `in`.readString()
        itemDisplayUPC = `in`.readString()
        itemUOMUPC = `in`.readString()
        itemIsReSale = `in`.readString()
        approveQty = `in`.readString()
        total = `in`.readString()
        itemTotalQty = `in`.readString()
        samplePermission=`in`.readString()
        itemCurrentPrice=`in`.readString()
        cust_segment=`in`.readString()
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(itemId)
        dest.writeString(itemCode)
        dest.writeString(itemName)
        dest.writeString(itemUOMId)
        dest.writeString(itemUOMName)
        dest.writeString(itemBatch)
        dest.writeString(itemPrice)
        dest.writeString(itemQty)
        dest.writeString(itemCatId)
        dest.writeString(itemDisplayUnitId)
        dest.writeString(itemDisplayUnitName)
        dest.writeString(itemDisplayUPC)
        dest.writeString(itemUOMUPC)
        dest.writeString(itemIsReSale)
        dest.writeString(approveQty)
        dest.writeString(total)
        dest.writeString(itemTotalQty)
        dest.writeString(samplePermission)
        dest.writeString(itemCurrentPrice)
        dest.writeString(cust_segment)
    }

    companion object {
        val CREATOR: Parcelable.Creator<Item> = object : Parcelable.Creator<Item> {
            override fun createFromParcel(`in`: Parcel): Item {
                return Item(`in`)
            }

            override fun newArray(size: Int): Array<Item?> {
                return arrayOfNulls<Item>(size)
            }
        }
    }
}