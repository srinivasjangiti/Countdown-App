package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val targetTimeMillis: Long,
    val notes: String? = null,
    val category: String? = null,
    val isPinned: Boolean = false,
    val createdTimeMillis: Long = System.currentTimeMillis(),
    val backgroundType: String = "solid",    // "solid", "builtin", "custom"
    val backgroundValue: String? = null      // Preset ID or custom local image URI
)
