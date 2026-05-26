package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM game_progress WHERE id = 1 LIMIT 1")
    fun getGameProgressFlow(): Flow<GameProgressEntity?>

    @Query("SELECT * FROM game_progress WHERE id = 1 LIMIT 1")
    suspend fun getGameProgressDirect(): GameProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGameProgress(progress: GameProgressEntity)

    @Update
    suspend fun updateGameProgress(progress: GameProgressEntity)

    @Query("SELECT * FROM high_scores ORDER BY score DESC LIMIT 10")
    fun getTopHighScoresFlow(): Flow<List<HighScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighScore(highScore: HighScoreEntity)
}
