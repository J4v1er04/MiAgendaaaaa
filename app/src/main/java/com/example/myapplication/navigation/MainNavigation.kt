package com.example.myapplication.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.R
import com.example.myapplication.ui.auth.AuthViewModel
import com.example.myapplication.ui.notifications.NotificationsScreen
import com.example.myapplication.ui.profile.ProfileScreen
import com.example.myapplication.ui.tasks.AddEditTaskScreen
import com.example.myapplication.ui.tasks.ChronologicalTasksScreen
import com.example.myapplication.ui.tasks.ManageFavoritesScreen
import com.example.myapplication.ui.tasks.TaskListScreen
import com.example.myapplication.ui.tasks.TaskViewModel

sealed class Screen(val route: String, val label: String, val icon: @Composable () -> Unit) {
    object Tasks : Screen("tasks", "Tareas", { Icon(Icons.Default.List, contentDescription = "Tareas") })
    object Notifications : Screen("notifications", "Notificaciones", { Icon(Icons.Default.Notifications, contentDescription = "Notificaciones") })
    object Profile : Screen("profile", "Perfil", { Icon(Icons.Default.Person, contentDescription = "Perfil") })
}

private const val ADD_EDIT_TASK_ROUTE = "add_edit_task?taskId={taskId}"
private const val MANAGE_FAVORITES_ROUTE = "manage_favorites"
private const val CHRONOLOGICAL_TASKS_ROUTE = "chronological_tasks"

val items = listOf(
    Screen.Tasks,
    Screen.Notifications,
    Screen.Profile,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val taskViewModel: TaskViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    var menuExpanded by remember { mutableStateOf(false) }
    var fabExpanded by remember { mutableStateOf(false) }

    Box {
        Image(
            painter = painterResource(id = R.drawable.background_main),
            contentDescription = "Fondo de la aplicación",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                if (currentDestination?.route != ADD_EDIT_TASK_ROUTE 
                    && currentDestination?.route != MANAGE_FAVORITES_ROUTE
                    && currentDestination?.route != CHRONOLOGICAL_TASKS_ROUTE) {
                    TopAppBar(
                        title = { Text(findScreen(currentDestination?.route)?.label ?: "Tareas") },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                        ),
                        actions = {
                            if (currentDestination?.route == Screen.Tasks.route) {
                                Box {
                                    IconButton(onClick = { menuExpanded = true }) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "Menú")
                                    }
                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Gestionar Favoritos") },
                                            onClick = { 
                                                navController.navigate(MANAGE_FAVORITES_ROUTE)
                                                menuExpanded = false 
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Ver por Fecha") },
                                            onClick = { 
                                                navController.navigate(CHRONOLOGICAL_TASKS_ROUTE)
                                                menuExpanded = false 
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Limpiar tareas realizadas") },
                                            onClick = { 
                                                taskViewModel.deleteCompletedTasks()
                                                menuExpanded = false 
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)) {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = screen.icon,
                            label = { Text(screen.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (currentDestination?.route == Screen.Tasks.route) {
                    Column(horizontalAlignment = Alignment.End) {
                        AnimatedVisibility(visible = fabExpanded) {
                            Column(horizontalAlignment = Alignment.End) {
                                SmallFloatingActionButton(
                                    onClick = { 
                                        navController.navigate("add_edit_task") 
                                        fabExpanded = false
                                    },
                                ) { Icon(Icons.Default.Add, contentDescription = "Añadir tarea") }
                                Spacer(modifier = Modifier.height(8.dp))
                                SmallFloatingActionButton(
                                    onClick = { fabExpanded = false },
                                ) { Icon(Icons.Default.Close, contentDescription = "Cancelar") }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        FloatingActionButton(onClick = { fabExpanded = !fabExpanded }) {
                            Icon(Icons.Default.Add, contentDescription = "Menú de acciones")
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController,
                startDestination = Screen.Tasks.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Tasks.route) {
                    TaskListScreen(
                        taskViewModel = taskViewModel,
                        onTaskClick = { task ->
                            task.id?.let { taskId ->
                                navController.navigate("add_edit_task?taskId=$taskId")
                            }
                        }
                    )
                }
                composable(Screen.Notifications.route) { NotificationsScreen() }
                composable(Screen.Profile.route) { ProfileScreen(authViewModel) }
                composable(MANAGE_FAVORITES_ROUTE) {
                    ManageFavoritesScreen(
                        taskViewModel = taskViewModel,
                        onBackClick = { navController.popBackStack() },
                        onTaskClick = { task ->
                            task.id?.let { taskId ->
                                navController.navigate("add_edit_task?taskId=$taskId")
                            }
                        }
                    )
                }
                composable(CHRONOLOGICAL_TASKS_ROUTE) {
                    ChronologicalTasksScreen(
                        taskViewModel = taskViewModel,
                        onBackClick = { navController.popBackStack() },
                        onTaskClick = { task ->
                            task.id?.let { taskId ->
                                navController.navigate("add_edit_task?taskId=$taskId")
                            }
                        }
                    )
                }
                composable(
                    route = ADD_EDIT_TASK_ROUTE,
                    arguments = listOf(navArgument("taskId") { 
                        type = NavType.StringType
                        nullable = true
                    })
                ) { backStackEntry ->
                    val taskId = backStackEntry.arguments?.getString("taskId")
                    AddEditTaskScreen(
                        taskId = taskId,
                        taskViewModel = taskViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

private fun findScreen(route: String?): Screen? {
    if (route == null) return null
    return items.find { it.route == route }
}
