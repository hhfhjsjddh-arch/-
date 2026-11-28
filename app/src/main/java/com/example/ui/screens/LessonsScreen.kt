package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CtfChallenge
import com.example.data.Lesson
import com.example.data.Unit9Curriculum
import com.example.data.UserProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.XpBadge
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LessonsScreen(
    progress: UserProgress,
    onBack: () -> Unit,
    onMarkLessonComplete: (String) -> Unit,
    onRateLesson: (lessonId: String, rating: Int) -> Unit,
    onGoToQuiz: () -> Unit,
    onOpenCtfChallenge: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val lessons = Unit9Curriculum.lessons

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
            // Top Navigation Row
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
                            .testTag("lessons_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "العودة للوحة التحكم",
                            tint = RoyalBlueDark
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.lessons_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = RoyalBlueDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${progress.completedLessonIds.size} من ${lessons.size} دروس مكتملة",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondary
                            )
                        )
                    }
                }
                XpBadge(xpPoints = progress.xpPoints)
            }

            // Micro-Learning Flashcards Carousel
            FlashcardsSection()

            // Lesson Cards
            lessons.forEachIndexed { index, lesson ->
                val isCompleted = progress.completedLessonIds.contains(lesson.id)
                val icon = when (index) {
                    0 -> Icons.Rounded.Lan
                    1 -> Icons.Rounded.Dns
                    else -> Icons.Rounded.Router
                }
                LessonCard(
                    lesson = lesson,
                    icon = icon,
                    isCompleted = isCompleted,
                    currentRating = progress.lessonRatings[lesson.id] ?: 0,
                    onRateLesson = { rating -> onRateLesson(lesson.id, rating) },
                    onCompleteClick = { onMarkLessonComplete(lesson.id) }
                )

                // Surprise Mid-Lesson Corporate CTF Lab Incident right after Lesson 1!
                if (index == 0) {
                    val surpriseCtf = Unit9Curriculum.ctfChallenges.first()
                    val isFlagCaptured = progress.capturedFlags.contains(surpriseCtf.id)
                    SurpriseCorporateCtfCard(
                        challenge = surpriseCtf,
                        isCaptured = isFlagCaptured,
                        onLaunchClick = { onOpenCtfChallenge(surpriseCtf.id) }
                    )
                }
            }

            // CTA to Jump Straight to Quiz
            OutlinedButton(
                onClick = onGoToQuiz,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("lessons_go_to_quiz_btn"),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(2.dp, GoldAccent),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = GoldContainer.copy(alpha = 0.65f),
                    contentColor = OnGoldContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Quiz,
                    contentDescription = null,
                    tint = GoldAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "جاهز للتحدي؟ اختبر نفسك الآن",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnGoldContainer
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SurpriseCorporateCtfCard(
    challenge: CtfChallenge,
    isCaptured: Boolean,
    onLaunchClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isCaptured) SuccessGreen else ErrorRose.copy(alpha = 0.7f)
        ),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("surprise_ctf_mid_lesson_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), BrandPurpleDark)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isCaptured) SuccessContainer else ErrorRose.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (isCaptured) SuccessGreen else ErrorRose.copy(alpha = 0.8f)
                        )
                    ) {
                        Text(
                            text = if (isCaptured) "✓ تم حل البلاغ والتقاط العلم" else "🚨 مهمة مفاجئة وسط الدرس (CTF)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (isCaptured) OnSuccessContainer else Color(0xFFFCA5A5),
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
                            text = "+${challenge.xpReward} XP",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = OnGoldContainer,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "${challenge.companyName} • تذكرة ${challenge.ticketCode}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color(0xFF7DD3FC),
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = challenge.urgentBrief,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.88f),
                        lineHeight = 21.sp
                    )
                )

                Button(
                    onClick = onLaunchClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("launch_surprise_ctf_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCaptured) SuccessGreen else GoldBright,
                        contentColor = if (isCaptured) Color.White else Color(0xFF0F172A)
                    )
                ) {
                    Text(
                        text = if (isCaptured) "مراجعة التيرمينال والعلم 🚩" else "ادخل التيرمينال وحل البلاغ الآن",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: Lesson,
    icon: ImageVector,
    isCompleted: Boolean,
    currentRating: Int,
    onRateLesson: (Int) -> Unit,
    onCompleteClick: () -> Unit
) {
    GlassCard(
        accentBorderColor = if (isCompleted) SuccessGreen.copy(alpha = 0.6f) else RoyalBlue.copy(alpha = 0.2f),
        modifier = Modifier.testTag("lesson_card_${lesson.id}")
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isCompleted) SuccessContainer else RoyalBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = lesson.title,
                        tint = if (isCompleted) SuccessGreen else RoyalBlue,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = lesson.numberLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = RoyalBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = RoyalBlueDark,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = lesson.analogyBadge,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = OnGoldContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = lesson.subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextSecondary
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Key lesson points
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            lesson.points.forEach { point ->
                Surface(
                    color = RoyalBlueContainer.copy(alpha = 0.32f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.14f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = point.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = RoyalBlueDark,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = point.highlightTag,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = point.description,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = TextPrimary,
                                fontSize = 15.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Summary Tip
        Surface(
            color = GoldContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = lesson.summaryTip,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OnGoldContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Understanding Star Rating Section
        LessonUnderstandingRatingBar(
            lessonId = lesson.id,
            currentRating = currentRating,
            onRate = onRateLesson
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (isCompleted) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("lesson_completed_${lesson.id}"),
                color = SuccessContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, SuccessGreen)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.lesson_completed_badge),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = OnSuccessContainer,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        } else {
            Button(
                onClick = onCompleteClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("complete_lesson_btn_${lesson.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = stringResource(R.string.lesson_complete_btn),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun LessonUnderstandingRatingBar(
    lessonId: String,
    currentRating: Int,
    onRate: (Int) -> Unit
) {
    val feedbackText = when (currentRating) {
        1 -> "محتاج مراجعة تاني 💪"
        2 -> "فهم مبدئي، راجع الأمثلة ✨"
        3 -> "فهم جيد، قربت تتقنه 👍"
        4 -> "فهم ممتاز جداً 🌟"
        5 -> "استيعاب كامل! جاهز للاختبار 🏆"
        else -> "اضغط على النجوم لتقييم مدى فهمك"
    }

    Surface(
        color = Color.White.copy(alpha = 0.85f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (currentRating > 0) GoldAccent.copy(alpha = 0.5f) else RoyalBlue.copy(alpha = 0.14f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rating_section_$lessonId")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "قيّم مدى فهمك للدرس:",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                )
                if (currentRating > 0) {
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "$currentRating / 5",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = OnGoldContainer,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                .testTag("rating_value_$lessonId")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..5).forEach { star ->
                    val isSelected = star <= currentRating
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "star_scale_${lessonId}_$star"
                    )
                    IconButton(
                        onClick = { onRate(star) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .scale(scale)
                            .testTag("rate_lesson_${lessonId}_star_$star")
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "تقييم $star من 5 نجوم",
                            tint = if (isSelected) GoldAccent else TextSecondary.copy(alpha = 0.45f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Text(
                text = feedbackText,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (currentRating > 0) OnGoldContainer else TextSecondary,
                    fontWeight = if (currentRating > 0) FontWeight.Bold else FontWeight.Medium
                ),
                modifier = Modifier.testTag("rating_feedback_$lessonId")
            )
        }
    }
}

@Composable
private fun FlashcardsSection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "بطاقات المراجعة السريعة (Flashcards)",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = RoyalBlueDark,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "اضغط لقلب البطاقة",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = RoyalBlue,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(Unit9Curriculum.flashcards, key = { it.id }) { card ->
                var isFlipped by remember(card.id) { mutableStateOf(false) }
                val rotation by animateFloatAsState(
                    targetValue = if (isFlipped) 180f else 0f,
                    animationSpec = tween(durationMillis = 420),
                    label = "flashcard_flip_${card.id}"
                )

                Surface(
                    modifier = Modifier
                        .width(265.dp)
                        .height(166.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { isFlipped = !isFlipped }
                        .testTag("flashcard_${card.id}"),
                    shape = RoundedCornerShape(22.dp),
                    color = if (rotation <= 90f) RoyalBlue else Color.White,
                    border = BorderStroke(
                        1.5.dp,
                        if (rotation <= 90f) GoldAccent.copy(alpha = 0.7f) else RoyalBlue.copy(alpha = 0.35f)
                    ),
                    shadowElevation = 6.dp
                ) {
                    if (rotation <= 90f) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = GoldContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = card.shortBadge,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = OnGoldContainer,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Flip,
                                    contentDescription = "اقلب البطاقة",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = card.term,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = card.frontPrompt,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = card.backExplanation,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 20.sp
                                )
                            )
                            Surface(
                                color = RoyalBlueContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = card.realWorldExample,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = RoyalBlueDark,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
