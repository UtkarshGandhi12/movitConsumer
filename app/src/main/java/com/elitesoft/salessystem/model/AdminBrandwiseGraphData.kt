package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class AdminBrandwiseGraphData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("brand_code")
        var brand_code: String,
        @SerializedName("brand_name")
        var brand_name: String,
        @SerializedName("total_sale")
        var total_sale: String

    )
}