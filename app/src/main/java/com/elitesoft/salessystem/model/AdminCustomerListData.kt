package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class AdminCustomerListData(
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
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("customer_category_code")
        var customer_category_code: String,
        @SerializedName("customer_category_name")
        var customer_category_name: String,
        @SerializedName("customer_type_name")
        var customer_type_name: String,
        @SerializedName("customer_type_code")
        var customer_type_code: String,
        @SerializedName("status")
        var status: String,
        @SerializedName("owner_name")
        var owner_name: String,

        @SerializedName("tin_no")
        var tin_no: String,
        @SerializedName("email")
        var email: String,
        @SerializedName("contact_no")
        var contact_no: String,
        @SerializedName("erp_customer")
        var erp_customer: String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("region_code")
        var region_code: String,
        @SerializedName("region_name")
        var region_name: String,
        @SerializedName("sub_region_code")
        var sub_region_code: String,
        @SerializedName("sub_region_name")
        var sub_region_name: String,
        @SerializedName("trading_center_code")
        var trading_center_code: String,
        @SerializedName("trading_name")
        var trading_name: String,
        @SerializedName("gl_code")
        var gl_code: String,
        @SerializedName("gl_name")
        var gl_name: String,
        @SerializedName("address")
        var address: String,
        @SerializedName("country_code")
        var country_code: String,
        @SerializedName("country_name")
        var country_name: String,
        @SerializedName("city_code")
        var city_code: String,
        @SerializedName("city_name")
        var city_name: String,
        @SerializedName("latitude")
        var latitude: String,
        @SerializedName("longitude")
        var longitude: String,
        @SerializedName("thresold_frequency")
        var thresold_frequency: String,

        @SerializedName("payment_code")
        var payment_code: String,
        @SerializedName("payment_term")
        var payment_term: String,
        @SerializedName("credit_limit")
        var credit_limit: String,
        @SerializedName("credit_days")
        var credit_days: String,
        @SerializedName("credit_balance")
        var credit_balance:String

    )
}