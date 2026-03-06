data class DiscountNewData(
    var status: Boolean = false,
    var message: String = "",
    var Result: List<Results> = listOf()
) {
    data class Results(
        var discounts: List<Ranges> = listOf(),
        var id: Int = 0,
        var material_id: List<String> = listOf(),
        var customer_category:List<String> = listOf(),
    ) {
        data class Ranges(
            var discount_type: String = "",
            var discount_value: Double = 0.0,
            var lower_limit:  Long? = null,
            var upper_limit: Long? = null
        )
    }
}