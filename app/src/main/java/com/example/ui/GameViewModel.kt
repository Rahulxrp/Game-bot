package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.GameProgressEntity
import com.example.data.GameRepository
import com.example.data.HighScoreEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class ScreenState {
    MAIN_MENU, PLAYING, GAME_OVER, SHOP, HIGH_SCORES
}

enum class RunnerAction {
    RUNNING, JUMPING, SLIDING, CRASHED
}

enum class ObstacleType {
    LOW_OBSTACLE,  // Jump over
    HIGH_OBSTACLE, // Slide under
    BOULDER_LEFT,  // Block left lane
    BOULDER_RIGHT, // Block right lane
    WALL_CENTER    // Block center lane
}

enum class PowerupType {
    MAGNET, SHIELD, BOOST
}

data class Obstacle(
    val id: Long,
    val type: ObstacleType,
    val lane: Int, // -1, 0, 1
    val distance: Float // Position along the path
)

data class Coin(
    val id: Long,
    val lane: Int,
    val distance: Float,
    val height: Float = 0f // 0 = standard ground, 1f = floating high (requires jump)
)

data class PowerupItem(
    val id: Long,
    val type: PowerupType,
    val lane: Int,
    val distance: Float
)

data class SparkParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: ULong,
    val maxAge: Int,
    var age: Int = 0
)

class GameViewModel(private val repository: GameRepository) : ViewModel() {

    // Screens
    private val _screen = MutableStateFlow(ScreenState.MAIN_MENU)
    val screen: StateFlow<ScreenState> = _screen.asStateFlow()

    // Room DB State binding
    private val _progress = MutableStateFlow(GameProgressEntity())
    val progress: StateFlow<GameProgressEntity> = _progress.asStateFlow()

    private val _highScores = MutableStateFlow<List<HighScoreEntity>>(emptyList())
    val highScores: StateFlow<List<HighScoreEntity>> = _highScores.asStateFlow()

    // Game Runtime states
    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _coinsCollected = MutableStateFlow(0)
    val coinsCollected: StateFlow<Int> = _coinsCollected.asStateFlow()

    private val _distanceRun = MutableStateFlow(0f)
    val distanceRun: StateFlow<Float> = _distanceRun.asStateFlow()

    // Player states
    private val _runnerLane = MutableStateFlow(0) // -1, 0, 1
    val runnerLane: StateFlow<Int> = _runnerLane.asStateFlow()

    private val _targetLane = MutableStateFlow(0)
    val targetLane: StateFlow<Int> = _targetLane.asStateFlow()

    private val _runnerAction = MutableStateFlow(RunnerAction.RUNNING)
    val runnerAction: StateFlow<RunnerAction> = _runnerAction.asStateFlow()

    private val _jumpY = MutableStateFlow(0f) // 0 to 1
    val jumpY: StateFlow<Float> = _jumpY.asStateFlow()

    private val _demonChaseDistance = MutableStateFlow(25f) // Distance of beast behind you (0 is catching you!)
    val demonChaseDistance: StateFlow<Float> = _demonChaseDistance.asStateFlow()

    // Sharp turn states
    private val _upcomingTurn = MutableStateFlow("NONE") // "NONE", "LEFT", "RIGHT"
    val upcomingTurn: StateFlow<String> = _upcomingTurn.asStateFlow()
    private var turnDistance = 0f
    private var turnHandled = false

    // Entities in world
    private val _obstacles = MutableStateFlow<List<Obstacle>>(emptyList())
    val obstacles: StateFlow<List<Obstacle>> = _obstacles.asStateFlow()

    private val _coins = MutableStateFlow<List<Coin>>(emptyList())
    val coins: StateFlow<List<Coin>> = _coins.asStateFlow()

    private val _powerups = MutableStateFlow<List<PowerupItem>>(emptyList())
    val powerups: StateFlow<List<PowerupItem>> = _powerups.asStateFlow()

