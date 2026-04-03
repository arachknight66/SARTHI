package com.example.sarthi.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sarthi.ui.theme.*
import com.example.sarthi.viewmodel.SarthiViewModel

enum class StepStatus {
    COMPLETED, CURRENT, PENDING
}

data class TrackingStep(
    val title: String,
    val status: StepStatus,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(viewModel: SarthiViewModel) {
    val steps = listOf(
        TrackingStep("Eligibility Checked", StepStatus.COMPLETED, Icons.Default.FactCheck),
        TrackingStep("Documents Uploaded", StepStatus.COMPLETED, Icons.Default.CloudUpload),
        TrackingStep("Application Submitted", StepStatus.CURRENT, Icons.Default.Send),
        TrackingStep("Verification in Progress", StepStatus.PENDING, Icons.Default.Search),
        TrackingStep("Final Approval", StepStatus.PENDING, Icons.Default.Verified)
    )

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    Scaffold(
        containerColor = BackgroundWhite,
        topBar = {
            TopAppBar(
                title = { Text("Application Tracker", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundWhite,
                    titleContentColor = TextBlack
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Progress Bar at Top
            val completedSteps = steps.count { it.status == StepStatus.COMPLETED }
            val progress = (completedSteps.toFloat() + 0.5f) / steps.size // Current step counts as half progress
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Overall Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${(progress * 100).toInt()}%", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = SuccessGreen,
                        trackColor = BorderGray
                    )
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(600)) + slideInVertically(initialOffsetY = { 20 })
            ) {
                TrackingCard(steps)
            }
        }
    }
}

@Composable
fun TrackingCard(steps: List<TrackingStep>) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(if (isHovered) 1.01f else 1f, label = "trackingCardScale")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .hoverable(interactionSource),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, hoveredElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                "PM-Kisan Samman Nidhi", 
                style = MaterialTheme.typography.headlineSmall, 
                fontWeight = FontWeight.ExtraBold,
                color = TextBlack
            )
            Text(
                "ID: SA-2024-00123", 
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            steps.forEachIndexed { index, step ->
                StepItem(step, isLast = index == steps.size - 1, index = index)
            }
        }
    }
}

@Composable
fun StepItem(step: TrackingStep, isLast: Boolean, index: Int) {
    val statusColor = when (step.status) {
        StepStatus.COMPLETED -> SuccessGreen
        StepStatus.CURRENT -> PrimaryBlue
        StepStatus.PENDING -> TextGray.copy(alpha = 0.5f)
    }
    
    val iconColor = when (step.status) {
        StepStatus.COMPLETED -> SuccessGreen
        StepStatus.CURRENT -> PrimaryBlue
        StepStatus.PENDING -> TextGray
    }

    var stepVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        stepVisible = true
    }

    AnimatedVisibility(
        visible = stepVisible,
        enter = fadeIn(animationSpec = tween(500, delayMillis = 200 + index * 100)) + 
                slideInHorizontally(initialOffsetX = { -20 }, animationSpec = tween(500, delayMillis = 200 + index * 100))
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.1f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (!isLast) {
                    Box(
                        modifier = Modifier
                            .height(48.dp) // Increased spacing between steps
                            .width(2.dp)
                            .background(statusColor)
                    )
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (step.status == StepStatus.PENDING) TextGray else TextBlack,
                    fontWeight = if (step.status == StepStatus.PENDING) FontWeight.Medium else FontWeight.Bold
                )
                if (!isLast) {
                    Spacer(modifier = Modifier.height(40.dp)) // More spacing between step text
                }
            }
        }
    }
}
