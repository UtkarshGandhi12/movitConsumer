package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ProductPlanWeeklyData(
    @SerializedName("Result")
    var `data`: WeeklyPlanData,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class WeeklyPlanData(
        @SerializedName("planned_visit")
        var planned_visit: Int,
        @SerializedName("pending_visit")
        var pending_visit: Int,
        @SerializedName("outlet_closed")
        var outlet_closed: Int,
        @SerializedName("outlet_sold")
        var outlet_sold: Int,
        @SerializedName("planned_outlet")
        var planned_outlet: Int


    )
}