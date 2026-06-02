package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    FuelTrackerScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun FuelTrackerScreen(
    modifier: Modifier = Modifier,
    viewModel: FuelTrackerViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .background(Color(0xFFF1F5F9)) // Slate 100 bg
            .verticalScroll(scrollState)
    ) {
        // 1. Top Luxury Header Banner
        HeaderBanner()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // STEP 1 Section Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE0E7FF), shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "स्टेप 1",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF3730A3)
                    )
                }
                Text(
                    text = "चार आवश्यक मेट्रिक्स दर्ज करें / Enter metrics:",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = Color(0xFF1F2937)
                )
            }

            // Input Fields Arrangement
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricInputField(
                    stepNumber = "1",
                    labelHindi = "चले गए किलोमीटर",
                    labelEnglish = "Kilometers Run",
                    value = uiState.kmRun,
                    onValueChange = { viewModel.updateKmRun(it) },
                    placeholder = "उदा. 1464",
                    testTag = "km_run_input",
                    modifier = Modifier.weight(1f)
                )
                MetricInputField(
                    stepNumber = "2",
                    labelHindi = "पिछला बैलेंस",
                    labelEnglish = "Previous Balance",
                    value = uiState.prevBalance,
                    onValueChange = { viewModel.updatePrevBalance(it) },
                    placeholder = "उदा. 19 लीटर",
                    testTag = "prev_balance_input",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricInputField(
                    stepNumber = "3",
                    labelHindi = "प्राप्त ईंधन",
                    labelEnglish = "Fuel Received",
                    value = uiState.fuelReceived,
                    onValueChange = { viewModel.updateFuelReceived(it) },
                    placeholder = "उदा. 182 लीटर",
                    testTag = "fuel_received_input",
                    modifier = Modifier.weight(1f)
                )
                MetricInputField(
                    stepNumber = "4",
                    labelHindi = "खपत ईंधन",
                    labelEnglish = "Fuel Consumed",
                    value = uiState.fuelConsumed,
                    onValueChange = { viewModel.updateFuelConsumed(it) },
                    placeholder = "उदा. 183 लीटर",
                    testTag = "fuel_consumed_input",
                    modifier = Modifier.weight(1f)
                )
            }

            // High-fidelity suggestion tip
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2F6)),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Tip Info",
                        tint = Color(0xFF4F46E5),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "सुझाव: फ़्लीट कार्यक्षमता को अनुकूलित करने के लिए नियमित रूप से खपत और तय की गई दूरी की निगरानी करें।",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFF374151)
                    )
                }
            }

            FlowDivider()

            // Calculations Result Title
            Text(
                text = "गणना के परिणाम (Calculated Results):",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF1E1B4B)
                )
            )

            // Calculations Results Cards
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Total Fuel
                ResultCard(
                    badgeChar = "A",
                    badgeBgColor = Color(0xFFF3F4F6),
                    badgeTxtColor = Color(0xFF374151),
                    labelHindi = "कुल ईंधन इन्वेंट्री",
                    labelEnglish = "Total Fuel",
                    valueString = "${formatDouble(uiState.totalFuel)} लीटर",
                    valueColor = Color(0xFF1F2937),
                    testTag = "total_fuel_text"
                )

                // Remaining Fuel
                val remainingColor = if (uiState.remainingFuel < 0.0) Color(0xFFE11D48) else Color(0xFFEA580C)
                ResultCard(
                    badgeChar = "B",
                    badgeBgColor = Color(0xFFFEF3C7),
                    badgeTxtColor = Color(0xFF92400E),
                    labelHindi = "शेष ईंधन",
                    labelEnglish = "Remaining Fuel",
                    valueString = "${formatDouble(uiState.remainingFuel)} लीटर",
                    valueColor = remainingColor,
                    testTag = "remaining_fuel_text"
                )

                // Mileage Efficiency
                val currentEfficiency = uiState.efficiency
                val efficiencyString = if (currentEfficiency != null) {
                    "${formatDouble(currentEfficiency)} किमी/लीटर"
                } else {
                    "0.00 किमी/लीटर"
                }

                val (efficiencyColor, badgeText, badgeColor) = when (uiState.efficiencyCategory) {
                    EfficiencyCategory.HIGH -> Triple(Color(0xFF059669), "उच्च कार्यक्षमता (High Efficiency) ✨", Color(0xFF059669))
                    EfficiencyCategory.LOW -> Triple(Color(0xFFE11D48), "कम माइलेज (Requires Maintenance) ⚠️", Color(0xFFE11D48))
                    EfficiencyCategory.NORMAL -> Triple(Color(0xFFD97706), "सामान्य स्तर (Aim for 18+ km/L) 🎯", Color(0xFFD97706))
                    EfficiencyCategory.NONE -> Triple(Color(0xFF312E81), "डेटा प्रतीक्षित", Color(0xFF6B7280))
                }

                ResultCard(
                    badgeChar = "C",
                    badgeBgColor = Color(0xFFE0E7FF),
                    badgeTxtColor = Color(0xFF3730A3),
                    labelHindi = "रीयल-टाइम माइलेज",
                    labelEnglish = "Efficiency",
                    valueString = efficiencyString,
                    valueColor = efficiencyColor,
                    testTag = "average_mileage_text",
                    subBadgeText = badgeText,
                    subBadgeColor = badgeColor
                )
            }

            // Benchmark Gauge
            EfficiencyGauge(efficiency = uiState.efficiency)

            // Warning Alerts
            WarningItemBox(warnings = uiState.warnings)

            // Reset Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = { viewModel.reset() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("reset_button")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Form",
                            tint = Color.White
                        )
                        Text(
                            text = "रीसेट करें (Reset)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Quick Formula Card
            FormulaGuideCard()

            // Footer info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlowDivider(color = Color(0xFFCBD5E1))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "स्मार्ट ईंधन प्रबंधन प्रणाली • व्यवस्थित विश्लेषण",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF64748B)
                )
                Text(
                    text = "© 2026 • ऑटोमोटिव दक्षता टूल्स",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
fun HeaderBanner() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81)) // bg-gradient-to-r from-indigo-900 to-indigo-800
                )
            )
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            GasPumpIcon(
                modifier = Modifier
                    .size(36.dp)
                    .padding(end = 8.dp)
            )
            Text(
                text = "स्मार्ट फ़्यूल ट्रैकिंग एसेंशियल्स",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            )
        }
        Text(
            text = "फ़्लीट दक्षता (Fleet Efficiency) अनुकूलित करने के लिए रीयल-टाइम ट्रैकिंग लॉगबुक",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = Color(0xFFC7D2FE),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
    // Bottom Gold Bar/Border Highlight
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .background(Color(0xFFFBBF24)) // border-amber-400
    )
}

