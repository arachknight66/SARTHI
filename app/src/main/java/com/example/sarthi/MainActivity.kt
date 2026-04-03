package com.example.sarthi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.sarthi.ui.Screen
import com.example.sarthi.ui.screens.*
import com.example.sarthi.ui.theme.*
import com.example.sarthi.viewmodel.SarthiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SarthiTheme {
                val navController = rememberNavController()
                val viewModel: SarthiViewModel = viewModel()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val bottomBarScreens = listOf(
                    Screen.Home.route,
                    Screen.AiAssistant.route,
                    Screen.Tracker.route,
                    Screen.HelpCenters.route,
                    Screen.Profile.route
                )
                
                val showBottomBar = currentDestination?.route in bottomBarScreens

                Scaffold(
                    containerColor = BackgroundWhite,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = BackgroundWhite,
                                tonalElevation = 0.dp
                            ) {
                                val items = listOf(
                                    Triple(Screen.Home, "Home", Icons.Default.Home),
                                    Triple(Screen.Tracker, "Track", Icons.AutoMirrored.Filled.List),
                                    Triple(Screen.AiAssistant, "AI Chat", Icons.AutoMirrored.Filled.Chat),
                                    Triple(Screen.HelpCenters, "Centers", Icons.Default.LocationOn),
                                    Triple(Screen.Profile, "Profile", Icons.Default.Person)
                                )
                                items.forEach { (screen, label, icon) ->
                                    val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                                    NavigationBarItem(
                                        icon = { Icon(icon, contentDescription = label) },
                                        label = { Text(label) },
                                        selected = isSelected,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = White,
                                            selectedTextColor = Black,
                                            indicatorColor = Black,
                                            unselectedIconColor = TextGray,
                                            unselectedTextColor = TextGray
                                        ),
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.SignIn.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.SignIn.route) {
                            SignInScreen(
                                viewModel = viewModel,
                                onSignInSuccess = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.SignIn.route) { inclusive = true }
                                    }
                                },
                                onSignUpClick = {
                                    navController.navigate(Screen.SignUp.route)
                                }
                            )
                        }
                        composable(Screen.SignUp.route) {
                            SignUpScreen(
                                onBack = { navController.popBackStack() },
                                onSignUpComplete = { profile ->
                                    viewModel.updateFullProfile(profile)
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.SignIn.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onNavigateToForm = { navController.navigate(Screen.EligibilityForm.route) }
                            )
                        }
                        composable(Screen.EligibilityForm.route) {
                            EligibilityFormScreen(
                                onBack = { navController.popBackStack() },
                                onComplete = { profile ->
                                    viewModel.submitProfile(profile)
                                    navController.navigate(Screen.Results.route)
                                }
                            )
                        }
                        composable(Screen.Results.route) {
                            val schemes by viewModel.eligibleSchemes.collectAsState()
                            val isLoading by viewModel.isLoading.collectAsState()
                            ResultsScreen(
                                isLoading = isLoading,
                                schemes = schemes,
                                onBack = { navController.popBackStack() },
                                onSelectScheme = { result ->
                                    viewModel.selectScheme(result)
                                    navController.navigate(Screen.SchemeDetail.route)
                                }
                            )
                        }
                        composable(Screen.SchemeDetail.route) {
                            val selectedResult by viewModel.selectedScheme.collectAsState()
                            SchemeDetailScreen(
                                result = selectedResult,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.AiAssistant.route) {
                            AiAssistantScreen(viewModel = viewModel)
                        }
                        composable(Screen.Tracker.route) {
                            TrackerScreen(viewModel = viewModel)
                        }
                        composable(Screen.HelpCenters.route) {
                            HelpCentersScreen()
                        }
                        composable(Screen.Profile.route) {
                            ProfileScreen(
                                viewModel = viewModel,
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate(Screen.SignIn.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
