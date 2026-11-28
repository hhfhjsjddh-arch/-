package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "zakkerha_sah_prefs")

class UserProgressRepository(private val context: Context) {

    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val DAILY_HOURS = intPreferencesKey("daily_hours")
        val SELECTED_GRADE = stringPreferencesKey("selected_grade")
        val XP_POINTS = intPreferencesKey("xp_points")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val EXAMS_COMPLETED = intPreferencesKey("exams_completed")
        val TOTAL_CORRECT_ANSWERS = intPreferencesKey("total_correct_answers")
        val COMPLETED_LABS = stringSetPreferencesKey("completed_labs")
        val STUDY_TASKS_DATA = stringPreferencesKey("study_tasks_data")
        val AWARDED_TASK_IDS = stringSetPreferencesKey("awarded_task_ids")
        val SCENARIO_COMPLETED = booleanPreferencesKey("scenario_completed")
        val SMART_PLAN_TITLE = stringPreferencesKey("smart_plan_title")
        val SMART_PLAN_PACE = stringPreferencesKey("smart_plan_pace")
        val SMART_PLAN_DATA = stringPreferencesKey("smart_plan_data")
        val CAPTURED_FLAGS = stringSetPreferencesKey("captured_flags")
        val SOLVED_SIMULATIONS = stringSetPreferencesKey("solved_simulations")
        fun lessonRatingKey(lessonId: String) = intPreferencesKey("lesson_rating_$lessonId")
    }

    val userProgress: Flow<UserProgress> = context.dataStore.data.map { prefs ->
        val ratings = Unit9Curriculum.lessons.mapNotNull { lesson ->
            prefs[Keys.lessonRatingKey(lesson.id)]?.let { lesson.id to it }
        }.toMap()
        val serializedTasks = prefs[Keys.STUDY_TASKS_DATA]
        val tasks = if (serializedTasks == null) {
            Unit9Curriculum.defaultStudyTasks
        } else {
            deserializeTasks(serializedTasks)
        }
        val studentName = prefs[Keys.STUDENT_NAME] ?: ""
        val dailyHours = (prefs[Keys.DAILY_HOURS] ?: 2).coerceIn(1, 4)
        val gradeId = prefs[Keys.SELECTED_GRADE] ?: GradeLevel.GRADE_2.id
        val grade = GradeLevel.entries.firstOrNull { it.id == gradeId } ?: GradeLevel.GRADE_2

        val savedPlanSteps = prefs[Keys.SMART_PLAN_DATA]?.let(::deserializePlanSteps)
        val personalizedPlan = if (savedPlanSteps != null && savedPlanSteps.isNotEmpty()) {
            PersonalizedStudyPlan(
                studentName = studentName.ifBlank { "البطل" },
                dailyHours = dailyHours,
                planTitle = prefs[Keys.SMART_PLAN_TITLE] ?: Unit9Curriculum.getSmartPlanTitle(dailyHours),
                paceSummary = prefs[Keys.SMART_PLAN_PACE] ?: "",
                estimatedDays = savedPlanSteps.size,
                steps = savedPlanSteps
            )
        } else {
            Unit9Curriculum.generatePersonalizedPlan(studentName, dailyHours)
        }

        UserProgress(
            studentName = studentName,
            dailyHours = dailyHours,
            selectedGrade = grade,
            personalizedPlan = personalizedPlan,
            xpPoints = prefs[Keys.XP_POINTS] ?: 0,
            completedLessonIds = prefs[Keys.COMPLETED_LESSONS] ?: emptySet(),
            lessonRatings = ratings,
            studyTasks = tasks,
            completedLabIds = prefs[Keys.COMPLETED_LABS] ?: emptySet(),
            capturedFlags = prefs[Keys.CAPTURED_FLAGS] ?: emptySet(),
            solvedSimulationIds = prefs[Keys.SOLVED_SIMULATIONS] ?: emptySet(),
            bestQuizScore = prefs[Keys.BEST_QUIZ_SCORE],
            examsCompletedCount = prefs[Keys.EXAMS_COMPLETED] ?: 0,
            totalCorrectAnswers = prefs[Keys.TOTAL_CORRECT_ANSWERS] ?: 0,
            scenarioCompleted = prefs[Keys.SCENARIO_COMPLETED] ?: false,
            isLoaded = true
        )
    }

    suspend fun saveProfile(name: String, dailyHours: Int) {
        saveSmartOnboardingAndGeneratePlan(name = name, dailyHours = dailyHours, grade = null)
    }

    suspend fun saveSmartOnboardingAndGeneratePlan(
        name: String,
        dailyHours: Int,
        grade: GradeLevel? = null
    ): PersonalizedStudyPlan {
        val cleanName = name.trim()
        val normalizedHours = dailyHours.coerceIn(1, 4)
        val generatedPlan = Unit9Curriculum.generatePersonalizedPlan(cleanName, normalizedHours)

        context.dataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = cleanName
            prefs[Keys.DAILY_HOURS] = normalizedHours
            if (grade != null) {
                prefs[Keys.SELECTED_GRADE] = grade.id
            }
            prefs[Keys.SMART_PLAN_TITLE] = generatedPlan.planTitle
            prefs[Keys.SMART_PLAN_PACE] = generatedPlan.paceSummary
            prefs[Keys.SMART_PLAN_DATA] = serializePlanSteps(generatedPlan.steps)
        }
        return generatedPlan
    }

    suspend fun selectGrade(grade: GradeLevel) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_GRADE] = grade.id
        }
    }

    suspend fun applyCloudProfile(profile: FirestoreUserProfile) {
        val normalizedHours = profile.dailyHours.toInt().coerceIn(1, 4)
        val grade = GradeLevel.entries.firstOrNull { it.id == profile.selectedGrade } ?: GradeLevel.GRADE_2
        val generatedPlan = Unit9Curriculum.generatePersonalizedPlan(profile.studentName, normalizedHours)

        context.dataStore.edit { prefs ->
            if (profile.studentName.isNotBlank()) {
                prefs[Keys.STUDENT_NAME] = profile.studentName
                prefs[Keys.SMART_PLAN_TITLE] = generatedPlan.planTitle
                prefs[Keys.SMART_PLAN_PACE] = generatedPlan.paceSummary
                prefs[Keys.SMART_PLAN_DATA] = serializePlanSteps(generatedPlan.steps)
            }
            prefs[Keys.DAILY_HOURS] = normalizedHours
            prefs[Keys.SELECTED_GRADE] = grade.id
            prefs[Keys.XP_POINTS] = maxOf(prefs[Keys.XP_POINTS] ?: 0, profile.xpPoints.toInt())
            prefs[Keys.COMPLETED_LESSONS] = (prefs[Keys.COMPLETED_LESSONS] ?: emptySet()) + profile.completedLessonIds
            prefs[Keys.COMPLETED_LABS] = (prefs[Keys.COMPLETED_LABS] ?: emptySet()) + profile.completedLabIds
            prefs[Keys.CAPTURED_FLAGS] = (prefs[Keys.CAPTURED_FLAGS] ?: emptySet()) + profile.capturedFlags
            prefs[Keys.SOLVED_SIMULATIONS] = (prefs[Keys.SOLVED_SIMULATIONS] ?: emptySet()) + profile.solvedSimulationIds
            prefs[Keys.EXAMS_COMPLETED] = maxOf(prefs[Keys.EXAMS_COMPLETED] ?: 0, profile.examsCompletedCount.toInt())
            prefs[Keys.TOTAL_CORRECT_ANSWERS] = maxOf(prefs[Keys.TOTAL_CORRECT_ANSWERS] ?: 0, profile.totalCorrectAnswers.toInt())
            prefs[Keys.SCENARIO_COMPLETED] = (prefs[Keys.SCENARIO_COMPLETED] ?: false) || profile.scenarioCompleted
            if (profile.bestQuizScore >= 0) {
                val existingBest = prefs[Keys.BEST_QUIZ_SCORE]
                val cloudBest = profile.bestQuizScore.toInt()
                if (existingBest == null || cloudBest > existingBest) {
                    prefs[Keys.BEST_QUIZ_SCORE] = cloudBest
                }
            }
        }
    }

    suspend fun markLessonCompleted(lessonId: String) {
        context.dataStore.edit { prefs ->
            val currentCompleted = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            if (!currentCompleted.contains(lessonId)) {
                prefs[Keys.COMPLETED_LESSONS] = currentCompleted + lessonId
                val currentXp = prefs[Keys.XP_POINTS] ?: 0
                prefs[Keys.XP_POINTS] = currentXp + 10
            }
        }
    }

    suspend fun saveLessonRating(lessonId: String, rating: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.lessonRatingKey(lessonId)] = rating.coerceIn(1, 5)
        }
    }

    suspend fun markLabCompleted(labId: String): Boolean {
        var newlyCompleted = false
        context.dataStore.edit { prefs ->
            val currentLabs = prefs[Keys.COMPLETED_LABS] ?: emptySet()
            if (!currentLabs.contains(labId)) {
                newlyCompleted = true
                prefs[Keys.COMPLETED_LABS] = currentLabs + labId
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 15
            }
        }
        return newlyCompleted
    }

    suspend fun recordCapturedFlag(challengeId: String, xpReward: Int): Boolean {
        var newlyCaptured = false
        context.dataStore.edit { prefs ->
            val currentFlags = prefs[Keys.CAPTURED_FLAGS] ?: emptySet()
            if (!currentFlags.contains(challengeId)) {
                newlyCaptured = true
                prefs[Keys.CAPTURED_FLAGS] = currentFlags + challengeId
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + xpReward
            }
        }
        return newlyCaptured
    }

    suspend fun recordSolvedSimulation(scenarioId: String, bonusXp: Int): Boolean {
        var newlySolved = false
        context.dataStore.edit { prefs ->
            val currentSolved = prefs[Keys.SOLVED_SIMULATIONS] ?: emptySet()
            if (!currentSolved.contains(scenarioId)) {
                newlySolved = true
                prefs[Keys.SOLVED_SIMULATIONS] = currentSolved + scenarioId
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + bonusXp
            }
        }
        return newlySolved
    }

    suspend fun toggleTaskCompletion(taskId: String): Boolean {
        var newlyCompletedWithXp = false
        context.dataStore.edit { prefs ->
            val currentTasks = prefs[Keys.STUDY_TASKS_DATA]?.let(::deserializeTasks)
                ?: Unit9Curriculum.defaultStudyTasks
            val awardedIds = prefs[Keys.AWARDED_TASK_IDS] ?: emptySet()

            val updatedTasks = currentTasks.map { task ->
                if (task.id == taskId) {
                    val nowDone = !task.isCompleted
                    if (nowDone && !awardedIds.contains(taskId)) {
                        newlyCompletedWithXp = true
                        prefs[Keys.AWARDED_TASK_IDS] = awardedIds + taskId
                        prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 5
                    }
                    task.copy(isCompleted = nowDone)
                } else {
                    task
                }
            }
            prefs[Keys.STUDY_TASKS_DATA] = serializeTasks(updatedTasks)
        }
        return newlyCompletedWithXp
    }

    suspend fun addCustomTask(title: String, category: String, dayTag: String) {
        val cleanTitle = title.trim().replace("\n", " ")
        if (cleanTitle.isEmpty()) return
        val newTask = StudyTask(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            category = category.trim().ifEmpty { "IP & Routing" },
            dayTag = dayTag.trim().ifEmpty { "اليوم" },
            isCompleted = false,
            isCustom = true
        )
        context.dataStore.edit { prefs ->
            val currentTasks = prefs[Keys.STUDY_TASKS_DATA]?.let(::deserializeTasks)
                ?: Unit9Curriculum.defaultStudyTasks
            prefs[Keys.STUDY_TASKS_DATA] = serializeTasks(listOf(newTask) + currentTasks)
        }
    }

    suspend fun deleteTask(taskId: String) {
        context.dataStore.edit { prefs ->
            val currentTasks = prefs[Keys.STUDY_TASKS_DATA]?.let(::deserializeTasks)
                ?: Unit9Curriculum.defaultStudyTasks
            val filtered = currentTasks.filterNot { it.id == taskId }
            prefs[Keys.STUDY_TASKS_DATA] = serializeTasks(filtered)
        }
    }

    suspend fun resetDefaultTasks() {
        context.dataStore.edit { prefs ->
            prefs[Keys.STUDY_TASKS_DATA] = serializeTasks(Unit9Curriculum.defaultStudyTasks)
        }
    }

    suspend fun addXpAndCorrectAnswer(xpAmount: Int) {
        context.dataStore.edit { prefs ->
            if (xpAmount > 0) {
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + xpAmount
            }
            prefs[Keys.TOTAL_CORRECT_ANSWERS] = (prefs[Keys.TOTAL_CORRECT_ANSWERS] ?: 0) + 1
        }
    }

    suspend fun recordQuizScore(score: Int) {
        context.dataStore.edit { prefs ->
            val previousBest = prefs[Keys.BEST_QUIZ_SCORE]
            if (previousBest == null || score > previousBest) {
                prefs[Keys.BEST_QUIZ_SCORE] = score
            }
            prefs[Keys.EXAMS_COMPLETED] = (prefs[Keys.EXAMS_COMPLETED] ?: 0) + 1
        }
    }

    suspend fun markScenarioCompleted() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SCENARIO_COMPLETED] = true
            prefs[Keys.EXAMS_COMPLETED] = (prefs[Keys.EXAMS_COMPLETED] ?: 0) + 1
        }
    }

    companion object {
        private const val RECORD_SEP = "\u001E"
        private const val FIELD_SEP = "\u001F"

        fun serializeTasks(tasks: List<StudyTask>): String {
            return tasks.joinToString(RECORD_SEP) { task ->
                listOf(
                    task.id.replace(FIELD_SEP, " ").replace(RECORD_SEP, " "),
                    task.title.replace(FIELD_SEP, " ").replace(RECORD_SEP, " "),
                    task.category.replace(FIELD_SEP, " ").replace(RECORD_SEP, " "),
                    task.dayTag.replace(FIELD_SEP, " ").replace(RECORD_SEP, " "),
                    task.isCompleted.toString(),
                    task.isCustom.toString()
                ).joinToString(FIELD_SEP)
            }
        }

        fun deserializeTasks(raw: String): List<StudyTask> {
            if (raw.isEmpty()) return emptyList()
            return raw.split(RECORD_SEP).mapNotNull { record ->
                val parts = record.split(FIELD_SEP)
                if (parts.size < 6) return@mapNotNull null
                StudyTask(
                    id = parts[0],
                    title = parts[1],
                    category = parts[2],
                    dayTag = parts[3],
                    isCompleted = parts[4].toBooleanStrictOrNull() ?: false,
                    isCustom = parts[5].toBooleanStrictOrNull() ?: false
                )
            }
        }

        fun serializePlanSteps(steps: List<SmartPlanStep>): String {
            return steps.joinToString(RECORD_SEP) { step ->
                listOf(
                    step.dayLabel.replace(FIELD_SEP, " ").replace(RECORD_SEP, " "),
                    step.topic.replace(FIELD_SEP, " ").replace(RECORD_SEP, " "),
                    step.durationHint.replace(FIELD_SEP, " ").replace(RECORD_SEP, " ")
                ).joinToString(FIELD_SEP)
            }
        }

        fun deserializePlanSteps(raw: String): List<SmartPlanStep> {
            if (raw.isEmpty()) return emptyList()
            return raw.split(RECORD_SEP).mapNotNull { record ->
                val parts = record.split(FIELD_SEP)
                if (parts.size < 3) return@mapNotNull null
                SmartPlanStep(
                    dayLabel = parts[0],
                    topic = parts[1],
                    durationHint = parts[2]
                )
            }
        }
    }
}
