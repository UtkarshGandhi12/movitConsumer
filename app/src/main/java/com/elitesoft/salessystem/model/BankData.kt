package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class BankData(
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
        @SerializedName("bank_code")
        var bank_code: String,
        @SerializedName("bank_name")
        var bank_name: String,
        @SerializedName("bank_account_number")
        var bank_account_number: String,
        @SerializedName("branch")
        var branch: String,
        @SerializedName("address")
        var address: String
      /*  @SerializedName("bank_account_number")
        var bank_account_number: String,
        @SerializedName("branch")
        var branch: String,
        @SerializedName("address")
        var address: String,
        @SerializedName("city_id")
        var city_id: Int,
        @SerializedName("city_code")
        var city_code: String,
        @SerializedName("city_name")
        var city_name: String*/
    )

}