package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class AdminSalesmenListData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("Message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("salesman_code")
        var salesman_code: String,
        @SerializedName("salesman_name")
        var salesman_name: String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("vehicle_number")
        var vehicle_number: String,
        @SerializedName("salesman_type_name")
        var salesman_type_name: String,
        @SerializedName("status")
        var status: String,
        @SerializedName("contact_number")
        var contact_number: String,
        @SerializedName("salesman_type_code")
        var salesman_type_code: String,
        @SerializedName("warehouse_code")
        var warehouse_code: String,
        @SerializedName("warehouse_name")
        var warehouse_name: String,
        @SerializedName("customer_from")
        var customer_from: String,
        @SerializedName("invoice_from")
        var invoice_from: String,
        @SerializedName("order_from")
        var order_from: String,
        @SerializedName("delivery_from")
        var delivery_from: String,
        @SerializedName("collection_from")
        var collection_from: String,
        @SerializedName("return_order_from")
        var return_order_from: String,
        @SerializedName("exchange_from")
        var exchange_from: String,
        @SerializedName("load_from")
        var load_from: String,
        @SerializedName("expense_from")
        var expense_from: String,
        @SerializedName("unload_from")
        var unload_from: String,
        @SerializedName("security_code")
        var security_code: String


    )
}