package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppScreen
import com.example.data.AssistantRole
import com.example.data.ChatMessage
import com.example.data.CloudSyncRepository
import com.example.data.GeminiChatService
import com.example.data.GeminiModelTier
import com.example.data.GradeLevel
import com.example.data.MainTab
import com.example.data.StudyTask
import com.example.data.Unit9Curriculum
import com.example.data.UserProgress
import com.example.data.UserProgressRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isCurrentAnswered: Boolean = false,
    val isCurrentCorrect: Boolean = false,
    val score: Int = 0,
    val earnedXpInSession: Int = 0,
    val isFinished: Boolean = false
)

data class ScenarioUiState(
    val currentStepIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val feedbackText: String? = null,
    val isStepSolved: Boolean = false,
    val earnedXp: Int = 0,
    val isFinished: Boolean = false
)

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.ONBOARDING,
    val selectedTab: MainTab = MainTab.HOME,
    val activeGradeUnits: GradeLevel = GradeLevel.GRADE_2,
    val progress: UserProgress = UserProgress(),
    val quizState: QuizUiState = QuizUiState(),
    val scenarioState: ScenarioUiState = ScenarioUiState(),
    val activeLabId: String? = null,
    val activeCtfId: String? = null,
    val ctfFeedbackMessage: String? = null,
    val ctfFeedbackIsError: Boolean = false,
    val simulationFeedbackMessage: String? = null,
    val simulationFeedbackIsError: Boolean = false,
    val chatMessages: List<ChatMessage> = listOf(WELCOME_CHAT_MESSAGE),
    val selectedModelTier: GeminiModelTier = GeminiModelTier.GENERAL,
    val selectedAssistantRole: AssistantRole = AssistantRole.TUTOR,
    val streamingReplyText: String? = null,
    val isAssistantTyping: Boolean = false,
    val chatErrorMessage: String? = null,
    val cloudSyncError: String? = null,
    val confettiTrigger: Int = 0,
    val confettiMessage: String? = null,
    val hasAutoRouted: Boolean = false
) {
    companion object {
        val WELCOME_CHAT_MESSAGE = ChatMessage(
            id = "welcome_msg",
            text = "أهلاً بك يا بطل في مساعد ذاكرها صح المدعوم بـ Gemini 🤖! اختر دور المساعد ومستوى النموذج، واسألني أي سؤال في الشبكات وأمن المعلومات (IPv4, IPv6, DNS, ARP, Default Gateway, CTF).",
            isFromUser = false,
            matchedTopic = "Gemini • مساعد الشبكات"
        )
    }
}

