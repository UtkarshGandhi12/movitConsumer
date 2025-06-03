package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RouteExpensesData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("Total_Count")
    var total_count: Int,
    @SerializedName("Total_expense")
    var total_expense:String,
    @SerializedName("page")
    var page: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("expense_no")
        var expense_no: String,
        @SerializedName("expense_type")
        var expense_type: String,
        @SerializedName("expense_amount")
        var expense_amount: String,
        @SerializedName("comment")
        var comment: String,
        @SerializedName("expense_date")
        var expense_date:String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("warehouse_code")
        var warehouse_code: String,
        @SerializedName("warehouse_name")
        var warehouse_name: String,
        @SerializedName("salesman_name")
        var salesman_name: String,
        @SerializedName("salesman_code")
        var salesman_code: String


    )
}