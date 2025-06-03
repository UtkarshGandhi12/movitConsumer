package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class CategoryData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: String
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("customer_category_name")
        var customer_category_name: String
    )
}