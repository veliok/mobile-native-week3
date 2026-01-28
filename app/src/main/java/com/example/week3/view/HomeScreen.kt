package com.example.week3.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.week3.model.Task
import com.example.week3.viewmodel.TaskFilter
import com.example.week3.viewmodel.TaskViewModel


@Composable
fun HomeScreen(taskViewModel: TaskViewModel = viewModel()) {
    val uiState by taskViewModel.uiState.collectAsState()
    val filteredTasks = remember(uiState.tasks, uiState.filter) {
        taskViewModel.getFilteredTasks()
    }
    val selectedTask by taskViewModel.selectedTask.collectAsState()

    Scaffold { paddingValues ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(24.dp)
        ) {
            // Painikkeet
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Filtterit
                TaskFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = uiState.filter == filter,
                        onClick = { taskViewModel.setFilter(filter) },
                        label = { Text(filter.name) }
                    )
                }
                // Järjestä
                Button(onClick = { taskViewModel.sortByDueDate() }) {
                    Text("Sort")
                }
            }

            // Tekstikenttä uudelle taskille TaskInput Compose-funktiolla
            TaskInput(taskViewModel = taskViewModel)

            // Latausindikaattori
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                // Taskilista TaskItem Compose-funktiolla
                LazyColumn(modifier = Modifier
                    .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = filteredTasks,
                        key = { it.id }
                    ) { item ->
                        TaskItem(
                            task = item,
                            onClick = { taskViewModel.selectTask(item)},
                            onToggle = { taskViewModel.toggleDone(item.id) },
                            onDelete = { taskViewModel.removeTask(item.id) }
                        )
                    }
                }
            }

            // Näytä dialogi jos task on valittu
            if (selectedTask != null) {
                DetailDialog(
                    task = selectedTask!!, // Pakota non-null, voi crashata jos onkin null
                    onClose = { taskViewModel.unselectTask() },
                    onUpdate = { taskViewModel.updateTask(it) },
                    onDelete = { taskViewModel.removeTask(it.id) }
                )
            }
        }
    }
}

// Composable funktio taskilistalle
@Composable
fun TaskItem (
    task: Task,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    // Kortin väri muuttuu tilasta riippuen
    val containerColor = if (task.done) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }
    // Kortin läpinäkyvyys vaihtuu tilasta riippuen
    val alpha = if (task.done) 0.6f else 1f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (task.done) 0.dp else 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        )
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(12.dp)
                .alpha(alpha)
        ) {
            Checkbox(
                checked = task.done,
                onCheckedChange = { onToggle() }
            )

            Column(modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = task.dueDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Poistonappi
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete task",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// Composable funktio tekstikentälle
@Composable
fun TaskInput(taskViewModel: TaskViewModel) {
    var text by remember { mutableStateOf("") }

    // FocusManager, jotta tekstikentän focus poistuukin joskus
    val focusManager = LocalFocusManager.current

    Row(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ){
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("New task") },
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))

        Button(onClick = {
            if (text.isNotBlank()) {
                taskViewModel.addTask(text)
                text = ""
                focusManager.clearFocus()
            }
        },
            // Painikkeen tyyli
            modifier = Modifier.height(56.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Add")
        }
    }
}