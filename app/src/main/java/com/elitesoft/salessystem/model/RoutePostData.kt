package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RoutePostData(
    @SerializedName("Result")
    val `data`: RouteData,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class RouteData(
        @SerializedName("id")
        var id: Int,
        @SerializedName("company_id")
        var company_id: Int,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("route_description")
        var route_description: String,
        @SerializedName("sales_area_id")
        var sales_area_id: Int,
        @SerializedName("distibutor_id")
        var distibutor_id: Int,
        @SerializedName("warehouse_id")
        var warehouse_id: Int,
        @SerializedName("region_id")
        var region_id: Int,
        @SerializedName("sub_region_id")
        var sub_region_id: Int,
        @SerializedName("vehicle_id")
        var vehicle_id: Int,
        @SerializedName("sales_exicutive")
        var sales_exicutive: Int,
        @SerializedName("status")
        var status: String

    )
}