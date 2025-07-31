package com.example.expansionapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.expansionapp.data.local.database.dao.ComponentDao
import com.example.expansionapp.data.local.database.dao.MiniAppDao
import com.example.expansionapp.data.local.database.entities.ComponentEntity
import com.example.expansionapp.data.local.database.entities.MiniAppEntity

@Database(
    entities = [
        MiniAppEntity::class,
        ComponentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ExpansionDatabase : RoomDatabase() {

    abstract fun miniAppDao(): MiniAppDao
    abstract fun componentDao(): ComponentDao
}