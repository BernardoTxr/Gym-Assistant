package com.bernardotxr.gymassistant

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.bernardotxr.gymassistant.data.*
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GymViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GymDatabase.get(application)
    private val dao = db.dao()
    val sessions = dao.observeSessions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val weights = dao.observeWeights().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val _notice = MutableStateFlow<String?>(null)
    val notice = _notice.asStateFlow()
    fun clearNotice() { _notice.value = null }
    private fun work(message: String, action: suspend () -> Unit) = viewModelScope.launch {
        try { action(); _notice.value = message } catch (_: Exception) { _notice.value = "Something went wrong. Please try again." }
    }
    fun saveGym(date: LocalDate, previous: SessionWithExercises?, selected: Map<String, Int>) = work("Session saved") {
        val id = previous?.session?.id ?: UUID.randomUUID().toString()
        val entries = selected.filterValues { it in 1..999 }.mapNotNull { (key, sets) ->
            Catalog.byId[key]?.let { SessionExerciseEntity(id, it.id, it.name, it.muscle, sets) }
        }
        require(entries.isNotEmpty())
        db.withTransaction {
            dao.putSession(SessionEntity(id, date.toString(), ActivityType.GYM, createdAt = previous?.session?.createdAt ?: System.currentTimeMillis()))
            dao.putExercises(entries)
        }
    }
    fun saveCardio(date: LocalDate, previous: SessionWithExercises?, type: String, seconds: Long, meters: Long) = work("Session saved") {
        require(type == ActivityType.RUN || type == ActivityType.BIKE)
        require(seconds > 0 && meters > 0)
        val id = previous?.session?.id ?: UUID.randomUUID().toString()
        dao.putSession(SessionEntity(id, date.toString(), type, seconds, meters, previous?.session?.createdAt ?: System.currentTimeMillis()))
    }
    fun saveVolley(date: LocalDate) = work("Volleyball added") {
        dao.putSession(SessionEntity(UUID.randomUUID().toString(), date.toString(), ActivityType.VOLLEY))
    }
    fun deleteSession(id: String) = work("Session deleted") { dao.deleteSession(id) }
    fun saveWeight(date: LocalDate, grams: Long) = work("Weight saved") { require(grams > 0); dao.putWeight(WeightEntity(date.toString(), grams)) }
    fun deleteWeight(date: LocalDate) = work("Weight deleted") { dao.deleteWeight(date.toString()) }
    fun exportTo(uri: Uri) = work("Backup exported") {
        val json = withContext(Dispatchers.IO) { db.withTransaction { Backup.encode(dao.getSessions(), dao.getWeights()) } }
        withContext(Dispatchers.IO) {
            requireNotNull(getApplication<Application>().contentResolver.openOutputStream(uri)).bufferedWriter(Charsets.UTF_8).use { it.write(json) }
        }
    }
    fun importFrom(uri: Uri) = work("Backup restored") {
        val backup = withContext(Dispatchers.IO) {
            val bytes = requireNotNull(getApplication<Application>().contentResolver.openInputStream(uri)).use { input ->
                val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192); var n: Int
                while (input.read(buffer).also { n = it } != -1) { require(out.size() + n <= 10_000_000); out.write(buffer, 0, n) }
                out.toString(Charsets.UTF_8.name())
            }
            Backup.decode(bytes)
        }
        db.withTransaction {
            dao.clearSessions(); dao.clearWeights()
            backup.sessions.forEach { dao.putSession(it.session); dao.putExercises(it.exercises) }
            backup.weights.forEach { dao.putWeight(it) }
        }
    }
}
