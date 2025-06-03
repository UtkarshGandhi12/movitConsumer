package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class AdminDiscountData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("discount_code")
        var discount_code: String,
        @SerializedName("discount_name")
        var discount_name: String,
        @SerializedName("from_date")
        var from_date: String,
        @SerializedName("to_date")
        var to_date: String,
        @SerializedName("status")
        var status: String,
        @SerializedName("discount_on")
        var discount_on: String

    )
}