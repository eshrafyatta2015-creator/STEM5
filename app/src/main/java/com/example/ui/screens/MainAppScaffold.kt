package com.example.ui.screens

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.theme.GoldenAmber
import com.example.ui.theme.SlateNavy
import com.example.viewmodel.StemBookViewModel

const val ROUTE_BOOK = "book"
const val ROUTE_HUB = "hub"
const val ROUTE_QA = "qa"
const val ROUTE_ACTIVITY = "activity/{activityId}"

private data class TopDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

private val topDestinations = listOf(
    TopDestination(ROUTE_BOOK, "الكتاب التفاعلي", Icons.Rounded.AutoStories, "nav_book"),
    TopDestination(ROUTE_HUB, "الأنشطة (18)", Icons.Rounded.Apps, "nav_hub"),
    TopDestination(ROUTE_QA, "الأسئلة والإجابات", Icons.Rounded.QuestionAnswer, "nav_qa")
)

@Composable
fun MainAppScaffold(
    stemViewModel: StemBookViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showNavChrome = currentRoute in listOf(ROUTE_BOOK, ROUTE_HUB, ROUTE_QA)

    val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openActivity: (String) -> Unit = { activityId ->
        navController.navigate("activity/$activityId") {
            launchSingleTop = true
        }
    }

    val openPageInBook: (Int) -> Unit = { page ->
        stemViewModel.requestJumpToPage(page)
        navController.navigate(ROUTE_BOOK) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (showNavChrome && isWideScreen) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.safeDrawing
                ) {
                    topDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(dest.route) },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = {
                                Text(
                                    text = dest.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SlateNavy,
                                selectedTextColor = SlateNavy,
                                indicatorColor = GoldenAmber.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.testTag(dest.tag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showNavChrome && !isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTopLevel(dest.route) },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SlateNavy,
                                        selectedTextColor = SlateNavy,
                                        indicatorColor = GoldenAmber.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier.testTag(dest.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_BOOK,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(ROUTE_BOOK) {
                        BookReaderScreen(
                            viewModel = stemViewModel,
                            onOpenActivity = openActivity,
                            onOpenHub = { navigateToTopLevel(ROUTE_HUB) }
                        )
                    }
                    composable(ROUTE_HUB) {
                        ActivitiesHubScreen(
                            viewModel = stemViewModel,
                            onOpenActivity = openActivity,
                            onOpenPageInBook = openPageInBook
                        )
                    }
                    composable(ROUTE_QA) {
                        QaBankScreen(
                            viewModel = stemViewModel,
                            onOpenActivity = openActivity,
                            onOpenPageInBook = openPageInBook
                        )
                    }
                    composable(
                        route = ROUTE_ACTIVITY,
                        arguments = listOf(navArgument("activityId") { type = NavType.StringType })
                    ) { entry ->
                        val activityId = entry.arguments?.getString("activityId") ?: ""
                        ActivityStudioScreen(
                            activityId = activityId,
                            viewModel = stemViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenPageInBook = openPageInBook
                        )
                    }
                }
            }
        }
    }
}
