package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class TaskListDateWiseData(
    @SerializedName("Result")
    val `data`: Data,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("today")
        var todayData: List<TodayData>,
        @SerializedName("tomorrow")
        var tomorrow: List<TomorrowData>,
        @SerializedName("upcomming")
        var upcomming: List<UpcommingData>
    ) {
        data class TodayData(
            @SerializedName("id")
            var id: Int,
            @SerializedName("assign_task_code")
            var assign_task_code: String,
            @SerializedName("valied_from")
            var valied_from: String,
            @SerializedName("valied_to")
            var valied_to: String,
            @SerializedName("header_id")
            var header_id: String,
            @SerializedName("merchandiser_id")
            var merchandiser_id: String,
            @SerializedName("task_name")
            var task_name: String,
            @SerializedName("merchandiser_name")
            var merchandiser_name: String,
            var str_date:String="Today"
        )


    }

    data class TomorrowData(
        @SerializedName("id")
        var id: Int,
        @SerializedName("assign_task_code")
        var assign_task_code: String,
        @SerializedName("valied_from")
        var valied_from: String,
        @SerializedName("valied_to")
        var valied_to: String,
        @SerializedName("header_id")
        var header_id: String,
        @SerializedName("merchandiser_id")
        var merchandiser_id: String,
        @SerializedName("task_name")
        var task_name: String,
        @SerializedName("merchandiser_name")
        var merchandiser_name: String,
        var str_date:String="Tomorrow"
    )

    data class UpcommingData(
        @SerializedName("id")
        var id: Int,
        @SerializedName("assign_task_code")
        var assign_task_code: String,
        @SerializedName("valied_from")
        var valied_from: String,
        @SerializedName("valied_to")
        var valied_to: String,
        @SerializedName("header_id")
        var header_id: String,
        @SerializedName("merchandiser_id")
        var merchandiser_id: String,
        @SerializedName("task_name")
        var task_name: String,
        @SerializedName("merchandiser_name")
        var merchandiser_name: String,
        var str_date:String="Upcomming"
    )


}