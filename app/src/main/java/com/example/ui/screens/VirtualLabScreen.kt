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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CtfChallenge
import com.example.data.Unit9Curriculum
import com.example.data.UserProgress
import com.example.data.VirtualLabExperiment
import com.example.ui.components.LabSimulationPanel
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.BrandRedOrange
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VirtualLabScreen(
    progress: UserProgress,
    activeLabId: String?,
    simulationFeedbackMessage: String? = null,
    simulationFeedbackIsError: Boolean = false,
    onOpenLab: (String) -> Unit,
    onCloseLab: () -> Unit,
    onCompleteLab: (String) -> Unit,
    onOpenCtfChallenge: (String) -> Unit = {},
    onScenarioChanged: () -> Unit = {},
    onSubmitSimulationFlag: (scenarioId: String, enteredFlag: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val labs = Unit9Curriculum.virtualLabs
    val tools = Unit9Curriculum.networkTools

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
            // Header matching Figma frame 00:18
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = BrandPurple.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = BrandPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "محاكاة تفاعلية آمنة",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = BrandPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "المختبر الافتراضي للشبكات",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "جرّب أوامر الشبكات وحل الأعطال عملياً بشكل آمن ومباشر",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Interactive Virtual Routing & IP CTF Lab Simulation Component
            item {
                LabSimulationPanel(
                    solvedSimulationIds = progress.solvedSimulationIds,
                    feedbackMessage = simulationFeedbackMessage,
                    feedbackIsError = simulationFeedbackIsError,
                    onScenarioChanged = onScenarioChanged,
                    onSubmitFlag = onSubmitSimulationFlag
                )
            }

            // Corporate CTF Challenges Section (Real Company Terminal Missions)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "مهمات الشركات الحقيقية (CTF) 🚩",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${progress.capturedFlags.size}/${Unit9Curriculum.ctfChallenges.size} أعلام",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = OnGoldContainer,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Unit9Curriculum.ctfChallenges.forEach { challenge ->
                        CtfLabCard(
                            challenge = challenge,
                            isCaptured = progress.capturedFlags.contains(challenge.id),
                            onStartClick = { onOpenCtfChallenge(challenge.id) }
                        )
                    }
                }
            }

            // 4 Colorful Gradient Lab Cards matching Figma frame 00:16-00:18
            item {
                Text(
                    text = "التجارب المتاحة",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            item {
                val gradients = listOf(
                    listOf(BrandBlue, BrandCyan),
                    listOf(BrandPurple, BrandPink),
                    listOf(SuccessGreen, Color(0xFF059669)),
                    listOf(BrandOrange, BrandRedOrange)
                )
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    labs.forEachIndexed { idx, lab ->
                        val isCompleted = progress.completedLabIds.contains(lab.id)
                        LabExperimentCard(
                            lab = lab,
                            gradient = gradients[idx % gradients.size],
                            isCompleted = isCompleted,
                            onStartClick = { onOpenLab(lab.id) }
                        )
                    }
                }
            }

            // Network Tools Grid matching Figma frame 00:20 ("أدوات المختبر المستخدمة")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "أدوات الشبكات المستخدمة",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    val toolIcons = listOf(
                        Icons.Rounded.Router,
                        Icons.Rounded.Lan,
                        Icons.Rounded.Terminal,
                        Icons.Rounded.Dns,
                        Icons.Rounded.Science,
                        Icons.Rounded.Security
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        tools.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEachIndexed { colIdx, tool ->
                                    val icon = toolIcons[(rowIdx * 2 + colIdx) % toolIcons.size]
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, SoftBorder),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0xFFF1F5F9)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = tool.name,
                                                    tint = BrandPurple,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = tool.name,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = tool.role,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = TextSecondary,
                                                    fontSize = 11.sp
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val selectedLab = labs.firstOrNull { it.id == activeLabId }
    if (selectedLab != null) {
        LabSimulatorDialog(
            lab = selectedLab,
            isAlreadyCompleted = progress.completedLabIds.contains(selectedLab.id),
            onDismiss = onCloseLab,
            onComplete = { onCompleteLab(selectedLab.id) }
        )
    }
}

@Composable
private fun CtfLabCard(
    challenge: CtfChallenge,
    isCaptured: Boolean,
    onStartClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isCaptured) SuccessGreen else BrandPurple.copy(alpha = 0.45f)
        ),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lab_ctf_card_${challenge.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), BrandPurpleDark)
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isCaptured) SuccessContainer else ErrorRose.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (isCaptured) "✓ تم التقاط العلم" else "تذكرة ${challenge.ticketCode}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (isCaptured) OnSuccessContainer else Color(0xFFFCA5A5),
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
                    text = challenge.companyName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color(0xFF7DD3FC),
                        fontWeight = FontWeight.SemiBold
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
                        color = Color.White.copy(alpha = 0.85f)
                    )
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onStartClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_ctf_btn_${challenge.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCaptured) SuccessGreen else GoldBright,
                        contentColor = if (isCaptured) Color.White else Color(0xFF0F172A)
                    )
                ) {
                    Text(
                        text = if (isCaptured) "مراجعة العلم والتيرمينال 🚩" else "تشغيل التيرمينال واستخراج العلم",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LabExperimentCard(
    lab: VirtualLabExperiment,
    gradient: List<Color>,
    isCompleted: Boolean,
    onStartClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SoftBorder),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lab_card_${lab.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (isCompleted) {
                    Surface(
                        color = SuccessContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "مكتملة +15 XP",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = OnSuccessContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = lab.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = lab.subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = lab.difficulty,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${lab.duration} • ${lab.stepsCount} خطوات",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("start_lab_btn_${lab.id}"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCompleted) "إعادة التجربة" else "ابدأ التجربة",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabSimulatorDialog(
    lab: VirtualLabExperiment,
    isAlreadyCompleted: Boolean,
    onDismiss: () -> Unit,
    onComplete: () -> Unit
) {
    var commandExecuted by remember(lab.id) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = lab.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                lab.steps.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                    )
                }

                // Simulated Terminal Box
                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "$ ${lab.commandSample}",
                            color = Color(0xFF38BDF8),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (commandExecuted) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lab.simulatedOutput,
                                color = Color(0xFF4ADE80),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                if (!commandExecuted) {
                    Button(
                        onClick = { commandExecuted = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_lab_command_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                    ) {
                        Text("تشغيل الأمر في المحاكي", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onComplete,
                enabled = commandExecuted,
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                modifier = Modifier.testTag("complete_lab_btn")
            ) {
                Text(
                    text = if (isAlreadyCompleted) "تم التنفيذ ✓" else "إتمام التجربة +15 XP",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
