package com.keagan.plandemic.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY rowid DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Insert
    suspend fun insert(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun delete(taskId: String)

    @Query("UPDATE tasks SET title = :newTitle WHERE id = :taskId")
    suspend fun updateTitle(taskId: String, newTitle: String)

    // Update all editable fields (title, due date, priority, subject)
    @Query("""
        UPDATE tasks 
        SET title = :title, dueDate = :dueDate, priority = :priority, subject = :subject 
        WHERE id = :taskId
    """)
    suspend fun updateDetails(taskId: String, title: String, dueDate: Long?, priority: Int, subject: String?)

    // Distinct non-null, non-empty subjects for suggestions/filters
    @Query("""
        SELECT DISTINCT subject FROM tasks 
        WHERE subject IS NOT NULL AND TRIM(subject) <> '' 
        ORDER BY subject COLLATE NOCASE
    """)
    fun observeSubjects(): Flow<List<String>>
}
