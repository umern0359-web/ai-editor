package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val clipId: String,
    val prompt: String,
    val creativeDirection: String,
    val lutPresetName: String,
    val intensityLevel: Int,
    val durationMs: Long,
    val faceLock: Boolean,
    val bodyLock: Boolean,
    val cutsLock: Boolean,
    val backgroundLock: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
