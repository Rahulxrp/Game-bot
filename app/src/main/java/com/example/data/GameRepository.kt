package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val gameDao: GameDao) {

    // Helper costs for upgrades
    val upgradeCosts = mapOf(
        1 to 100,
        2 to 250,
        3 to 500,
        4 to 1000
    )

    fun getUpgradeCost(currentLevel: Int): Int {
        return upgradeCosts[currentLevel] ?: -1 // -1 means max level
    }

    // Reactively observe progress, falling back to clean defaults if empty
    val gameProgressFlow: Flow<GameProgressEntity> = gameDao.getGameProgressFlow().map { progress ->
        progress ?: GameProgressEntity(id = 1, totalCoins = 0, magnetLevel = 1, shieldLevel = 1, speedLevel = 1)
    }

    val topHighScoresFlow: Flow<List<HighScoreEntity>> = gameDao.getTopHighScoresFlow()

    suspend fun addCoins(coins: Int) {
        val current = gameDao.getGameProgressDirect() 
            ?: GameProgressEntity(id = 1, totalCoins = 0, magnetLevel = 1, shieldLevel = 1, speedLevel = 1)
        
        val updated = current.copy(totalCoins = current.totalCoins + coins)
        gameDao.insertGameProgress(updated)
    }

    suspend fun insertHighScore(highScore: HighScoreEntity) {
        gameDao.insertHighScore(highScore)
    }

    suspend fun upgradeMagnet(): Boolean {
        val current = gameDao.getGameProgressDirect() 
            ?: GameProgressEntity(id = 1, totalCoins = 0, magnetLevel = 1, shieldLevel = 1, speedLevel = 1)
        
        val cost = getUpgradeCost(current.magnetLevel)
        if (cost != -1 && current.totalCoins >= cost) {
            val updated = current.copy(
                totalCoins = current.totalCoins - cost,
                magnetLevel = current.magnetLevel + 1
            )
            gameDao.insertGameProgress(updated)
            return true
        }
        return false
    }

    suspend fun upgradeShield(): Boolean {
        val current = gameDao.getGameProgressDirect() 
            ?: GameProgressEntity(id = 1, totalCoins = 0, magnetLevel = 1, shieldLevel = 1, speedLevel = 1)
        
        val cost = getUpgradeCost(current.shieldLevel)
        if (cost != -1 && current.totalCoins >= cost) {
            val updated = current.copy(
                totalCoins = current.totalCoins - cost,
                shieldLevel = current.shieldLevel + 1
            )
            gameDao.insertGameProgress(updated)
            return true
        }
        return false
    }

    suspend fun upgradeSpeed(): Boolean {
        val current = gameDao.getGameProgressDirect() 
            ?: GameProgressEntity(id = 1, totalCoins = 0, magnetLevel = 1, shieldLevel = 1, speedLevel = 1)
        
        val cost = getUpgradeCost(current.speedLevel)
        if (cost != -1 && current.totalCoins >= cost) {
            val updated = current.copy(
                totalCoins = current.totalCoins - cost,
                speedLevel = current.speedLevel + 1
            )
            gameDao.insertGameProgress(updated)
            return true
        }
        return false
    }
}
