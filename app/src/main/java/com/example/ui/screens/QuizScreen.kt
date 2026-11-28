package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Unit9Curriculum
import com.example.ui.components.GlassCard
import com.example.ui.components.XpBadge
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.QuizUiState
import com.example.ui.viewmodel.ScenarioUiState

@Composable
fun QuizScreen(
    quizState: QuizUiState,
    scenarioState: ScenarioUiState,
    totalXp: Int,
    onBack: () -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRetryQuiz: () -> Unit,
    onSelectScenarioOption: (Int) -> Unit,
    onNextScenarioStep: () -> Unit,
    onRetryScenario: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    // 0 = Scenario-Based Decision Tree Exam, 1 = 5-Question MCQ Quiz
    var selectedMode by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color.White)
                            .testTag("quiz_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "العودة للوحة التحكم",
                            tint = RoyalBlueDark
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.quiz_title),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = RoyalBlueDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                XpBadge(xpPoints = totalXp)
            }

            // Mode Switcher: Scenario-Based Decision Tree vs Classic 5 MCQ
            Surface(
                color = Color.White.copy(alpha = 0.88f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val modes = listOf(
                        Triple(0, "سيناريو عملي", Icons.Rounded.AccountTree),
                        Triple(1, "اختبار 5 أسئلة", Icons.Rounded.Quiz)
                    )
                    modes.forEach { (idx, title, icon) ->
                        val active = selectedMode == idx
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedMode = idx }
                                .testTag("exam_mode_tab_$idx"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) RoyalBlue else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (active) GoldBright else RoyalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (active) Color.White else RoyalBlueDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (selectedMode == 0) {
                ScenarioDecisionTreeSection(
                    scenarioState = scenarioState,
                    onSelectOption = onSelectScenarioOption,
                    onNextStep = onNextScenarioStep,
                    onRetry = onRetryScenario,
                    onBackToDashboard = onBack
                )
            } else {
                ClassicMcqSection(
                    quizState = quizState,
                    onSelectAnswer = onSelectAnswer,
                    onNextQuestion = onNextQuestion,
                    onRetryQuiz = onRetryQuiz,
                    onBackToDashboard = onBack
                )
            }
        }
    }
}

