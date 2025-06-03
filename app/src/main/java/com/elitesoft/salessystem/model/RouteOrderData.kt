package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteOrderData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("Total_Count")
    var total_count: Int,
    @SerializedName("Total_amount")
    var total_amount: String,
    @SerializedName("page")
    var page: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("order_number")
        var order_number: String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("salesman_code")
        var salesman_code: String,
        @SerializedName("salesman_name")
        var salesman_name: String,
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("order_date")
        var order_date: String,
        @SerializedName("route_delivery_date")
        var route_delivery_date: String,
        @SerializedName("warehouse_code")
        var warehouse_code: String,
        @SerializedName("warehouse_name")
        var warehouse_name: String,
        @SerializedName("trading_center_code")
        var trading_center_code: String,
        @SerializedName("trading_name")
        var trading_name: String,
        @SerializedName("total_order_value")
        var total_order_value: String,
        @SerializedName("total_gross")
        var total_gross: String,
        @SerializedName("total_vat")
        var total_vat: String,
        @SerializedName("total_discount")
        var total_discount: String,
        @SerializedName("net_total_amount")
        var net_total_amount: String,
        @SerializedName("status")
        var status: String


    )
}