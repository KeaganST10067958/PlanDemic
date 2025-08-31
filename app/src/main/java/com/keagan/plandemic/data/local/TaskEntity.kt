package com.keagan.plandemic.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * v3 schema:
 * - Adds subject (nullable String)
 * v2 schema added:
 * - dueDate (nullable epoch millis)
 * - priority (0=Low, 1=Medium, 2=High)
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val dueDate: Long?,   // null = no due date
    val priority: Int,    // 0=Low, 1=Medium, 2=High
    val subject: String?  // null/blank = no subject
)
