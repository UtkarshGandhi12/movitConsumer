package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ShopCloseReasonData(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("data")
    val data: List<Data>
) {
    data class Data(
        @SerializedName("id")
        val id: Int,

        @SerializedName("reson_code")
        val resonCode: String,

        @SerializedName("reson_name")
        val resonName: String,

        @SerializedName("status")
        val status: String
    )

}