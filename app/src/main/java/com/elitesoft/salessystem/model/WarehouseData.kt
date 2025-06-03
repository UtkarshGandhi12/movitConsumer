package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class WarehouseData(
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
       /* @SerializedName("warehouse_type")
        var warehouse_type: String,*/
        @SerializedName("warehouse_code")
        var warehouse_code: String,
        @SerializedName("warehouse_name")
        var warehouse_name: String
       /* @SerializedName("status")
        var status: String,
        @SerializedName("logo")
        var logo: String,
        @SerializedName("company_warehouse")
        var company_warehouse: String,
        @SerializedName("address")
        var address: String*/
    )
}