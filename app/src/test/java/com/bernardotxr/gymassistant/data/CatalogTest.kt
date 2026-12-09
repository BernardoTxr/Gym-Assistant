package com.bernardotxr.gymassistant.data

import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    @Test fun retiredExerciseIsHiddenForNewSessionsButPreservedForExistingOnes() {
        val retired = SessionExerciseEntity("old-session", "cable-rear-delt-fly", "Rear delt fly", "Shoulders", 3)
        assertNull(Catalog.byId[retired.exerciseId])
        assertFalse(Catalog.withPreviouslyLogged(emptyList()).any { it.id == retired.exerciseId })

        val restored = Catalog.withPreviouslyLogged(listOf(retired)).single { it.id == retired.exerciseId }
        assertEquals("Rear delt fly", restored.name)
        assertEquals("Shoulders", restored.muscle)
        assertEquals("Previously logged", restored.equipment)
    }

    @Test fun currentExercisesAreNotDuplicatedWhenEditing() {
        val logged = SessionExerciseEntity("existing", "pec-deck", "Pec fly", "Chest", 4)
        assertEquals(1, Catalog.withPreviouslyLogged(listOf(logged)).count { it.id == logged.exerciseId })
    }
}
