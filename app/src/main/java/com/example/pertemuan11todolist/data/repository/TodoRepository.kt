package com.example.pertemuan11todolist.data.repository

import com.example.pertemuan11todolist.data.model.Todo
import com.google.firebase.Firebase
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TodoRepository {
    private val firestore = Firebase.firestore


    private fun getTodoCollection(userId: String) =
        firestore.collection("users").document(userId).collection("todos")


    fun getTodos(userId: String): Flow<List<Todo>> = callbackFlow {
        val subscription = getTodoCollection(userId)
            .orderBy("priority", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val todos = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Todo::class.java)
                    }
                    trySend(todos)
                }
            }

        awaitClose { subscription.remove() }
    }

    suspend fun addTodo(userId: String, title: String) {
        try {
            val documentRef = getTodoCollection(userId).document()
            val todo = Todo(
                todoId = documentRef.id,
                id = documentRef.id,
                title = title,
                isDone = false,
                priority = 3
            )
            documentRef.set(todo).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    suspend fun updateTodoStatus(userId: String, todoId: String, isDone: Boolean) {
        getTodoCollection(userId).document(todoId).update("isDone", isDone).await()
    }


    suspend fun updateTodoTitle(userId: String, todoId: String, newTitle: String) {
        getTodoCollection(userId).document(todoId).update("title", newTitle).await()
    }


    suspend fun deleteTodo(userId: String, todoId: String) {
        getTodoCollection(userId).document(todoId).delete().await()
    }
}