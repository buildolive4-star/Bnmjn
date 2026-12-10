package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.SmartCampusViewModel
import com.example.ui.components.BottomNavItem
import com.example.ui.components.CosmicAnimatedBackground
import com.example.ui.components.FloatingNeonBottomBar
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.ExaminationsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.HomeworkScreen
import com.example.ui.screens.ImprovementPlanScreen
import com.example.ui.screens.LearningHubScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.SmartCampusTheme

const val ROUTE_HOME = "home"
const val ROUTE_LEARNING = "learning"
const val ROUTE_MATERIALS = "materials"
const val ROUTE_HOMEWORK = "homework"
const val ROUTE_RESULTS = "results"
const val ROUTE_PROFILE = "profile"
const val ROUTE_ATTENDANCE = "attendance"
const val ROUTE_EXAMS = "exams"
const val ROUTE_IMPROVEMENT = "improvement"
const val ROUTE_NOTIFICATIONS = "notifications"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartCampusTheme {
                SmartCampusAppShell()
            }
        }
    }
}

@Composable
private fun SmartCampusAppShell(
    viewModel: SmartCampusViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = LocalCampusColors.current

    LaunchedEffect(state.bannerMessage) {
        val message = state.bannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.dismissBanner()
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        val topLevelTabs = setOf(ROUTE_HOME, ROUTE_LEARNING, ROUTE_HOMEWORK, ROUTE_RESULTS, ROUTE_PROFILE)
        if (route in topLevelTabs) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    val bottomItems = remember(state.pendingHomeworkCount) {
        listOf(
            BottomNavItem(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavItem(ROUTE_LEARNING, "Learning", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
            BottomNavItem(
                ROUTE_HOMEWORK,
                "Homework",
                Icons.AutoMirrored.Filled.Assignment,
                Icons.AutoMirrored.Outlined.Assignment,
                badgeCount = state.pendingHomeworkCount
            ),
            BottomNavItem(ROUTE_RESULTS, "Results", Icons.Filled.Assessment, Icons.Outlined.Assessment),
            BottomNavItem(ROUTE_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val activeBottomRoute = when (currentRoute) {
        ROUTE_MATERIALS -> ROUTE_LEARNING
        ROUTE_IMPROVEMENT -> ROUTE_RESULTS
        ROUTE_ATTENDANCE, ROUTE_EXAMS, ROUTE_NOTIFICATIONS -> ROUTE_HOME
        else -> currentRoute
    }

    CosmicAnimatedBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 96.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = colors.glassHighlight,
                        contentColor = Color.White
                    )
                }
            }
        ) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) },
                    popEnterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(240)
                        ) + fadeIn(tween(200))
                    },
                    popExitTransition = { fadeOut(animationSpec = tween(180)) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(ROUTE_HOME) {
                        HomeDashboardScreen(
                            state = state,
                            onNavigate = navigateTo
                        )
                    }
                    composable(ROUTE_LEARNING) {
                        LearningHubScreen(
                            state = state,
                            initialTab = 0,
                            onSaveLectureProgress = viewModel::saveLectureProgress
                        )
                    }
                    composable(ROUTE_MATERIALS) {
                        LearningHubScreen(
                            state = state,
                            initialTab = 1,
                            onSaveLectureProgress = viewModel::saveLectureProgress
                        )
                    }
                    composable(ROUTE_HOMEWORK) {
                        HomeworkScreen(
                            state = state,
                            onSubmitAnswer = viewModel::submitHomework
                        )
                    }
                    composable(ROUTE_RESULTS) {
                        ResultsScreen(
                            state = state,
                            onOpenImprovementPlan = { navigateTo(ROUTE_IMPROVEMENT) }
                        )
                    }
                    composable(ROUTE_PROFILE) {
                        ProfileScreen(
                            state = state,
                            onUpdateProfile = viewModel::updateProfile,
                            onUpdatePreferences = viewModel::updatePreferences,
                            onResetPrototype = viewModel::resetPrototype
                        )
                    }
                    composable(ROUTE_ATTENDANCE) {
                        AttendanceScreen(
                            state = state,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(ROUTE_EXAMS) {
                        ExaminationsScreen(
                            state = state,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(ROUTE_IMPROVEMENT) {
                        ImprovementPlanScreen(
                            state = state,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(ROUTE_NOTIFICATIONS) {
                        NotificationsScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onMarkRead = viewModel::markNotificationRead,
                            onMarkAllRead = viewModel::markAllNotificationsRead
                        )
                    }
                }

                FloatingNeonBottomBar(
                    items = bottomItems,
                    selectedRoute = activeBottomRoute,
                    onSelect = navigateTo,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
