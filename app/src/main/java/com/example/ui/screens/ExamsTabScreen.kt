package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProgress
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleContainer
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ExamsTabScreen(
    progress: UserProgress,
    onOpenExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header matching Figma frame 00:12
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(listOf(BrandPurple, BrandPink))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "الاختبارات التقييمية",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "اختبر معلوماتك وتابع تقدمك الدراسي",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Colored top-bar Exam Cards matching Figma frame 00:12-00:13
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExamTopicCard(
                        title = "سيناريو عملي في الشركة (شجرة قرار)",
                        questionsLabel = "3 مواقف عملية",
                        durationLabel = "تدريب مهني",
                        difficulty = "متوسط",
                        difficultyBg = Color(0xFFFEF3C7),
                        difficultyFg = OnGoldContainer,
                        topGradient = listOf(SuccessGreen, BrandCyan),
                        isScenario = true,
                        onClick = onOpenExam
                    )
                    ExamTopicCard(
                        title = "اختبار Unit 9: Routing & IP",
                        questionsLabel = "5 أسئلة",
                        durationLabel = "10 دقائق",
                        difficulty = "سهل",
                        difficultyBg = SuccessContainer,
                        difficultyFg = OnSuccessContainer,
                        topGradient = listOf(BrandPurple, BrandPink),
                        onClick = onOpenExam
                    )
                    ExamTopicCard(
                        title = "اختبار البروتوكولات (DNS & ARP)",
                        questionsLabel = "5 أسئلة",
                        durationLabel = "10 دقائق",
                        difficulty = "متوسط",
                        difficultyBg = Color(0xFFFEF3C7),
                        difficultyFg = OnGoldContainer,
                        topGradient = listOf(BrandBlue, BrandCyan),
                        onClick = onOpenExam
                    )
                    ExamTopicCard(
                        title = "اختبار تحدي Default Gateway",
                        questionsLabel = "5 أسئلة",
                        durationLabel = "8 دقائق",
                        difficulty = "صعب",
                        difficultyBg = Color(0xFFFEE2E2),
                        difficultyFg = Color(0xFF991B1B),
                        topGradient = listOf(BrandOrange, GoldAccent),
                        onClick = onOpenExam
                    )
                }
            }

            // Bottom 3 Vibrant Gradient Summary Cards matching Figma frame 00:13-00:14
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientStatBannerCard(
                            value = "${progress.examsCompletedCount}",
                            label = "اختبار مكتمل",
                            gradient = listOf(BrandBlue, BrandCyan),
                            modifier = Modifier.weight(1f)
                        )
                        GradientStatBannerCard(
                            value = "${progress.averageScorePercent}%",
                            label = "متوسط الدرجات",
                            gradient = listOf(SuccessGreen, Color(0xFF059669)),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    GradientStatBannerCard(
                        value = "${progress.totalCorrectAnswers}",
                        label = "إجابة صحيحة من أسئلة الشبكات وسيناريو العمل",
                        gradient = listOf(BrandPurple, BrandMagenta, BrandPink),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamTopicCard(
    title: String,
    questionsLabel: String,
    durationLabel: String,
    difficulty: String,
    difficultyBg: Color,
    difficultyFg: Color,
    topGradient: List<Color>,
    isScenario: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SoftBorder),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_card_${title.hashCode()}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Brush.horizontalGradient(topGradient))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(topGradient)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isScenario) Icons.Rounded.AccountTree else Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Surface(
                        color = difficultyBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = difficulty,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = difficultyFg,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "عدد الأسئلة: $questionsLabel",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                    Text(
                        text = "المدة: $durationLabel",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(if (isScenario) "start_scenario_exam_btn" else "start_mcq_exam_btn_${title.hashCode()}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPurpleContainer,
                        contentColor = BrandPurpleDark
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = "ابدأ الاختبار",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GradientStatBannerCard(
    value: String,
    label: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradient))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.92f),
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}
