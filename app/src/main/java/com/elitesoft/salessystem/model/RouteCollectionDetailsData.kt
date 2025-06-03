package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteCollectionDetailsData(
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
        @SerializedName("header_id")
        var header_id: String,
        @SerializedName("invoice_no")
        var invoice_no: String,
        @SerializedName("outstanding_amt")
        var outstanding_amt: String,
        @SerializedName("paid_amt")
        var paid_amt: String,
        @SerializedName("total_outstanding")
        var total_outstanding: Int


    )
}