package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class PaymentCollectionData(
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
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("trading_name")
        var trading_name: String,
        @SerializedName("trading_center_code")
        var trading_center_code: String,
        @SerializedName("amount_outsatnding")
        var amount_outsatnding: String

    )
}