package com.gsoft.jobapplications

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gsoft.jobapplications.ui.screen.JobFormScreen
import com.gsoft.jobapplications.ui.screen.JobListScreen

@Composable
fun App() {
    val navController = rememberNavController()
    MaterialTheme {
        NavHost(navController = navController, startDestination = "list") {
            composable("list") {
                JobListScreen(navController = navController)
            }
            composable(
                route = "form/{applicationId}",
                arguments = listOf(
                    navArgument("applicationId") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->
                val applicationId = entry.arguments?.getString("applicationId")
                JobFormScreen(
                    navController = navController,
                    applicationId = applicationId
                )
            }
        }
    }
}
