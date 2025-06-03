package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class PlanogramData(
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
        @SerializedName("planogram_code")
        var planogram_code: String,
        @SerializedName("planogram_name")
        var planogram_name: String,
        @SerializedName("shelf_display_name")
        var shelf_display_name: String,

        @SerializedName("valid_from")
        var valid_from: String,

        @SerializedName("valid_to")
        var valid_to: String,

        /* @SerializedName("planogram_image1")
         var planogram_image1: String,

         @SerializedName("planogram_image2")
         var planogram_image2: String,
 */
        @SerializedName("note")
        var note: String,

        @SerializedName("customer_details")
        var customer_details: List<CustomerDetails>,

        @SerializedName("image")
        var image: PlanogramImage
    ) {
        data class CustomerDetails(
            @SerializedName("customer_id")
            var customer_id: Int,
            @SerializedName("customer_code")
            var customer_code: String,
            @SerializedName("customer_name")
            var customer_name: String,
            @SerializedName("status")
            var status: String
        )
    }

    data class PlanogramImage(
        @SerializedName("planogram_image1")
        var planogram_image1: String,
        @SerializedName("planogram_image2")
        var planogram_image2: String
    )


}