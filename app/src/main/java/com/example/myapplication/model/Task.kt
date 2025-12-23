package com.example.myapplication.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Task(
    @DocumentId val id: String? = null,
    val userId: String? = null,
    val name: String = "",
    val description: String = "",
    val dueDate: Timestamp? = null,
    val isCompleted: Boolean = false,
    val isFavorite: Boolean = false,
    val isUrgent: Boolean = false,
    val isImportant: Boolean = false
)
