package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class DeliveryData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: Int,
        @SerializedName("route_delivery_number")
        var route_delivery_number: String,
        @SerializedName("customer_id")
        var customer_id: String,
        @SerializedName("order_date")
        var order_date: String,
        @SerializedName("total_gross")
        var total_gross: String,
        @SerializedName("total_vat")
        var total_vat: String,
        @SerializedName("net_total_amount")
        var net_total_amount: String,
        @SerializedName("total_order_value")
        var total_order_value: String,
        @SerializedName("load_status")
        var load_status: String,
        @SerializedName("FDN_number")
        var fdnNo: String,
        @SerializedName("ura_qrCode")
        var fdnQR: String,
        @SerializedName("invoice_code")
        var invoice_no: String,
        @SerializedName("invoice_date")
        var invoice_date: String,
        @SerializedName("customer_code")
        var customer_code: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("customer_contact")
        var customer_phone: String,
        @SerializedName("customer_address")
        var customer_address: String,
        @SerializedName("city_name")
        var customer_city: String,
        @SerializedName("country_name")
        var customer_country: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_id")
        var route_id: String,
        @SerializedName("subregion_id")
        var subregion_id: String,
        @SerializedName("region_id")
        var region_id: String,
        @SerializedName("material")
        var material: List<Material>,
        @SerializedName("status")
        var status: String,
    ) {
        data class Material(
            @SerializedName("material_id")
            var material_id: Int,
            @SerializedName("uom_id")
            var uom_id: String,
            @SerializedName("quantity")
            var quantity: String,
            @SerializedName("total")
            var total: String,
            @SerializedName("unite_price")
            var unite_price: String,
            @SerializedName("gross_total")
            var gross_total: String,
            @SerializedName("net_amount")
            var net_amount: String,
            @SerializedName("vat")
            var vat: String
        )
    }
}