package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Order : Parcelable {
    var orderNo: String? = null
    var stockId: String? = null
    var orderType: String? = null
    var orderDate: String? = null
    var deliveryDate: String? = null
    var customerId: String? = null
    var gross: String? = null
    var discount: String? = null
    var net: String? = null
    var excAmt: String? = null
    var vat: String? = null
    var total: String? = null
    var comment: String? = null
    var dueDate: String? = null
    var payemntId: String? = null
    var invoiceId: String? = null
    var reason: String? = null
    var isDamaged: String? = null
    var lob_id: String? = null
    var isExchange: String? = null
    var exchangeNo: String? = null
    var isRequested: String? = null
    var lpoNo: String? = null
    var uuid: String? = null
    var status: String? = null
    var invoiceNo: String? = null
    var invoiceAmt: String? = null
    var signature: String? = null
    var loadStatus: String? = null
    var basicAmount: String? = null
    var routeCode: String? = null
    var routeName: String? = null
    var customerName: String? = null
    var tradingName: String? = null
    var custCode: String? = null
    var returnNo: String? = null
    var routeId: String? = null
    var regionId: String? = null
    var subregionId: String? = null

    var fdnNumber: String? = null
    var fdnCode: String? = null
    var fdnQR: String? = null

    var customerType: String? = null
    var collectionType: String? = null
    var collectionNo: String? = null

    var paymentType: String? = null
    var paymentAmount: String? = null
    var collectionFrom: String? = null
    var chequeNo: String? = null
    var chequeDate: String? = null
    var collectionBank: String? = null
    var mobileNumber: String? = null
    var mobileName: String? = null
    var returnType: String? = null
    var invoiceType: String? = null
    var image1: String? = null
    var image2: String? = null
    var paymentMode: String? = null
    var trip_id: String? = null
    var discount_type:String?=null

    var latitude: String? = null
    var longitude:String?=null

    constructor() {}
    protected constructor(`in`: Parcel) {
        orderNo = `in`.readString()
        orderDate = `in`.readString()
        deliveryDate = `in`.readString()
        customerId = `in`.readString()
        gross = `in`.readString()
        discount = `in`.readString()
        discount_type = `in`.readString()
        net = `in`.readString()
        vat = `in`.readString()
        total = `in`.readString()
        comment = `in`.readString()
        orderType = `in`.readString()
        dueDate = `in`.readString()
        payemntId = `in`.readString()
        invoiceId = `in`.readString()
        reason = `in`.readString()
        isDamaged = `in`.readString()
        lob_id = `in`.readString()
        isExchange = `in`.readString()
        exchangeNo = `in`.readString()
        lpoNo = `in`.readString()
        isRequested = `in`.readString()
        uuid = `in`.readString()
        status = `in`.readString()
        invoiceNo = `in`.readString()
        invoiceAmt = `in`.readString()
        excAmt = `in`.readString()
        signature = `in`.readString()
        loadStatus = `in`.readString()
        basicAmount = `in`.readString()
        routeCode = `in`.readString()
        routeName = `in`.readString()
        customerName = `in`.readString()
        tradingName = `in`.readString()
        custCode = `in`.readString()
        returnNo = `in`.readString()
        routeId = `in`.readString()
        regionId = `in`.readString()
        subregionId = `in`.readString()


        fdnNumber = `in`.readString()
        fdnCode = `in`.readString()
        fdnQR = `in`.readString()


        customerType = `in`.readString()
        collectionType = `in`.readString()
        collectionNo = `in`.readString()
        paymentType = `in`.readString()

        paymentAmount = `in`.readString()
        collectionFrom = `in`.readString()
        chequeNo = `in`.readString()
        chequeDate = `in`.readString()

        collectionBank = `in`.readString()
        mobileNumber = `in`.readString()
        mobileName = `in`.readString()
        returnType=`in`.readString()
        invoiceType=`in`.readString()

        image1=`in`.readString()
        image2=`in`.readString()
        paymentMode=`in`.readString()
        trip_id=`in`.readString()

        latitude=`in`.readString()
        longitude=`in`.readString()
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(orderNo)
        dest.writeString(stockId)
        dest.writeString(orderDate)
        dest.writeString(deliveryDate)
        dest.writeString(customerId)
        dest.writeString(gross)
        dest.writeString(discount)
        dest.writeString(net)
        dest.writeString(vat)
        dest.writeString(total)
        dest.writeString(comment)
        dest.writeString(orderType)
        dest.writeString(dueDate)
        dest.writeString(payemntId)
        dest.writeString(invoiceId)
        dest.writeString(reason)
        dest.writeString(isDamaged)
        dest.writeString(lob_id)
        dest.writeString(isExchange)
        dest.writeString(exchangeNo)
        dest.writeString(lpoNo)
        dest.writeString(isRequested)
        dest.writeString(uuid)
        dest.writeString(status)
        dest.writeString(invoiceNo)
        dest.writeString(invoiceAmt)
        dest.writeString(excAmt)
        dest.writeString(signature)
        dest.writeString(loadStatus)
        dest.writeString(basicAmount)
        dest.writeString(routeCode)
        dest.writeString(routeName)
        dest.writeString(customerName)
        dest.writeString(tradingName)
        dest.writeString(custCode)
        dest.writeString(returnNo)
        dest.writeString(routeId)
        dest.writeString(regionId)
        dest.writeString(subregionId)

        dest.writeString(fdnNumber)
        dest.writeString(fdnCode)
        dest.writeString(fdnQR)

        dest.writeString(customerType)
        dest.writeString(collectionType)
        dest.writeString(collectionNo)
        dest.writeString(paymentType)
        dest.writeString(paymentAmount)
        dest.writeString(collectionFrom)

        dest.writeString(chequeNo)
        dest.writeString(chequeDate)
        dest.writeString(collectionBank)
        dest.writeString(mobileName)
        dest.writeString(mobileNumber)
        dest.writeString(returnType)
        dest.writeString(invoiceType)

        dest.writeString(image1)
        dest.writeString(image2)
        dest.writeString(paymentMode)
        dest.writeString(trip_id)
        dest.writeString(stockId)
        dest.writeString(discount_type)

        dest.writeString(latitude)
        dest.writeString(longitude)

    }

    companion object {
        val CREATOR: Parcelable.Creator<Order> = object : Parcelable.Creator<Order> {
            override fun createFromParcel(`in`: Parcel): Order {
                return Order(`in`)
            }

            override fun newArray(size: Int): Array<Order?> {
                return arrayOfNulls<Order>(size)
            }
        }
    }
}