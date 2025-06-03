package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class AdminPricingPlanData(
    @SerializedName("Result")
    var `data`: List<Data>,
    @SerializedName("message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("plan_name")
        var plan_name: String,
        @SerializedName("price_applied_on")
        var price_applied_on: String,
        @SerializedName("valid_to")
        var valid_to: String,
        @SerializedName("valid_from")
        var valid_from: String,
        @SerializedName("status")
        var status: String,
        @SerializedName("material")
        var material_details: List<MaterialDetails>


    ){
        data class MaterialDetails(
            @SerializedName("material_id")
            var material_id: Int,
            @SerializedName("material_name")
            var material_name: String,
            @SerializedName("material_code")
            var material_code: String,
            @SerializedName("new_price")
            var new_price: String,
            @SerializedName("current_price")
            var current_price: String,
            @SerializedName("uom_name")
            var uom_name: String
        )
    }
}