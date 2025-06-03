package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class OutstandingData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("customer_id")
        var customer_id: String,
        @SerializedName("total_amount_outsatnding")
        var total_pending_amt: String,
        @SerializedName("get_outstanding_customer_wise")
        var invoiceList: List<CustomerOutstanding>
    ) {
        data class CustomerOutstanding(
            @SerializedName("outstanding_id")
            var outstanding_id: Int,
            @SerializedName("customer_id")
            var customer_id: String,
            @SerializedName("invoice_id")
            var invoice_id: String,
            @SerializedName("invoice_number")
            var invoice_number: String,
            @SerializedName("invoice_date")
            var invoice_date: String,
            @SerializedName("remaining_outstanding")
            var remaining_outstanding: String,
            @SerializedName("total_paid_amount")
            var total_paid_amount: String,
            @SerializedName("total_outstanding")
            var total_outstanding: String
        )
    }
}