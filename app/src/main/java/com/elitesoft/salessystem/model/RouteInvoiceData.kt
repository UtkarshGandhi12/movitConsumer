package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteInvoiceData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("Total_Count")
    var total_count: Int,
    @SerializedName("total_amount")
    var total_amount: String,
    @SerializedName("page")
    var page: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("invoice_number")
        var invoice_number: String,
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("invoice_date")
        var invoice_date: String,

        @SerializedName("total_invoice_value")
        var total_invoice_value: String,
        @SerializedName("total_gross")
        var total_gross: String,
        @SerializedName("total_vat")
        var total_vat: String,
        @SerializedName("total_discount")
        var total_discount: String,
        @SerializedName("net_total_amount")
        var net_total_amount: String


    )
}