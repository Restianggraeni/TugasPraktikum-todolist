package com.example.pertemuan11todolist.data.model

import com.google.firebase.firestore.PropertyName

data class Todo(

    val id: String = "",
    val title: String = "",
    val priority: Int = 3,
    val createdAt: Long = System.currentTimeMillis(),


    @get:PropertyName("isDone")
    @field:PropertyName("isDone")
    val isDone: Boolean = false
)