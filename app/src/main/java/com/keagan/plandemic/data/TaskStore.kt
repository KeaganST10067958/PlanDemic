package com.keagan.plandemic.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String
)

/**
 * Simple in-memory store for now (lives while app is running).
 * We’ll swap this to Room later.
 */
object TaskStore {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    fun add(title: String) {
        if (title.isBlank()) return
        _tasks.value = _tasks.value + Task(title = title.trim())
    }

    fun delete(id: String) {
        _tasks.value = _tasks.value.filterNot { it.id == id }
    }
}
