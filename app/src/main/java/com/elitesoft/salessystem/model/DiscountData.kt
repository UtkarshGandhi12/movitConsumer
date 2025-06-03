data class DiscountData(
    var API_Status: Int = 0,
    var Message: String = "",
    var Result: List<Results> = listOf()
) {
    data class Results(
        var Range: List<Ranges> = listOf(),
        var cat_customer_segment: String = "",
        var cat_region: String = "",
        var discount_based_on: String = "",
        var discount_code: String = "",
        var discount_id: String = "",
        var discount_name: String = "",
        var distribution: String = "",
        var from_date: String = "",
        var id: Int = 0,
        var material_id: List<String> = listOf(),
        var product_distribution: Int = 0,
        var status: String = "",
        var to_date: String = ""
    ) {
        data class Ranges(
            var discount_type: String = "",
            var discount_value: Double = 0.0,
            var lower_range: Int = 0,
            var upper_range: Int = 0
        )
    }
}