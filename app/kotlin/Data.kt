package com.oraz.noteapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val color: Int,
    val pinned: Boolean,
    val time: Long
)

object Store {
    private const val KEY = "notes"

    fun load(c: Context): List<Note> = try {
        val a = JSONArray(c.getSharedPreferences("n", 0).getString(KEY, null) ?: "[]")
        List(a.length()) { i ->
            val o = a.getJSONObject(i)
            Note(o.getLong("id"), o.getString("t"), o.getString("b"), o.getInt("c"), o.getBoolean("p"), o.getLong("m"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun save(c: Context, list: List<Note>) {
        val a = JSONArray()
        list.forEach {
            a.put(JSONObject().put("id", it.id).put("t", it.title).put("b", it.body)
                .put("c", it.color).put("p", it.pinned).put("m", it.time))
        }
        c.getSharedPreferences("n", 0).edit().putString(KEY, a.toString()).apply()
    }
}
