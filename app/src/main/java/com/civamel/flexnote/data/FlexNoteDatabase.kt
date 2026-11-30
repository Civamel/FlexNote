package com.civamel.flexnote.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NoteEntity::class], version = 1, exportSchema = false)
abstract class FlexNoteDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile private var INSTANCE: FlexNoteDatabase? = null

        fun getInstance(context: Context): FlexNoteDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlexNoteDatabase::class.java,
                    "flexnote.db"
                ).build().also { INSTANCE = it }
            }
    }
}
