package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteCollectionData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("Total_Count")
    var total_count: Int,
    @SerializedName("page")
    var page: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("collection_number")
        var collection_number: String,
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("collection_date")
        var collection_date: String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String


    )
}