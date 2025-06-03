package com.elitesoft.salessystem.model


data class PdfDetails(
    var company_name: String? = null,
    var company_address: String? = null,
    var company_email: String? = null,
    var customerName: String? = null,
    var invoiceDate: String? = null,
    var invoiceNo: String? = null,
    var basisAmount:String?=null,
    var grossAmt: String? = null,
    var itemDiscountAmt: String? = null,
    var discountAmt: String? = null,
    var netAmt: String? = null,
    var vatAmt: String? = null,
    var totalAmt: String? = null,
    var customer_tin: String,
    var customer_address: String,
    var customer_phone: String,
    var fdn_number: String,
    var fdn_code: String,
    var fdn_qr: String,
    var salesman_name:String,
    var salesman_no:String,
    var salesmen_contact:String,
    var salemen_route:String,
    var fdncheck:String,
    val ItemDetailsList: ArrayList<Item>
)