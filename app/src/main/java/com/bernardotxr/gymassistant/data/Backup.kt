package com.bernardotxr.gymassistant.data

import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

object Backup {
    data class Data(val sessions: List<SessionWithExercises>, val weights: List<WeightEntity>)

    suspend fun restore(db: GymDatabase, backup: Data) = db.withTransaction {
        val dao = db.dao()
        dao.clearSessions()
        dao.clearWeights()
        backup.sessions.forEach { dao.putSession(it.session); dao.putExercises(it.exercises) }
        backup.weights.forEach { dao.putWeight(it) }
    }

    fun encode(sessions: List<SessionWithExercises>, weights: List<WeightEntity>): String {
        val ss = JSONArray()
        sessions.forEach { item ->
            val s = item.session
            val ex = JSONArray()
            item.exercises.forEach { x ->
                ex.put(JSONObject().put("id", x.exerciseId).put("name", x.exerciseName).put("muscle", x.primaryMuscle).put("sets", x.sets))
            }
            ss.put(JSONObject().put("id", s.id).put("date", s.date).put("type", s.type)
                .put("createdAt", s.createdAt).put("durationSeconds", s.durationSeconds ?: JSONObject.NULL)
                .put("distanceMeters", s.distanceMeters ?: JSONObject.NULL).put("exercises", ex))
        }
        val ws = JSONArray()
        weights.forEach { ws.put(JSONObject().put("date", it.date).put("grams", it.grams)) }
        return JSONObject().put("format", "gym-assistant").put("version", 1).put("sessions", ss).put("weights", ws).toString(2)
    }

    fun decode(raw: String): Data {
        require(raw.length <= 10_000_000) { "Backup is too large." }
        val root = JSONObject(raw)
        require(root.getString("format") == "gym-assistant" && root.getInt("version") == 1) { "Unsupported backup format." }
        val sessions = mutableListOf<SessionWithExercises>()
        val ids = mutableSetOf<String>()
        val arr = root.getJSONArray("sessions")
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val id = o.getString("id").also { require(it.isNotBlank() && ids.add(it)) }
            val date = LocalDate.parse(o.getString("date")).toString()
            val type = o.getString("type").also { require(it in ActivityType.all) }
            val seconds = if (o.isNull("durationSeconds")) null else o.getLong("durationSeconds")
            val meters = if (o.isNull("distanceMeters")) null else o.getLong("distanceMeters")
            val ex = o.getJSONArray("exercises")
            val exercises = mutableListOf<SessionExerciseEntity>()
            val exerciseIds = mutableSetOf<String>()
            for (j in 0 until ex.length()) {
                val e = ex.getJSONObject(j)
                val exerciseId = e.getString("id").also { require(it.isNotBlank() && exerciseIds.add(it)) }
                val name = e.getString("name").also { require(it.isNotBlank()) }
                val muscle = e.getString("muscle").also { require(it.isNotBlank()) }
                val sets = e.getInt("sets").also { require(it in 1..999) }
                exercises.add(SessionExerciseEntity(id, exerciseId, name, muscle, sets))
            }
            when (type) {
                ActivityType.GYM -> require(seconds == null && meters == null && exercises.isNotEmpty())
                ActivityType.VOLLEY -> require(seconds == null && meters == null && exercises.isEmpty())
                else -> require(seconds != null && seconds > 0 && meters != null && meters > 0 && exercises.isEmpty())
            }
            sessions.add(SessionWithExercises(SessionEntity(id, date, type, seconds, meters, o.getLong("createdAt")), exercises))
        }
        val ws = root.getJSONArray("weights")
        val weightDates = mutableSetOf<String>()
        val weights = mutableListOf<WeightEntity>()
        for (i in 0 until ws.length()) {
            val o = ws.getJSONObject(i)
            val date = LocalDate.parse(o.getString("date")).toString().also { require(weightDates.add(it)) }
            weights.add(WeightEntity(date, o.getLong("grams").also { require(it > 0) }))
        }
        return Data(sessions, weights)
    }
}
