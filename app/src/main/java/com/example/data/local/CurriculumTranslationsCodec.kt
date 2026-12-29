package com.example.data.local

import org.json.JSONObject

object CurriculumTranslationsCodec {
    fun encode(
        titleEn: String,
        titleHi: String,
        titleMr: String,
        bodyEn: String,
        bodyHi: String,
        bodyMr: String
    ): String = JSONObject().apply {
        put("title", JSONObject().apply {
            put("en", titleEn)
            put("hi", titleHi)
            put("mr", titleMr)
        })
        put("body", JSONObject().apply {
            put("en", bodyEn)
            put("hi", bodyHi)
            put("mr", bodyMr)
        })
    }.toString()

    fun decode(json: String): CurriculumTranslations? {
        if (json.isBlank()) return null
        return try {
            val root = JSONObject(json)
            CurriculumTranslations(
                title = localizedStrings(root.optJSONObject("title")),
                body = localizedStrings(root.optJSONObject("body"))
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun localizedStrings(value: JSONObject?): Map<String, String> {
        if (value == null) return emptyMap()
        return buildMap {
            for (language in listOf("en", "hi", "mr")) {
                val text = value.optString(language, "")
                if (text.isNotBlank()) put(language, text)
            }
        }
    }
}

data class CurriculumTranslations(
    val title: Map<String, String>,
    val body: Map<String, String>
)
