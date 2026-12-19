package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.KrewtideAppTopBar
import com.example.ui.screens.ActivityDetailsScreen
import com.example.ui.screens.CreateActivityScreen
import com.example.ui.screens.ExploreActivitiesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.JoinManagementScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SafetySettingsScreen
import com.example.ui.theme.KrewtideThemeTokens
import com.example.ui.theme.ThemeMode

object KrewtideRoutes {
    const val LANDING = "landing"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val CREW = "crew"
    const val MESSAGES = "messages"
    const val CREATE = "create"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
    const val SAFETY = "safety"
    const val DETAILS_BASE = "details"
    const val DETAILS = "details/{activityId}"

    fun detailsRoute(activityId: String) = "$DETAILS_BASE/$activityId"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun KrewtideApp(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isDarkTheme: Boolean = false,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    viewModel: KrewtideViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: KrewtideRoutes.LANDING
    val snackbarHostState = remember { SnackbarHostState() }
    val ext = KrewtideThemeTokens.colors

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeMessage()
        }
    }

    val navTabs = remember {
        listOf(
            NavTabItem(KrewtideRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavTabItem(KrewtideRoutes.EXPLORE, "Explore", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
            NavTabItem(KrewtideRoutes.CREW, "My Crew", Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_crew"),
            NavTabItem(KrewtideRoutes.MESSAGES, "Messages", Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_messages"),
        )
    }

    val showAppShell by remember(currentRoute) {
        derivedStateOf {
            currentRoute in setOf(
                KrewtideRoutes.HOME,
                KrewtideRoutes.EXPLORE,
                KrewtideRoutes.CREW,
                KrewtideRoutes.MESSAGES,
                KrewtideRoutes.NOTIFICATIONS,
                KrewtideRoutes.PROFILE,
                KrewtideRoutes.SAFETY,
            )
        }
    }

    val navigateToTab: (String) -> Unit = remember(navController) {
        { route ->
            navController.navigate(route) {
                popUpTo(KrewtideRoutes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val density = LocalDensity.current
    var isExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                val expanded = with(density) { size.width.toDp() >= 840.dp }
                if (expanded != isExpanded) isExpanded = expanded
            },
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (showAppShell) {
                    KrewtideAppTopBar(
                        avatarUrl = state.userProfile.avatarUrl,
                        userInitials = state.userProfile.initials,
                        unreadCount = state.unreadNotificationCount,
                        isNotificationsActive = currentRoute == KrewtideRoutes.NOTIFICATIONS,
                        isProfileActive = currentRoute == KrewtideRoutes.PROFILE || currentRoute == KrewtideRoutes.SAFETY,
                        onLogoClick = { navController.navigate(KrewtideRoutes.LANDING) { launchSingleTop = true } },
                        onCreateClick = { navController.navigate(KrewtideRoutes.CREATE) { launchSingleTop = true } },
                        onNotificationsClick = { navigateToTab(KrewtideRoutes.NOTIFICATIONS) },
                        onProfileClick = { navigateToTab(KrewtideRoutes.PROFILE) },
                        onToggleDarkMode = {
                            onThemeModeChange(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                        },
                        modifier = Modifier.statusBarsPadding(),
                    )
                }
            },
            bottomBar = {
                if (showAppShell && !isExpanded) {
                    Column(
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 0.dp,
                        ) {
                            navTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        val badgeCount = if (tab.route == KrewtideRoutes.CREW) state.pendingRequestCount else 0
                                        if (badgeCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(
                                                        containerColor = ext.categoryOrange,
                                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                                    ) {
                                                        Text(badgeCount.toString())
                                                    }
                                                },
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label,
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label,
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showAppShell && isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = KrewtideRoutes.LANDING,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    composable(KrewtideRoutes.LANDING) {
                        LandingScreen(
                            featuredActivities = state.activities,
                            onSignUpClick = { navController.navigate(KrewtideRoutes.ONBOARDING) },
                            onExploreClick = { query ->
                                viewModel.updateSearchQuery(query)
                                viewModel.selectCategory(null)
                                navController.navigate(KrewtideRoutes.EXPLORE)
                            },
                            onCategoryClick = { cat ->
                                viewModel.selectCategory(cat)
                                navController.navigate(KrewtideRoutes.EXPLORE)
                            },
                            onOpenHomeClick = {
                                navController.navigate(KrewtideRoutes.HOME) {
                                    popUpTo(KrewtideRoutes.LANDING) { inclusive = true }
                                }
                            },
                            onActivityClick = { id ->
                                navController.navigate(KrewtideRoutes.detailsRoute(id))
                            },
                            onToggleDarkMode = {
                                onThemeModeChange(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                            },
                        )
                    }

                    composable(KrewtideRoutes.ONBOARDING) {
                        OnboardingScreen(
                            profile = state.userProfile,
                            onEmailChange = viewModel::updateEmail,
                            onToggleInterest = viewModel::toggleInterest,
                            onLocationChange = viewModel::updateCityAndNeighbourhood,
                            onBioChange = viewModel::updateBio,
                            onSkipToHome = {
                                navController.navigate(KrewtideRoutes.HOME) {
                                    popUpTo(KrewtideRoutes.LANDING) { inclusive = true }
                                }
                            },
                            onFinish = {
                                viewModel.showMessage("Welcome to Krewtide, ${state.userProfile.name.substringBefore(" ")}!")
                                navController.navigate(KrewtideRoutes.HOME) {
                                    popUpTo(KrewtideRoutes.LANDING) { inclusive = true }
                                }
                            },
                            onBackToLanding = { navController.popBackStack() },
                        )
                    }

                    composable(KrewtideRoutes.HOME) {
                        HomeDashboardScreen(
                            state = state,
                            onCitySelected = viewModel::selectCity,
                            onSearchSubmit = { q ->
                                viewModel.updateSearchQuery(q)
                                navigateToTab(KrewtideRoutes.EXPLORE)
                            },
                            onCategoryClick = { cat ->
                                viewModel.selectCategory(cat)
                                navigateToTab(KrewtideRoutes.EXPLORE)
                            },
                            onExploreClick = { navigateToTab(KrewtideRoutes.EXPLORE) },
                            onActivityClick = { id ->
                                navController.navigate(KrewtideRoutes.detailsRoute(id))
                            },
                            onOpenChatForActivity = { id ->
                                viewModel.openChatForActivity(id)
                                navigateToTab(KrewtideRoutes.MESSAGES)
                            },
                        )
                    }

                    composable(KrewtideRoutes.EXPLORE) {
                        ExploreActivitiesScreen(
                            state = state,
                            onSearchChange = viewModel::updateSearchQuery,
                            onCategoryChange = viewModel::selectCategory,
                            onDateFilterChange = viewModel::selectDateFilter,
                            onMaxDistanceChange = viewModel::selectMaxDistance,
                            onCostFilterChange = viewModel::selectCostFilter,
                            onMapModeChange = viewModel::setMapMode,
                            onActivityClick = { id ->
                                navController.navigate(KrewtideRoutes.detailsRoute(id))
                            },
                        )
                    }

                    composable(
                        route = KrewtideRoutes.DETAILS,
                        arguments = listOf(navArgument("activityId") { type = NavType.StringType }),
                    ) { entry ->
                        val activityId = entry.arguments?.getString("activityId") ?: state.activities.first().id
                        val activity = state.activities.firstOrNull { it.id == activityId } ?: state.activities.first()
                        ActivityDetailsScreen(
                            activity = activity,
                            onBack = { navController.popBackStack() },
                            onToggleBookmark = { viewModel.toggleBookmark(activity.id) },
                            onToggleJoinRequest = { viewModel.toggleJoinRequest(activity.id) },
                            onOpenChat = {
                                viewModel.openChatForActivity(activity.id)
                                navigateToTab(KrewtideRoutes.MESSAGES)
                            },
                        )
                    }

                    composable(KrewtideRoutes.CREATE) {
                        CreateActivityScreen(
                            draft = state.createDraft,
                            onDraftChange = viewModel::updateDraft,
                            onPublish = {
                                val createdId = viewModel.publishDraftActivity()
                                navController.navigate(KrewtideRoutes.detailsRoute(createdId)) {
                                    popUpTo(KrewtideRoutes.HOME)
                                }
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(KrewtideRoutes.CREW) {
                        JoinManagementScreen(
                            activity = state.managedActivity,
                            requests = state.joinRequests,
                            onDecision = viewModel::decideJoinRequest,
                            onViewActivity = {
                                navController.navigate(KrewtideRoutes.detailsRoute(state.managedActivity.id))
                            },
                            onOpenGroupChat = {
                                viewModel.openChatForActivity(state.managedActivity.id)
                                navigateToTab(KrewtideRoutes.MESSAGES)
                            },
                        )
                    }

                    composable(KrewtideRoutes.MESSAGES) {
                        MessagesScreen(
                            chats = state.chats,
                            selectedChatId = state.selectedChatId,
                            onSelectChat = viewModel::selectChat,
                            onSendMessage = viewModel::sendMessage,
                            onManageRequestsClick = { navigateToTab(KrewtideRoutes.CREW) },
                            onOpenActivityDetails = { id ->
                                navController.navigate(KrewtideRoutes.detailsRoute(id))
                            },
                        )
                    }

                    composable(KrewtideRoutes.NOTIFICATIONS) {
                        NotificationsScreen(
                            notifications = state.notifications,
                            onMarkAllRead = viewModel::markAllNotificationsRead,
                            onNotificationClick = { notif ->
                                viewModel.markNotificationRead(notif.id)
                                when (notif.targetRoute) {
                                    "messages" -> {
                                        notif.targetActivityId?.let(viewModel::openChatForActivity)
                                        navigateToTab(KrewtideRoutes.MESSAGES)
                                    }
                                    "crew" -> navigateToTab(KrewtideRoutes.CREW)
                                    "details" -> {
                                        val targetId = notif.targetActivityId ?: state.activities.first().id
                                        navController.navigate(KrewtideRoutes.detailsRoute(targetId))
                                    }
                                }
                            },
                            onBack = { navigateToTab(KrewtideRoutes.HOME) },
                        )
                    }

                    composable(KrewtideRoutes.PROFILE) {
                        ProfileScreen(
                            profile = state.userProfile,
                            activities = state.activities,
                            onSafetySettingsClick = { navController.navigate(KrewtideRoutes.SAFETY) },
                            onEditProfileClick = { navController.navigate(KrewtideRoutes.ONBOARDING) },
                            onManageCrewClick = { navigateToTab(KrewtideRoutes.CREW) },
                            onActivityClick = { id ->
                                navController.navigate(KrewtideRoutes.detailsRoute(id))
                            },
                            onBack = { navigateToTab(KrewtideRoutes.HOME) },
                        )
                    }

                    composable(KrewtideRoutes.SAFETY) {
                        SafetySettingsScreen(
                            profile = state.userProfile,
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange,
                            onToggleShowVerified = viewModel::toggleShowVerifiedBadge,
                            onToggleAllowDms = viewModel::toggleAllowDirectMessages,
                            onSignOut = {
                                viewModel.showMessage("Signed out of Krewtide")
                                navController.navigate(KrewtideRoutes.LANDING) {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
