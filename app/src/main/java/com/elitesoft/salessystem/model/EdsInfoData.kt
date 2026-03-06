package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class EdsInfoData(
    @SerializedName("data")
    val `data`: List<Data>,
    @SerializedName("status")
    val status: String
) {
    data class Data(
        @SerializedName("Customer_id")
        var Customer_id: Int,
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("EDS_code")
        var EDS_code: String,
        @SerializedName("contact_no")
        var contact_no: String,
        @SerializedName("customer_name")
        var customer_name: String
    )
}