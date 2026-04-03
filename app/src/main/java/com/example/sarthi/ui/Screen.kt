package com.example.sarthi.ui

sealed class Screen(val route: String) {
    object SignIn : Screen("sign_in")
    object SignUp : Screen("sign_up")
    object Home : Screen("home")
    object EligibilityForm : Screen("eligibility_form")
    object Results : Screen("results")
    object SchemeDetail : Screen("scheme_detail")
    object AiAssistant : Screen("ai_assistant")
    object Tracker : Screen("tracker")
    object HelpCenters : Screen("help_centers")
    object Profile : Screen("profile")
}
