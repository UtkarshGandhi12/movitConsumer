package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class DistributionItemData(
    @SerializedName("product_details")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("header")
        var header: DistributionHeader,
        @SerializedName("details")
        var itemDetail: List<ModelStock>
    ){
        data class DistributionHeader(
            @SerializedName("id")
            var id: Int,
            @SerializedName("customer_id")
            var customer_id: Int,
            @SerializedName("shelf_display")
            var shelf_display: String,
            @SerializedName("brand_id")
            var brand_id: Int,
            @SerializedName("customer_code")
            var customer_code: String,
        )

        data class ModelStock(
            @SerializedName("header_id")
            var header_id: Int,
            @SerializedName("material_id")
            var material_id: String,
            @SerializedName("material_code")
            var material_code: String,
            @SerializedName("material_name")
            var material_name: String,
            @SerializedName("uom")
            var uom: String,
            @SerializedName("qty")
            var qty: Int,
            @SerializedName("capacity")
            var capacity: Int,
            @SerializedName("no_of_phashing")
            var no_of_phashing: Int
        )
    }


}