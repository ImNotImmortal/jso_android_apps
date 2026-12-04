package com.example.todolister.model

import java.util.UUID

/**
 * Model reprezentujúci jednu činnosť (úlohu) v todo liste.
 */
data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val isCompleted: Boolean = false
)
