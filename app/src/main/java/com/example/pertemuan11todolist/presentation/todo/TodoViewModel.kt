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
        viewModelScope.launch {
            repository.getTodos(userId).collect { listTodo ->
                _todos.value = listTodo
            }
        }
    }
    fun add(userId: String, title: String, priority: Int) {
        viewModelScope.launch {
            repository.addTodo(userId, title)
        }
    }

    fun toggle(userId: String, todo: Todo) {
        viewModelScope.launch {
            repository.updateTodoStatus(
                userId = userId,
                todoId = todo.todoId,
                isDone = !todo.isDone
            )
        }
    }

    fun updateTitle(userId: String, todoId: String, newTitle: String) {
        viewModelScope.launch {
            repository.updateTodoTitle(userId, todoId, newTitle)
        }
    }

    fun delete(userId: String, todoId: String) {
        viewModelScope.launch {
            repository.deleteTodo(userId, todoId)
        }
    }
}