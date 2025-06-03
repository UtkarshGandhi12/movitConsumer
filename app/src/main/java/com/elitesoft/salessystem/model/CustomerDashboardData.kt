package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class CustomerDashboardData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("active_customer")
        var active_customer: String,
        @SerializedName("inactive_customer")
        var inactive_customer: String,
        @SerializedName("total_customer")
        var total_customer: String,

        @SerializedName("new_customer")
        var new_customer: String,

        @SerializedName("retention_no")
        var retention_no: String,

        @SerializedName("retention_rate")
        var retention_rate: String

    )
}