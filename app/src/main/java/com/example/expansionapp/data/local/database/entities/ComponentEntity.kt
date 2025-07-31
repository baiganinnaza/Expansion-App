package com.example.expansionapp.data.local.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "components",
    foreignKeys = [
        ForeignKey(
            entity = MiniAppEntity::class,
            parentColumns = ["id"],
            childColumns = ["appId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("appId")]
)
data class ComponentEntity(
    @PrimaryKey
    val id: String,
    val appId: String,
    val name: String,
    val type: String,
    val code: String,
    val properties: String // JSON string
)