    private val _particles = MutableStateFlow<List<SparkParticle>>(emptyList())
    val particles: StateFlow<List<SparkParticle>> = _particles.asStateFlow()

    // Active power-ups timer countdowns (in frames or ms)
    private val _magnetActiveTime = MutableStateFlow(0f) // seconds
    val magnetActiveTime: StateFlow<Float> = _magnetActiveTime.asStateFlow()

    private val _shieldActive = MutableStateFlow(false)
    val shieldActive: StateFlow<Boolean> = _shieldActive.asStateFlow()

    private val _boostActiveTime = MutableStateFlow(0f) // seconds
    val boostActiveTime: StateFlow<Float> = _boostActiveTime.asStateFlow()

    private val _vibeShake = MutableStateFlow(0f) // Screen shake offset percentage
    val vibeShake: StateFlow<Float> = _vibeShake.asStateFlow()

    var isPlaying = false
    private var nextEntityId = 1L
    private var speed = 15f // Initial base speed (meters per second)
    private var lastDistanceSpawned = 20f

    // Upgrades dialogs
    private val _purchaseStatus = MutableStateFlow<String?>(null)
    val purchaseStatus: StateFlow<String?> = _purchaseStatus.asStateFlow()

    init {
        // Hydrate Flow from Room DB
        viewModelScope.launch {
            repository.gameProgressFlow.distinctUntilChanged().collect {
                _progress.value = it
            }
        }
        viewModelScope.launch {
            repository.topHighScoresFlow.distinctUntilChanged().collect {
                _highScores.value = it
            }
        }
    }

    fun setScreen(newScreen: ScreenState) {
        _screen.value = newScreen
        if (newScreen == ScreenState.PLAYING) {
            startGame()
        } else {
            isPlaying = false
        }
    }

    private fun startGame() {
        _score.value = 0
        _coinsCollected.value = 0
        _distanceRun.value = 0f
        _runnerLane.value = 0
        _targetLane.value = 0
        _runnerAction.value = RunnerAction.RUNNING
        _jumpY.value = 0f
        _demonChaseDistance.value = 25f
        _obstacles.value = emptyList()
        _coins.value = emptyList()
        _powerups.value = emptyList()
        _particles.value = emptyList()
        _magnetActiveTime.value = 0f
        _shieldActive.value = false
        _boostActiveTime.value = 0f
        _upcomingTurn.value = "NONE"
        _vibeShake.value = 0f
        turnDistance = 0f
        turnHandled = false
        
        speed = 10f + (_progress.value.speedLevel * 1.5f) // Upgraded base speed
        lastDistanceSpawned = 15f
        isPlaying = true
    }

    // Swiping logic
    fun swipeLeft() {
        if (_screen.value != ScreenState.PLAYING || _runnerAction.value == RunnerAction.CRASHED) return
        
        // Check for sharp turn
        if (_upcomingTurn.value == "LEFT" && _distanceRun.value > turnDistance - 25f && _distanceRun.value < turnDistance + 10f) {
            clearTurn()
            triggerScreenShake(4f)
            return
        }

        // Standard lane switch left
        if (_targetLane.value > -1) {
            _targetLane.value = _targetLane.value - 1
        }
    }

    fun swipeRight() {
        if (_screen.value != ScreenState.PLAYING || _runnerAction.value == RunnerAction.CRASHED) return

        // Check for sharp turn
        if (_upcomingTurn.value == "RIGHT" && _distanceRun.value > turnDistance - 25f && _distanceRun.value < turnDistance + 10f) {
            clearTurn()
            triggerScreenShake(4f)
            return
        }

        // Standard lane switch right
        if (_targetLane.value < 1) {
            _targetLane.value = _targetLane.value + 1
        }
    }

