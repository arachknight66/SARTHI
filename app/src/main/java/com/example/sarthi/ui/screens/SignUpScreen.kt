package com.example.sarthi.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sarthi.data.model.UserProfile
import com.example.sarthi.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onSignUpComplete: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var guardianName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var adharNumber by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var category by remember { mutableStateOf("General") }
    var occupation by remember { mutableStateOf("") }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    Scaffold(
        containerColor = BackgroundWhite,
        topBar = {
            TopAppBar(
                title = { Text("Create Account", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextBlack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -20 })
            ) {
                Text(
                    "Personal Details",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )
            }

            // Using explicit lambdas to avoid resolution issues
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 100)) + 
                        slideInHorizontally(initialOffsetX = { -20 })
            ) {
                SignUpTextField(value = name, onValueChange = { name = it }, label = "Full Name")
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 150)) + 
                        slideInHorizontally(initialOffsetX = { -20 })
            ) {
                SignUpTextField(value = guardianName, onValueChange = { guardianName = it }, label = "Father/Guardian Name")
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 200)) + 
                        slideInHorizontally(initialOffsetX = { -20 })
            ) {
                SignUpTextField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = "Phone Number")
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 250)) + 
                        slideInHorizontally(initialOffsetX = { -20 })
            ) {
                SignUpTextField(value = adharNumber, onValueChange = { adharNumber = it }, label = "Aadhar Number")
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 300)) + 
                        slideInHorizontally(initialOffsetX = { -20 })
            ) {
                SignUpTextField(value = age, onValueChange = { age = it }, label = "Age")
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 400))
            ) {
                Column {
                    Text("Gender", fontWeight = FontWeight.Bold, color = TextBlack)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Male", "Female", "Other").forEach { g ->
                            FilterChip(
                                selected = gender == g,
                                onClick = { gender = g },
                                label = { Text(g) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Black,
                                    selectedLabelColor = White,
                                    containerColor = SurfaceLight
                                )
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 500))
            ) {
                Column {
                    Text("Category", fontWeight = FontWeight.Bold, color = TextBlack)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("General", "OBC", "EWS", "SC", "ST").forEach { c ->
                            FilterChip(
                                selected = category == c,
                                onClick = { category = c },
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
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 600)) + 
                        slideInHorizontally(initialOffsetX = { -20 })
            ) {
                SignUpTextField(value = occupation, onValueChange = { occupation = it }, label = "Occupation")
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(500, delayMillis = 800)) + scaleIn(initialScale = 0.9f)
            ) {
                Button(
                    onClick = {
                        onSignUpComplete(
                            UserProfile(
                                name = name,
                                guardianName = guardianName,
                                phoneNumber = phoneNumber,
                                adharNumber = adharNumber,
                                age = age.toIntOrNull() ?: 0,
                                gender = gender,
                                category = category,
                                occupation = occupation
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Black, contentColor = White),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 4.dp)
                ) {
                    Text("Complete Registration", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SignUpTextField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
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
