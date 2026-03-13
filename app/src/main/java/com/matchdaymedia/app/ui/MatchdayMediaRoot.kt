package com.matchdaymedia.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.matchdaymedia.app.ui.dashboard.DashboardScreen
import com.matchdaymedia.app.ui.dashboard.DashboardViewModel
import com.matchdaymedia.app.ui.graphics.GraphicEditorScreen
import com.matchdaymedia.app.ui.graphics.GraphicEditorViewModel
import com.matchdaymedia.app.ui.graphics.GraphicsHubScreen
import com.matchdaymedia.app.ui.graphics.GraphicsHubViewModel
import com.matchdaymedia.app.ui.fixtures.FixturesScreen
import com.matchdaymedia.app.ui.fixtures.FixturesViewModel
import com.matchdaymedia.app.ui.league.LeagueScreen
import com.matchdaymedia.app.ui.league.LeagueViewModel
import com.matchdaymedia.app.ui.matchdetail.MatchDetailScreen
import com.matchdaymedia.app.ui.matchdetail.MatchDetailViewModel
import com.matchdaymedia.app.ui.matches.MatchEditorScreen
import com.matchdaymedia.app.ui.matches.MatchEditorViewModel
import com.matchdaymedia.app.ui.matches.MatchesScreen
import com.matchdaymedia.app.ui.matches.MatchesViewModel
import com.matchdaymedia.app.ui.navigation.DetailRoutes
import com.matchdaymedia.app.ui.navigation.NavRoute
import com.matchdaymedia.app.ui.navigation.bottomRoutes
import com.matchdaymedia.app.ui.settings.ClubConfigViewModel
import com.matchdaymedia.app.ui.settings.ClubSetupScreen
import com.matchdaymedia.app.ui.settings.SettingsScreen
import com.matchdaymedia.app.ui.settings.SettingsViewModel

@Composable
fun MatchdayMediaRoot(
    rootViewModel: RootViewModel = hiltViewModel(),
) {
    LaunchedEffect(rootViewModel) { /* Keep root startup tasks alive. */ }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val selectedRoute = bottomRoutes.firstOrNull { route ->
        destination?.hierarchy?.any { it.route == route.route } == true
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomRoutes.forEach { route ->
                    NavigationBarItem(
                        selected = selectedRoute?.route == route.route,
                        onClick = {
                            navController.navigate(route.route) {
                                launchSingleTop = true
                                restoreState = true
                                popUpTo(NavRoute.Dashboard.route) { saveState = true }
                            }
                        },
                        icon = { Icon(route.icon, contentDescription = route.label) },
                        label = { Text(route.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = NavRoute.Dashboard.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(NavRoute.Dashboard.route) {
                val vm: DashboardViewModel = hiltViewModel()
                DashboardScreen(
                    viewModel = vm,
                    onCreateMatch = { navController.navigate(DetailRoutes.MATCH_CREATE) },
                    onOpenMatch = { matchId ->
                        navController.navigate("${DetailRoutes.MATCH_DETAIL_BASE}/$matchId")
                    },
                    onQuickGraphic = { matchId, type ->
                        navController.navigate("${DetailRoutes.GRAPHIC_EDITOR_BASE}/$matchId/${type.name}")
                    },
                    onOpenLeague = { navController.navigate(NavRoute.League.route) },
                )
            }
            composable(NavRoute.Matches.route) {
                val vm: MatchesViewModel = hiltViewModel()
                MatchesScreen(
                    viewModel = vm,
                    onOpenMatch = { matchId ->
                        navController.navigate("${DetailRoutes.MATCH_DETAIL_BASE}/$matchId")
                    },
                    onCreateMatch = { navController.navigate(DetailRoutes.MATCH_CREATE) },
                    onEditMatch = { matchId ->
                        navController.navigate("${DetailRoutes.MATCH_EDIT_BASE}/$matchId")
                    },
                )
            }
            composable(DetailRoutes.MATCH_CREATE) {
                val vm: MatchEditorViewModel = hiltViewModel()
                MatchEditorScreen(
                    viewModel = vm,
                    editingMatchId = null,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = DetailRoutes.MATCH_EDIT_PATTERN,
                arguments = listOf(navArgument("matchId") { type = NavType.LongType }),
            ) { entry ->
                val matchId = entry.arguments?.getLong("matchId") ?: return@composable
                val vm: MatchEditorViewModel = hiltViewModel()
                MatchEditorScreen(
                    viewModel = vm,
                    editingMatchId = matchId,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(NavRoute.Graphics.route) {
                val vm: GraphicsHubViewModel = hiltViewModel()
                GraphicsHubScreen(
                    viewModel = vm,
                    onOpenEditor = { matchId, type ->
                        navController.navigate("${DetailRoutes.GRAPHIC_EDITOR_BASE}/$matchId/${type.name}")
                    },
                )
            }
            composable(NavRoute.League.route) {
                val vm: LeagueViewModel = hiltViewModel()
                LeagueScreen(
                    viewModel = vm,
                    onOpenFixtures = { navController.navigate(DetailRoutes.FIXTURES) },
                )
            }
            composable(NavRoute.Settings.route) {
                val vm: SettingsViewModel = hiltViewModel()
                SettingsScreen(
                    viewModel = vm,
                    onOpenClubSetup = { navController.navigate(DetailRoutes.CLUB_SETUP) },
                )
            }
            composable(DetailRoutes.CLUB_SETUP) {
                val vm: ClubConfigViewModel = hiltViewModel()
                ClubSetupScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(DetailRoutes.FIXTURES) {
                val vm: FixturesViewModel = hiltViewModel()
                FixturesScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = DetailRoutes.MATCH_DETAIL_PATTERN,
                arguments = listOf(navArgument("matchId") { type = NavType.LongType }),
            ) { entry ->
                val matchId = entry.arguments?.getLong("matchId") ?: return@composable
                val vm: MatchDetailViewModel = hiltViewModel()
                MatchDetailScreen(
                    viewModel = vm,
                    matchId = matchId,
                    onOpenGraphicEditor = { type ->
                        navController.navigate("${DetailRoutes.GRAPHIC_EDITOR_BASE}/$matchId/${type.name}")
                    },
                )
            }
            composable(
                route = DetailRoutes.GRAPHIC_EDITOR_PATTERN,
                arguments = listOf(
                    navArgument("matchId") { type = NavType.LongType },
                    navArgument("graphicType") { type = NavType.StringType },
                ),
            ) { entry ->
                val matchId = entry.arguments?.getLong("matchId") ?: return@composable
                val graphicType = entry.arguments?.getString("graphicType") ?: return@composable
                val vm: GraphicEditorViewModel = hiltViewModel()
                GraphicEditorScreen(
                    viewModel = vm,
                    matchId = matchId,
                    graphicTypeName = graphicType,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
