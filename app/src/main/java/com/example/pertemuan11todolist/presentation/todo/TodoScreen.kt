package com.example.pertemuan11todolist.presentation.todo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pertemuan11todolist.data.model.Todo
import com.example.pertemuan11todolist.data.model.UserData
import com.example.pertemuan11todolist.ui.theme.HighPriority
import com.example.pertemuan11todolist.ui.theme.MediumPriority
import com.example.pertemuan11todolist.ui.theme.LowPriority

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    userData: UserData?,
    viewModel: TodoViewModel,
    onSignOut: () -> Unit,
    onNavigateToEdit: (Todo) -> Unit
) {
    val todos by viewModel.todos.collectAsState()

    LaunchedEffect(userData?.userId) {
        userData?.userId?.let { viewModel.observeTodos(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Creative Todo", style = MaterialTheme.typography.headlineSmall) },
                actions = {
                    userData?.let {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = it.username ?: "", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.width(8.dp))
                            AsyncImage(
                                model = it.profilePictureUrl,
                                contentDescription = "Profile Picture",
                                modifier = Modifier.size(35.dp).clip(CircleShape)
                            )
                            IconButton(onClick = onSignOut) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "Logout",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Bagian Input Tugas
            AddTodoSection(onAddClick = { title, priority ->
                userData?.userId?.let { uid ->
                    viewModel.add(uid, title, priority)
                }
            })

            Spacer(modifier = Modifier.height(16.dp))

            // Bagian List Tugas menggunakan Card
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(todos) { todo ->
                    TodoItem(
                        todo = todo,
                        onNavigateToEdit = onNavigateToEdit,
                        onToggle = {
                            userData?.userId?.let { uid -> viewModel.toggle(uid, todo) }
                        },
                        onDelete = {
                            userData?.userId?.let { uid -> viewModel.delete(uid, todo.todoId) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddTodoSection(onAddClick: (String, Int) -> Unit) {
    var text by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedPriority by remember { mutableIntStateOf(3) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Tambah tugas baru...") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Priority",
                            tint = when (selectedPriority) {
                                1 -> HighPriority
                                2 -> MediumPriority
                                else -> Color.Gray
                            }
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onAddClick(text, selectedPriority)
                        text = ""
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(56.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("🔥 High Priority") }, onClick = { selectedPriority = 1; expanded = false })
            DropdownMenuItem(text = { Text("⚡ Medium Priority") }, onClick = { selectedPriority = 2; expanded = false })
            DropdownMenuItem(text = { Text("☁️ Low Priority") }, onClick = { selectedPriority = 3; expanded = false })
        }
    }
}

@Composable
fun TodoItem(
    todo: Todo,
    onNavigateToEdit: (Todo) -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (todo.priority) {
        1 -> HighPriority.copy(alpha = 0.15f)
        2 -> MediumPriority.copy(alpha = 0.15f)
        else -> LowPriority.copy(alpha = 0.15f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToEdit(todo) },
        colors = CardDefaults.cardColors(containerColor = priorityColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = todo.isDone,
                onCheckedChange = { onToggle() }
            )

            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (todo.isDone) TextDecoration.LineThrough else null,
                    color = if (todo.isDone) Color.Gray else Color.Black
                )
                Text(
                    text = when (todo.priority) {
                        1 -> "High Priority"
                        2 -> "Medium Priority"
                        else -> "Low Priority"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.DarkGray
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = Color(0xFFB71C1C)
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}