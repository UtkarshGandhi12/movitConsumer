package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ProductivityWeeklyData(
    @SerializedName("Result")
    var `data`: WeeklyData,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class WeeklyData(
        @SerializedName("route_productivity_rate")
        var success_rate: String,
        @SerializedName("route_success_rate")
        var productivity_rate: String

    )
}