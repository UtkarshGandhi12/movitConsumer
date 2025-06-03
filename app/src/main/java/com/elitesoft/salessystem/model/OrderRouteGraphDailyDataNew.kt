package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class OrderRouteGraphDailyDataNew(
    @SerializedName("hour")
    val `hour`: List<Hour>,
    @SerializedName("Final_Total")
    val `weeklydata`: List<WeeklyData>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Hour(
        @SerializedName("hour")
        var hour: String,
        @SerializedName("footer_total")
        var footer_total: String
    )

    data class WeeklyData(
        @SerializedName("footer_total")
        var total: String,
        @SerializedName("total_vat")
        var total_vat: String,
        @SerializedName("total_discount")
        var total_discount: String,
        @SerializedName("net_total_amount")
        var net_total_amount: String

    )

}