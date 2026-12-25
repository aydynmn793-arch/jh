package ir.studytracker.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class StudyEntry(
    val id: Long,
    val date: String,
    val subject: String,
    val minutes: Int,
    val note: String
)

object StudyData {
    private const val PREFS = "study_tracker_data"
    private const val KEY = "entries"

    fun all(context: Context): List<StudyEntry> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                StudyEntry(o.getLong("id"), o.getString("date"), o.getString("subject"),
                    o.getInt("minutes"), o.optString("note", ""))
            }.sortedByDescending { it.id }
        } catch (_: Exception) { emptyList() }
    }

    fun add(context: Context, subject: String, minutes: Int, note: String = "", date: String = LocalDate.now().toString()) {
        val entries = all(context).toMutableList()
        entries.add(StudyEntry(System.currentTimeMillis(), date, subject.trim(), minutes, note.trim()))
        save(context, entries)
    }

    fun delete(context: Context, id: Long) {
        save(context, all(context).filterNot { it.id == id })
    }

    private fun save(context: Context, entries: List<StudyEntry>) {
        val array = JSONArray()
        entries.forEach { e ->
            array.put(JSONObject().put("id", e.id).put("date", e.date)
                .put("subject", e.subject).put("minutes", e.minutes).put("note", e.note))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }

    fun totalForDate(context: Context, date: String): Int =
        all(context).filter { it.date == date }.sumOf { it.minutes }
}
