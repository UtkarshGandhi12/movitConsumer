package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class SubCategoryData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: String
) {
    data class Data(
        @SerializedName("sub_category_id")
        var sub_category_id: Int,
        @SerializedName("customer_sub_category_code")
        var customer_sub_category_code: String,
        @SerializedName("customer_sub_category_name")
        var customer_sub_category_name: String,
        @SerializedName("category_id")
        var category_id: Int,
        @SerializedName("customer_category_code")
        var customer_category_code: String,
        @SerializedName("customer_category_name")
        var customer_category_name: String,
        @SerializedName("status")
        var status: String
    )
}