package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class OtpValidateResponse(
    @SerializedName("result")
    val result: List<Any>,

    @SerializedName("api_status")
    val apiStatus: Int,

    @SerializedName("message")
    val message: String
)
