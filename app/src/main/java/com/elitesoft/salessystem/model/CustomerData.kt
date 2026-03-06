package com.elitesoft.salessystem.model
import com.google.gson.annotations.SerializedName

data class CustomerData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("customer_id")
        var customerId: Int,
        @SerializedName("payment_term_id")
        var customerType: String,
        @SerializedName("customer_name")
        var customerName: String,
        @SerializedName("customer_code")
        var customerCode: String,
        @SerializedName("contact_no")
        var phone: String,
        @SerializedName("email")
        var email: String,
        @SerializedName("customer_category_id")
        var customer_category_id: String,
        @SerializedName("customer_category_name")
        var customer_category_name: String,
        @SerializedName("tin_no")
        var tin_no: String,
        @SerializedName("credit_days")
        var credit_days: String,
        @SerializedName("credit_limit")
        var credit_limit: String,
        @SerializedName("region_id")
        var region_id: String,
        @SerializedName("region_name")
        var region_name: String,
        @SerializedName("sub_region_id")
        var sub_region_id: String,
        @SerializedName("sub_region_name")
        var sub_region_name: String,
        @SerializedName("route_id")
        var route_id: String,
        @SerializedName("address")
        var address: String,
        @SerializedName("country_id")
        var country_id: String,
        @SerializedName("country_name")
        var country_name: String,
        @SerializedName("city_id")
        var city_id: String,
        @SerializedName("city_name")
        var city_name: String,
        @SerializedName("latitude")
        var latitude: String,
        @SerializedName("longitude")
        var longitude: String,
        @SerializedName("amount_outstanding")
        var amount_outstanding: String,
        @SerializedName("thresold_frequency")
        var thresold_frequency: String,
        @SerializedName("trading_center_id")
        var trading_center_id: String,
        @SerializedName("trading_name")
        var trading_name: String,
        @SerializedName("mark_for_post")
        var markForPost: String,
        @SerializedName("efris_category")
        var efris_category: String,
        @SerializedName("language_id")
        var language_id: String,
        @SerializedName("language_name")
        var language_name: String,
        @SerializedName("comments")
        var comments: String,
        @SerializedName("customer_business_type")
        var customer_business_type: String,
        @SerializedName("estimated_monthly_revenue")
        var estimated_monthly_revenue: String,
        @SerializedName("estimated_stock_holding_ugx")
        var estimated_stock_holding_ugx: String,
        @SerializedName("outlet_tag_no")
        var outlet_tag_no: String,
        @SerializedName("outlet_business_name")
        var outlet_business_name: String,
        @SerializedName("outlet_manager_con_no")
        var outlet_manager_con_no: String,
        @SerializedName("EDS_customer_from")
        var EDS_customer_from: String,
        @SerializedName("outlet_manager_name")
        var outlet_manager_name: String,
        @SerializedName("status")
        var cus_status:String,
        @SerializedName("discount_below_60k")
        var discount_below_60k:String,
        @SerializedName("discount_above_60k")
        var discount_above_60k:String,
        @SerializedName("customer_sub_category")
        var customer_sub_category:String
    )
}