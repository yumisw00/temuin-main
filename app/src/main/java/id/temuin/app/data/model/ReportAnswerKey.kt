package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReportAnswerKey(
    @SerialName("question_id")
    val questionId: String,
    @SerialName("answer")
    val answer: String
)
