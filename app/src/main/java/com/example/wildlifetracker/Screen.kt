package com.example.wildlifetracker
//
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login") // <-- NEW
    object Dashboard : Screen("dashboard")
    object Form : Screen("form")
    object Media : Screen("media")
}