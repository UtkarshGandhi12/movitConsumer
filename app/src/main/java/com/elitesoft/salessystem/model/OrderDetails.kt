package com.elitesoft.salessystem.model

data class OrderDetails(
    var API_Status: Int = 0,
    var Message: String = "",
    var Result: List<Results> = listOf()
) {
    data class Results(
        var currency_id: Int = 0,
        var customer_id: Int = 0,
        var id: Int = 0,
        var material: List<Material> = listOf(),
        var net_total_amount: String = "",
        var order_date: String = "",
        var order_number: String = "",
        var region_id: Any? = null,
        var route_delivery_date: Any? = null,
        var route_id: Int = 0,
        var salesman_id: Int = 0,
        var status: String = "",
        var subregion_id: Any? = null,
        var total_discount: String = "",
        var total_gross: String = "",
        var total_order_value: String = "",
        var total_vat: String = "",
        var trading_center_id: Int = 0,
        var warehouse_id: Int = 0
    ) {
        data class Material(
            var gross_total: String = "",
            var material_code: String = "",
            var material_id: Int = 0,
            var material_name: String = "",
            var net_amount: String = "",
            var quantity: Int = 0,
            var total: String = "",
            var unite_price: String = "",
            var uom_id: Int = 0,
            var uom_name: String = "",
            var vat: String = ""
        )
    }
}