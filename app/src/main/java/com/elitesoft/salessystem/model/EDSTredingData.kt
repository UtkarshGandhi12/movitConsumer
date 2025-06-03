package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class EDSTredingData(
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
        @SerializedName("trading_name")
        var trading_name: String,
        @SerializedName("trading_center_code")
        var trading_center_code: String,
        @SerializedName("route_id")
        var route_id: Int
    )
}