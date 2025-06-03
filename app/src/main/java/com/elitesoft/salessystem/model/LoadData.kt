package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class LoadData(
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
        @SerializedName("load_date")
        var load_date: String,
        @SerializedName("load_number")
        var load_number: String,
        @SerializedName("total_load_value")
        var total: String,
        @SerializedName("status")
        var status: String,
        @SerializedName("material")
        var item: List<Item>
    ) {
        data class Item(
            @SerializedName("material_id")
            var material_id: Int,
            @SerializedName("uom_id")
            var uom_id: String,
            @SerializedName("uom_name")
            var uom_name: String,
            @SerializedName("quantity")
            var quantity: String,
            @SerializedName("price")
            var price: String,
            @SerializedName("total")
            var total: String
        )
    }
}