package com.bernardotxr.gymassistant.data

data class Exercise(val id: String, val name: String, val muscle: String, val equipment: String)

object Catalog {
    val exercises = listOf(
        Exercise("machine-chest-press", "Chest press", "Chest", "Machine"),
        Exercise("pec-deck", "Pec fly", "Chest", "Machine"),
        Exercise("cable-crossover-high", "Crossover · High", "Chest", "Cable"),
        Exercise("cable-crossover-middle", "Crossover · Middle", "Chest", "Cable"),
        Exercise("cable-crossover-low", "Crossover · Low", "Chest", "Cable"),
        Exercise("push-up", "Push-up", "Chest", "Bodyweight"),
        Exercise("incline-push-up", "Incline push-up", "Chest", "Bodyweight"),
        Exercise("chest-dip", "Chest dip", "Chest", "Bodyweight"),
        Exercise("lat-pulldown", "Lat pulldown", "Back", "Machine"),
        Exercise("seated-row", "Seated row", "Back", "Machine"),
        Exercise("assisted-pull-up", "Assisted pull-up", "Back", "Machine"),
        Exercise("pull-up", "Pull-up", "Back", "Bodyweight"),
        Exercise("straight-arm-pulldown", "Straight-arm pulldown", "Back", "Cable"),
        Exercise("machine-shoulder-press", "Shoulder press", "Shoulders", "Machine"),
        Exercise("cable-lateral-raise", "Lateral raise", "Shoulders", "Cable"),
        Exercise("cable-front-raise", "Front raise", "Shoulders", "Cable"),
        Exercise("reverse-pec-deck", "Reverse pec fly", "Shoulders", "Machine"),
        Exercise("cable-curl", "Cable curl", "Biceps", "Cable"),
        Exercise("single-arm-high-cable-curl", "High cable curl", "Biceps", "Cable · 1 arm"),
        Exercise("chin-up", "Chin-up", "Biceps", "Bodyweight"),
        Exercise("tricep-pushdown", "Triceps pushdown", "Triceps", "Cable"),
        Exercise("overhead-cable-triceps-extension", "Overhead triceps extension", "Triceps", "Cable"),
        Exercise("assisted-dip", "Assisted dip", "Triceps", "Machine"),
        Exercise("dip", "Dip", "Triceps", "Bodyweight"),
        Exercise("leg-press", "Leg press", "Quads", "Machine"),
        Exercise("bodyweight-squat", "Squat", "Quads", "Bodyweight"),
        Exercise("forward-lunge", "Forward lunge", "Quads", "Bodyweight"),
        Exercise("towel-hamstring-curl", "Sliding hamstring curl", "Hamstrings", "Towel"),
        Exercise("back-extension", "Back extension", "Lower back", "Bench"),
        Exercise("glute-bridge", "Glute bridge", "Glutes", "Bodyweight"),
        Exercise("hip-abduction-machine", "Hip abduction", "Glutes", "Machine"),
        Exercise("hip-adduction-machine", "Hip adduction", "Adductors", "Machine"),
        Exercise("calf-raise", "Calf raise", "Calves", "Bodyweight"),
        Exercise("single-leg-calf-raise", "Single-leg calf raise", "Calves", "Bodyweight"),
        Exercise("crunch", "Crunch", "Core", "Bodyweight"),
        Exercise("reverse-crunch", "Reverse crunch", "Core", "Bodyweight"),
        Exercise("bicycle-crunch", "Bicycle crunch", "Core", "Bodyweight"),
        Exercise("plank", "Plank", "Core", "Bodyweight"),
        Exercise("side-plank", "Side plank", "Core", "Bodyweight"),
        Exercise("dead-bug", "Dead bug", "Core", "Bodyweight"),
        Exercise("hanging-knee-raise", "Hanging knee raise", "Core", "Pull-up bar")
    )
    val muscles = exercises.map { it.muscle }.distinct()
    val byId = exercises.associateBy { it.id }

    // Keep retired exercises editable in sessions that already contain them.
    fun withPreviouslyLogged(previous: List<SessionExerciseEntity>): List<Exercise> =
        exercises + previous.filter { it.exerciseId !in byId }.map {
            Exercise(it.exerciseId, it.exerciseName, it.primaryMuscle, "Previously logged")
        }.distinctBy { it.id }
}

object ActivityType {
    const val GYM = "gym"
    const val RUN = "run"
    const val BIKE = "bike"
    const val VOLLEY = "volley"
    val all = setOf(GYM, RUN, BIKE, VOLLEY)
}
