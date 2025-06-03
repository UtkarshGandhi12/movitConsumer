package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class BankingReportData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("deposit_bank_name")
        var deposit_bank_name: String,
        @SerializedName("deposit_code")
        var deposit_code: String,
        @SerializedName("deposit_date")
        var deposit_date: String,
        @SerializedName("deposit_amount")
        var deposit_amount: String,
        @SerializedName("status")
        var status: String
    )
}