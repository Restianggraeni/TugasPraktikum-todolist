package com.example.pertemuan11todolist.presentation.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pertemuan11todolist.data.model.Todo
import com.example.pertemuan11todolist.data.repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TodoViewModel : ViewModel() {

    private val repository = TodoRepository()

    private val _todos = MutableStateFlow<List<Todo>>(emptyList())
    val todos = _todos.asStateFlow()


    fun observeTodos(userId: String) {
        if (userId.isEmpty()) return

        viewModelScope.launch {
            repository.getTodos(userId).collect { listTodo ->
                _todos.value = listTodo
            }
        }
    }

    fun add(userId: String, title: String, priority: Int) {
        if (title.isBlank()) return

        viewModelScope.launch {
            repository.addTodo(userId, title)

        }
    }


    fun toggle(userId: String, todo: Todo) {
        viewModelScope.launch {
            repository.updateTodoStatus(
                userId = userId,
                todoId = todo.id,
                isDone = !todo.isDone
            )
        }
    }


    fun updateTitle(userId: String, todoId: String, newTitle: String) {
        if (newTitle.isBlank()) return

        viewModelScope.launch {
            repository.updateTodoTitle(userId, todoId, newTitle)
        }
    }


    fun delete(userId: String, id: String) {
        viewModelScope.launch {
            repository.deleteTodo(userId, id)
        }
    }
}