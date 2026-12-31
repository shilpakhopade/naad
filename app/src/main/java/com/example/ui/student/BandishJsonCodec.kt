package com.example.ui.student

import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight JSON codec for persisting Admin-edited BandishComposition lists
 * inside CurriculumItemEntity.compositionsJson using built-in org.json.
 */
object BandishJsonCodec {

    fun encode(compositions: List<BandishComposition>): String {
        if (compositions.isEmpty()) return ""
        val arr = JSONArray()
        compositions.forEach { b ->
            val obj = JSONObject().apply {
                put("id", b.id)
                put("title", b.title)
                if (b.titleMr.isNotEmpty()) put("titleMr", b.titleMr)
                put("formEn", b.formEn)
                put("formMr", b.formMr)
                put("taal", b.taal)
                put("laya", b.laya)
                put("startNoteEn", b.startNoteEn)
                put("startNoteMr", b.startNoteMr)
                put("lyricsDevanagari", b.lyricsDevanagari)
                put("lyricsRoman", b.lyricsRoman)
                if (b.photoUri.isNotEmpty()) put("photoUri", b.photoUri)
                val secArr = JSONArray()
                b.sections.forEach { sec ->
                    val secObj = JSONObject().apply {
                        put("labelEn", sec.labelEn)
                        put("labelMr", sec.labelMr)
                        val avArr = JSONArray()
                        sec.avartans.forEach { av ->
                            val vibArr = JSONArray()
                            av.vibhags.forEach { vib ->
                                val cellArr = JSONArray()
                                vib.forEach { cell ->
                                    val noteArr = JSONArray()
                                    cell.notes.forEach { sw ->
                                        noteArr.put(
                                            JSONObject().apply {
                                                put("mr", sw.glyphMr)
                                                put("en", sw.glyphEn)
                                                if (sw.isKomal) put("k", true)
                                                if (sw.isTeevra) put("t", true)
                                                if (sw.octave != 0) put("o", sw.octave)
                                                if (sw.isSustain) put("s", true)
                                                if (sw.isRest) put("r", true)
                                            }
                                        )
                                    }
                                    cellArr.put(
                                        JSONObject().apply {
                                            put("m", cell.matra)
                                            put("n", noteArr)
                                            if (cell.lyricDevanagari.isNotEmpty()) put("lm", cell.lyricDevanagari)
                                            if (cell.lyricRoman.isNotEmpty()) put("le", cell.lyricRoman)
                                            if (cell.taalSign.isNotEmpty()) put("ts", cell.taalSign)
                                            if (cell.isMeend) put("md", true)
                                        }
                                    )
                                }
                                vibArr.put(cellArr)
                            }
                            avArr.put(vibArr)
                        }
                        put("avartans", avArr)
                    }
                    secArr.put(secObj)
                }
                put("sections", secArr)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decode(json: String): List<BandishComposition> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val layaStr = obj.optString("laya", "Madhya")
                    val secArr = obj.optJSONArray("sections") ?: JSONArray()
                    val sections = buildList {
                        for (sIdx in 0 until secArr.length()) {
                            val secObj = secArr.optJSONObject(sIdx) ?: continue
                            val avArr = secObj.optJSONArray("avartans") ?: JSONArray()
                            val avartans = buildList {
                                for (aIdx in 0 until avArr.length()) {
                                    val vibArr = avArr.optJSONArray(aIdx) ?: continue
                                    val vibhags = buildList {
                                        for (vIdx in 0 until vibArr.length()) {
                                            val cellArr = vibArr.optJSONArray(vIdx) ?: continue
                                            val cells = buildList {
                                                for (cIdx in 0 until cellArr.length()) {
                                                    val cObj = cellArr.optJSONObject(cIdx) ?: continue
                                                    val noteArr = cObj.optJSONArray("n") ?: JSONArray()
                                                    val notes = buildList {
                                                        for (nIdx in 0 until noteArr.length()) {
                                                            val nObj = noteArr.optJSONObject(nIdx) ?: continue
                                                            add(
                                                                BhatkhandeSwara(
                                                                    glyphMr = nObj.optString("mr", "–"),
                                                                    glyphEn = nObj.optString("en", "–"),
                                                                    isKomal = nObj.optBoolean("k", false),
                                                                    isTeevra = nObj.optBoolean("t", false),
                                                                    octave = nObj.optInt("o", 0),
                                                                    isSustain = nObj.optBoolean("s", false),
                                                                    isRest = nObj.optBoolean("r", false)
                                                                )
                                                            )
                                                        }
                                                    }.ifEmpty {
                                                        listOf(BhatkhandeSwara("–", "–", isSustain = true))
                                                    }
                                                    add(
                                                        BhatkhandeCell(
                                                            matra = cObj.optInt("m", cIdx + 1),
                                                            notes = notes,
                                                            lyricDevanagari = cObj.optString("lm", ""),
                                                            lyricRoman = cObj.optString("le", ""),
                                                            taalSign = cObj.optString("ts", ""),
                                                            isMeend = cObj.optBoolean("md", false)
                                                        )
                                                    )
                                                }
                                            }
                                            add(cells)
                                        }
                                    }
                                    add(BhatkhandeAvartan(vibhags))
                                }
                            }
                            add(
                                BhatkhandeSection(
                                    labelEn = secObj.optString("labelEn", "Sthayi"),
                                    labelMr = secObj.optString("labelMr", "स्थायी"),
                                    avartans = avartans
                                )
                            )
                        }
                    }
                    add(
                        BandishComposition(
                            id = obj.optString("id", "comp_$i"),
                            title = obj.optString("title", "Composition ${i + 1}"),
                            formEn = obj.optString("formEn", "Chhota Khayal"),
                            formMr = obj.optString("formMr", "छोटा ख्याल"),
                            taal = obj.optString("taal", "Teental (16 Matras)"),
                            laya = layaStr,
                            layaTag = inferBandishLaya(layaStr),
                            startNoteEn = obj.optString("startNoteEn", ""),
                            startNoteMr = obj.optString("startNoteMr", ""),
                            sections = sections,
                            lyricsDevanagari = obj.optString("lyricsDevanagari", ""),
                            lyricsRoman = obj.optString("lyricsRoman", ""),
                            titleMr = obj.optString("titleMr", ""),
                            photoUri = obj.optString("photoUri", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
