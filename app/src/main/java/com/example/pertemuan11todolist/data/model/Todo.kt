package com.example.pertemuan11todolist.data.model

import com.google.firebase.firestore.PropertyName

data class Todo(
    val todoId: String = "",
    val title: String = "",
    val priority: Int = 3,
    val createdAt: Long = System.currentTimeMillis(),
    val id: String = "",

    @get:PropertyName("isDone")
    @set:PropertyName("isDone")
    var isDone: Boolean = false
)
