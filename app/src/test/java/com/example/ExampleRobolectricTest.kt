package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.Unit9Curriculum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ذاكرها صح", appName)
  }

  @Test
  fun `curriculum has 3 lessons and 5 quiz questions`() {
    assertEquals(3, Unit9Curriculum.lessons.size)
    assertEquals(5, Unit9Curriculum.quizQuestions.size)
    assertTrue(Unit9Curriculum.getSmartPlanSteps(1).isNotEmpty())
    assertTrue(Unit9Curriculum.getSmartPlanSteps(2).size == 4)
    assertTrue(Unit9Curriculum.getSmartPlanSteps(3).size == 2)
  }
}
