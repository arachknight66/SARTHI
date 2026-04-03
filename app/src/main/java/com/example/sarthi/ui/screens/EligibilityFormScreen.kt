package com.example.sarthi.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sarthi.data.model.UserProfile
import com.example.sarthi.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EligibilityFormScreen(
    onBack: () -> Unit,
    onComplete: (UserProfile) -> Unit
) {
    var step by remember { mutableStateOf(1) }
    
    // Form State
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var income by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }

    val animatedProgress by animateFloatAsState(
        targetValue = step / 3f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "progressAnimation"
    )

    Scaffold(
        containerColor = BackgroundWhite,
        topBar = {
            TopAppBar(
                title = { Text("Tell Us About You", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { if (step > 1) step-- else onBack() }) {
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
            Surface(
                color = BackgroundWhite,
                modifier = Modifier.padding(16.dp)
            ) {
                Button(
                    onClick = {
                        if (step < 3) {
                            step++
                        } else {
                            onComplete(
                                UserProfile(
                                    age = age.toIntOrNull() ?: 0,
                                    gender = gender,
                                    income = income.toDoubleOrNull() ?: 0.0,
                                    occupation = occupation,
                                    state = state,
                                    district = district,
                                    category = category
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Black,
                        contentColor = White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 4.dp)
                ) {
                    Text(if (step < 3) "Next" else "Find Schemes", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryBlue,
                trackColor = SurfaceLight,
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { -it } + fadeOut())
                    } else {
                        (slideInHorizontally { -it } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
                    }.using(SizeTransform(clip = false))
                },
                label = "stepAnimation"
            ) { targetStep ->
                Column {
                    when (targetStep) {
                        1 -> StepPersonalInfo(age, { age = it }, gender, { gender = it })
                        2 -> StepFinancial(income, { income = it }, occupation, { occupation = it })
                        3 -> StepLocation(state, { state = it }, district, { district = it }, category, { category = it })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepPersonalInfo(age: String, onAgeChange: (String) -> Unit, gender: String, onGenderChange: (String) -> Unit) {
    Text("Personal Information", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = TextBlack)
    Spacer(modifier = Modifier.height(24.dp))
    
    OutlinedTextField(
        value = age,
        onValueChange = onAgeChange,
        label = { Text("Your Age") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderGray,
            focusedContainerColor = SurfaceLight,
            unfocusedContainerColor = SurfaceLight
        )
    )
    
    Spacer(modifier = Modifier.height(32.dp))
    
    Text("Gender", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextBlack)
    Spacer(modifier = Modifier.height(12.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Male", "Female", "Other").forEach { g ->
            FilterChip(
                selected = gender == g,
                onClick = { onGenderChange(g) },
                label = { Text(g) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Black,
                    selectedLabelColor = White,
                    containerColor = SurfaceLight,
                    labelColor = TextBlack
                ),
                border = FilterChipDefaults.filterChipBorder(
                    borderColor = BorderGray,
                    selectedBorderColor = Black,
                    enabled = true,
                    selected = gender == g
                )
            )
        }
    }
}

@Composable
fun StepFinancial(income: String, onIncomeChange: (String) -> Unit, occupation: String, onOccupationChange: (String) -> Unit) {
    Text("Income & Occupation", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = TextBlack)
    Spacer(modifier = Modifier.height(24.dp))
    
    OutlinedTextField(
        value = income,
        onValueChange = onIncomeChange,
        label = { Text("Annual Family Income (₹)") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderGray,
            focusedContainerColor = SurfaceLight,
            unfocusedContainerColor = SurfaceLight
        ),
        trailingIcon = { IconButton(onClick = {}) { Icon(Icons.Default.Mic, "Voice Input", tint = PrimaryBlue) } }
    )
    
    Spacer(modifier = Modifier.height(16.dp))
    
    OutlinedTextField(
        value = occupation,
        onValueChange = onOccupationChange,
        label = { Text("Occupation (e.g. Farmer, Student)") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderGray,
            focusedContainerColor = SurfaceLight,
            unfocusedContainerColor = SurfaceLight
        )
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StepLocation(state: String, onStateChange: (String) -> Unit, district: String, onDistrictChange: (String) -> Unit, category: String, onCategoryChange: (String) -> Unit) {
    Text("Location & Category", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = TextBlack)
    Spacer(modifier = Modifier.height(24.dp))
    
    OutlinedTextField(
        value = state,
        onValueChange = onStateChange,
        label = { Text("State") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderGray,
            focusedContainerColor = SurfaceLight,
            unfocusedContainerColor = SurfaceLight
        )
    )
    
    Spacer(modifier = Modifier.height(16.dp))
    
    OutlinedTextField(
        value = district,
        onValueChange = onDistrictChange,
        label = { Text("District") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderGray,
            focusedContainerColor = SurfaceLight,
            unfocusedContainerColor = SurfaceLight
        )
    )

    Spacer(modifier = Modifier.height(32.dp))
    
    Text("Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextBlack)
    Spacer(modifier = Modifier.height(12.dp))
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("General", "OBC", "EWS", "SC", "ST").forEach { c ->
            FilterChip(
                selected = category == c,
                onClick = { onCategoryChange(c) },
                label = { Text(c) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Black,
                    selectedLabelColor = White,
                    containerColor = SurfaceLight
                )
            )
        }
    }
}