@Composable
fun GasPumpIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Pump frame body
        drawRoundRect(
            color = Color(0xFFFBBF24), // Gold highlight
            topLeft = Offset(w * 0.22f, h * 0.18f),
            size = Size(w * 0.52f, h * 0.72f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        // Screen window inside pump
        drawRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.32f, h * 0.26f),
            size = Size(w * 0.32f, h * 0.18f)
        )
        // Pump nozzle wire/hose outline curving on the right
        val path = Path().apply {
            moveTo(w * 0.74f, h * 0.45f)
            quadraticTo(w * 0.90f, h * 0.58f, w * 0.78f, h * 0.85f)
        }
        drawPath(
            path = path,
            color = Color(0xFFFBBF24),
            style = Stroke(width = 3.dp.toPx())
        )
        // Tiny circle representing nozzle tip nozzle
        drawCircle(
            color = Color(0xFFFBBF24),
            radius = 3.dp.toPx(),
            center = Offset(w * 0.78f, h * 0.85f)
        )
    }
}

@Composable
fun StepNumberBadge(step: String) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(Color(0xFFE0E7FF), shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = step,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3730A3)
            )
        )
    }
}

@Composable
fun MetricInputField(
    stepNumber: String,
    labelHindi: String,
    labelEnglish: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StepNumberBadge(step = stepNumber)
                Column {
                    Text(
                        text = labelHindi,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF374151)
                    )
                    Text(
                        text = labelEnglish,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6B7280)
                    )
                }
            }
            
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF9CA3AF)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color(0xFFD1D5DB),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color(0xFFF9FAFB)
                )
            )
        }
    }
}

