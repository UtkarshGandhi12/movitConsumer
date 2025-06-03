package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class CustomerGrowthData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("month_name")
        var month_name: String,
        @SerializedName("customer_count")
        var customer_count: String

    )
}