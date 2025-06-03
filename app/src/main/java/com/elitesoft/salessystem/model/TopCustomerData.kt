package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class TopCustomerData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("region_code")
        var region_code: String,
        @SerializedName("region_name")
        var region_name: String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("current_month_sale")
        var current_month_sale: String,
        @SerializedName("previous_month_sale")
        var previous_month_sale: String


    )
}