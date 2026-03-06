package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class UserData(
    @SerializedName("Result")
    var `data`: UserInfo,
    @SerializedName("Message")
    var message: String,
    @SerializedName("API_Status")
    var status: Int,
    @SerializedName("accessToken")
    var accessToken: String,
) {
    data class UserInfo(
        @SerializedName("login_type")
        var login_type: String,
        @SerializedName("customr_wise_discount")
        var customr_wise_discount:String,
        @SerializedName("salesman_route_pass")
        var salesman_route_pass: String,
        @SerializedName("salesman_type_id")
        var salesman_type_id: String,
        @SerializedName("salesman_type_name")
        var salesman_type_name: String,
        @SerializedName("salesman_name")
        var salesman_name: String,
        @SerializedName("salesman_code")
        var salesman_code: String,
        @SerializedName("salesman_id")
        var salesman_id: String,
        @SerializedName("user_id")
        var user_id: Int,
        @SerializedName("contact_number")
        var contact_number: Int,
        @SerializedName("route_id")
        var route_id: String,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String,
        @SerializedName("route_description")
        var route_description: String,
        @SerializedName("printer_configuration")
        var printer_configuration: String,
        @SerializedName("customer_from")
        var customer_from: String,
        @SerializedName("invoice_from")
        var invoice_from: String,
        @SerializedName("complaint_no")
        var complaint_no: String,
        @SerializedName("order_from")
        var order_from: String,
        @SerializedName("delivery_from")
        var delivery_from: String,
        @SerializedName("collection_from")
        var collection_from: String,
        @SerializedName("return_order_from")
        var return_order_from: String,
        @SerializedName("exchange_from")
        var exchange_from: String,
        @SerializedName("load_from")
        var load_from: String,
        @SerializedName("unload_from")
        var unload_from: String,
        @SerializedName("expense_from")
        var expense_from: String,
        @SerializedName("currency_notation")
        var currency_notation: String,
        @SerializedName("vat")
        var vat: String,
        @SerializedName("customer_type")
        var customer_type: Int,
        @SerializedName("warehouse_id")
        var warehouse_id: Int,
        @SerializedName("vehicle_number")
        var vehicle_number: String,
        @SerializedName("region_id")
        var region_id: Int,
        @SerializedName("sub_region_id")
        var sub_region_id: Int,
        @SerializedName("distibutor_id")
        var distibutor_id: Int,
        @SerializedName("distibutor_name")
        var distibutor_name: String,
        @SerializedName("distibutor_code")
        var distibutor_code: String,
        @SerializedName("distibutor_tin")
        var distibutor_tin: String,
        @SerializedName("distibutor_address")
        var distibutor_address: String,
        @SerializedName("distibutor_contact_no")
        var distibutor_contact_no: String,
        @SerializedName("distibutor_email")
        var distibutor_email: String,
        @SerializedName("salesman_picture")
        var salesman_picture: String,
        @SerializedName("currency_id")
        var currency_id: String,
        @SerializedName("country_id")
        var country_id: String,
        @SerializedName("security_code")
        var security_code: String,
        @SerializedName("city_id")
        var city_id: String,
        @SerializedName("company_name")
        var company_name: String,
        @SerializedName("address")
        var address: String,
        @SerializedName("company_tin_no")
        var company_tin_no: String,
        @SerializedName("company_email")
        var company_email: String,
        @SerializedName("user_first_name")
        var user_first_name: String,
        @SerializedName("user_code")
        var user_code: String,
        @SerializedName("country_name")
        var country_name: String,
        @SerializedName("position_code")
        var position_code: String,
        @SerializedName("position_name")
        var position_name: String,
        @SerializedName("warehouse_name")
        var warehouse_name: String,
        @SerializedName("menu_permission")
        var menu_permission: List<MenuPermission>,
        @SerializedName("permission")
        var permission: List<MenuPermission>,
        @SerializedName("customer_action")
        var customer_action: List<CustomerAction>,
        @SerializedName("route_details")
        var route_details: List<RouteList>,
        @SerializedName("user_name")
        var user_name: String,
        @SerializedName("company_logo")
        var company_logo: String,
        @SerializedName("integration_activation")
        var integration_activation:String,
        @SerializedName("integration_with")
        var integration_with:String,
        @SerializedName("warehouse")
        var warehouse_details: List<WarehouseList>,
    ) {
        data class MenuPermission(
            @SerializedName("id")
            var id: Int,
            @SerializedName("menu_name")
            var menu_name: String,
            @SerializedName("menu_icon")
            var menu_icon: String
        )


    }

    data class CustomerAction(
        @SerializedName("id")
        var id: Int,
        @SerializedName("menu_name")
        var menu_name: String,
        @SerializedName("menu_icon")
        var menu_icon: String
    )

    data class RouteList(
        @SerializedName("id")
        var id: Int,
        @SerializedName("route_code")
        var route_code: String,
        @SerializedName("route_name")
        var route_name: String
    )

    data class WarehouseList(
        @SerializedName("id")
        var id: Int,
        @SerializedName("warehouse_name")
        var warehouse_name: String,
        @SerializedName("warehouse_code")
        var warehouse_code: String
    )


}