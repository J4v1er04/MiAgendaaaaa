package com.example.myapplication.ui.tasks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Task
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    taskId: String?,
    taskViewModel: TaskViewModel,
    onBack: () -> Unit
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val task = tasks.find { it.id == taskId }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf<Date?>(null) }
    var isNameValid by remember { mutableStateOf(true) }

    fun validateName() {
        isNameValid = name.isNotBlank()
    }

    // Rellena los campos si estamos editando una tarea
    LaunchedEffect(task) {
        if (task != null) {
            name = task.name
            description = task.description
            date = task.dueDate?.toDate()
        }
    }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    date?.let { calendar.time = it }

    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            date = calendar.time
        },
        calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay: Int, minute: Int ->
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            date = calendar.time
        },
        calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (taskId == null) "Nueva Tarea" else "Editar Tarea") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            if (isNameValid) { // Botón solo visible si el nombre es válido
                FloatingActionButton(onClick = {
                    validateName()
                    if (isNameValid) {
                        val dueDate = date?.let { Timestamp(it) }
                        if (taskId == null) {
                            taskViewModel.addTask(name, description, dueDate)
                        } else {
                            val updatedTask = task!!.copy(
                                name = name,
                                description = description,
                                dueDate = dueDate
                            )
                            taskViewModel.updateTask(updatedTask)
                        }
                        onBack()
                    }
                }) {
                    Icon(Icons.Default.Done, contentDescription = "Guardar tarea")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { 
                    name = it
                    validateName()
                 },
                label = { Text("Nombre de la tarea") },
                modifier = Modifier.fillMaxWidth(),
                isError = !isNameValid,
                supportingText = { if (!isNameValid) Text("El nombre no puede estar vacío") },
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.padding(top = 8.dp).fillMaxWidth()
            )
            Row(modifier = Modifier.padding(top = 8.dp)) {
                val dateFormat = SimpleDateFormat.getDateInstance(SimpleDateFormat.MEDIUM, Locale.getDefault())
                val timeFormat = SimpleDateFormat.getTimeInstance(SimpleDateFormat.SHORT, Locale.getDefault())

                OutlinedTextField(
                    value = date?.let { dateFormat.format(it) } ?: "Seleccionar fecha",
                    onValueChange = {},
                    label = { Text("Fecha") },
                    modifier = Modifier.weight(1f).clickable { datePickerDialog.show() },
                    enabled = false
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = date?.let { timeFormat.format(it) } ?: "Seleccionar hora",
                    onValueChange = {},
                    label = { Text("Hora") },
                    modifier = Modifier.weight(1f).clickable { timePickerDialog.show() },
                    enabled = false
                )
            }
        }
    }
}
