package com.elitesoft.salessystem.model

data class NewPriceModel(
    var API_Status: Int = 0,
    var Message: String = "",
    var Result: List<Results> = listOf()
) {
    data class Results(
        var company_id: Int = 0,
        var distributor_id: String = "",
        var id: Int = 0,
        var key_account: String = "",
        var material: List<Material> = listOf(),
        var plan_name: String = "",
        var price_applied_on: String = "",
        var region_id: List<String> = listOf(),
        var route_id: List<String> = listOf(),
        var customer_segment: List<String> = listOf(),
        var status: String = "",
        var sub_region_id: List<String> = listOf(),
        var valid_from: String = "",
        var valid_to: String = ""
    ) {
        data class Material(
            var brand: String = "",
            var created_user: Any? = null,
            var current_price: String = "",
            var group_id: Int = 0,
            var material_category_id: Int = 0,
            var material_id: Int = 0,
            var material_name: String = "",
            var material_code: String = "",
            var new_price: String = "",
            var uom_id: String = "",
            var uom_name: String = ""
        )
    }
}