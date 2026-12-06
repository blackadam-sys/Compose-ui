package com.fabulouslife.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fabulouslife.app.data.local.UserProfileEntity
import com.fabulouslife.app.data.preferences.UserPreferences
import com.fabulouslife.app.data.repository.AppRepository
import com.fabulouslife.app.viewmodel.FabulousViewModel
import com.fabulouslife.app.ui.screens.*
import kotlinx.coroutines.launch

private data class Destination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
private val destinations = listOf(
    Destination("home", "Home", Icons.Outlined.Home),
    Destination("journeys", "Journeys", Icons.Outlined.Explore),
    Destination("habits", "Habits", Icons.Outlined.CheckCircle),
    Destination("wellness", "Wellness", Icons.Outlined.Spa),
    Destination("profile", "Profile", Icons.Outlined.Person)
)

@Composable
fun FabulousRoot(repository: AppRepository, preferences: UserPreferences) {
    val viewModel: FabulousViewModel = viewModel(factory = FabulousViewModel.Factory(repository))
    val profile by viewModel.profile.collectAsState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { viewModel.seedDefaults() }

    if (profile == null) {
        OnboardingScreen { newProfile: UserProfileEntity ->
            viewModel.completeOnboarding(newProfile)
            scope.launch { preferences.setThemeMode(newProfile.themeMode) }
        }
    } else {
        FabulousNavigation(viewModel, preferences)
    }
}

@Composable
private fun FabulousNavigation(viewModel: FabulousViewModel, preferences: UserPreferences) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentDestination = backStack?.destination
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                destinations.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true ||
                        (destination.route == "profile" && currentDestination?.route == "analytics")
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        } },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                        alwaysShowLabel = true
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        NavHost(navController = navController, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                HomeScreen(viewModel, onOpenJourneys = { navController.navigate("journeys") }, onOpenHabits = { navController.navigate("habits") }, onOpenAnalytics = { navController.navigate("analytics") }, onOpenRoutines = { navController.navigate("routines") })
            }
            composable("journeys") { JourneysScreen(viewModel) }
            composable("habits") { HabitsScreen(viewModel) }
            composable("wellness") { WellnessScreen(viewModel) }
            composable("profile") { ProfileScreen(viewModel, preferences, onOpenAnalytics = { navController.navigate("analytics") }) }
            composable("analytics") { AnalyticsScreen(viewModel) { navController.popBackStack() } }
            composable("routines") { RoutinesScreen(viewModel) { navController.popBackStack() } }
        }
    }
}
