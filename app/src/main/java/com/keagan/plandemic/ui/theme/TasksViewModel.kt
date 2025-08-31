package com.keagan.plandemic.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.keagan.plandemic.data.TaskRepository
import com.keagan.plandemic.data.local.TaskEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TaskUi(
    val id: String,
    val title: String,
    val dueDate: Long?,
    val priority: Int,
    val subject: String?
)

class TasksViewModel(private val repo: TaskRepository) : ViewModel() {

    val tasks = repo.observe()
        .map { list -> list.map { TaskUi(it.id, it.title, it.dueDate, it.priority, it.subject) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val subjects = repo.observeSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Editing state
    val editingId = MutableStateFlow<String?>(null)
    val editingTitle = MutableStateFlow("")
    val editingDue = MutableStateFlow<Long?>(null)
    val editingPriority = MutableStateFlow(0)
    val editingSubject = MutableStateFlow<String?>(null)

    /** Add with provided id so UI can schedule/cancel reminders uniquely. */
    fun add(id: String, title: String, dueDate: Long?, priority: Int, subject: String?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.add(
                TaskEntity(
                    id = id,
                    title = title.trim(),
                    dueDate = dueDate,
                    priority = priority,
                    subject = subject?.trim().takeUnless { it.isNullOrBlank() }
                )
            )
        }
    }

    fun delete(id: String) {
        viewModelScope.launch { repo.delete(id) }
    }

    fun startEdit(id: String, title: String, due: Long?, priority: Int, subject: String?) {
        editingId.value = id
        editingTitle.value = title
        editingDue.value = due
        editingPriority.value = priority
        editingSubject.value = subject
    }

    fun cancelEdit() {
        editingId.value = null
        editingTitle.value = ""
        editingDue.value = null
        editingPriority.value = 0
        editingSubject.value = null
    }

    fun saveEdit() {
        val id = editingId.value ?: return
        val t = editingTitle.value.trim()
        if (t.isBlank()) return
        val d = editingDue.value
        val p = editingPriority.value
        val s = editingSubject.value?.trim().takeUnless { it.isNullOrBlank() }
        viewModelScope.launch {
            repo.updateDetails(id, t, d, p, s)
            cancelEdit()
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repo = TaskRepository.get(context)
                    return TasksViewModel(repo) as T
                }
            }
    }
}
