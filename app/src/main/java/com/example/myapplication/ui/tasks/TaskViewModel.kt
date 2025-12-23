package com.example.myapplication.ui.tasks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.Task
import com.example.myapplication.util.AlarmScheduler
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObjects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.Duration
import java.util.Date

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val alarmScheduler = AlarmScheduler(application)

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    init {
        getTasks()
    }

    private fun getTasks() {
        val userId = auth.currentUser?.uid ?: return
        firestore.collection("tasks")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    _tasks.value = it.toObjects()
                }
            }
    }

    fun addTask(name: String, description: String, dueDate: Timestamp?) {
        viewModelScope.launch {
            val userId = auth.currentUser?.uid ?: return@launch
            val task = Task(
                userId = userId,
                name = name,
                description = description,
                dueDate = dueDate
            )
            val documentRef = firestore.collection("tasks").add(task).await()
            val savedTask = task.copy(id = documentRef.id)
            if (savedTask.dueDate != null) {
                alarmScheduler.schedule(savedTask)
            }
        }
    }
    
    fun toggleFavorite(task: Task) {
        val taskId = task.id ?: return
        val isCurrentlyFavorite = task.isFavorite
        _tasks.value = _tasks.value.map { 
            if (it.id == taskId) it.copy(isFavorite = !isCurrentlyFavorite) else it 
        }
        viewModelScope.launch {
            try {
                firestore.collection("tasks").document(taskId)
                    .update("isFavorite", !isCurrentlyFavorite).await()
            } catch (e: Exception) {
                 _tasks.value = _tasks.value.map { 
                    if (it.id == taskId) it.copy(isFavorite = isCurrentlyFavorite) else it 
                }
            }
        }
    }

    fun toggleCompleted(task: Task) {
        val taskId = task.id ?: return
        val isCurrentlyCompleted = task.isCompleted
        _tasks.value = _tasks.value.map { 
            if (it.id == taskId) it.copy(isCompleted = !isCurrentlyCompleted) else it 
        }
        viewModelScope.launch {
            try {
                firestore.collection("tasks").document(taskId)
                    .update("isCompleted", !isCurrentlyCompleted).await()
            } catch (e: Exception) {
                _tasks.value = _tasks.value.map { 
                    if (it.id == taskId) it.copy(isCompleted = isCurrentlyCompleted) else it 
                }
            }
        }
    }
    
    fun updateTask(task: Task) {
        val taskId = task.id ?: return
        _tasks.value = _tasks.value.map { if (it.id == taskId) task else it }
        viewModelScope.launch {
            firestore.collection("tasks").document(taskId).set(task).await()
            if (task.dueDate != null) {
                alarmScheduler.schedule(task)
            } else {
                alarmScheduler.cancel(task)
            }
        }
    }
    
    fun snoozeTask(taskId: String?, duration: Duration) {
        val task = _tasks.value.find { it.id == taskId } ?: return
        val currentDueDate = task.dueDate?.toDate() ?: return
        
        val newDueDate = Date.from(currentDueDate.toInstant().plus(duration))
        val updatedTask = task.copy(dueDate = Timestamp(newDueDate))
        
        updateTask(updatedTask)
    }

    fun deleteTask(task: Task) {
        val taskId = task.id ?: return
        _tasks.value = _tasks.value.filterNot { it.id == taskId }
        viewModelScope.launch {
            firestore.collection("tasks").document(taskId).delete().await()
            alarmScheduler.cancel(task)
        }
    }

    fun deleteCompletedTasks() {
        val completedTasks = _tasks.value.filter { it.isCompleted }
        _tasks.value = _tasks.value.filterNot { it.isCompleted }
        viewModelScope.launch {
            for (task in completedTasks) {
                task.id?.let {
                    firestore.collection("tasks").document(it).delete().await()
                    alarmScheduler.cancel(task)
                }
            }
        }
    }
}