    fun swipeUp() {
        if (_screen.value != ScreenState.PLAYING || _runnerAction.value == RunnerAction.CRASHED) return
        if (_runnerAction.value == RunnerAction.RUNNING) {
            _runnerAction.value = RunnerAction.JUMPING
            viewModelScope.launch {
                // Perform simple parabola jump simulation
                var count = 0
                val totalSteps = 12
                while (count <= totalSteps) {
                    val angle = (count.toFloat() / totalSteps) * Math.PI
                    _jumpY.value = Math.sin(angle).toFloat() * 1.1f
                    count++
                    kotlinx.coroutines.delay(20)
                }
                _jumpY.value = 0f
                if (_runnerAction.value == RunnerAction.JUMPING) {
                    _runnerAction.value = RunnerAction.RUNNING
                }
            }
        }
    }

    fun swipeDown() {
        if (_screen.value != ScreenState.PLAYING || _runnerAction.value == RunnerAction.CRASHED) return
        if (_runnerAction.value == RunnerAction.RUNNING) {
            _runnerAction.value = RunnerAction.SLIDING
            viewModelScope.launch {
                kotlinx.coroutines.delay(400) // 400ms slide duration
                if (_runnerAction.value == RunnerAction.SLIDING) {
                    _runnerAction.value = RunnerAction.RUNNING
                }
            }
        }
    }

    private fun clearTurn() {
        _upcomingTurn.value = "NONE"
        // Move current obstacle queue back so user feels the bend
        _obstacles.value = _obstacles.value.map { it.copy(distance = it.distance + 40f) }
        _coins.value = _coins.value.map { it.copy(distance = it.distance + 40f) }
        _powerups.value = _powerups.value.map { it.copy(distance = it.distance + 40f) }
        turnHandled = true
        // Award bonus turn score
        _score.value = _score.value + 500
    }

    // Primary Game Loop update (called from Frame layout - e.g., 60 FPS)
    fun update(deltaTimeNanos: Long) {
        if (!isPlaying || _runnerAction.value == RunnerAction.CRASHED) return

        val dt = (deltaTimeNanos / 1_000_000_000f).coerceAtMost(0.05f) // Cap frame time spike

        // Smoothly move runnerLane closer to targetLane
        val diff = _targetLane.value - _runnerLane.value.toFloat()
        if (Math.abs(diff) > 0.05f) {
            _runnerLane.value = _targetLane.value // Instantly or near-instantly switch lane for crisp arcade responsiveness
        }

        // Calculate actual running speed
        var currentSpeed = speed
        if (_boostActiveTime.value > 0f) {
            currentSpeed *= 2.0f
            _boostActiveTime.value = (_boostActiveTime.value - dt).coerceAtLeast(0f)
            // In Boost mode, we automatically switch target lane if a coin is ahead, or just bypass obstacles
            _vibeShake.value = 0.5f + Random.nextFloat() * 0.5f
        } else {
            // Decay screen shake
            if (_vibeShake.value > 0f) {
                _vibeShake.value = (_vibeShake.value - dt * 2.5f).coerceAtLeast(0f)
            }
        }

        val distanceIntake = currentSpeed * dt
        _distanceRun.value = _distanceRun.value + distanceIntake
        _score.value = _score.value + (distanceIntake * (_progress.value.speedLevel + 1)).toInt()

        // Decay other active timers
        if (_magnetActiveTime.value > 0f) {
            _magnetActiveTime.value = (_magnetActiveTime.value - dt).coerceAtLeast(0f)
        }

        // Manage Demon chasing beast
        // If beast is trailing close (< 10m), it catches you on collision stumbles
        if (_demonChaseDistance.value < 25f) {
            _demonChaseDistance.value = (_demonChaseDistance.value + dt * 1.5f).coerceAtMost(25f)
        }

        // Manage turn penalties (if turn was reached and passed but NOT handled)
        if (_upcomingTurn.value != "NONE" && _distanceRun.value > turnDistance + 12f) {
            // Player missed the turn! Running off cliff/crashing
            gameOver()
            return
        }

        // Check Entity spawners
        spawnWorldElements()

        // Update elements positions or animations
        updateParticles(dt)
        updateGameEntities(dt)
    }

