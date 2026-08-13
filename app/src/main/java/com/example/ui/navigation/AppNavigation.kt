package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AuthRepository
import com.example.ui.screens.AudioCallScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.ConversationsScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VideoCallScreen

sealed class Screen(val route: String, val title: String? = null, val icon: (@Composable () -> Unit)? = null) {
    object Login : Screen("login")
    object Register : Screen("register")

    object Conversations : Screen(
        route = "conversations",
        title = "Чаты",
        icon = { Icon(Icons.Default.Chat, contentDescription = "Чаты") }
    )

    object Contacts : Screen(
        route = "contacts",
        title = "Контакты",
        icon = { Icon(Icons.Default.People, contentDescription = "Контакты") }
    )

    object Settings : Screen(
        route = "settings",
        title = "Настройки",
        icon = { Icon(Icons.Default.Settings, contentDescription = "Настройки") }
    )

    object Chat : Screen("chat/{conversationId}") {
        fun createRoute(conversationId: String) = "chat/$conversationId"
    }

    object AudioCall : Screen("audio_call/{contactId}") {
        fun createRoute(contactId: String) = "audio_call/$contactId"
    }

    object VideoCall : Screen("video_call/{contactId}") {
        fun createRoute(contactId: String) = "video_call/$contactId"
    }

    object Diagnostics : Screen("diagnostics")
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val currentUser by AuthRepository.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarScreens = listOf(
        Screen.Conversations,
        Screen.Contacts,
        Screen.Settings
    )

    val showBottomBar = currentRoute in bottomBarScreens.map { it.route }

    val startDestination = if (currentUser != null) Screen.Conversations.route else Screen.Login.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomBarScreens.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { screen.icon?.invoke() },
                            label = { screen.title?.let { Text(it) } },
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Conversations.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Screen.Conversations.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Conversations.route) {
                ConversationsScreen(
                    onSelectConversation = { convId ->
                        navController.navigate(Screen.Chat.createRoute(convId))
                    },
                    onNavigateToContacts = {
                        navController.navigate(Screen.Contacts.route)
                    }
                )
            }

            composable(Screen.Contacts.route) {
                ContactsScreen(
                    onSelectContactForChat = { convId ->
                        navController.navigate(Screen.Chat.createRoute(convId))
                    },
                    onStartAudioCall = { contactId ->
                        navController.navigate(Screen.AudioCall.createRoute(contactId))
                    },
                    onStartVideoCall = { contactId ->
                        navController.navigate(Screen.VideoCall.createRoute(contactId))
                    }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToDiagnostics = {
                        navController.navigate(Screen.Diagnostics.route)
                    },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.Chat.route,
                arguments = listOf(navArgument("conversationId") { type = NavType.StringType })
            ) { backStackEntry ->
                val convId = backStackEntry.arguments?.getString("conversationId") ?: "conv_somchai"
                ChatScreen(
                    conversationId = convId,
                    onBackClick = { navController.popBackStack() },
                    onStartAudioCall = { contactId ->
                        navController.navigate(Screen.AudioCall.createRoute(contactId))
                    },
                    onStartVideoCall = { contactId ->
                        navController.navigate(Screen.VideoCall.createRoute(contactId))
                    }
                )
            }

            composable(
                route = Screen.AudioCall.route,
                arguments = listOf(navArgument("contactId") { type = NavType.StringType })
            ) { backStackEntry ->
                val contactId = backStackEntry.arguments?.getString("contactId") ?: "user_somchai"
                AudioCallScreen(
                    contactId = contactId,
                    onEndCall = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.VideoCall.route,
                arguments = listOf(navArgument("contactId") { type = NavType.StringType })
            ) { backStackEntry ->
                val contactId = backStackEntry.arguments?.getString("contactId") ?: "user_somchai"
                VideoCallScreen(
                    contactId = contactId,
                    onEndCall = { navController.popBackStack() }
                )
            }

            composable(Screen.Diagnostics.route) {
                DiagnosticsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
