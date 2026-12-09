package com.bernardotxr.gymassistant

import androidx.test.ext.junit.runners.AndroidJUnit4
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

    @Test fun invalidBackupIsRejected() {
        try {
            Backup.decode("{\"format\":\"gym-assistant\",\"version\":10,\"sessions\":[],\"weights\":[]}")
            fail("Expected unsupported version to be rejected")
        } catch (_: IllegalArgumentException) { }
    }
}
