package com.smsforward.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.smsforward.ui.dashboard.DashboardScreen
import com.smsforward.ui.logs.LogDetailScreen
import com.smsforward.ui.logs.LogsScreen
import com.smsforward.ui.rules.RuleEditorScreen
import com.smsforward.ui.rules.RulesScreen
import com.smsforward.ui.settings.SettingsScreen
import com.smsforward.ui.smtp.SmtpConfigScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Route.DASHBOARD) {
        composable(Route.DASHBOARD) {
            DashboardScreen(
                onNavigateToRules = { navController.navigate(Route.RULES) },
                onNavigateToSmtp = { navController.navigate(Route.SMTP_CONFIG) },
                onNavigateToLogs = { navController.navigate(Route.LOGS) },
                onNavigateToSettings = { navController.navigate(Route.SETTINGS) }
            )
        }
        composable(Route.RULES) {
            RulesScreen(
                onNavigateToEditor = { ruleId ->
                    navController.navigate(Route.ruleEditor(ruleId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            Route.RULE_EDITOR,
            arguments = listOf(navArgument("ruleId") { type = NavType.LongType })
        ) { backStackEntry ->
            val ruleId = backStackEntry.arguments?.getLong("ruleId") ?: 0L
            RuleEditorScreen(
                ruleId = ruleId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Route.SMTP_CONFIG) {
            SmtpConfigScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Route.LOGS) {
            LogsScreen(
                onNavigateToDetail = { logId ->
                    navController.navigate(Route.logDetail(logId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            Route.LOG_DETAIL,
            arguments = listOf(navArgument("logId") { type = NavType.LongType })
        ) { backStackEntry ->
            val logId = backStackEntry.arguments?.getLong("logId") ?: 0L
            LogDetailScreen(
                logId = logId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Route.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
