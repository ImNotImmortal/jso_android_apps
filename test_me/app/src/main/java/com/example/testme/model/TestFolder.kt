package com.example.testme.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class TestFolder(
    val id: String,
    val title: String,
    val description: String,
    val questions: List<Question>,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toJsonObject(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("title", title)
            put("description", description)
            put("createdAt", createdAt)
            val qArray = JSONArray()
            questions.forEach { qArray.put(it.toJsonObject()) }
            put("questions", qArray)
        }
    }

    companion object {
        fun fromJsonObject(jsonStr: String): TestFolder {
            val obj = JSONObject(jsonStr)
            val qArray = obj.optJSONArray("questions") ?: JSONArray()
            val questionsList = mutableListOf<Question>()
            for (i in 0 until qArray.length()) {
                qArray.optJSONObject(i)?.let {
                    questionsList.add(Question.fromJsonObject(it))
                }
            }
            return TestFolder(
                id = obj.optString("id", UUID.randomUUID().toString()),
                title = obj.optString("title", "Nový test"),
                description = obj.optString("description", ""),
                questions = questionsList,
                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
            )
        }
    }
}
