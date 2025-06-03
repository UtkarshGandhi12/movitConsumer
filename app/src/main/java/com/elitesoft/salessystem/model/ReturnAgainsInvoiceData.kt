package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ReturnAgainsInvoiceData(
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
        @SerializedName("invoice_number")
        var invoice_number: String,
        @SerializedName("customer_name")
        var customer_name: String,
        @SerializedName("invoice_date")
        var invoice_date: String,
        @SerializedName("total_vat")
        var total_vat: String,
        @SerializedName("net_total_amount")
        var net_total_amount: String,
        @SerializedName("total_discount")
        var total_discount: String,
        @SerializedName("total_gross")
        var total_gross: String,
        @SerializedName("total_invoice_value")
        var total_invoice_value: String,
        @SerializedName("footer_total")
        var footer_total: String,
        @SerializedName("ura_invoiceNo")
        var ura_invoiceNo: String,
        @SerializedName("ura_qrCode")
        var ura_qrCode: String,
        @SerializedName("Details")
        var item_Details: List<ItemDetails>,

        ){
        data class ItemDetails(
            @SerializedName("material_id")
            var material_id:Int,
            @SerializedName("material_code")
            var material_code: String,
            @SerializedName("material_name")
            var material_name: String,
            @SerializedName("uom_id")
            var uom_id: String,
            @SerializedName("uom_name")
            var uom_name: String,
            @SerializedName("quantity")
            var quantity: String,
            @SerializedName("total")
            var total: String,
            @SerializedName("gross_total")
            var gross_total: String,
            @SerializedName("unite_price")
            var unite_price: String,
            @SerializedName("net_amount")
            var net_amount: String,
            @SerializedName("vat")
            var vat: String,
            @SerializedName("discount")
            var discount: String
        )
    }

}

