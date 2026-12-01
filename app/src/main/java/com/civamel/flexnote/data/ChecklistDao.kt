package com.civamel.flexnote.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChecklistDao {
    @Query("SELECT * FROM checklists ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ChecklistEntity>>

    @Insert
    suspend fun insert(checklist: ChecklistEntity): Long

    @Query("SELECT * FROM checklists")
    suspend fun getAll(): List<ChecklistEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(checklists: List<ChecklistEntity>)

    @Update
    suspend fun update(checklist: ChecklistEntity)

    @Delete
    suspend fun delete(checklist: ChecklistEntity)

    @Query("DELETE FROM checklists WHERE isDeleted = 1 AND updatedAt <= :cutoff")
    suspend fun permanentlyDeleteExpired(cutoff: Long): Int
}
