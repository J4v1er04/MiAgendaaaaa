package com.example.myapplication.ui.tasks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Task
import java.time.Duration

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskListScreen(taskViewModel: TaskViewModel, onTaskClick: (Task) -> Unit) {
    val tasks by taskViewModel.tasks.collectAsState()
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

    LazyColumn(
        modifier = Modifier.padding(8.dp)
    ) {
        items(tasks, key = { it.id!! }) { task ->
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

@Composable
fun TaskItem(
    task: Task,
    onCheckChange: () -> Unit,
    onFavoriteClick: () -> Unit,
    onSnooze: (Duration) -> Unit,
    onDeleteRequest: () -> Unit,
    onTaskClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onTaskClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onCheckChange) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = "Marcar como completada",
                    tint = if (task.isCompleted) Color.Green else Color.White
                )
            }
            Text(
                text = task.name,
                color = Color.White,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (task.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Marcar como favorita",
                    tint = if (task.isFavorite) Color.Yellow else Color.White
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = Color.White)
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Pospener 5 minutos") }, 
                        onClick = { 
                            onSnooze(Duration.ofMinutes(5))
                            menuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Pospener 1 hora") }, 
                        onClick = { 
                            onSnooze(Duration.ofHours(1))
                            menuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Pospener 1 día") }, 
                        onClick = { 
                            onSnooze(Duration.ofDays(1))
                            menuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar") }, 
                        onClick = { 
                            onDeleteRequest()
                            menuExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirmar Eliminación") },
        text = { Text("¿Estás seguro de que quieres eliminar esta tarea?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
