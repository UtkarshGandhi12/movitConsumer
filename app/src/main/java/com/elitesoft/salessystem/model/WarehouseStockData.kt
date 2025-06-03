package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class WarehouseStockData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("material_code")
        var material_code: String,
        @SerializedName("material_name")
        var material_name: String,
        @SerializedName("available_qty_in_ctn")
        var available_qty_in_ctn: String,
        @SerializedName("uom")
        var uom: String

    )
}