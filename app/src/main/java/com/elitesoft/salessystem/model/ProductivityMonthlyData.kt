package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ProductivityMonthlyData(
    @SerializedName("Result")
    var `data`: MonthlyData,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class MonthlyData(
        @SerializedName("month_name")
        var month_name: String,
        @SerializedName("success_rate")
        var success_rate: String,
        @SerializedName("productivity_rate")
        var productivity_rate: String,
        @SerializedName("route_incompletion")
        var route_incompletion: String,
        @SerializedName("closed_rate")
        var closed_rate: String

    )
}