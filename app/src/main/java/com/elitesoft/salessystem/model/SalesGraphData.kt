package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class SalesGraphData(
    @SerializedName("Final_sale_Total")
    val `data`: List<Data>,
    @SerializedName("day")
    val `day`: List<Day>,
    @SerializedName("sale_total")
    val `sale_total`: List<SaleTotal>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("total")
        var total: String,
        @SerializedName("total_vat")
        var total_vat: String,
        @SerializedName("total_discount")
        var total_discount: String,
        @SerializedName("net_total_amount")
        var net_total_amount: String,
        @SerializedName("sales_target")
        var sales_target: Int,
    )

    data class Day(
        @SerializedName("days")
        var days: String,
        @SerializedName("footer_total")
        var footer_total: Double

    )

    data class SaleTotal(
       /* @SerializedName("total")
        var total: String,
        @SerializedName("total_vat")
        var total_vat: String,
        @SerializedName("total_discount")
        var total_discount: String,
        @SerializedName("net_total_amount")
        var net_total_amount: String,
        @SerializedName("sales_target")
        var sales_target: Int,*/
       @SerializedName("route_id")
       var route_id: Int,
       @SerializedName("route_code")
       var route_code: String,
       @SerializedName("route_name")
       var route_name: String,
       @SerializedName("Details")
       var totalSales_details: List<TotalSalesDetails>

    ){
        data class TotalSalesDetails(
            @SerializedName("total")
            var total: String,
            @SerializedName("total_vat")
            var total_vat: String,
            @SerializedName("total_discount")
            var total_discount: String,
            @SerializedName("net_total_amount")
            var net_total_amount: String,
            @SerializedName("sales_target")
            var sales_target: Int
        )
    }

}