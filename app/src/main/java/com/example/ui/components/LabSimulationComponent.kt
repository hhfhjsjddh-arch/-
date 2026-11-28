package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentPasteGo
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LabSimulationCheckResult
import com.example.data.LabSimulationScenario
import com.example.data.Unit9Curriculum
import com.example.data.VirtualNetworkConfig
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandPurpleContainer
import com.example.ui.theme.BrandPurpleDark
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGoldContainer
import com.example.ui.theme.OnSuccessContainer
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LabSimulationPanel(
    solvedSimulationIds: Set<String>,
    feedbackMessage: String?,
    feedbackIsError: Boolean,
    onScenarioChanged: () -> Unit,
    onSubmitFlag: (scenarioId: String, enteredFlag: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scenarios = Unit9Curriculum.labSimulationScenarios
    var selectedIndex by remember { mutableIntStateOf(0) }
    val scenario = scenarios[selectedIndex.coerceIn(0, scenarios.lastIndex)]
    val isSolved = solvedSimulationIds.contains(scenario.id)

    var ipAddress by remember(scenario.id) { mutableStateOf(scenario.brokenConfig.ipAddress) }
    var subnetMask by remember(scenario.id) { mutableStateOf(scenario.brokenConfig.subnetMask) }
    var defaultGateway by remember(scenario.id) { mutableStateOf(scenario.brokenConfig.defaultGateway) }
    var dnsServer by remember(scenario.id) { mutableStateOf(scenario.brokenConfig.dnsServer) }
    var staticRoute by remember(scenario.id) { mutableStateOf(scenario.brokenConfig.staticRouteNextHop) }
    var showHints by remember(scenario.id) { mutableStateOf(false) }
    var checkResult by remember(scenario.id) { mutableStateOf<LabSimulationCheckResult?>(null) }
    var flagInput by remember(scenario.id) {
        mutableStateOf(if (isSolved) scenario.expectedFlag else "")
    }

    val runDiagnostics = {
        checkResult = Unit9Curriculum.evaluateLabNetworkConfig(
            scenarioId = scenario.id,
            config = VirtualNetworkConfig(
                ipAddress = ipAddress,
                subnetMask = subnetMask,
                defaultGateway = defaultGateway,
                dnsServer = dnsServer,
                staticRouteNextHop = staticRoute
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, if (isSolved) SuccessGreen else BrandPurple.copy(alpha = 0.35f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("lab_simulation_component")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Dark Cyber CTF Header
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
                            color = BrandCyan.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, BrandCyan.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SettingsEthernet,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "محاكاة التوجيه والـ IP (CTF)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color(0xFFE0F2FE),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Surface(
                            color = if (isSolved) SuccessContainer else GoldContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (isSolved) "✓ محلولة (+${scenario.bonusXp} XP)" else "+${scenario.bonusXp} XP إضافية",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSolved) OnSuccessContainer else OnGoldContainer,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Scenario Selector Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        scenarios.forEachIndexed { idx, item ->
                            val selected = idx == selectedIndex
                            val itemSolved = solvedSimulationIds.contains(item.id)
                            Surface(
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) GoldBright else Color.White.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedIndex = idx
                                        onScenarioChanged()
                                    }
                                    .testTag("sim_scenario_tab_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (itemSolved) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = item.ticketCode,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (selected) BrandPurpleDark else Color.White,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "${scenario.companyName} • الهدف: ${scenario.targetServerLabel}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFF7DD3FC),
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Text(
                        text = scenario.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Text(
                        text = scenario.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.88f),
                            lineHeight = 21.sp
                        )
                    )
                }
            }

            // Interactive Topology + Configurator Body
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Visual Packet Flow Topology Bar
                TopologyProbeRow(checkResult = checkResult)

                // Hints & Quick Helpers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إعدادات كارت الشبكة والتوجيه",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = { showHints = !showHints },
                            modifier = Modifier.testTag("sim_hint_toggle_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showHints) "إخفاء التلميح" else "تلميح",
                                color = OnGoldContainer,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        TextButton(
                            onClick = {
                                ipAddress = scenario.brokenConfig.ipAddress
                                subnetMask = scenario.brokenConfig.subnetMask
                                defaultGateway = scenario.brokenConfig.defaultGateway
                                dnsServer = scenario.brokenConfig.dnsServer
                                staticRoute = scenario.brokenConfig.staticRouteNextHop
                                checkResult = null
                            },
                            modifier = Modifier.testTag("sim_reset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = "إعادة ضبط",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "إعادة",
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showHints) {
                    Surface(
                        color = GoldContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            scenario.hints.forEach { hint ->
                                Text(
                                    text = "• $hint",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = OnGoldContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BrandPurple.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        ipAddress = scenario.recommendedConfig.ipAddress
                                        subnetMask = scenario.recommendedConfig.subnetMask
                                        defaultGateway = scenario.recommendedConfig.defaultGateway
                                        dnsServer = scenario.recommendedConfig.dnsServer
                                        staticRoute = scenario.recommendedConfig.staticRouteNextHop
                                    }
                                    .testTag("sim_autofill_config_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoFixHigh,
                                        contentDescription = null,
                                        tint = BrandPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "تعبئة الإعدادات الموصى بها للتجربة",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = BrandPurpleDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Editable Virtual IP & Routing Fields (LTR monospace values)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NetworkConfigField(
                                label = "IPv4 Address",
                                value = ipAddress,
                                onValueChange = { ipAddress = it },
                                tag = "sim_ip_input",
                                modifier = Modifier.weight(1f)
                            )
                            NetworkConfigField(
                                label = "Subnet Mask",
                                value = subnetMask,
                                onValueChange = { subnetMask = it },
                                tag = "sim_subnet_input",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NetworkConfigField(
                                label = "Default Gateway",
                                value = defaultGateway,
                                onValueChange = { defaultGateway = it },
                                tag = "sim_gateway_input",
                                modifier = Modifier.weight(1f)
                            )
                            NetworkConfigField(
                                label = "DNS Server",
                                value = dnsServer,
                                onValueChange = { dnsServer = it },
                                tag = "sim_dns_input",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        NetworkConfigField(
                            label = "Static Route Next-Hop (مسار التوجيه للسيرفر)",
                            value = staticRoute,
                            onValueChange = { staticRoute = it },
                            tag = "sim_route_input",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Apply & Test Routing Button
                Button(
                    onClick = runDiagnostics,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sim_apply_test_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NetworkCheck,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تطبيق الإعدادات وفحص الشبكة",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Diagnostics Console Output
                val result = checkResult
                if (result != null) {
                    Surface(
                        color = Color(0xFF090D16),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (result.isResolved) SuccessGreen else Color(0xFF334155)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sim_diagnostics_console")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "$ netsh ip apply && ping ${scenario.targetServerLabel}",
                                color = Color(0xFF38BDF8),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            result.diagnostics.forEach { line ->
                                val color = when {
                                    line.startsWith("✅") || line.startsWith("🚀") -> Color(0xFF4ADE80)
                                    line.startsWith("🚩") -> GoldBright
                                    else -> Color(0xFFFCA5A5)
                                }
                                Text(
                                    text = line,
                                    color = color,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    val unlocked = result.unlockedFlag
                    if (unlocked != null) {
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, GoldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { flagInput = unlocked }
                                .testTag("sim_autofill_flag_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Flag,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "تم فتح العلم السري! اضغط لإدراجه",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = OnGoldContainer,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = unlocked,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.5.sp,
                                            color = BrandPurpleDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ContentPasteGo,
                                    contentDescription = "إدراج العلم",
                                    tint = BrandPurpleDark
                                )
                            }
                        }
                    }
                }

                // CTF Flag Submission
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = flagInput,
                        onValueChange = { flagInput = it },
                        label = { Text("CTF Flag (العلم المستخرج)") },
                        placeholder = {
                            Text(
                                text = "ZAKKERHA{...}",
                                fontFamily = FontFamily.Monospace,
                                color = TextSecondary.copy(alpha = 0.6f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = BrandPurple
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPurple,
                            unfocusedBorderColor = SoftBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sim_flag_input")
                    )
                }

                if (feedbackMessage != null) {
                    Surface(
                        color = if (feedbackIsError) ErrorContainer else SuccessContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (feedbackIsError) ErrorRose else SuccessGreen
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (feedbackIsError) Icons.Rounded.Close else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (feedbackIsError) OnErrorContainer else SuccessGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = feedbackMessage,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (feedbackIsError) OnErrorContainer else OnSuccessContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Button(
                    onClick = { onSubmitFlag(scenario.id, flagInput) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sim_submit_flag_btn"),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(BrandPurple, BrandMagenta)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "تسليم العلم وكسب +${scenario.bonusXp} XP إضافية",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopologyProbeRow(checkResult: LabSimulationCheckResult?) {
    val lanColor = when {
        checkResult == null -> TextSecondary
        checkResult.lanConnected -> SuccessGreen
        else -> ErrorRose
    }
    val gwColor = when {
        checkResult == null -> TextSecondary
        checkResult.gatewayConnected -> SuccessGreen
        else -> ErrorRose
    }
    val srvColor = when {
        checkResult == null -> TextSecondary
        checkResult.serverReachable -> SuccessGreen
        else -> ErrorRose
    }

    Surface(
        color = BrandPurpleContainer.copy(alpha = 0.35f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TopologyNode(icon = Icons.Rounded.Computer, label = "الجهاز", color = lanColor)
            TopologyConnector(active = checkResult?.lanConnected)
            TopologyNode(icon = Icons.Rounded.Hub, label = "السويتش", color = lanColor)
            TopologyConnector(active = checkResult?.gatewayConnected)
            TopologyNode(icon = Icons.Rounded.Router, label = "الراوتر", color = gwColor)
            TopologyConnector(active = checkResult?.serverReachable)
            TopologyNode(icon = Icons.Rounded.Dns, label = "السيرفر", color = srvColor)
        }
    }
}

@Composable
private fun TopologyNode(
    icon: ImageVector,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TopologyConnector(active: Boolean?) {
    val color = when (active) {
        true -> SuccessGreen
        false -> ErrorRose
        null -> SoftBorder
    }
    Box(
        modifier = Modifier
            .width(18.dp)
            .height(3.dp)
            .clip(RoundedCornerShape(50))
            .background(color)
    )
}

@Composable
private fun NetworkConfigField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                fontSize = 11.5.sp,
                maxLines = 1
            )
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        ),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BrandPurple,
            unfocusedBorderColor = SoftBorder
        ),
        modifier = modifier.testTag(tag)
    )
}
