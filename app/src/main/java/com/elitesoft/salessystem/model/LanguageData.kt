package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class LanguageData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: String
) {
    data class Data(
        @SerializedName("language_id")
        var id: Int,
        @SerializedName("language_name")
        var language_name: String
    )
}