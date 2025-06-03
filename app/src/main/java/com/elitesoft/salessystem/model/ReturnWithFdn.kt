package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ReturnWithFdn(
    @SerializedName("header")
    val header: Header,
    @SerializedName("Result")
    val data: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Header(
        @SerializedName("id") val id: Int,
        @SerializedName("company_id") val companyId: Any?,
        @SerializedName("invoice_number") val invoiceNumber: String,
        @SerializedName("mobile_invoice_no") val mobileInvoiceNo: String,
        @SerializedName("distibutor_id") val distributorId: Any?,
        @SerializedName("is_exchange") val isExchange: Any?,
        @SerializedName("is_exchange12") val isExchange12: Any?,
        @SerializedName("invoice_date") val invoiceDate: String,
        @SerializedName("cash_customer") val cashCustomer: String,
        @SerializedName("customer_name") val customerName: String,
        @SerializedName("warehouse_id") val warehouseId: Int,
        @SerializedName("salesman_id") val salesmanId: Int,
        @SerializedName("region_id") val regionId: Int,
        @SerializedName("route_id") val routeId: Int,
        @SerializedName("delivery_id") val deliveryId: Any?,
        @SerializedName("latitude") val latitude: String,
        @SerializedName("longitude") val longitude: String,
        @SerializedName("delivery_salesman_id") val deliverySalesmanId: Any?,
        @SerializedName("subregion_id") val subregionId: Int,
        @SerializedName("trading_center_id") val tradingCenterId: Int,
        @SerializedName("pricing_plan_id") val pricingPlanId: Any?,
        @SerializedName("remark") val remark: Any?,
        @SerializedName("is_counter") val isCounter: String,
        @SerializedName("is_counter_collection") val isCounterCollection: String,
        @SerializedName("counter_sales_code") val counterSalesCode: Any?,
        @SerializedName("total_gross") val totalGross: String,
        @SerializedName("footer_total") val footerTotal: String,
        @SerializedName("total_vat") val totalVat: String,
        @SerializedName("total_discount") val totalDiscount: String,
        @SerializedName("net_total_amount") val netTotalAmount: String,
        @SerializedName("total_invoice_value") val totalInvoiceValue: String,
        @SerializedName("jv_id") val jvId: Int,
        @SerializedName("journal_entry_date") val journalEntryDate: String,
        @SerializedName("journal_entry_code") val journalEntryCode: String,
        @SerializedName("currency_id") val currencyId: Int,
        @SerializedName("created_user") val createdUser: Any?,
        @SerializedName("created_by") val createdBy: Any?,
        @SerializedName("ura_invoiceId") val uraInvoiceId: Any?,
        @SerializedName("fdn_No_duplicate") val fdnNoDuplicate: String,
        @SerializedName("ura_invoiceNo") val uraInvoiceNo: String,
        @SerializedName("ura_antifakeCode") val uraAntifakeCode: String,
        @SerializedName("ura_qrCode") val uraQrCode: String,
        @SerializedName("qr_image") val qrImage: Any?,
        @SerializedName("efris_posted") val efrisPosted: String,
        @SerializedName("updated_user") val updatedUser: Any?,
        @SerializedName("efris_return_flag") val efrisReturnFlag: Any?,
        @SerializedName("trip_agenist_flag") val tripAgenistFlag: String,
        @SerializedName("created_at") val createdAt: String,
        @SerializedName("updated_at") val updatedAt: String,
        @SerializedName("trip_id") val tripId: Int,
        @SerializedName("created_by_salesman") val createdBySalesman: String,
        @SerializedName("invoie_type") val invoiceType: Any?,
        @SerializedName("reverse_flag") val reverseFlag: String,
        @SerializedName("reverse_by") val reverseBy: Any?,
        @SerializedName("reverse_date") val reverseDate: Any?,
        @SerializedName("reverse_resoan") val reverseReason: Any?,
        @SerializedName("reverse_jv_id") val reverseJvId: Any?,
        @SerializedName("reverse_journal_entry_code") val reverseJournalEntryCode: Any?,
        @SerializedName("reverse_journal_entry_date") val reverseJournalEntryDate: Any?,
        @SerializedName("counter_sales_dil_jv_id") val counterSalesDilJvId: Any?,
        @SerializedName("counter_sales_dil_jv_code") val counterSalesDilJvCode: Any?,
        @SerializedName("counter_sales_dil_jv_date") val counterSalesDilJvDate: Any?,
        @SerializedName("counter_sales_invo_jv_id") val counterSalesInvoJvId: Any?,
        @SerializedName("counter_sales_invo_jv_code") val counterSalesInvoJvCode: Any?,
        @SerializedName("counter_sales_invo_jv_date") val counterSalesInvoJvDate: Any?,
        @SerializedName("approved_by") val approvedBy: Any?,
        @SerializedName("approved_date") val approvedDate: Any?,
        @SerializedName("collection_date") val collectionDate: String,
        @SerializedName("collected_by") val collectedBy: Any?,
        @SerializedName("cancel_by") val cancelBy: Any?,
        @SerializedName("cancel_date") val cancelDate: Any?,
        @SerializedName("status") val status: String,
        @SerializedName("reason") val reason: Any?,
        @SerializedName("paid_collection") val paidCollection: Any?,
        @SerializedName("remaining_collection") val remainingCollection: Any?,
        @SerializedName("collection_outstanding") val collectionOutstanding: Any?,
        @SerializedName("collection_status") val collectionStatus: String,
        @SerializedName("payment_type") val paymentType: Int,
        @SerializedName("payment_method") val paymentMethod: Any?,
        @SerializedName("is_return") val isReturn: Int,
        @SerializedName("tra_response_value") val traResponseValue: Any?,
        @SerializedName("sales_wise_flag") val salesWiseFlag: String
    )

    data class Data(
        @SerializedName("material_id")
        var material_id:String,
        @SerializedName("material_code")
        var material_code: String,
        @SerializedName("material_name")
        var material_name: String,
        @SerializedName("uom_id")
        var uom_id: Int,
        @SerializedName("quantity")
        var quantity: Int,
        @SerializedName("unite_price")
        var unite_price: String,
        @SerializedName("total")
        var total: String,
        @SerializedName("gross_total")
        var gross_total: String,
        @SerializedName("vat")
        var vat: String,
        @SerializedName("net_amount")
        var net_amount: String
    )
}
