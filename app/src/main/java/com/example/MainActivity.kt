package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppScreen
import com.example.data.CloudSyncRepository
import com.example.data.GeminiChatService
import com.example.data.MainTab
import com.example.data.Unit9Curriculum
import com.example.data.UserProgressRepository
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutFromGoogleAndFirebase
import com.example.ui.components.BottomMainNavBar
import com.example.ui.components.ConfettiAnimation
import com.example.ui.components.CtfMissionDialog
import com.example.ui.components.FreeInitiativeBanner
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExamsTabScreen
import com.example.ui.screens.GradeUnitsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SmartOnboardingScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.VirtualLabScreen
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleContainer
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.SkyBackground
import com.example.ui.theme.ZakkerhaSahTheme
import com.example.ui.viewmodel.ZakkerhaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ZakkerhaSahTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ZakkerhaRootGate()
                }
            }
        }
    }
}

@Composable
fun ZakkerhaRootGate(
    auth: FirebaseAuth = Firebase.auth
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            ZakkerhaSahApp(
                currentUserId = user.uid,
                userEmail = user.email,
                onSignOut = {
                    signOutFromGoogleAndFirebase(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }
            )
        }
    }
}

@Composable
fun ZakkerhaSahApp(
    currentUserId: String,
    userEmail: String? = null,
    onSignOut: () -> Unit = {},
    viewModel: ZakkerhaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ZakkerhaViewModel(
                    repository = UserProgressRepository(app.applicationContext),
                    cloudRepository = CloudSyncRepository(db),
                    geminiChatService = GeminiChatService(),
                    currentUserId = currentUserId
                )
            }
        }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = SkyBackground,
            topBar = {
                FreeInitiativeBanner(
                    showGamificationStrip = uiState.progress.isLoaded && uiState.currentScreen != AppScreen.ONBOARDING,
                    xpPoints = uiState.progress.xpPoints,
                    completedLessons = uiState.progress.completedLessonIds.size,
                    totalLessons = Unit9Curriculum.lessons.size
                )
            },
            bottomBar = {
                if (uiState.progress.isLoaded && uiState.currentScreen == AppScreen.MAIN_TABS) {
                    BottomMainNavBar(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = { tab -> viewModel.selectMainTab(tab) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                BrandPurpleContainer.copy(alpha = 0.25f),
                                SkyBackground,
                                Color(0xFFF1F5F9)
                            )
                        )
                    )
                    .padding(innerPadding)
            ) {
                if (!uiState.progress.isLoaded) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BrandPurple)
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (!uiState.cloudSyncError.isNullOrBlank()) {
                            Surface(
                                color = ErrorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = uiState.cloudSyncError!!,
                                        color = OnErrorContainer,
                                        fontSize = 12.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { viewModel.dismissCloudSyncError() }) {
                                        Text("إغلاق", color = OnErrorContainer)
                                    }
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = uiState.currentScreen to uiState.selectedTab,
                            transitionSpec = {
                                (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 12 }) togetherWith
                                    (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 12 })
                            },
                            label = "screen_transition",
                            modifier = Modifier.weight(1f)
                        ) { (screen, tab) ->
                            Column(modifier = Modifier.fillMaxSize()) {
                                when (screen) {
                                    AppScreen.ONBOARDING -> SmartOnboardingScreen(
                                        initialName = uiState.progress.studentName,
                                        initialHours = uiState.progress.dailyHours,
                                        initialGrade = uiState.progress.selectedGrade,
                                        canNavigateBack = uiState.progress.isOnboarded,
                                        onBack = { viewModel.navigateBackToMainTabs() },
                                        onStartClicked = { name, hours, grade ->
                                            viewModel.completeOnboarding(name, hours, grade)
                                        }
                                    )
                                    AppScreen.MAIN_TABS -> when (tab) {
                                        MainTab.HOME -> HomeScreen(
                                            progress = uiState.progress,
                                            onSelectGrade = { grade -> viewModel.openGradeUnits(grade) },
                                            onStartJourneyNow = { viewModel.navigateTo(AppScreen.LESSONS) },
                                            onOpenTasks = { viewModel.navigateTo(AppScreen.TASKS) },
                                            onOpenAssistant = { viewModel.navigateTo(AppScreen.ASSISTANT) },
                                            onEditSmartPlan = { viewModel.openSmartOnboarding() }
                                        )
                                        MainTab.EXAMS -> ExamsTabScreen(
                                            progress = uiState.progress,
                                            onOpenExam = { viewModel.navigateTo(AppScreen.QUIZ) }
                                        )
                                        MainTab.LAB -> VirtualLabScreen(
                                            progress = uiState.progress,
                                            activeLabId = uiState.activeLabId,
                                            simulationFeedbackMessage = uiState.simulationFeedbackMessage,
                                            simulationFeedbackIsError = uiState.simulationFeedbackIsError,
                                            onOpenLab = { labId -> viewModel.openLabExperiment(labId) },
                                            onCloseLab = { viewModel.closeLabExperiment() },
                                            onCompleteLab = { labId -> viewModel.completeLabExperiment(labId) },
                                            onOpenCtfChallenge = { ctfId -> viewModel.openCtfChallenge(ctfId) },
                                            onScenarioChanged = { viewModel.clearSimulationFeedback() },
                                            onSubmitSimulationFlag = { scenarioId, flag ->
                                                viewModel.submitLabSimulationFlag(scenarioId, flag)
                                            }
                                        )
                                        MainTab.PROFILE -> ProfileScreen(
                                            progress = uiState.progress,
                                            userEmail = userEmail,
                                            onUpdateProfile = { name, hours -> viewModel.updateProfile(name, hours) },
                                            onOpenTasks = { viewModel.navigateTo(AppScreen.TASKS) },
                                            onOpenAssistant = { viewModel.navigateTo(AppScreen.ASSISTANT) },
                                            onSignOut = onSignOut
                                        )
                                    }
                                    AppScreen.GRADE_UNITS -> GradeUnitsScreen(
                                        grade = uiState.activeGradeUnits,
                                        progress = uiState.progress,
                                        onBack = { viewModel.navigateBackToMainTabs(MainTab.HOME) },
                                        onOpenLessons = { viewModel.navigateTo(AppScreen.LESSONS) }
                                    )
                                    AppScreen.LESSONS -> LessonsScreen(
                                        progress = uiState.progress,
                                        onBack = { viewModel.navigateBackToMainTabs() },
                                        onMarkLessonComplete = { lessonId ->
                                            viewModel.markLessonCompleted(lessonId)
                                        },
                                        onRateLesson = { lessonId, rating ->
                                            viewModel.rateLesson(lessonId, rating)
                                        },
                                        onGoToQuiz = { viewModel.navigateTo(AppScreen.QUIZ) },
                                        onOpenCtfChallenge = { ctfId -> viewModel.openCtfChallenge(ctfId) }
                                    )
                                    AppScreen.QUIZ -> QuizScreen(
                                        quizState = uiState.quizState,
                                        scenarioState = uiState.scenarioState,
                                        totalXp = uiState.progress.xpPoints,
                                        onBack = { viewModel.navigateBackToMainTabs() },
                                        onSelectAnswer = { idx ->
                                            viewModel.selectQuizAnswer(idx)
                                        },
                                        onNextQuestion = { viewModel.nextQuizQuestion() },
                                        onRetryQuiz = { viewModel.restartQuiz() },
                                        onSelectScenarioOption = { idx ->
                                            viewModel.selectScenarioOption(idx)
                                        },
                                        onNextScenarioStep = { viewModel.nextScenarioStep() },
                                        onRetryScenario = { viewModel.restartScenario() }
                                    )
                                    AppScreen.TASKS -> TasksScreen(
                                        progress = uiState.progress,
                                        onBack = { viewModel.navigateBackToMainTabs() },
                                        onToggleTask = { taskId -> viewModel.toggleTask(taskId) },
                                        onAddTask = { title, category, dayTag ->
                                            viewModel.addCustomTask(title, category, dayTag)
                                        },
                                        onDeleteTask = { taskId -> viewModel.deleteTask(taskId) },
                                        onResetDefaultTasks = { viewModel.resetDefaultTasks() }
                                    )
                                    AppScreen.ASSISTANT -> AssistantScreen(
                                        messages = uiState.chatMessages,
                                        selectedModelTier = uiState.selectedModelTier,
                                        selectedRole = uiState.selectedAssistantRole,
                                        streamingReplyText = uiState.streamingReplyText,
                                        isTyping = uiState.isAssistantTyping,
                                        errorMessage = uiState.chatErrorMessage,
                                        onBack = { viewModel.navigateBackToMainTabs() },
                                        onSelectModelTier = { tier -> viewModel.selectModelTier(tier) },
                                        onSelectRole = { role -> viewModel.selectAssistantRole(role) },
                                        onSendMessage = { query -> viewModel.sendChatMessage(query) },
                                        onClearHistory = { viewModel.clearChatHistory() },
                                        onDismissError = { viewModel.clearChatError() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val activeCtf = Unit9Curriculum.ctfChallenges.firstOrNull { it.id == uiState.activeCtfId }
        if (activeCtf != null) {
            CtfMissionDialog(
                challenge = activeCtf,
                isAlreadyCaptured = uiState.progress.capturedFlags.contains(activeCtf.id),
                feedbackMessage = uiState.ctfFeedbackMessage,
                feedbackIsError = uiState.ctfFeedbackIsError,
                onDismiss = { viewModel.closeCtfChallenge() },
                onSubmitFlag = { flag -> viewModel.submitCtfFlag(activeCtf.id, flag) }
            )
        }

        // Visual confetti burst overlay above all screens
        ConfettiAnimation(
            triggerKey = uiState.confettiTrigger,
            celebrationMessage = uiState.confettiMessage
        )
    }
}
