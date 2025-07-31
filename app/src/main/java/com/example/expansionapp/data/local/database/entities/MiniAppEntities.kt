package com.example.expansionapp.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mini_apps")
data class MiniAppEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val type: String,
    val iconPath: String? = null,
    val createdAt: Long,
    val lastModified: Long
)