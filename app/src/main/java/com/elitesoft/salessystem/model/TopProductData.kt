package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class TopProductData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("material_name")
        var material_name: String,
        @SerializedName("material_code")
        var material_code: String,
        @SerializedName("current_month_stock_out")
        var current_month_stock_out: String,
        @SerializedName("previous_month_stock_out")
        var previous_month_stock_out: String

    )
}