    private fun spawnWorldElements() {
        val playerDist = _distanceRun.value
        if (playerDist > lastDistanceSpawned + 30f) {
            lastDistanceSpawned = playerDist
            val spawnType = Random.nextInt(100)

            // 1. Spawning Sharp Turns (5% chance if far, and no turn active)
            if (spawnType < 10 && _upcomingTurn.value == "NONE" && playerDist > 100f) {
                val turnSide = if (Random.nextBoolean()) "LEFT" else "RIGHT"
                _upcomingTurn.value = turnSide
                turnDistance = playerDist + 70f
                turnHandled = false
                return
            }

            // 2. Spawning powerups (10% chance)
            if (spawnType >= 10 && spawnType < 20) {
                val pType = PowerupType.values().random()
                val pLane = Random.nextInt(-1, 2)
                _powerups.value = _powerups.value + PowerupItem(
                    id = nextEntityId++,
                    type = pType,
                    lane = pLane,
                    distance = playerDist + 90f
                )
            }

            // 3. Spawning obstacles
            if (spawnType >= 20 && spawnType < 60) {
                val oType = ObstacleType.values().random()
                val oLane = when (oType) {
                    ObstacleType.BOULDER_LEFT -> -1
                    ObstacleType.BOULDER_RIGHT -> 1
                    ObstacleType.WALL_CENTER -> 0
                    else -> Random.nextInt(-1, 2)
                }

                _obstacles.value = _obstacles.value + Obstacle(
                    id = nextEntityId++,
                    type = oType,
                    lane = oLane,
                    distance = playerDist + 80f
                )
            }

            // 4. Spawning coin lines
            val coinLane = Random.nextInt(-1, 2)
            val lineLength = Random.nextInt(3, 7)
            val newCoins = mutableListOf<Coin>()
            val highFloating = Random.nextBoolean()
            for (i in 0 until lineLength) {
                newCoins.add(
                    Coin(
                        id = nextEntityId++,
                        lane = coinLane,
                        distance = playerDist + 60f + (i * 4f),
                        height = if (highFloating) 0.8f else 0f
                    )
                )
            }
            _coins.value = _coins.value + newCoins
        }
    }

