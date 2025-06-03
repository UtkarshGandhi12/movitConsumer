package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class TripExpensesData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("expense_code")
        var expense_code: String,
        @SerializedName("expense_date")
        var expense_date: String,
        @SerializedName("expense_amount")
        var expense_amount: String,
        @SerializedName("expense_type_code")
        var expense_type_code: String,
        @SerializedName("expense_type_name")
        var expense_type_name: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("warehouse_code")
        var warehouse_code: String,
        @SerializedName("warehouse_name")
        var warehouse_name: String,
        @SerializedName("salesman_names")
        var salesman_name: String


    )
}