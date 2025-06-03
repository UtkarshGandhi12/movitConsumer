package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Brand : Parcelable {

    var brandId: String? = null
    var name: String? = null
    var code: String? = null
    var isClick: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        brandId = `in`.readString()
        name = `in`.readString()
        code = `in`.readString()
        isClick = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(brandId)
        dest.writeString(name)
        dest.writeString(code)
        dest.writeString(isClick)
    }

    companion object {
        val CREATOR: Parcelable.Creator<Brand> = object : Parcelable.Creator<Brand> {
            override fun createFromParcel(`in`: Parcel): Brand {
                return Brand(`in`)
            }

            override fun newArray(size: Int): Array<Brand?> {
                return arrayOfNulls<Brand>(size)
            }
        }
    }
}