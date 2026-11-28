package com.example

import com.example.data.AssistantKnowledgeBase
import com.example.data.GradeLevel
import com.example.data.StudyTask
import com.example.data.Unit9Curriculum
import com.example.data.UserProgress
import com.example.data.UserProgressRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `only grade 1 and grade 2 exist without grade 3`() {
    assertEquals(2, GradeLevel.entries.size)
    assertEquals(GradeLevel.GRADE_1, GradeLevel.entries[0])
    assertEquals(GradeLevel.GRADE_2, GradeLevel.entries[1])
    assertEquals(3, Unit9Curriculum.unitsForGrade(GradeLevel.GRADE_1).size)
    assertEquals(4, Unit9Curriculum.unitsForGrade(GradeLevel.GRADE_2).size)
  }

  @Test
  fun `curriculum has lessons flashcards scenario labs and quiz questions`() {
    assertEquals(3, Unit9Curriculum.lessons.size)
    assertEquals(5, Unit9Curriculum.flashcards.size)
    assertEquals(3, Unit9Curriculum.workplaceScenario.size)
    assertEquals(4, Unit9Curriculum.virtualLabs.size)
    assertEquals(5, Unit9Curriculum.quizQuestions.size)
    Unit9Curriculum.quizQuestions.forEach { q ->
      assertTrue(q.options.size == 4)
      assertTrue(q.correctIndex in q.options.indices)
      assertTrue(q.wrongFeedback.isNotBlank())
    }
  }

  @Test
  fun `smart plan adapts to selected study hours`() {
    assertEquals(4, Unit9Curriculum.getSmartPlanSteps(1).size)
    assertEquals(4, Unit9Curriculum.getSmartPlanSteps(2).size)
    assertEquals(2, Unit9Curriculum.getSmartPlanSteps(3).size)
  }

  @Test
  fun `user progress tracks lesson star ratings and focus level`() {
    val progress = UserProgress(
      studentName = "أحمد",
      xpPoints = 85,
      lessonRatings = mapOf("lesson_1" to 5, "lesson_2" to 4)
    )
    assertEquals(5, progress.lessonRatings["lesson_1"])
    assertEquals("ممتاز", progress.focusLevelLabel)
  }

  @Test
  fun `assistant keyword matching answers DNS and Gateway queries`() {
    val (dnsTopic, dnsReply) = AssistantKnowledgeBase.answerQuestion("إيه هو الـ DNS؟")
    assertEquals("DNS", dnsTopic)
    assertTrue(dnsReply.contains("دفتر تليفونات"))

    val (gwTopic, gwReply) = AssistantKnowledgeBase.answerQuestion("مش فاهم الـ Gateway")
    assertEquals("Default Gateway", gwTopic)
    assertTrue(gwReply.contains("الباب"))
  }

  @Test
  fun `default study tasks and serialization round-trip preserve milestones`() {
    val tasks = Unit9Curriculum.defaultStudyTasks + StudyTask(
      id = "custom_1",
      title = "تطبيق عملي على Subnetting",
      category = "IPv4 / IPv6",
      dayTag = "اليوم",
      isCompleted = true,
      isCustom = true
    )
    assertEquals(7, tasks.size)
    val serialized = UserProgressRepository.serializeTasks(tasks)
    val deserialized = UserProgressRepository.deserializeTasks(serialized)
    assertEquals(tasks, deserialized)
  }

  @Test
  fun `personalized study plan generation and serialization round-trip`() {
    val plan = Unit9Curriculum.generatePersonalizedPlan("سارة", 3)
    assertEquals("سارة", plan.studentName)
    assertEquals(3, plan.dailyHours)
    assertEquals(2, plan.estimatedDays)
    assertTrue(plan.planTitle.contains("سارة"))
    assertEquals(2, plan.steps.size)

    val serializedSteps = UserProgressRepository.serializePlanSteps(plan.steps)
    val deserializedSteps = UserProgressRepository.deserializePlanSteps(serializedSteps)
    assertEquals(plan.steps, deserializedSteps)
  }

  @Test
  fun `corporate ctf terminal simulation uncovers flag on valid troubleshooting sequence`() {
    val ctf = Unit9Curriculum.ctfChallenges.first()
    val ipRes = Unit9Curriculum.executeCtfCommand(ctf.id, "ipconfig")
    assertTrue(ipRes.output.contains("10.20.30.1"))
    assertEquals(null, ipRes.discoveredFlag)

    val dnsRes = Unit9Curriculum.executeCtfCommand(ctf.id, "nslookup payroll.niletech.local")
    assertTrue(dnsRes.output.contains("10.20.30.50"))

    val flagRes = Unit9Curriculum.executeCtfCommand(ctf.id, "curl 10.20.30.50/flag")
    assertEquals(ctf.expectedFlag, flagRes.discoveredFlag)
    assertTrue(flagRes.output.contains(ctf.expectedFlag))
  }

  @Test
  fun `lab simulation validates virtual routing and IP settings before unlocking flag`() {
    val scenario = Unit9Curriculum.labSimulationScenarios.first()

    val brokenResult = Unit9Curriculum.evaluateLabNetworkConfig(scenario.id, scenario.brokenConfig)
    assertTrue(!brokenResult.isResolved)
    assertEquals(null, brokenResult.unlockedFlag)

    val fixedResult = Unit9Curriculum.evaluateLabNetworkConfig(scenario.id, scenario.recommendedConfig)
    assertTrue(fixedResult.isResolved)
    assertTrue(fixedResult.serverReachable)
    assertEquals(scenario.expectedFlag, fixedResult.unlockedFlag)
  }
}
