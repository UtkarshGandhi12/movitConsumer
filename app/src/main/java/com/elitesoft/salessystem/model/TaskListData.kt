package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class TaskListData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: String,
        @SerializedName("assign_task_code")
        var assign_task_code: String,
        @SerializedName("valied_from")
        var valied_from: String,
        @SerializedName("valied_to")
        var valied_to: String,

        @SerializedName("created_at")
        var created_at: String,

        @SerializedName("salesman_name")
        var salesman_name: String,

        @SerializedName("salesman_code")
        var salesman_code: String,

        @SerializedName("task_details")
        var task_details: List<TaskDetails>
    ) {
        data class TaskDetails(
            @SerializedName("task_id")
            var task_id: Int,
            @SerializedName("task_code")
            var task_code: String,
            @SerializedName("assign_task_name")
            var assign_task_name: String,
            @SerializedName("assign_task_description")
            var assign_task_description: String,
            @SerializedName("status")
            var status: String,
            @SerializedName("created_at")
            var created_at: String
        )
    }
}