    private fun updateParticles(dt: Float) {
        val pList = _particles.value.toMutableList()
        val iterator = pList.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.age++
            if (p.age >= p.maxAge) {
                iterator.remove()
            } else {
                // Apply simple kinetic motion
                // Note: modifying inside list is fine as we copied it
            }
        }
        _particles.value = pList
    }

    private fun spawnBurst(lane: Float, yGround: Float, color: ULong = 0xFFFFD700UL) {
        val parts = mutableListOf<SparkParticle>()
        for (i in 0..12) {
            parts.add(
                SparkParticle(
                    x = lane,
                    y = yGround,
                    vx = (Random.nextFloat() - 0.5f) * 1.5f,
                    vy = (Random.nextFloat() - 0.5f) * 1.5f - 1.5f,
                    color = color,
                    maxAge = 15 + Random.nextInt(15)
                )
            )
        }
        _particles.value = _particles.value + parts
    }

    private fun triggerScreenShake(intensity: Float) {
        _vibeShake.value = intensity
    }

    private fun updateGameEntities(dt: Float) {
        val playerDist = _distanceRun.value
        val playerLane = _targetLane.value
        val playerAction = _runnerAction.value
        val isJumping = playerAction == RunnerAction.JUMPING
        val isSliding = playerAction == RunnerAction.SLIDING
        val hasMagnet = _magnetActiveTime.value > 0f
        val hasBoost = _boostActiveTime.value > 0f

        // 1. Process Coins (Magnet or collision collection)
        val currentCoins = _coins.value.toMutableList()
        val coinIterator = currentCoins.iterator()
        while (coinIterator.hasNext()) {
            val coin = coinIterator.next()

            // Magnet effect pulls coin closer to player
            var drawLane = coin.lane.toFloat()
            var drawDist = coin.distance

            if (hasMagnet && Math.abs(coin.distance - playerDist) < 60f) {
                // Smoothly pull lane values and distance closer to the player
                val stepLane = (playerLane - coin.lane) * 0.15f
                val stepDist = (playerDist - coin.distance) * 0.15f
                // We keep them as original coin, but handle in visual rendering, or collect them here directly!
                // To keep physics simple, let's trigger collection if close enough!
                if (Math.abs(coin.distance - playerDist) < 18f) {
                    collectCoin()
                    spawnBurst(coin.lane.toFloat(), coin.distance, 0xFFFFD700UL) // Golden burst
                    coinIterator.remove()
                    continue
                }
            }

            // Normal collision check
            if (Math.abs(coin.distance - playerDist) < 1.8f) {
                // Check height requirements
                val heightMatch = if (coin.height > 0.5f) isJumping else !isJumping
                if (coin.lane == playerLane && (heightMatch || hasBoost)) {
                    collectCoin()
                    spawnBurst(coin.lane.toFloat(), coin.distance, 0xFFFF5080UL) // Pink sparkle
                    coinIterator.remove()
                    continue
                }
            }

            // Remove out of bound
            if (coin.distance < playerDist - 15f) {
                coinIterator.remove()
            }
        }
        _coins.value = currentCoins

        // 2. Process Powerups
        val currentPowerups = _powerups.value.toMutableList()
        val powerupIterator = currentPowerups.iterator()
        while (powerupIterator.hasNext()) {
            val p = powerupIterator.next()
            if (Math.abs(p.distance - playerDist) < 2.0f && p.lane == playerLane) {
                activatePowerup(p.type)
                spawnBurst(p.lane.toFloat(), p.distance, 0xFF33FFFFUL) // Cyan burst
                powerupIterator.remove()
                continue
            }
            if (p.distance < playerDist - 15f) {
                powerupIterator.remove()
            }
        }
        _powerups.value = currentPowerups

        // 3. Process Obstacles
        val currentObstacles = _obstacles.value.toMutableList()
        val obsIterator = currentObstacles.iterator()
        while (obsIterator.hasNext()) {
            val obs = obsIterator.next()

            if (Math.abs(obs.distance - playerDist) < 1.5f) {
                // Collision!
                // If Boost active, we smash right through it! Good feeling action!
                if (hasBoost) {
                    spawnBurst(obs.lane.toFloat(), obs.distance, 0xFFFF0055UL)
                    obsIterator.remove()
                    _score.value = _score.value + 200 // Demolition score!
                    continue
                }

                // Check lane blocking obstacles
                val inObstacleLane = when (obs.type) {
                    ObstacleType.BOULDER_LEFT -> playerLane == -1
                    ObstacleType.BOULDER_RIGHT -> playerLane == 1
                    ObstacleType.WALL_CENTER -> playerLane == 0
                    else -> obs.lane == playerLane
                }

                if (inObstacleLane) {
                    // Check obstacle height responses
                    var fatalCrash = false
                    when (obs.type) {
                        ObstacleType.LOW_OBSTACLE -> {
                            if (!isJumping) fatalCrash = true
                        }
                        ObstacleType.HIGH_OBSTACLE -> {
                            if (!isSliding) fatalCrash = true
                        }
                        else -> {
                            // Lane blockers are always solid walls! Must bypass
                            fatalCrash = true
                        }
                    }

                    if (fatalCrash) {
                        // Have safety shielding?
                        if (_shieldActive.value) {
                            _shieldActive.value = false
                            triggerScreenShake(7f)
                            spawnBurst(obs.lane.toFloat(), obs.distance, 0xFF9933FFUL) // purple shield breaking sparks
                            obsIterator.remove()
                        } else {
                            // Fallback stumbling penalty or instant death
                            if (_demonChaseDistance.value <= 10f) {
                                // Beast caught up completely, GameOver!
                                gameOver()
                                return
                            } else {
                                // Tripped! Beast catches up closely, you stumble with screen shake!
                                _demonChaseDistance.value = 4.0f // Beast is right on your shoulder!
                                triggerScreenShake(9f)
                                spawnBurst(obs.lane.toFloat(), obs.distance, 0xFFFF5500UL) // Burning red sparks
                                obsIterator.remove()
                            }
                        }
                        continue
                    }
                }
            }

            if (obs.distance < playerDist - 15f) {
                obsIterator.remove()
            }
        }
        _obstacles.value = currentObstacles
    }

    private fun collectCoin() {
        _coinsCollected.value = _coinsCollected.value + 1
        // Extra points per coin
        _score.value = _score.value + 100
    }

    private fun activatePowerup(type: PowerupType) {
        viewModelScope.launch {
            when (type) {
                PowerupType.MAGNET -> {
                    val duration = 10f + (_progress.value.magnetLevel * 3f)
                    _magnetActiveTime.value = duration
                }
                PowerupType.SHIELD -> {
                    _shieldActive.value = true
                }
                PowerupType.BOOST -> {
                    val duration = 6f + (_progress.value.speedLevel * 2f)
                    _boostActiveTime.value = duration
                }
            }
        }
    }

    private fun gameOver() {
        _runnerAction.value = RunnerAction.CRASHED
        // Game stops, persist stats into Room DB
        isPlaying = false
        triggerScreenShake(12f)
        saveCurrentRun()
    }

    private fun saveCurrentRun() {
        viewModelScope.launch {
            val totalCoinsGained = _coinsCollected.value
            // Add coins permanently to upgrades currency pool
            repository.addCoins(totalCoinsGained)

            // Auto insert high-score
            val defaultName = listOf("Adventurer", "Explorer", "TreasureHunter", "TempleEscape").random() + "#" + Random.nextInt(100, 999)
            repository.insertHighScore(
                HighScoreEntity(
                    playerName = defaultName,
                    score = _score.value,
                    coins = _coinsCollected.value,
                    distance = _distanceRun.value.toInt()
                )
            )
            // Trigger score overlay
            _screen.value = ScreenState.GAME_OVER
        }
    }

    // Upgrades functions
    fun purchaseMagnet() {
        viewModelScope.launch {
            _purchaseStatus.value = null
            val success = repository.upgradeMagnet()
            if (success) {
                _purchaseStatus.value = "Active Coin Magnet upgraded!"
            } else {
                _purchaseStatus.value = "NOT ENOUGH COINS for upgrade!"
            }
        }
    }

    fun purchaseShield() {
        viewModelScope.launch {
            _purchaseStatus.value = null
            val success = repository.upgradeShield()
            if (success) {
                _purchaseStatus.value = "Shield Protector upgraded!"
            } else {
                _purchaseStatus.value = "NOT ENOUGH COINS for upgrade!"
            }
        }
    }

    fun purchaseSpeed() {
        viewModelScope.launch {
            _purchaseStatus.value = null
            val success = repository.upgradeSpeed()
            if (success) {
                _purchaseStatus.value = "Super Velocity Runner upgraded!"
            } else {
                _purchaseStatus.value = "NOT ENOUGH COINS for upgrade!"
            }
        }
    }

    fun clearPurchaseStatus() {
        _purchaseStatus.value = null
    }

    fun getUpgradeCost(currentLevel: Int): Int {
        return repository.getUpgradeCost(currentLevel)
    }
}

class GameViewModelFactory(private val repository: GameRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
