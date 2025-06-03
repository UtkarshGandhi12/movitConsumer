package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Competitior : Parcelable {
    var competitiorNo: String? = null
    var companyName: String? = null
    var brandame: String? = null
    var itemName: String? = null
    var itemPrice: String? = null
    var promotion: String? = null
    var note: String? = null
    var image1: String? = null
    var image2: String? = null
    var image3: String? = null
    var route: String? = null


    constructor() {}
    protected constructor(`in`: Parcel) {
        competitiorNo = `in`.readString()
        companyName = `in`.readString()
        brandame = `in`.readString()
        itemName = `in`.readString()
        itemPrice = `in`.readString()
        promotion = `in`.readString()
        note = `in`.readString()
        image1 = `in`.readString()
        image2 = `in`.readString()
        image3 = `in`.readString()
        route = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(competitiorNo)
        dest.writeString(companyName)
        dest.writeString(brandame)
        dest.writeString(itemName)
        dest.writeString(itemPrice)
        dest.writeString(promotion)
        dest.writeString(note)
        dest.writeString(image1)
        dest.writeString(image2)
        dest.writeString(image3)
        dest.writeString(route)

    }

    companion object {
        val CREATOR: Parcelable.Creator<Competitior> = object : Parcelable.Creator<Competitior> {
            override fun createFromParcel(`in`: Parcel): Competitior {
                return Competitior(`in`)
            }

            override fun newArray(size: Int): Array<Competitior?> {
                return arrayOfNulls<Competitior>(size)
            }
        }
    }
}