@Composable
fun ResultCard(
    badgeChar: String,
    badgeBgColor: Color,
    badgeTxtColor: Color,
    labelHindi: String,
    labelEnglish: String,
    valueString: String,
    valueColor: Color,
    testTag: String,
    subBadgeText: String? = null,
    subBadgeColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Circle Badge (A, B, C)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(badgeBgColor, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeChar,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = badgeTxtColor
                    )
                }
                
                Column {
                    Text(
                        text = labelHindi,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        text = labelEnglish,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4B5563)
                    )
                }
            }
            
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = valueString,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = valueColor,
                    modifier = Modifier.testTag(testTag)
                )
                if (subBadgeText != null) {
                    Text(
                        text = subBadgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = subBadgeColor ?: Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EfficiencyGauge(
    efficiency: Double?,
    modifier: Modifier = Modifier
) {
    // Range scale: 0.0 to 24.0 km/L
    val rawVal = efficiency ?: 0.0
    val safeVal = if (rawVal.isNaN() || rawVal.isInfinite()) 0.0 else rawVal
    val finalEfficiency = safeVal.coerceIn(0.0, 24.0)
    val fraction = if (finalEfficiency.isNaN() || finalEfficiency.isInfinite()) 0f else (finalEfficiency / 24.0).toFloat()
    
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "gauge"
    )
    
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "दक्षता स्तर बेंचमार्क (Efficiency Benchmark Gauge)",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF4B5563)
            )
            
            // Continuous scale ribbon
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                
                // Color scale gradient
                val gradient = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFEF4444), // Red
                        Color(0xFFF97316), // Orange
                        Color(0xFFFBBF24), // Yellow
                        Color(0xFF10B981)  // Emerald
                    )
                )
                
                drawRoundRect(
                    brush = gradient,
                    size = size,
                    cornerRadius = cornerRadius
                )
            }
            
            // Pointer slider indicator pointing up
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val safeFraction = if (animatedFraction.isNaN() || animatedFraction.isInfinite()) 0f else animatedFraction.coerceIn(0f, 1f)
                    val pointerX = safeFraction * size.width
                    // Pointing Upward Triangle
                    val path = Path().apply {
                        moveTo(pointerX, 10.dp.toPx())
                        lineTo(pointerX - 6.dp.toPx(), 0f)
                        lineTo(pointerX + 6.dp.toPx(), 0f)
                        close()
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFF4F46E5) // Indigo Pointer color
                    )
                }
            }
            
            // Scaled tick details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "< 12 किमी/लीटर",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFEF4444)
                    )
                    Text("रखरखाव की जरूरत", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "12 - 18 किमी/लीटर",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFD97706)
                    )
                    Text("सामान्य स्तर", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "18+ किमी/लीटर",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF10B981)
                    )
                    Text("उच्च कार्यक्षमता", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun WarningItemBox(warnings: List<String>) {
    AnimatedVisibility(
        visible = warnings.isNotEmpty(),
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)), // Amber 100 bg
            border = BorderStroke(1.dp, Color(0xFFFCD34D)) // Amber 300 border
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                warnings.forEach { warningHtml ->
                    val annotatedString = parseHtmlToAnnotatedString(warningHtml)
                    Text(
                        text = annotatedString,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF92400E) // Dark Amber text
                    )
                }
            }
        }
    }
}

@Composable
fun FormulaGuideCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)), // Slate 50
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)) // Slate 200 border
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "गणना सूत्र मार्गदर्शिका (Formulas Used)",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF1E293B)
            )
            
            FlowDivider(color = Color(0xFFE2E8F0))
            
            Text(
                text = "• कुल ईंधन = पिछला बैलेंस + प्राप्त ईंधन\n(Total Fuel = Previous Balance + Fuel Received)",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569),
                textAlign = TextAlign.Center
            )
            Text(
                text = "• शेष ईंधन = कुल ईंधन - खपत ईंधन\n(Remaining Fuel = Total Fuel - Fuel Consumed)",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569),
                textAlign = TextAlign.Center
            )
            Text(
                text = "• माइलेज (Efficiency) = चले गए किलोमीटर / खपत किया गया ईंधन\n(Efficiency = Kilometers Run / Fuel Consumed)",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FlowDivider(color: Color = Color(0xFFE2E8F0)) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}

fun parseHtmlToAnnotatedString(html: String): AnnotatedString {
    val builder = AnnotatedString.Builder()
    var index = 0
    val strongStart = "<strong>"
    val strongEnd = "</strong>"
    
    while (index < html.length) {
        val startTag = html.indexOf(strongStart, index)
        if (startTag == -1) {
            builder.append(html.substring(index))
            break
        }
        builder.append(html.substring(index, startTag))
        val endTag = html.indexOf(strongEnd, startTag + strongStart.length)
        if (endTag == -1) {
            builder.append(html.substring(startTag))
            break
        }
        builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
        builder.append(html.substring(startTag + strongStart.length, endTag))
        builder.pop()
        index = endTag + strongEnd.length
    }
    return builder.toAnnotatedString()
}

fun formatDouble(value: Double): String {
    if (value.isNaN()) return "0.00"
    if (value.isInfinite()) return if (value > 0.0) "∞" else "-∞"
    return try {
        String.format(java.util.Locale.US, "%.2f", value)
    } catch (e: Exception) {
        val multiplied = (value * 100).toLong()
        val integral = multiplied / 100
        val fractional = kotlin.math.abs(multiplied % 100)
        "$integral.${fractional.toString().padStart(2, '0')}"
    }
}
