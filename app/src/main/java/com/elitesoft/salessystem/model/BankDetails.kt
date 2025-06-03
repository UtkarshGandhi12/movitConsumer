package com.elitesoft.salessystem.model

data class BankDetails(
    var API_Status: Int = 0,
    var Message: String = "",
    var Result: List<Results> = listOf()
) {
    data class Results(
        var address: String = "",
        var bank_account_number: String = "",
        var bank_code: String = "",
        var bank_name: String = "",
        var branch: String = "",
        var city_code: String = "",
        var city_id: Int = 0,
        var city_name: String = "",
        var company_id: Int = 0,
        var country_code: String = "",
        var country_id: Int = 0,
        var country_name: String = "",
        var id: Int = 0
    )
}