package com.kathasutra.data

import android.content.Context
import org.json.JSONObject

object Seeder {
    // assets/gita.json theke prothom launch-e Room-e data load kore
    suspend fun seedIfEmpty(ctx: Context, dao: KsDao) {
        if (dao.textCount() > 0) return
        val json = JSONObject(ctx.assets.open("gita.json").bufferedReader().use { it.readText() })
        val t = json.getJSONObject("text")
        val textId = dao.insertText(TextEntity(name = t.getString("name"), language = t.getString("language")))

        val secIds = HashMap<Int, Long>()
        val secs = json.getJSONArray("sections")
        for (i in 0 until secs.length()) {
            val s = secs.getJSONObject(i)
            val id = dao.insertSection(
                Section(textId = textId, number = s.getInt("number"),
                    title = s.getString("title"), verseCount = s.getInt("verseCount"))
            )
            secIds[s.getInt("number")] = id
        }

        val vs = json.getJSONArray("verses")
        val list = ArrayList<Verse>()
        for (i in 0 until vs.length()) {
            val v = vs.getJSONObject(i)
            val sid = secIds[v.getInt("section")] ?: continue
            list.add(
                Verse(
                    sectionId = sid, number = v.getInt("number"),
                    sanskrit = v.getString("sanskrit"),
                    banglaUccharon = v.getString("uccharon"),
                    banglaArtho = v.optString("artho"),
                    englishArtho = v.optString("english"),
                    storyText = v.optString("story"),
                    contextText = v.optString("context"),
                    spiritualText = v.optString("spiritual"),
                    personalText = v.optString("personal"),
                    familyText = v.optString("family"),
                    professionalText = v.optString("professional"),
                    audioMale = v.optString("audioMale").ifEmpty { null },
                    audioFemale = v.optString("audioFemale").ifEmpty { null }
                )
            )
        }
        dao.insertVerses(list)
    }
}