class ZakkerhaViewModel(
    private val repository: UserProgressRepository,
    private val cloudRepository: CloudSyncRepository,
    private val geminiChatService: GeminiChatService,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var hasSeededCloud = false
    private var cloudTasksSnapshot: List<StudyTask>? = null

    init {
        observeLocalProgress()
        observeCloudProfile()
        observeCloudTasks()
        observeCloudChatHistory()
    }

    private fun observeLocalProgress() {
        viewModelScope.launch {
            repository.userProgress.collect { localProgress ->
                val effectiveTasks = cloudTasksSnapshot ?: localProgress.studyTasks
                val mergedProgress = localProgress.copy(studyTasks = effectiveTasks)

                _uiState.update { state ->
                    val nextScreen = if (!state.hasAutoRouted && mergedProgress.isLoaded) {
                        if (mergedProgress.isOnboarded) AppScreen.MAIN_TABS else AppScreen.ONBOARDING
                    } else {
                        state.currentScreen
                    }
                    state.copy(
                        progress = mergedProgress,
                        activeGradeUnits = mergedProgress.selectedGrade,
                        currentScreen = nextScreen,
                        hasAutoRouted = state.hasAutoRouted || mergedProgress.isLoaded
                    )
                }

                if (mergedProgress.isLoaded && !hasSeededCloud) {
                    hasSeededCloud = true
                    seedCloudIfNeeded(mergedProgress)
                }
            }
        }
    }

    private fun seedCloudIfNeeded(localProgress: UserProgress) {
        viewModelScope.launch {
            cloudRepository.seedDefaultTasksIfEmpty(currentUserId, localProgress.studyTasks)
                .onFailure { err ->
                    _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
                }
        }
    }

    private fun observeCloudProfile() {
        viewModelScope.launch {
            cloudRepository.observeUserProfile(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Cloud profile listener error", rootError)
                    _uiState.update {
                        it.copy(cloudSyncError = rootError.localizedMessage ?: "تعذر مزامنة الملف الشخصي سحابياً.")
                    }
                }
                .collect { cloudProfile ->
                    if (cloudProfile != null) {
                        repository.applyCloudProfile(cloudProfile)
                    } else {
                        val localNow = repository.userProgress.first()
                        cloudRepository.saveUserProfile(currentUserId, localNow)
                            .onFailure { err ->
                                _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
                            }
                    }
                }
        }
    }

    private fun observeCloudTasks() {
        viewModelScope.launch {
            cloudRepository.observeTasks(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Cloud tasks listener error", rootError)
                    _uiState.update {
                        it.copy(cloudSyncError = rootError.localizedMessage ?: "تعذر مزامنة المهام سحابياً.")
                    }
                }
                .collect { cloudTasks ->
                    if (cloudTasks.isNotEmpty()) {
                        cloudTasksSnapshot = cloudTasks
                        _uiState.update { state ->
                            state.copy(
                                progress = state.progress.copy(studyTasks = cloudTasks),
                                cloudSyncError = null
                            )
                        }
                    }
                }
        }
    }

    private fun observeCloudChatHistory() {
        viewModelScope.launch {
            cloudRepository.observeChatMessages(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Cloud chat listener error", rootError)
                    _uiState.update {
                        it.copy(chatErrorMessage = rootError.localizedMessage ?: "تعذر تحميل سجل المحادثة السحابي.")
                    }
                }
                .collect { cloudMsgs ->
                    val displayed = if (cloudMsgs.isEmpty()) {
                        listOf(MainUiState.WELCOME_CHAT_MESSAGE)
                    } else {
                        cloudMsgs
                    }
                    _uiState.update { it.copy(chatMessages = displayed) }
                }
        }
    }

    private fun syncCurrentProgressToCloud() {
        viewModelScope.launch {
            val latest = repository.userProgress.first()
            cloudRepository.saveUserProfile(currentUserId, latest)
                .onFailure { err ->
                    _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
                }
        }
    }

    fun dismissCloudSyncError() {
        _uiState.update { it.copy(cloudSyncError = null) }
    }

    fun completeOnboarding(
        name: String,
        dailyHours: Int,
        grade: GradeLevel = _uiState.value.progress.selectedGrade
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.saveSmartOnboardingAndGeneratePlan(
                name = trimmed,
                dailyHours = dailyHours,
                grade = grade
            )
            syncCurrentProgressToCloud()
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.MAIN_TABS,
                    selectedTab = MainTab.HOME,
                    activeGradeUnits = grade,
                    confettiTrigger = it.confettiTrigger + 1,
                    confettiMessage = "خطتك الذكية جاهزة يا $trimmed!"
                )
            }
        }
    }

    fun openSmartOnboarding() {
        _uiState.update { it.copy(currentScreen = AppScreen.ONBOARDING) }
    }

    fun updateProfile(name: String, dailyHours: Int) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.saveProfile(trimmed, dailyHours)
            syncCurrentProgressToCloud()
        }
    }

    fun selectMainTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.MAIN_TABS,
                selectedTab = tab
            )
        }
    }

    fun openGradeUnits(grade: GradeLevel) {
        viewModelScope.launch {
            repository.selectGrade(grade)
            syncCurrentProgressToCloud()
        }
        _uiState.update {
            it.copy(
                activeGradeUnits = grade,
                currentScreen = AppScreen.GRADE_UNITS
            )
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen == AppScreen.QUIZ) {
            _uiState.update {
                it.copy(
                    currentScreen = screen,
                    quizState = QuizUiState()
                )
            }
        } else {
            _uiState.update { it.copy(currentScreen = screen) }
        }
    }

    fun navigateBackToMainTabs(tab: MainTab = _uiState.value.selectedTab) {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.MAIN_TABS,
                selectedTab = tab
            )
        }
    }

    fun markLessonCompleted(lessonId: String) {
        val alreadyDone = _uiState.value.progress.completedLessonIds.contains(lessonId)
        val lessonTitle = Unit9Curriculum.lessons.firstOrNull { it.id == lessonId }?.title ?: "الدرس"
        viewModelScope.launch {
            repository.markLessonCompleted(lessonId)
            syncCurrentProgressToCloud()
            if (!alreadyDone) {
                _uiState.update {
                    it.copy(
                        confettiTrigger = it.confettiTrigger + 1,
                        confettiMessage = "أتممت درس $lessonTitle بنجاح! +10 XP"
                    )
                }
            }
        }
    }

    fun rateLesson(lessonId: String, rating: Int) {
        viewModelScope.launch {
            repository.saveLessonRating(lessonId, rating)
        }
    }

    fun openLabExperiment(labId: String) {
        _uiState.update { it.copy(activeLabId = labId) }
    }

    fun closeLabExperiment() {
        _uiState.update { it.copy(activeLabId = null) }
    }

    fun completeLabExperiment(labId: String) {
        viewModelScope.launch {
            val newlyDone = repository.markLabCompleted(labId)
            syncCurrentProgressToCloud()
            _uiState.update {
                it.copy(
                    activeLabId = null,
                    confettiTrigger = if (newlyDone) it.confettiTrigger + 1 else it.confettiTrigger
                )
            }
        }
    }

    fun openCtfChallenge(challengeId: String) {
        _uiState.update {
            it.copy(
                activeCtfId = challengeId,
                ctfFeedbackMessage = null,
                ctfFeedbackIsError = false
            )
        }
    }

    fun closeCtfChallenge() {
        _uiState.update {
            it.copy(
                activeCtfId = null,
                ctfFeedbackMessage = null,
                ctfFeedbackIsError = false
            )
        }
    }

    fun submitCtfFlag(challengeId: String, enteredFlag: String) {
        val challenge = Unit9Curriculum.ctfChallenges.firstOrNull { it.id == challengeId } ?: return
        val normalizedEntered = enteredFlag.trim()
        if (normalizedEntered.equals(challenge.expectedFlag, ignoreCase = true)) {
            viewModelScope.launch {
                val newlyCaptured = repository.recordCapturedFlag(challenge.id, challenge.xpReward)
                syncCurrentProgressToCloud()
                _uiState.update {
                    it.copy(
                        ctfFeedbackMessage = if (newlyCaptured) {
                            "عاش يا مهندس! تم إغلاق تذكرة ${challenge.ticketCode} بنجاح وحصلت على +${challenge.xpReward} XP 🏆"
                        } else {
                            "علم صحيح! تم توثيق حل تذكرة ${challenge.ticketCode} بنجاح ✓"
                        },
                        ctfFeedbackIsError = false,
                        confettiTrigger = it.confettiTrigger + 1
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    ctfFeedbackMessage = "العلم غير صحيح! نفّذ الأوامر في التيرمينال لحد ما توصل لسطر FLAG: ZAKKERHA{...}",
                    ctfFeedbackIsError = true
                )
            }
        }
    }

    fun clearSimulationFeedback() {
        _uiState.update {
            it.copy(
                simulationFeedbackMessage = null,
                simulationFeedbackIsError = false
            )
        }
    }

    fun submitLabSimulationFlag(scenarioId: String, enteredFlag: String) {
        val scenario = Unit9Curriculum.labSimulationScenarios.firstOrNull { it.id == scenarioId } ?: return
        val normalized = enteredFlag.trim()
        if (normalized.equals(scenario.expectedFlag, ignoreCase = true)) {
            viewModelScope.launch {
                val newlySolved = repository.recordSolvedSimulation(scenario.id, scenario.bonusXp)
                syncCurrentProgressToCloud()
                _uiState.update {
                    it.copy(
                        simulationFeedbackMessage = if (newlySolved) {
                            "بطل! تم حل العطل في ${scenario.ticketCode} واستخراج العلم +${scenario.bonusXp} XP إضافية 🏆"
                        } else {
                            "تم التحقق من العلم! تذكرة ${scenario.ticketCode} محلولة بالكامل ✓"
                        },
                        simulationFeedbackIsError = false,
                        confettiTrigger = it.confettiTrigger + 1
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    simulationFeedbackMessage = "العلم غير مطابق! اضبط إعدادات الـ IP والتوجيه ثم اضغط \"تطبيق الإعدادات وفحص الشبكة\" لاستخراج العلم.",
                    simulationFeedbackIsError = true
                )
            }
        }
    }

    fun toggleTask(taskId: String) {
        val existingTask = _uiState.value.progress.studyTasks.firstOrNull { it.id == taskId }
        val nowCompleted = !(existingTask?.isCompleted ?: false)
        viewModelScope.launch {
            val awarded = repository.toggleTaskCompletion(taskId)
            cloudRepository.toggleTask(currentUserId, taskId, nowCompleted)
                .onFailure { err ->
                    _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
                }
            syncCurrentProgressToCloud()
            if (awarded) {
                _uiState.update { it.copy(confettiTrigger = it.confettiTrigger + 1) }
            }
        }
    }

    fun addCustomTask(title: String, category: String, dayTag: String) {
        viewModelScope.launch {
            repository.addCustomTask(title, category, dayTag)
            cloudRepository.addCustomTask(currentUserId, title, category, dayTag)
                .onFailure { err ->
                    _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
                }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
            cloudRepository.deleteTask(currentUserId, taskId)
                .onFailure { err ->
                    _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
                }
        }
    }

    fun resetDefaultTasks() {
        viewModelScope.launch {
            repository.resetDefaultTasks()
            cloudRepository.resetDefaultTasks(currentUserId)
                .onFailure { err ->
                    _uiState.update { it.copy(cloudSyncError = err.localizedMessage) }
                }
        }
    }

    fun selectQuizAnswer(optionIndex: Int) {
        val currentQuiz = _uiState.value.quizState
        if (currentQuiz.isCurrentAnswered || currentQuiz.isFinished) return

        val question = Unit9Curriculum.quizQuestions[currentQuiz.currentQuestionIndex]
        val isCorrect = optionIndex == question.correctIndex

        _uiState.update { state ->
            state.copy(
                quizState = currentQuiz.copy(
                    selectedOptionIndex = optionIndex,
                    isCurrentAnswered = true,
                    isCurrentCorrect = isCorrect,
                    score = if (isCorrect) currentQuiz.score + 1 else currentQuiz.score,
                    earnedXpInSession = if (isCorrect) currentQuiz.earnedXpInSession + 10 else currentQuiz.earnedXpInSession
                ),
                confettiTrigger = if (isCorrect) state.confettiTrigger + 1 else state.confettiTrigger,
                confettiMessage = if (isCorrect) "إجابة صحيحة! +10 XP" else state.confettiMessage
            )
        }

        if (isCorrect) {
            viewModelScope.launch {
                repository.addXpAndCorrectAnswer(10)
                syncCurrentProgressToCloud()
            }
        }
    }

    fun nextQuizQuestion() {
        val currentQuiz = _uiState.value.quizState
        val total = Unit9Curriculum.quizQuestions.size
        if (currentQuiz.currentQuestionIndex + 1 < total) {
            _uiState.update {
                it.copy(
                    quizState = currentQuiz.copy(
                        currentQuestionIndex = currentQuiz.currentQuestionIndex + 1,
                        selectedOptionIndex = null,
                        isCurrentAnswered = false,
                        isCurrentCorrect = false
                    )
                )
            }
        } else {
            viewModelScope.launch {
                repository.recordQuizScore(currentQuiz.score)
                syncCurrentProgressToCloud()
            }
            _uiState.update {
                val passed = currentQuiz.score >= 3
                it.copy(
                    quizState = currentQuiz.copy(isFinished = true),
                    confettiTrigger = if (passed) it.confettiTrigger + 1 else it.confettiTrigger,
                    confettiMessage = if (passed) "مبروك! نجحت في الاختبار (${currentQuiz.score}/$total)" else it.confettiMessage
                )
            }
        }
    }

    fun restartQuiz() {
        _uiState.update { it.copy(quizState = QuizUiState()) }
    }

    fun selectScenarioOption(optionIndex: Int) {
        val currentScenario = _uiState.value.scenarioState
        if (currentScenario.isStepSolved || currentScenario.isFinished) return

        val step = Unit9Curriculum.workplaceScenario[currentScenario.currentStepIndex]
        val option = step.options.getOrNull(optionIndex) ?: return

        val xpGain = if (option.isCorrect) 10 else 0
        _uiState.update { state ->
            state.copy(
                scenarioState = currentScenario.copy(
                    selectedOptionIndex = optionIndex,
                    feedbackText = option.feedback,
                    isStepSolved = option.isCorrect,
                    earnedXp = currentScenario.earnedXp + xpGain
                ),
                confettiTrigger = if (option.isCorrect) state.confettiTrigger + 1 else state.confettiTrigger
            )
        }

        if (option.isCorrect) {
            viewModelScope.launch {
                repository.addXpAndCorrectAnswer(xpGain)
                syncCurrentProgressToCloud()
            }
        }
    }

    fun nextScenarioStep() {
        val currentScenario = _uiState.value.scenarioState
        val totalSteps = Unit9Curriculum.workplaceScenario.size
        if (currentScenario.currentStepIndex + 1 < totalSteps) {
            _uiState.update {
                it.copy(
                    scenarioState = currentScenario.copy(
                        currentStepIndex = currentScenario.currentStepIndex + 1,
                        selectedOptionIndex = null,
                        feedbackText = null,
                        isStepSolved = false
                    )
                )
            }
        } else {
            viewModelScope.launch {
                repository.markScenarioCompleted()
                syncCurrentProgressToCloud()
            }
            _uiState.update {
                it.copy(
                    scenarioState = currentScenario.copy(isFinished = true),
                    confettiTrigger = it.confettiTrigger + 1,
                    confettiMessage = "عاش يا مهندس! حلّيت السيناريو العملي بنجاح"
                )
            }
        }
    }

    fun restartScenario() {
        _uiState.update { it.copy(scenarioState = ScenarioUiState()) }
    }

    fun selectModelTier(tier: GeminiModelTier) {
        _uiState.update { it.copy(selectedModelTier = tier, chatErrorMessage = null) }
    }

    fun selectAssistantRole(role: AssistantRole) {
        _uiState.update { it.copy(selectedAssistantRole = role, chatErrorMessage = null) }
    }

    fun clearChatError() {
        _uiState.update { it.copy(chatErrorMessage = null) }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            cloudRepository.clearChatHistory(currentUserId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            chatMessages = listOf(MainUiState.WELCOME_CHAT_MESSAGE),
                            streamingReplyText = null,
                            chatErrorMessage = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(chatErrorMessage = err.localizedMessage ?: "تعذر مسح سجل المحادثة.")
                    }
                }
        }
    }

    fun sendChatMessage(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || _uiState.value.isAssistantTyping) return

        val tier = _uiState.value.selectedModelTier
        val role = _uiState.value.selectedAssistantRole
        val priorHistory = _uiState.value.chatMessages

        _uiState.update {
            it.copy(
                isAssistantTyping = true,
                streamingReplyText = "",
                chatErrorMessage = null
            )
        }

        viewModelScope.launch {
            val saveUserResult = cloudRepository.saveChatMessage(
                userId = currentUserId,
                text = trimmed,
                fromUser = true,
                tier = tier,
                role = role,
                badgeLabel = ""
            )
            saveUserResult.onFailure { err ->
                Log.w(TAG, "Failed saving user message to Firestore", err)
            }

            var finalReply = ""
            try {
                geminiChatService.streamReply(
                    tier = tier,
                    role = role,
                    priorHistory = priorHistory,
                    userMessage = trimmed
                ).collect { partialText ->
                    finalReply = partialText
                    _uiState.update { it.copy(streamingReplyText = partialText) }
                }

                val badge = "${role.title} • ${tier.shortBadge}"
                cloudRepository.saveChatMessage(
                    userId = currentUserId,
                    text = finalReply,
                    fromUser = false,
                    tier = tier,
                    role = role,
                    badgeLabel = badge
                ).onFailure { err ->
                    _uiState.update {
                        it.copy(chatErrorMessage = err.localizedMessage ?: "تعذر حفظ الرد سحابياً.")
                    }
                }

                _uiState.update {
                    it.copy(
                        isAssistantTyping = false,
                        streamingReplyText = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat inference failed", e)
                _uiState.update {
                    it.copy(
                        isAssistantTyping = false,
                        streamingReplyText = null,
                        chatErrorMessage = e.localizedMessage ?: "حدث خطأ أثناء الاتصال بـ Gemini."
                    )
                }
            }
        }
    }

    private companion object {
        const val TAG = "ZakkerhaVM"
    }
}
