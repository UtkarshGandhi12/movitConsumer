package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class DeliveryStockData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("qty")
        var qty: String,
        @SerializedName("item_id")
        var item_id: String,
        @SerializedName("uom_id")
        var uom_id: String,
        @SerializedName("unit_notation")
        var unit_notation: String,
        @SerializedName("material_code")
        var material_code: String,
        @SerializedName("material_name")
        var material_name: String,
        @SerializedName("brand_id")
        var brand_id: String,
        @SerializedName("brand_code")
        var brand_code: String,
        @SerializedName("brand_name")
        var brand_name: String

    )
}