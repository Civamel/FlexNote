package com.civamel.flexnote.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val isPinned: Boolean = false,
    @ColumnInfo(defaultValue = "0") val isArchived: Boolean = false,
    @ColumnInfo(defaultValue = "'Umum'") val category: String = "Umum",
    @ColumnInfo(defaultValue = "0") val isDeleted: Boolean = false,
    @ColumnInfo(defaultValue = "-4642") val backgroundColor: Int = 0xFFFFEDDE.toInt(),
    val reminderAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val bodyBold: Boolean = false,
    @ColumnInfo(defaultValue = "0") val bodyItalic: Boolean = false,
    @ColumnInfo(defaultValue = "0") val bodyUnderline: Boolean = false,
    @ColumnInfo(defaultValue = "18.0") val bodyFontSize: Float = 18f,
    @ColumnInfo(defaultValue = "0") val bodyHighlightColor: Int = 0,
    @ColumnInfo(defaultValue = "'[]'") val bodySpans: String = "[]",
    @ColumnInfo(defaultValue = "0") val isLocked: Boolean = false,
    @ColumnInfo(defaultValue = "2") val themeId: Int = 2,
    @ColumnInfo(defaultValue = "-283577") val headerColor: Int = 0xFFFBAC47.toInt(),
    @ColumnInfo(defaultValue = "-11415") val lineColor: Int = 0xFFFFD669.toInt(),
    @ColumnInfo(defaultValue = "-16777216") val textColor: Int = 0xFF000000.toInt(),
    @ColumnInfo(defaultValue = "-2") val backgroundImageIndex: Int = -2
)
