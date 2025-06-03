package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class AdminMaterialwiseGraphData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("material_group_code")
        var material_group_code: String,
        @SerializedName("material_group_name")
        var material_group_name: String,
        @SerializedName("total_sale")
        var total_sale: String

    )
}