package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class CheckVersionData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("company_id")
        var company_id: Int,
        @SerializedName("company_code")
        var company_code: String,
        @SerializedName("company_name")
        var company_name: String,
        @SerializedName("current_app_version")
        var current_app_version: String


    )
}