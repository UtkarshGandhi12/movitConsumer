package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteListData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("company_id")
        var company_id: Int,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("region_id")
        var region_id: Int,
        @SerializedName("region_code")
        var region_code: String,
        @SerializedName("region_name")
        var region_name: String,
        @SerializedName("route_description")
        var route_description: String
    )
}