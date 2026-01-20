package com.example.pertemuan11todolist.data.repository

import com.example.pertemuan11todolist.data.model.Todo
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TodoRepository {
    private val firestore = FirebaseFirestore.getInstance()


    private fun getTodoCollection(userId: String) =
        firestore.collection("users").document(userId).collection("todos")

    fun getTodos(userId: String): Flow<List<Todo>> = callbackFlow {

        if (userId.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }

        val subscription = getTodoCollection(userId)
            .orderBy("priority", Query.Direction.ASCENDING)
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
                id = documentRef.id,
                title = title,
                isDone = false,
                priority = 3,
                createdAt = System.currentTimeMillis()
            )
            documentRef.set(todo).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun updateTodoStatus(userId: String, todoId: String, isDone: Boolean) {
        try {
            getTodoCollection(userId).document(todoId).update("isDone", isDone).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateTodoTitle(userId: String, todoId: String, newTitle: String) {
        try {
            getTodoCollection(userId).document(todoId).update("title", newTitle).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteTodo(userId: String, todoId: String) {
        try {
            getTodoCollection(userId).document(todoId).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}