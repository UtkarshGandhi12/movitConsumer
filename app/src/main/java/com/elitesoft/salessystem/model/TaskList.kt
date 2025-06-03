package com.elitesoft.salessystem.model

import android.os.Build
import android.os.Parcel
import android.os.Parcelable
import androidx.annotation.RequiresApi

open class TaskList : Parcelable {
    var uniuqeid:String?=null
    var task_id:String?=null
    var task_code: String? = null
    var assign_task_name: String? = null
    var assign_task_description: String? = null
    var task_date: String? = null
    var status: String? = null
    var created_at: String? = null
    var task_id_post: String? = null
    var isSelected = false

    constructor() {}
    protected constructor(`in`: Parcel) {
        uniuqeid = `in`.readString()
        task_id = `in`.readString()
        task_code = `in`.readString()
        assign_task_name = `in`.readString()
        assign_task_description = `in`.readString()
        task_date = `in`.readString()
        status = `in`.readString()
        created_at = `in`.readString()
        task_id_post=`in`.readString()


    }

    override fun describeContents(): Int {
        return 0
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeString(uniuqeid)
        dest.writeString(task_id)
        dest.writeString(task_code)
        dest.writeString(assign_task_name)
        dest.writeString(assign_task_description)
        dest.writeString(task_date)
        dest.writeString(status)
        dest.writeString(created_at)
        dest.writeBoolean(isSelected)
        dest.writeString(task_id_post)

    }

    companion object {
        val CREATOR: Parcelable.Creator<TaskList> = object : Parcelable.Creator<TaskList> {
            override fun createFromParcel(`in`: Parcel): TaskList {
                return TaskList(`in`)
            }

            override fun newArray(size: Int): Array<TaskList?> {
                return arrayOfNulls<TaskList>(size)
            }
        }
    }
}