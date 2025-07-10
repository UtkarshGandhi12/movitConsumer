package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class CollectionReportDetailData(
    @SerializedName("collection_number")
    val collectionNumber: String,

    @SerializedName("total_paid_amount")
    val totalPaidAmount: String,

    @SerializedName("details")
    val details: List<Data>
) {
    data class Data(
        @SerializedName("id")
        val id: Int,

        @SerializedName("invoice_no")
        val invoiceNo: String,

        @SerializedName("header_id")
        val headerId: String,

        @SerializedName("invoice_id")
        val invoiceId: String,

        @SerializedName("invoice_date")
        val invoiceDate: String,

        @SerializedName("outstanding_amt")
        val outstandingAmt: String,

        @SerializedName("paid_amt")
        val paidAmt: String,

        @SerializedName("total_outstanding")
        val totalOutstanding: Int,

        @SerializedName("created_user")
        val createdUser: String,

        @SerializedName("updated_user")
        val updatedUser: String,

        @SerializedName("created_at")
        val createdAt: String,

        @SerializedName("updated_at")
        val updatedAt: String?
    )
}