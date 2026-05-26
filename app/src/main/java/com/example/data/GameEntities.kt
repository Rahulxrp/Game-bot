package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_progress")
data class GameProgressEntity(
    @PrimaryKey val id: Int = 1,
    val totalCoins: Int = 0,
    val magnetLevel: Int = 1,
    val shieldLevel: Int = 1,
    val speedLevel: Int = 1
)

@Entity(tableName = "high_scores")
data class HighScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val score: Int,
    val coins: Int,
    val distance: Int,
    val timestamp: Long = System.currentTimeMillis()
)
