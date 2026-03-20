package com.clmte.todo.model

import androidx.compose.ui.graphics.Color
import com.clmte.todo.screens.pastelColors
import java.util.UUID

data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val isDone: Boolean = false,
    val color: Color = pastelColors.random()
)