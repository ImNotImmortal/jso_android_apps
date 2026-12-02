package com.example.testme.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class QuestionType {
    MULTIPLE_CHOICE,
    OPEN_ENDED
}

data class Question(
    val id: String,
    val text: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val type: QuestionType = QuestionType.MULTIPLE_CHOICE,
    val sampleAnswer: String? = null,
    val keywords: List<String> = emptyList()
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("text", text)
            put("type", if (type == QuestionType.OPEN_ENDED) "open" else "multiple_choice")
            if (options.isNotEmpty()) {
                put("options", JSONArray(options))
            }
            put("correctIndex", correctIndex)
            sampleAnswer?.let { put("sampleAnswer", it) }
            if (keywords.isNotEmpty()) {
                put("keywords", JSONArray(keywords))
            }
        }
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): Question {
            val typeStr = obj.optString("type", "").lowercase()
            val optionsList = mutableListOf<String>()
            val optArray = obj.optJSONArray("options") ?: obj.optJSONArray("answers")
            if (optArray != null) {
                for (i in 0 until optArray.length()) {
                    optArray.optString(i)?.let { optionsList.add(it) }
                }
            }

            val isExplicitOpen = typeStr == "open" || typeStr == "open_ended"
            val type = if (isExplicitOpen || (optionsList.isEmpty() && (obj.has("sampleAnswer") || obj.has("correctAnswer")))) {
                QuestionType.OPEN_ENDED
            } else {
                QuestionType.MULTIPLE_CHOICE
            }

            val sampleAns = obj.optString("sampleAnswer", "").ifBlank {
                obj.optString("correctAnswer", "").ifBlank { null }
            }

            val keywordsList = mutableListOf<String>()
            val kwArray = obj.optJSONArray("keywords")
            if (kwArray != null) {
                for (i in 0 until kwArray.length()) {
                    kwArray.optString(i)?.let { keywordsList.add(it) }
                }
            }

            val correctIdx = obj.optInt("correctIndex", -1).let { idx ->
                if (idx != -1) idx
                else {
                    val correctAnsStr = obj.optString("correctAnswer", "")
                    optionsList.indexOf(correctAnsStr).takeIf { it != -1 } ?: 0
                }
            }

            return Question(
                id = obj.optString("id", UUID.randomUUID().toString()),
                text = obj.optString("text") ?: obj.optString("question", "Neznáma otázka"),
                options = optionsList,
                correctIndex = correctIdx,
                type = type,
                sampleAnswer = sampleAns,
                keywords = keywordsList
            )
        }
    }
}
