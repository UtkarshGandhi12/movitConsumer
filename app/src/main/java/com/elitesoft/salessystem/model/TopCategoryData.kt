package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class TopCategoryData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("material_group_code")
        var category_code: String,
        @SerializedName("material_group_name")
        var category_name: String,
        @SerializedName("current_month_sale")
        var current_month_sale: String

    )
}