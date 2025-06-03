package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ActiveCustomerGrowthData(
    @SerializedName("Customer_List")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("contact_no")
        var contact_no: String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("first_invoice_date")
        var first_invoice_date: String

    )
}