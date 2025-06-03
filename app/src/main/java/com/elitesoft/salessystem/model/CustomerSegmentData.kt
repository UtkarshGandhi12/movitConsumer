package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class CustomerSegmentData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("total_customer")
        var total_customer: Int,
        @SerializedName("customer_category_name")
        var customer_category_name: String,
        @SerializedName("customer_category_code")
        var customer_category_code: String

    )
}