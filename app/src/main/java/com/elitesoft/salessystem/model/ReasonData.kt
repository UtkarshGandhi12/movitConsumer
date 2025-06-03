package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ReasonData(
    @SerializedName("Data")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("Status")
    val status: String
) {
    data class Data(
        @SerializedName("id")
        var reasonId: Int,
        @SerializedName("reasion_type")
        var reason: String,
        @SerializedName("return_type")
        var returnTypeId: String,
        @SerializedName("return_type_name")
        var returnType: String
    )
}