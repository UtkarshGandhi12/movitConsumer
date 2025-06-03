package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class OrderRouteGraphMonthData(
    @SerializedName("Route_Wise")
    val `data`: List<Data>,
    @SerializedName("month")
    val `month`: List<Month>,
    @SerializedName("Final_Total")
    val `weeklydata`: List<WeeklyData>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("route_id")
        var route_id: Int,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("Details")
        var totalSales_details: List<TotalSalesDetails>
    ){
        data class TotalSalesDetails(
            @SerializedName("footer_total")
            var total: String,
            @SerializedName("total_vat")
            var total_vat: String,
            @SerializedName("total_discount")
            var total_discount: String,
            @SerializedName("net_total_amount")
            var net_total_amount: String
        )
    }

    data class Month(
        @SerializedName("month_name")
        var month_name: String,
        @SerializedName("footer_total")
        var footer_total: Double
    )

    data class WeeklyData(
        @SerializedName("footer_total")
        var total: String,
        @SerializedName("total_vat")
        var total_vat: String,
        @SerializedName("total_discount")
        var total_discount: String,
        @SerializedName("net_total_amount")
        var net_total_amount: String

    )

}