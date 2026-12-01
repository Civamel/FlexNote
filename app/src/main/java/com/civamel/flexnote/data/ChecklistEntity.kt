package com.civamel.flexnote.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "checklists")
data class ChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    // Each line stores one item; prefix "✓ " means checked.
    val items: String,
    val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val isDeleted: Boolean = false,
    @ColumnInfo(defaultValue = "-4642") val backgroundColor: Int = 0xFFFFEDDE.toInt(),
    @ColumnInfo(defaultValue = "2") val themeId: Int = 2,
    @ColumnInfo(defaultValue = "-283577") val headerColor: Int = 0xFFFBAC47.toInt(),
    @ColumnInfo(defaultValue = "-11415") val lineColor: Int = 0xFFFFD669.toInt(),
    @ColumnInfo(defaultValue = "-16777216") val textColor: Int = 0xFF000000.toInt(),
    @ColumnInfo(defaultValue = "-2") val backgroundImageIndex: Int = -2
)
