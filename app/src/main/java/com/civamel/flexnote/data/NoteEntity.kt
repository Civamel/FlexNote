package com.civamel.flexnote.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val category: String = "Umum",
    val isDeleted: Boolean = false,
    val backgroundColor: Int = 0xFFFFEDDE.toInt()
)
