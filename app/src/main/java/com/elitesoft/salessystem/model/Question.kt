package com.elitesoft.salessystem.model

import android.os.Parcel
import android.os.Parcelable

open class Question : Parcelable {
    var surveyId: String? = null
    var questinId: String? = null
    var questin: String? = null
    var questinType: String? = null
    var selectBaseValue: String? = null
    var answer: String? = null
    var customerId: String? = null

    constructor() {}
    protected constructor(`in`: Parcel) {
        surveyId = `in`.readString()
        questinId = `in`.readString()
        questin = `in`.readString()
        questinType = `in`.readString()
        selectBaseValue = `in`.readString()
        answer = `in`.readString()
        customerId = `in`.readString()

    }

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(surveyId)
        dest.writeString(questinId)
        dest.writeString(questin)
        dest.writeString(questinType)
        dest.writeString(selectBaseValue)
        dest.writeString(answer)
        dest.writeString(customerId)

    }

    companion object {
        val CREATOR: Parcelable.Creator<Question> = object : Parcelable.Creator<Question> {
            override fun createFromParcel(`in`: Parcel): Question {
                return Question(`in`)
            }

            override fun newArray(size: Int): Array<Question?> {
                return arrayOfNulls<Question>(size)
            }
        }
    }
}