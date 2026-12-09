package com.bernardotxr.gymassistant

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import com.bernardotxr.gymassistant.data.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupTest {
    @Test fun backupRoundTripPreservesAllRecordedFields() {
        val gym = SessionWithExercises(SessionEntity("g", "2026-12-01", ActivityType.GYM, createdAt = 123),
            listOf(SessionExerciseEntity("g", "push-up", "Push-up", "Chest", 3)))
        val run = SessionWithExercises(SessionEntity("r", "2026-12-02", ActivityType.RUN, 1800, 5000, 456), emptyList())
        val volley = SessionWithExercises(SessionEntity("v", "2026-12-02", ActivityType.VOLLEY, createdAt = 789), emptyList())
        val weight = WeightEntity("2026-12-02", 82350)
        val restored = Backup.decode(Backup.encode(listOf(gym, run, volley), listOf(weight)))
        assertEquals(listOf(gym, run, volley), restored.sessions)
        assertEquals(listOf(weight), restored.weights)
    }

    @Test fun restoreWritesRealDatabaseWithoutPartialUpdates() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, GymDatabase::class.java).build()
        try {
            db.dao().putWeight(WeightEntity("2026-01-01", 80000))
            val session = SessionWithExercises(SessionEntity("g2", "2026-12-03", ActivityType.GYM, createdAt = 123),
                listOf(SessionExerciseEntity("g2", "pull-up", "Pull-up", "Back", 4)))
            val backup = Backup.decode(Backup.encode(listOf(session), listOf(WeightEntity("2026-12-03", 82500))))
            Backup.restore(db, backup)
            assertEquals(listOf(session), db.dao().getSessions())
            assertEquals(listOf(WeightEntity("2026-12-03", 82500)), db.dao().getWeights())
        } finally { db.close() }
    }

    @Test fun invalidBackupIsRejected() {
        try {
            Backup.decode("{\"format\":\"gym-assistant\",\"version\":10,\"sessions\":[],\"weights\":[]}")
            fail("Expected unsupported version to be rejected")
        } catch (_: IllegalArgumentException) { }
    }
}
