package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class PaymentTermData(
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
        @SerializedName("payment_term")
        var payment_term: String,
        @SerializedName("payment_code")
        var payment_code: String
    )
}