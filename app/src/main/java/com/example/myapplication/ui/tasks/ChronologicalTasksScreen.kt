package com.example.myapplication.ui.tasks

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Task
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ChronologicalTasksScreen(
    taskViewModel: TaskViewModel,
    onBackClick: () -> Unit,
    onTaskClick: (Task) -> Unit
) {
    val tasks by taskViewModel.tasks.collectAsState()
    var taskToDelete by remember { mutableStateOf<Task?>(null) }

    val tasksWithDates = tasks
        .filter { it.dueDate != null }
        .groupBy { 
            val instant = Instant.ofEpochSecond(it.dueDate!!.seconds, it.dueDate.nanoseconds.toLong())
            instant.atZone(ZoneId.systemDefault()).toLocalDate()
        }
        .toSortedMap()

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
                title = { Text("Vista Cronológica") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues).padding(8.dp)) {
            tasksWithDates.forEach { (date, tasksForDate) ->
                stickyHeader {
                    Text(
                        text = formatDate(date),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp, top = 16.dp, bottom = 8.dp)
                    )
                }
                items(tasksForDate, key = { it.id!! }) { task ->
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

private fun formatDate(date: LocalDate): String {
    val today = LocalDate.now()
    val yesterday = today.minusDays(1)
    val tomorrow = today.plusDays(1)

    return when (date) {
        today -> "Hoy"
        yesterday -> "Ayer"
        tomorrow -> "Mañana"
        else -> {
            val formatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("es", "ES"))
            date.format(formatter).replaceFirstChar { it.uppercase() }
        }
    }
}
