package com.bernardotxr.gymassistant

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bernardotxr.gymassistant.data.Catalog
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun bottomNavigationStaysAboveSystemNavigationAndWorks() {
        app.waitForIdle()
        val decor = app.activity.window.decorView
        val inset = ViewCompat.getRootWindowInsets(decor)
            ?.getInsets(WindowInsetsCompat.Type.navigationBars())?.bottom ?: 0
        val bottom = app.onNodeWithText("Analysis").getUnclippedBoundsInRoot().bottom.value *
            app.activity.resources.displayMetrics.density
        assertTrue("Analysis label overlaps the system navigation area", bottom <= decor.height - inset + 1f)
        app.onNodeWithText("Analysis").assertIsDisplayed().performClick()
        app.onNodeWithText("Calendar").assertIsDisplayed().performClick()
    }

    @Test fun everySelectableExerciseHasTwoLocalIllustrations() {
        val assets = InstrumentationRegistry.getInstrumentation().targetContext.assets
        Catalog.exercises.forEach { exercise ->
            listOf(1, 3).forEach { frame ->
                assets.open("exercises/${exercise.id}-$frame.svg").use { assertTrue(it.read() >= 0) }
            }
        }
    }
}