@Composable
private fun ScenarioDecisionTreeSection(
    scenarioState: ScenarioUiState,
    onSelectOption: (Int) -> Unit,
    onNextStep: () -> Unit,
    onRetry: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    val steps = Unit9Curriculum.workplaceScenario
    val totalSteps = steps.size

    if (scenarioState.isFinished) {
        GlassCard(accentBorderColor = GoldBright) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(SuccessGreen, Color(0xFF059669)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Build,
                        contentDescription = "إتمام السيناريو العملي",
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "تم حل عطل الشركة بنجاح! 🛠️🏆",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "أثبتّ إنك فني شبكات محترف! فحصت الـ Default Gateway، ضبطت الـ IP، وشخّصت مشكلة الـ DNS بدون تسرع.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = TextSecondary
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = GoldContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "كسبت +${scenarioState.earnedXp} XP في السيناريو العملي ⚡",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = OnGoldContainer,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("scenario_retry_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إعادة محاكاة السيناريو", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onBackToDashboard,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.quiz_back_dashboard), fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val step = steps[scenarioState.currentStepIndex]
    val progress = (scenarioState.currentStepIndex + 1).toFloat() / totalSteps.toFloat()

    GlassCard(accentBorderColor = RoyalBlue.copy(alpha = 0.25f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = RoyalBlueContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "موقف عملي • خطوة ${step.stepNumber} من $totalSteps",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "شجرة قرار",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = OnGoldContainer,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(50)),
            color = SuccessGreen,
            trackColor = RoyalBlueContainer,
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            color = RoyalBlueContainer.copy(alpha = 0.35f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.16f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = step.situation,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 25.sp
                    ),
                    modifier = Modifier.testTag("scenario_situation_text")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = step.clue,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            step.options.forEachIndexed { idx, option ->
                val isSelected = scenarioState.selectedOptionIndex == idx
                val containerColor = when {
                    isSelected && option.isCorrect -> SuccessContainer
                    isSelected && !option.isCorrect -> ErrorContainer
                    else -> Color.White
                }
                val borderColor = when {
                    isSelected && option.isCorrect -> SuccessGreen
                    isSelected && !option.isCorrect -> ErrorRose
                    else -> SoftBorder
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !scenarioState.isStepSolved) {
                            onSelectOption(idx)
                        }
                        .testTag("scenario_option_$idx"),
                    shape = RoundedCornerShape(16.dp),
                    color = containerColor,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option.text,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = if (option.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = if (option.isCorrect) SuccessGreen else ErrorRose
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = scenarioState.feedbackText != null,
            enter = fadeIn() + slideInVertically { it / 6 }
        ) {
            Column {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = if (scenarioState.isStepSolved) SuccessContainer else ErrorContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.2.dp,
                        if (scenarioState.isStepSolved) SuccessGreen else ErrorRose
                    ),
                    modifier = Modifier.testTag("scenario_feedback_banner")
                ) {
                    Text(
                        text = scenarioState.feedbackText ?: "",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (scenarioState.isStepSolved) OnSuccessContainer else OnErrorContainer,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                }

                if (scenarioState.isStepSolved) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val isLast = scenarioState.currentStepIndex + 1 == totalSteps
                    Button(
                        onClick = onNextStep,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("scenario_next_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text(
                            text = if (isLast) "إنهاء السيناريو واستلام المكافأة" else "الخطوة التالية",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassicMcqSection(
    quizState: QuizUiState,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRetryQuiz: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    val questions = Unit9Curriculum.quizQuestions
    val totalQuestions = questions.size

    if (quizState.isFinished) {
        QuizResultCard(
            score = quizState.score,
            total = totalQuestions,
            earnedXp = quizState.earnedXpInSession,
            onRetry = onRetryQuiz,
            onBackToDashboard = onBackToDashboard
        )
    } else {
        val question = questions[quizState.currentQuestionIndex]
        val stepProgress = (quizState.currentQuestionIndex + 1).toFloat() / totalQuestions.toFloat()

        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "السؤال ${quizState.currentQuestionIndex + 1} من $totalQuestions",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.testTag("quiz_question_counter")
                )
                Surface(
                    color = GoldContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "النتيجة: ${quizState.score}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = OnGoldContainer,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { stepProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = GoldAccent,
                trackColor = RoyalBlueContainer,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = question.question,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 28.sp
                ),
                modifier = Modifier.testTag("quiz_question_text")
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEachIndexed { index, optionText ->
                    val isSelected = quizState.selectedOptionIndex == index
                    val isCorrectOption = index == question.correctIndex

                    val containerColor = when {
                        !quizState.isCurrentAnswered -> Color.White
                        isCorrectOption -> SuccessContainer
                        isSelected && !quizState.isCurrentCorrect -> ErrorContainer
                        else -> Color.White.copy(alpha = 0.6f)
                    }
                    val borderColor = when {
                        !quizState.isCurrentAnswered -> SoftBorder
                        isCorrectOption -> SuccessGreen
                        isSelected && !quizState.isCurrentCorrect -> ErrorRose
                        else -> SoftBorder
                    }
                    val textColor = when {
                        !quizState.isCurrentAnswered -> TextPrimary
                        isCorrectOption -> OnSuccessContainer
                        isSelected && !quizState.isCurrentCorrect -> OnErrorContainer
                        else -> TextSecondary
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !quizState.isCurrentAnswered) {
                                onSelectAnswer(index)
                            }
                            .testTag("quiz_option_$index"),
                        shape = RoundedCornerShape(16.dp),
                        color = containerColor,
                        border = BorderStroke(
                            width = if (isSelected || (quizState.isCurrentAnswered && isCorrectOption)) 2.dp else 1.dp,
                            color = borderColor
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = textColor,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            if (quizState.isCurrentAnswered) {
                                if (isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "إجابة صحيحة",
                                        tint = SuccessGreen
                                    )
                                } else if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cancel,
                                        contentDescription = "إجابة خاطئة",
                                        tint = ErrorRose
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = quizState.isCurrentAnswered,
                enter = fadeIn() + slideInVertically { it / 6 }
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = if (quizState.isCurrentCorrect) SuccessContainer else ErrorContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.2.dp,
                            if (quizState.isCurrentCorrect) SuccessGreen else ErrorRose
                        ),
                        modifier = Modifier.testTag("quiz_feedback_banner")
                    ) {
                        Text(
                            text = if (quizState.isCurrentCorrect) {
                                stringResource(R.string.quiz_correct_msg)
                            } else {
                                question.wrongFeedback
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = if (quizState.isCurrentCorrect) OnSuccessContainer else OnErrorContainer,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val isLastQuestion = quizState.currentQuestionIndex + 1 == totalQuestions
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (isLastQuestion) {
                                stringResource(R.string.quiz_finish_btn)
                            } else {
                                stringResource(R.string.quiz_next_btn)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizResultCard(
    score: Int,
    total: Int,
    earnedXp: Int,
    onRetry: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    val praiseMessage = when {
        score == total -> "أداء أسطوري! قفّلت الوحدة التاسعة بجدارة 🏆"
        score >= 3 -> "عاش يا بطل! مستوى ممتاز جداً في الشبكات 👏"
        else -> "بداية كويسة! راجع الدروس وحاول تاني وهتقفلها 💪"
    }

    GlassCard(
        accentBorderColor = GoldBright
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(GoldAccent, GoldBright)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "نتيجة الاختبار",
                    tint = Color.White,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "نتيجتك النهائية",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = TextSecondary
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$score / $total",
                style = MaterialTheme.typography.displaySmall.copy(
                    color = RoyalBlueDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp
                ),
                modifier = Modifier.testTag("quiz_final_score")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "كسبت +$earnedXp XP في الاختبار ده ⚡",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = OnGoldContainer,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = praiseMessage,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("quiz_retry_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White
                )
            ) {
                Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.quiz_retry_btn),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onBackToDashboard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quiz_back_dashboard_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, RoyalBlue.copy(alpha = 0.4f))
            ) {
                Text(
                    text = stringResource(R.string.quiz_back_dashboard),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
