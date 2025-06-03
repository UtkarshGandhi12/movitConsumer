package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Planogram : Parcelable {

    var planogramId: String? = null
    var toolName: String? = null
    var name: String? = null
    var customer: String? = null
    var uniqueId: String? = null
    var beforeImage: String? = null
    var afterImage: String? = null
    var image1: String? = null
    var image2: String? = null
    var comment: String? = null
    var validfrom: String? = null
    var validto: String? = null
    var status: String? = null

    // var arrImages: ArrayList<String> = ArrayList()
    var arrImages: MutableList<HashMap<String, String>>? = ArrayList()

    constructor() {}
    protected constructor(`in`: Parcel) {
        planogramId = `in`.readString()
        toolName = `in`.readString()
        name = `in`.readString()
        beforeImage = `in`.readString()
        afterImage = `in`.readString()
        image1 = `in`.readString()
        image2 = `in`.readString()
        comment = `in`.readString()
        customer = `in`.readString()
        uniqueId = `in`.readString()
        validfrom = `in`.readString()
        validto = `in`.readString()
        status= `in`.readString()
        // arrImages = `in`.readList(null, null) as ArrayList<String>
        arrImages = `in`.readList(listOf<String?>(null), null) as ArrayList<HashMap<String, String>>
    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(planogramId)
        dest.writeString(name)
        dest.writeString(toolName)
        dest.writeString(customer)
        dest.writeString(uniqueId)
        dest.writeString(beforeImage)
        dest.writeString(afterImage)
        dest.writeString(image1)
        dest.writeString(image2)
        dest.writeString(comment)
        dest.writeString(validfrom)
        dest.writeString(validto)
        dest.writeString(status)
        dest.writeList(arrImages as List<*>?)
    }

    companion object {
        val CREATOR: Parcelable.Creator<Planogram> = object : Parcelable.Creator<Planogram> {
            override fun createFromParcel(`in`: Parcel): Planogram {
                return Planogram(`in`)
            }

            override fun newArray(size: Int): Array<Planogram?> {
                return arrayOfNulls<Planogram>(size)
            }
        }
    }
}