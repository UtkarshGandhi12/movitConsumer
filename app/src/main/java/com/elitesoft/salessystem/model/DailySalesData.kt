package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class DailySalesData(
    @SerializedName("Result")
    val `data`: Data,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("total_order")
        var total_order: String,
        @SerializedName("total_sale")
        var total_sale: String,
        @SerializedName("total_collection")
        var total_collection: String,
        @SerializedName("total_expense")
        var total_expense: String,
        @SerializedName("total_return")
        var total_return: String
    )
}