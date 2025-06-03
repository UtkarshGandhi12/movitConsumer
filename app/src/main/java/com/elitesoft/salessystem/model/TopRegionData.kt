package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class TopRegionData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("region_name")
        var region_name: String,
        @SerializedName("current_month_sale")
        var current_month_sale: String,
        @SerializedName("previous_month_sale")
        var previous_month_sale: String

    )
}