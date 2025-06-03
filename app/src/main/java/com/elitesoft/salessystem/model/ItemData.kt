package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class ItemData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("material_id")
        var itemId: Int,
        @SerializedName("material_types_id")
        var material_types_id: Int,
        @SerializedName("material_type_name")
        var material_type_name: String,
        @SerializedName("material_code")
        var itemCode: String,
        @SerializedName("material_name")
        var itemName: String,
        @SerializedName("brand_id")
        var brandId: String,
        @SerializedName("uom_id")
        var uom_id: Int,
        @SerializedName("bar_code")
        var barCode: String,
        @SerializedName("material_category_id")
        var material_category_id: Int,
        @SerializedName("vat")
        var vatPercentage: String,
        @SerializedName("sample_material")
        var sample_material: Int,
        @SerializedName("is_focus")
        var is_focus: String,
        @SerializedName("Material_uom")
        var itemUOM: List<ItemUOM>,
        var itemSelectUOM: List<UomData>
    ) {
        data class ItemUOM(
            @SerializedName("name")
            var name: String,
            @SerializedName("size")
            var uomUPC: String,
            @SerializedName("price")
            var price: String,
            @SerializedName("uom_id")
            var uom_id: Int
        )
    }
}