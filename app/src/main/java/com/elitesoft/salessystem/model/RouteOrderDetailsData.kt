package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteOrderDetailsData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("header_id")
        var header_id: Int,
        @SerializedName("material_name")
        var material_name: String,
        @SerializedName("material_code")
        var material_code: String,
        @SerializedName("uom_name")
        var uom_name: String,
        @SerializedName("quantity")
        var quantity: Int,
        @SerializedName("unite_price")
        var unite_price: String,
        @SerializedName("total")
        var total: String


    )
}