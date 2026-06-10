package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val isStarred: Boolean = false,
    val isTrashed: Boolean = false,
    val trashedTime: Long? = null,
    val lastModified: Long = System.currentTimeMillis(),
    val size: Long = content.toByteArray().size.toLong(),
    val category: String = "",
    val isImage: Boolean = false,
    val imageUrl: String? = null
)
