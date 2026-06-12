package com.denil.libre.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Relapse(
    val time: Long,
    val note: String
)

data class Habit(
    val id: String,
    val name: String,
    val emoji: String,
    val created: Long,
    val start: Long,
    val relapses: List<Relapse>
)

object HabitRepository {

    private const val PREFS = "libre_prefs"
    private const val KEY = "habits"

    fun load(context: Context): List<Habit> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val rel = o.optJSONArray("relapses") ?: JSONArray()
                Habit(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    emoji = o.optString("emoji", "🎯"),
                    created = o.getLong("created"),
                    start = o.getLong("start"),
                    relapses = (0 until rel.length()).map { j ->
                        val r = rel.getJSONObject(j)
                        Relapse(r.getLong("time"), r.optString("note", ""))
                    }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, habits: List<Habit>) {
        val arr = JSONArray()
        habits.forEach { h ->
            val o = JSONObject()
            o.put("id", h.id)
            o.put("name", h.name)
            o.put("emoji", h.emoji)
            o.put("created", h.created)
            o.put("start", h.start)
            val rel = JSONArray()
            h.relapses.forEach { r ->
                rel.put(JSONObject().put("time", r.time).put("note", r.note))
            }
            o.put("relapses", rel)
            arr.put(o)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, arr.toString())
            .apply()
    }
}
