package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: String
) {
    data class Data(
        @SerializedName("id")
        var routeId: Int,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name:String ,
        @SerializedName("warehouse_id")
        var warehouse_id:Int
    )
}