package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ComplaintData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("id")
        var routeId: Int,
        @SerializedName("complaint_no")
        var complaint_no: String,
        @SerializedName("customer_id")
        var customer_id: String,
        @SerializedName("complaint_image")
        var complaint_image: String,
        @SerializedName("about")
        var about: String,
        @SerializedName("complain")
        var complain: String,
        @SerializedName("brand")
        var brand: String,
        @SerializedName("item_id")
        var item: String,
        @SerializedName("status")
        var status: String,
        @SerializedName("responsed_name")
        var responded_name: String,
        @SerializedName("responsed_message")
        var responsed_message: String,
        @SerializedName("responsed_date")
        var responsed_date: String,
        @SerializedName("complaint_type_id")
        var complaint_type_id: Int,
        @SerializedName("complaint_type_code")
        var complaint_type_code: String,
        @SerializedName("complaint_type_name")
        var complaint_type_name: String,
        @SerializedName("brand_name")
        var brand_name: String,
        @SerializedName("material_name")
        var material_name: String

    )
}