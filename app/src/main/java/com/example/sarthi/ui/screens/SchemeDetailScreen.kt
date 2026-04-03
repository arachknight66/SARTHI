package com.example.sarthi.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sarthi.data.repository.EligibilityResult
import com.example.sarthi.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchemeDetailScreen(result: EligibilityResult?, onBack: () -> Unit) {
    if (result == null) return
    val scheme = result.scheme

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    Scaffold(
        containerColor = BackgroundWhite,
        topBar = {
            TopAppBar(
                title = { Text("Scheme Details", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBlack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundWhite,
                    titleContentColor = TextBlack
                )
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn()
            ) {
                Button(
                    onClick = { /* Apply logic */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Black, contentColor = White),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text("Apply Now", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(600)) + slideInHorizontally(initialOffsetX = { -20 })
            ) {
                Text(
                    text = scheme.name, 
                    style = MaterialTheme.typography.headlineMedium, 
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(600, delayMillis = 100)) + scaleIn(initialScale = 0.9f)
            ) {
                Surface(
                    color = PrimaryBlue,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = scheme.benefit,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        color = White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            DetailSection(
                icon = Icons.Default.Info, 
                title = "Why You Qualify ⭐", 
                delay = 200,
                visible = visible
            ) {
                Column(modifier = Modifier.padding(start = 32.dp)) {
                    Text(
                        "Match Score: ${result.score}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    result.reasons.forEach { reason ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("• ", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                            Text(reason, style = MaterialTheme.typography.bodyLarge, color = TextBlack)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            DetailSection(
                icon = Icons.Default.Description, 
                title = "Required Documents", 
                delay = 300,
                visible = visible
            ) {
                scheme.documents.forEach { doc ->
                    Row(
                        modifier = Modifier.padding(start = 32.dp, top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(doc, style = MaterialTheme.typography.bodyLarge, color = TextBlack)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            DetailSection(
                icon = Icons.Default.CheckCircle, 
                title = "Application Steps", 
                delay = 400,
                visible = visible
            ) {
                scheme.steps.forEachIndexed { index, step ->
                    Row(modifier = Modifier.padding(start = 8.dp, top = 16.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Black,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text((index + 1).toString(), color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(step, style = MaterialTheme.typography.bodyLarge, color = TextBlack)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun DetailSection(
    icon: ImageVector, 
    title: String, 
    delay: Int, 
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(500, delayMillis = delay)) + slideInVertically(initialOffsetY = { 20 }, animationSpec = tween(500, delayMillis = delay))
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextBlack)
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
