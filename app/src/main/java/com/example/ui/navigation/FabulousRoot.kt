package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.UserProfileEntity
import com.example.data.preferences.UserPreferences
import com.example.data.repository.AppRepository
import com.example.ui.components.SunriseMark
import com.example.ui.screens.*
import com.example.viewmodel.FabulousViewModel
import com.example.viewmodel.ProfileUiState
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_JOURNEYS = "journeys"
const val ROUTE_HABITS = "habits"
const val ROUTE_WELLNESS = "wellness"
const val ROUTE_PROFILE = "profile"
const val ROUTE_ANALYTICS = "analytics"
const val ROUTE_ROUTINES = "routines"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainDestinations = listOf(
    NavDestinationItem(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavDestinationItem(ROUTE_JOURNEYS, "Journeys", Icons.Filled.Explore, Icons.Outlined.Explore),
    NavDestinationItem(ROUTE_HABITS, "Habits", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
    NavDestinationItem(ROUTE_WELLNESS, "Wellness", Icons.Filled.Spa, Icons.Outlined.Spa),
    NavDestinationItem(ROUTE_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun FabulousRoot(repository: AppRepository, preferences: UserPreferences) {
    val viewModel: FabulousViewModel = viewModel(factory = FabulousViewModel.Factory(repository))
    val profileState by viewModel.profileUiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.seedDefaults()
    }

    when (profileState) {
        ProfileUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SunriseMark(size = 84.dp)
                    Text(
                        text = "Fabulous Life",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
        ProfileUiState.NeedsOnboarding -> {
            OnboardingScreen { newProfile: UserProfileEntity ->
                viewModel.completeOnboarding(newProfile)
                scope.launch { preferences.setThemeMode(newProfile.themeMode) }
            }
        }
        is ProfileUiState.Ready -> {
            FabulousNavigation(viewModel = viewModel, preferences = preferences)
        }
    }
}

@Composable
private fun FabulousNavigation(
    viewModel: FabulousViewModel,
    preferences: UserPreferences
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentDestination = backStack?.destination

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        Box(Modifier.padding(vertical = 12.dp)) {
                            SunriseMark(size = 42.dp)
                        }
                    },
                    windowInsets = WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Vertical + WindowInsetsSides.Start
                    )
                ) {
                    Spacer(Modifier.height(8.dp))
                    mainDestinations.forEach { destination ->
                        val selected = isDestinationSelected(currentDestination, destination.route)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(destination.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("nav_rail_${destination.route}"),
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Vertical + WindowInsetsSides.End
                    )
                ) { padding ->
                    FabulousNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        preferences = preferences,
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        mainDestinations.forEach { destination ->
                            val selected = isDestinationSelected(currentDestination, destination.route)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(destination.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = destination.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = destination.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                alwaysShowLabel = true,
                                modifier = Modifier.testTag("nav_bar_${destination.route}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { padding ->
                FabulousNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    preferences = preferences,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

private fun isDestinationSelected(
    currentDestination: androidx.navigation.NavDestination?,
    route: String
): Boolean {
    return currentDestination?.hierarchy?.any { it.route == route } == true ||
        (route == ROUTE_PROFILE && currentDestination?.route == ROUTE_ANALYTICS) ||
        (route == ROUTE_HOME && currentDestination?.route == ROUTE_ROUTINES)
}

@Composable
private fun FabulousNavHost(
    navController: NavHostController,
    viewModel: FabulousViewModel,
    preferences: UserPreferences,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME,
        modifier = modifier
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                viewModel = viewModel,
                onOpenJourneys = { navController.navigate(ROUTE_JOURNEYS) },
                onOpenHabits = { navController.navigate(ROUTE_HABITS) },
                onOpenAnalytics = { navController.navigate(ROUTE_ANALYTICS) },
                onOpenRoutines = { navController.navigate(ROUTE_ROUTINES) }
            )
        }
        composable(ROUTE_JOURNEYS) { JourneysScreen(viewModel) }
        composable(ROUTE_HABITS) { HabitsScreen(viewModel) }
        composable(ROUTE_WELLNESS) { WellnessScreen(viewModel) }
        composable(ROUTE_PROFILE) {
            ProfileScreen(
                viewModel = viewModel,
                preferences = preferences,
                onOpenAnalytics = { navController.navigate(ROUTE_ANALYTICS) }
            )
        }
        composable(ROUTE_ANALYTICS) {
            AnalyticsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(ROUTE_ROUTINES) {
            RoutinesScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
    }
}
