package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class TopRouteData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("current_month_sale")
        var current_month_sale: String,
        @SerializedName("previous_month_sale")
        var previous_month_sale: String

    )
}