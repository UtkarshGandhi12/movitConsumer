package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class DistributionData(
    @SerializedName("details")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("shelf_id")
        var shelf_id: Int,
        @SerializedName("name")
        var shelf_name: String,
        @SerializedName("customer_id")
        var customer_id: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("brand_id")
        var brand_id: String,
    )
}