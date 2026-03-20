spackage com.clmte.todo.screens
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.clmte.todo.model.TodoItem
import java.util.UUID
import kotlin.math.roundToInt
val PastelGreen = Color(0xFFB5EAD7)
val PastelBlue = Color(0xFFC7CEEA)
val PastelPink = Color(0xFFFFDAC1)
val PastelYellow = Color(0xFFFFF2B2)
val PastelPurple = Color(0xFFE2F0CB)
val BackgroundColor = Color(0xFF89ABBB)

val pastelColors = listOf(PastelGreen, PastelBlue, PastelPink, PastelYellow, PastelPurple)



@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun TodoMainScreen() {
    var todos by remember { mutableStateOf(listOf<TodoItem>()) }
    var searchQuery by remember { mutableStateOf("") }

    var showCreateDialog by remember { mutableStateOf(false) }
    var todoToEdit by remember { mutableStateOf<TodoItem?>(null) }

    var draggedTodo by remember { mutableStateOf<TodoItem?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var dragInitialPosition by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Todo")
            }
        },
        containerColor = BackgroundColor
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Search your tasks...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = PastelBlue
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp)
                ) {
                    val filteredTodos = todos.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                                it.description.contains(searchQuery, ignoreCase = true)
                    }

                    TodoColumn(
                        title = "TODO",
                        modifier = Modifier.weight(1f),
                        items = filteredTodos.filter { !it.isDone },
                        onItemClick = { todoToEdit = it },
                        onDragStart = { todo, startPos ->
                            draggedTodo = todo
                            dragInitialPosition = startPos
                            isDragging = true
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragOffset += dragAmount
                        },
                        onDragEnd = {
                            handleDrop(
                                currentPosition = dragInitialPosition + dragOffset,
                                draggedTodo = draggedTodo,
                                screenWidthPx = screenWidthPx,
                                screenHeightPx = screenHeightPx,
                                onMoveToDone = { id ->
                                    todos = todos.map { if (it.id == id) it.copy(isDone = true) else it }
                                },
                                onMoveToTodo = { id ->
                                    todos = todos.map { if (it.id == id) it.copy(isDone = false) else it }
                                },
                                onDelete = { id ->
                                    todos = todos.filter { it.id != id }
                                }
                            )
                            isDragging = false
                            draggedTodo = null
                            dragOffset = Offset.Zero
                            dragInitialPosition = Offset.Zero
                        }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    TodoColumn(
                        title = "DONE",
                        modifier = Modifier.weight(1f),
                        items = filteredTodos.filter { it.isDone },
                        onItemClick = { todoToEdit = it },
                        onDragStart = { todo, startPos ->
                            draggedTodo = todo
                            dragInitialPosition = startPos
                            isDragging = true
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragOffset += dragAmount
                        },
                        onDragEnd = {
                            handleDrop(
                                currentPosition = dragInitialPosition + dragOffset,
                                draggedTodo = draggedTodo,
                                screenWidthPx = screenWidthPx,
                                screenHeightPx = screenHeightPx,
                                onMoveToDone = { id ->
                                    todos = todos.map { if (it.id == id) it.copy(isDone = true) else it }
                                },
                                onMoveToTodo = { id ->
                                    todos = todos.map { if (it.id == id) it.copy(isDone = false) else it }
                                },
                                onDelete = { id ->
                                    todos = todos.filter { it.id != id }
                                }
                            )
                            isDragging = false
                            draggedTodo = null
                            dragOffset = Offset.Zero
                            dragInitialPosition = Offset.Zero
                        }
                    )
                }
            }

            if (isDragging) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 32.dp)
                        .size(64.dp)
                        .shadow(8.dp, CircleShape)
                        .background(Color(0xFFFF6B6B), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Drop Zone",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            if (isDragging && draggedTodo != null) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (dragInitialPosition.x + dragOffset.x).roundToInt(),
                                (dragInitialPosition.y + dragOffset.y).roundToInt()
                            )
                        }
                ) {
                    val columnWidth = (configuration.screenWidthDp / 2).dp - 24.dp
                    Box(modifier = Modifier.width(columnWidth)) {
                        TodoCard(item = draggedTodo!!, onClick = {})
                    }
                }
            }
        }
    }

    if (showCreateDialog || todoToEdit != null) {
        TodoManageDialog(
            initialTodo = todoToEdit,
            onDismiss = {
                showCreateDialog = false
                todoToEdit = null
            },
            onSave = { title, desc ->
                if (todoToEdit != null) {
                    todos = todos.map {
                        if (it.id == todoToEdit!!.id) it.copy(title = title, description = desc) else it
                    }
                } else {
                    todos = todos + TodoItem(title = title, description = desc)
                }
                showCreateDialog = false
                todoToEdit = null
            },
            onDelete = {
                if (todoToEdit != null) {
                    todos = todos.filter { it.id != todoToEdit!!.id }
                }
                showCreateDialog = false
                todoToEdit = null
            }
        )
    }
}

fun handleDrop(
    currentPosition: Offset,
    draggedTodo: TodoItem?,
    screenWidthPx: Float,
    screenHeightPx: Float,
    onMoveToDone: (String) -> Unit,
    onMoveToTodo: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    if (draggedTodo == null) return

    if (currentPosition.y > screenHeightPx * 0.8f) {
        onDelete(draggedTodo.id)
        return
    }

    if (currentPosition.x > screenWidthPx * 0.5f && !draggedTodo.isDone) {
        onMoveToDone(draggedTodo.id)
    }
    else if (currentPosition.x < screenWidthPx * 0.5f && draggedTodo.isDone) {
        onMoveToTodo(draggedTodo.id)
    }
}





