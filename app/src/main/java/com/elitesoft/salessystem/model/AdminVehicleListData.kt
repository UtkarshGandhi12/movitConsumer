package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class AdminVehicleListData(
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
        @SerializedName("vehicle_code")
        var vehicle_code: String,
        @SerializedName("vehicle_number")
        var vehicle_number: String,
        @SerializedName("vehicle_owner")
        var vehicle_owner: String,
        @SerializedName("vehicle_chechis_number")
        var vehicle_chechis_number: String,
        @SerializedName("vehicle_type_code")
        var vehicle_type_code: String,
        @SerializedName("vehicle_type_name")
        var vehicle_type_name: String,
        @SerializedName("status")
        var status: String,
        @SerializedName("warehouse_name")
        var warehouse_name: String


    )
}