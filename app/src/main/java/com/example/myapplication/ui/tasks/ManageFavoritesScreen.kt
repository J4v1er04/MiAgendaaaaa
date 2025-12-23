package com.example.myapplication.ui.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Task
import java.time.Duration

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ManageFavoritesScreen(
    taskViewModel: TaskViewModel,
    onBackClick: () -> Unit,
    onTaskClick: (Task) -> Unit
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val (favoriteTasks, otherTasks) = tasks.partition { it.isFavorite }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    if (taskToDelete != null) {
        DeleteConfirmationDialog(
            onConfirm = {
                taskToDelete?.let { taskViewModel.deleteTask(it) }
                taskToDelete = null
            },
            onDismiss = { taskToDelete = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestionar Favoritos") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues).padding(8.dp)
        ) {
            if (favoriteTasks.isNotEmpty()) {
                stickyHeader {
                    Text(
                        text = "Favoritas",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
                    )
                }
                items(favoriteTasks, key = { it.id!! }) { task ->
                    AnimatedVisibility(
                        visible = true, // Siempre visible en la lista, la animación es manejada por la key
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically(),
                    ) {
                        TaskItem(
                            task = task,
                            onCheckChange = { taskViewModel.toggleCompleted(task) },
                            onFavoriteClick = { taskViewModel.toggleFavorite(task) },
                            onSnooze = { duration -> taskViewModel.snoozeTask(task.id, duration) },
                            onDeleteRequest = { taskToDelete = task },
                            onTaskClick = { onTaskClick(task) }
                        )
                    }
                }
            }

            if (otherTasks.isNotEmpty()) {
                stickyHeader {
                    Text(
                        text = "Otras Tareas",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 8.dp, top = 16.dp, bottom = 8.dp)
                    )
                }
                items(otherTasks, key = { it.id!! }) { task ->
                     AnimatedVisibility(
                        visible = true, 
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically(),
                    ) {
                        TaskItem(
                            task = task,
                            onCheckChange = { taskViewModel.toggleCompleted(task) },
                            onFavoriteClick = { taskViewModel.toggleFavorite(task) },
                            onSnooze = { duration -> taskViewModel.snoozeTask(task.id, duration) },
                            onDeleteRequest = { taskToDelete = task },
                            onTaskClick = { onTaskClick(task) }
                        )
                    }
                }
            }
        }
    }
}
