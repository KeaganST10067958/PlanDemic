package com.keagan.plandemic.data

import android.content.Context
import com.keagan.plandemic.data.local.AppDatabase
import com.keagan.plandemic.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository private constructor(context: Context) {
    private val dao = AppDatabase.get(context).tasks()

    fun observe(): Flow<List<TaskEntity>> = dao.observeAll()

    // subjects for suggestions/filters
    fun observeSubjects(): Flow<List<String>> = dao.observeSubjects()

    suspend fun add(task: TaskEntity) = dao.insert(task)

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun updateTitle(id: String, title: String) = dao.updateTitle(id, title)

    suspend fun updateDetails(id: String, title: String, dueDate: Long?, priority: Int, subject: String?) =
        dao.updateDetails(id, title, dueDate, priority, subject)

    companion object {
        @Volatile private var INSTANCE: TaskRepository? = null
        fun get(context: Context): TaskRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: TaskRepository(context).also { INSTANCE = it }
            }
    }
}
