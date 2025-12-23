package com.example.myapplication.ui.notifications

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.model.Task
import com.example.myapplication.ui.tasks.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotificationsScreen(taskViewModel: TaskViewModel = viewModel()) {
    val tasks by taskViewModel.tasks.collectAsState()
    
    val tasksWithAlarms = tasks
        .filter { it.dueDate != null }
        .sortedBy { it.dueDate!!.seconds }

    LazyColumn(modifier = Modifier.padding(8.dp)) {
        items(tasksWithAlarms, key = { it.id!! }) { task ->
            NotificationItem(task = task)
        }
    }
}

@Composable
fun NotificationItem(task: Task) {
    val dateFormat = remember { SimpleDateFormat("EEEE, d 'de' MMMM 'a las' HH:mm", Locale("es", "ES")) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = task.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            task.dueDate?.toDate()?.let {
                Text(
                    text = dateFormat.format(it).replaceFirstChar { char -> char.uppercase() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}