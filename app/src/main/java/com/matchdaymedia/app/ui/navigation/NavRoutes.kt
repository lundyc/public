package com.matchdaymedia.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavRoute(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Dashboard : NavRoute("dashboard", "Dashboard", Icons.Default.Home)
    data object Matches : NavRoute("matches", "Matches", Icons.Default.SportsSoccer)
    data object Graphics : NavRoute("graphics", "Graphics", Icons.Default.AutoAwesome)
    data object League : NavRoute("league", "League", Icons.Default.TableChart)
    data object Settings : NavRoute("settings", "Settings", Icons.Default.Settings)
}

val bottomRoutes = listOf(
    NavRoute.Dashboard,
    NavRoute.Matches,
    NavRoute.Graphics,
    NavRoute.League,
    NavRoute.Settings,
)

object DetailRoutes {
    const val MATCH_DETAIL_PATTERN = "match/{matchId}"
    const val MATCH_DETAIL_BASE = "match"
    const val MATCH_CREATE = "match_create"
    const val MATCH_EDIT_PATTERN = "match_edit/{matchId}"
    const val MATCH_EDIT_BASE = "match_edit"
    const val GRAPHIC_EDITOR_PATTERN = "graphic/{matchId}/{graphicType}"
    const val GRAPHIC_EDITOR_BASE = "graphic"
    const val CLUB_SETUP = "club_setup"
    const val FIXTURES = "fixtures"
}
