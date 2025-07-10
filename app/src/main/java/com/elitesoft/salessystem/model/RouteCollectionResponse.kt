package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteCollectionResponse(
    @SerializedName("Result")
    val data: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("id")
        val id: Int,
        @SerializedName("collection_number")
        val collectionNumber: String,
        @SerializedName("warehouse_id")
        val warehouseId: String,
        @SerializedName("warehouse_code")
        val warehouseCode: String,
        @SerializedName("warehouse_name")
        val warehouseName: String,
        @SerializedName("customer_id")
        val customerId: String,
        @SerializedName("customer_code")
        val customerCode: String,
        @SerializedName("customer_name")
        val customerName: String,
        @SerializedName("route_id")
        val routeId: String,
        @SerializedName("route_code")
        val routeCode: String,
        @SerializedName("route_name")
        val routeName: String,
        @SerializedName("trading_center_id")
        val tradingCenterId: String,
        @SerializedName("trading_center_code")
        val tradingCenterCode: String,
        @SerializedName("trading_name")
        val tradingName: String,
        @SerializedName("collection_type")
        val collectionType: String,
        @SerializedName("cheque_number")
        val chequeNumber: String?,
        @SerializedName("bank_name")
        val bankName: String?,
        @SerializedName("account_number")
        val accountNumber: String?,
        @SerializedName("branch_name")
        val branchName: String?,
        @SerializedName("created_by")
        val createdBy: String?,
        @SerializedName("collection_date")
        val collectionDate: String,
        @SerializedName("details")
        val details: List<Detail>
    )

    data class Detail(
        @SerializedName("header_id")
        val headerId: String,
        @SerializedName("invoice_no")
        val invoiceNo: String,
        @SerializedName("invoice_id")
        val invoiceId: String,
        @SerializedName("outstanding_amt")
        val outstandingAmt: String,
        @SerializedName("paid_amt")
        val paidAmt: String,
        @SerializedName("total_outstanding")
        val totalOutstanding: String
    )
}
