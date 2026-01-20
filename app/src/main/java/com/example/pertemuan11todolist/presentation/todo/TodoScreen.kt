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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.pertemuan11todolist.data.model.Todo
import com.example.pertemuan11todolist.data.model.UserData

val HighPriority = Color(0xFFFF5252)
val MediumPriority = Color(0xFFFFAB40)
val LowPriority = Color(0xFF448AFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    userData: UserData?,
    viewModel: TodoViewModel,
    onSignOut: () -> Unit,
    onNavigateToEdit: (Todo) -> Unit
) {

    val todos by viewModel.todos.collectAsStateWithLifecycle()

    LaunchedEffect(userData?.userId) {
        userData?.userId?.let { uid ->
            viewModel.observeTodos(uid)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Creative Todo", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    userData?.let {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            AsyncImage(
                                model = it.profilePictureUrl,
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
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
            AddTodoSection(onAddClick = { title, priority ->
                userData?.userId?.let { uid ->
                    viewModel.add(uid, title, priority)
                }
            })

            Spacer(modifier = Modifier.height(16.dp))

            if (todos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Belum ada tugas hari ini.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(todos, key = { it.id }) { todo ->
                        TodoItem(
                            todo = todo,
                            onNavigateToEdit = onNavigateToEdit,
                            onToggle = {
                                userData?.userId?.let { uid -> viewModel.toggle(uid, todo) }
                            },
                            onDelete = {
                                userData?.userId?.let { uid -> viewModel.delete(uid, todo.id) }
                            }
                        )
                    }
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

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Apa rencana Anda?") },
            singleLine = true,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                Box {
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
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("🔥 High") }, onClick = { selectedPriority = 1; expanded = false })
                        DropdownMenuItem(text = { Text("⚡ Medium") }, onClick = { selectedPriority = 2; expanded = false })
                        DropdownMenuItem(text = { Text("☁️ Low") }, onClick = { selectedPriority = 3; expanded = false })
                    }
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
}

@Composable
fun TodoItem(
    todo: Todo,
    onNavigateToEdit: (Todo) -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val backgroundColor = when (todo.priority) {
        1 -> HighPriority.copy(alpha = 0.12f)
        2 -> MediumPriority.copy(alpha = 0.12f)
        else -> LowPriority.copy(alpha = 0.12f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToEdit(todo) },
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp)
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
                        style = MaterialTheme.typography.titleMedium, // Baris yang error di gambar Anda
                        textDecoration = if (todo.isDone) TextDecoration.LineThrough else null,
                        color = if (todo.isDone) Color.Gray else Color.Unspecified
                    )

            }
        }
    }
}
