package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ComplaintTypeData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("complaint_type_id")
        var complaint_type_id: Int,
        @SerializedName("complaint_type_code")
        var complaint_type_code: String,
        @SerializedName("complaint_type_name")
        var complaint_type_name: String
    )
}