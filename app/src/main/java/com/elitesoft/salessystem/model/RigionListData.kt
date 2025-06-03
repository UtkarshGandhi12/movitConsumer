package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class RigionListData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("company_id")
        var company_id: Int,
        @SerializedName("region_name")
        var region_name: String,
        @SerializedName("region_code")
        var region_code: String
    )
}