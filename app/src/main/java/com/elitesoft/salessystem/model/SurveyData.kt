package com.elitesoft.salessystem.model

import com.google.gson.annotations.SerializedName

data class SurveyData(
    @SerializedName("Result")
    val `data`: List<Data>,
    @SerializedName("Message")
    val message: String?,
    @SerializedName("API_Status")
    val status: Int
) {
    data class Data(
        @SerializedName("id")
        var id: String,
        @SerializedName("survey_name")
        var survey_name: String,
        @SerializedName("questions")
        var questions: List<Question>
    ) {
        data class Question(
            @SerializedName("id")
            var id: Int,
            @SerializedName("question")
            var question: String,
            @SerializedName("question_type")
            var question_type: String,
            @SerializedName("question_type_select_based")
            var question_type_select_based: String
        )
    }
}