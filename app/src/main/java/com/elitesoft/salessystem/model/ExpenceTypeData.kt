package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ExpenceTypeData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: String
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("expense_code")
        var expense_code: String,
        @SerializedName("expense_name")
        var expense_name: String,
        @SerializedName("expense_category_code")
        var expense_category_code: String,
        @SerializedName("expense_category")
        var expense_category: String
    )
}