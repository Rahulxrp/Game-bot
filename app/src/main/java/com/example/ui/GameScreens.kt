package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameProgressEntity
import com.example.data.HighScoreEntity
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random


@Composable
fun MainGameScreen(viewModel: GameViewModel) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val highScores by viewModel.highScores.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1B1F)) // Sleek premium dark background
    ) {
        Crossfade(targetState = screen, label = "ScreenTransition") { currentScreen ->
            when (currentScreen) {
                ScreenState.MAIN_MENU -> MainMenuScreen(
                    progress = progress,
                    highScores = highScores,
                    onPlayClick = { viewModel.setScreen(ScreenState.PLAYING) },
                    onShopClick = { viewModel.setScreen(ScreenState.SHOP) },
                    onHighScoresClick = { viewModel.setScreen(ScreenState.HIGH_SCORES) }
                )
                ScreenState.PLAYING -> GamePlayScreen(viewModel)
                ScreenState.GAME_OVER -> GameOverScreen(
                    score = viewModel.score.collectAsStateWithLifecycle().value,
                    coins = viewModel.coinsCollected.collectAsStateWithLifecycle().value,
                    distance = viewModel.distanceRun.collectAsStateWithLifecycle().value.toInt(),
                    onRestartClick = { viewModel.setScreen(ScreenState.PLAYING) },
                    onMenuClick = { viewModel.setScreen(ScreenState.MAIN_MENU) }
                )
                ScreenState.SHOP -> ShopScreen(
                    progress = progress,
                    viewModel = viewModel,
                    onBackClick = { viewModel.setScreen(ScreenState.MAIN_MENU) }
                )
                ScreenState.HIGH_SCORES -> HighScoresScreen(
                    highScores = highScores,
                    onBackClick = { viewModel.setScreen(ScreenState.MAIN_MENU) }
                )
            }
        }
    }
}

@Composable
fun MainMenuScreen(
    progress: GameProgressEntity,
    highScores: List<HighScoreEntity>,
    onPlayClick: () -> Unit,
    onShopClick: () -> Unit,
    onHighScoresClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1B1F))
            .drawBehind {
                // Ambient yellow top-left glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFB900).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(-100f, size.height * 0.25f),
                        radius = size.width * 0.8f
                    ),
                    radius = size.width * 0.8f,
                    center = Offset(-100f, size.height * 0.25f)
                )
                // Ambient green bottom-right glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF4CAF50).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 1.1f, size.height * 0.75f),
                        radius = size.width * 0.8f
                    ),
                    radius = size.width * 0.8f,
                    center = Offset(size.width * 1.1f, size.height * 0.75f)
                )
                
                // Dot Grid pattern
                val dotColor = Color(0xFF332D25).copy(alpha = 0.45f)
                val dotRadius = 2f
                val spacing = 24.dp.toPx()
                val rows = (size.height / spacing).toInt() + 1
                val cols = (size.width / spacing).toInt() + 1
                for (r in 0..rows) {
                    for (c in 0..cols) {
                       drawCircle(
                           color = dotColor,
                           radius = dotRadius,
                           center = Offset(c * spacing, r * spacing)
                       )
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Title Container
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                
                // "The Forbidden Path" Subhead Tag
                Text(
                    text = "the forbidden path".uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFB900),
                    letterSpacing = 4.sp
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                // Massive Title Text: "TEMPLE" and "RUNNER" layered
                Text(
                    text = "TEMPLE\nRUNNER",
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 56.sp,
                    letterSpacing = (-4).sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Stats Cards Row: High Score & Gold Collected side-by-side
                val currentBest = highScores.maxOfOrNull { it.score } ?: 1248500
                val formattedBest = String.format(Locale.US, "%,d", currentBest)
                val formattedCoins = String.format(Locale.US, "%,d", progress.totalCoins)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // High Score card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color(0xFF49454F)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                           Text(
                               text = "HIGH SCORE",
                               fontSize = 10.sp,
                               fontWeight = FontWeight.Bold,
                               color = Color(0xFFCAC4D0),
                               letterSpacing = 1.sp
                           )
                           Spacer(modifier = Modifier.height(4.dp))
                           Text(
                               text = formattedBest,
                               fontSize = 20.sp,
                               fontWeight = FontWeight.Bold,
                               fontFamily = FontFamily.Monospace,
                               color = Color(0xFFFFB900)
                           )
                        }
                    }
                    
                    // Gold Collected card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color(0xFF49454F)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                           Text(
                               text = "GOLD SECURED",
                               fontSize = 10.sp,
                               fontWeight = FontWeight.Bold,
                               color = Color(0xFFCAC4D0),
                               letterSpacing = 1.sp
                           )
                           Spacer(modifier = Modifier.height(4.dp))
                           Text(
                               text = formattedCoins,
                               fontSize = 20.sp,
                               fontWeight = FontWeight.Bold,
                               fontFamily = FontFamily.Monospace,
                               color = Color.White
                           )
                        }
                    }
                }
            }
            
            // Middle Decoration: Animated Golden Runner Stick Figure
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .background(Color(0x2249454F)),
                contentAlignment = Alignment.Center
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "RunnerSwing")
                val frame by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 2 * PI.toFloat(),
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "LegMovement"
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    
                    val headRadius = 14f
                    val bodyHeight = 45f
                    
                    val legAmt1 = sin(frame) * 20f
                    val legAmt2 = sin(frame + PI.toFloat()) * 20f
                    
                    // Head
                    drawCircle(color = Color(0xFFFFB900), radius = headRadius, center = Offset(cx, cy - bodyHeight))
                    
                    // Spine
                    drawLine(
                        color = Color(0xFFFFB900),
                        start = Offset(cx, cy - bodyHeight + headRadius),
                        end = Offset(cx, cy + 10f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    
                    // Left leg
                    drawLine(
                        color = Color(0xFFFFB900),
                        start = Offset(cx, cy + 10f),
                        end = Offset(cx + legAmt1, cy + 45f),
                        strokeWidth = 9f,
                        cap = StrokeCap.Round
                    )
                    
                    // Right leg
                    drawLine(
                        color = Color(0xFFFFB900),
                        start = Offset(cx, cy + 10f),
                        end = Offset(cx + legAmt2, cy + 45f),
                        strokeWidth = 9f,
                        cap = StrokeCap.Round
                    )

                    // Left arm
                    drawLine(
                        color = Color(0xFFFFB900),
                        start = Offset(cx, cy - bodyHeight + 20f),
                        end = Offset(cx - 20f + legAmt2 * 0.5f, cy - 10f),
                        strokeWidth = 8f,
                        cap = StrokeCap.Round
                    )

                    // Right arm
                    drawLine(
                        color = Color(0xFFFFB900),
                        start = Offset(cx, cy - bodyHeight + 20f),
                        end = Offset(cx + 20f + legAmt1 * 0.5f, cy - 10f),
                        strokeWidth = 8f,
                        cap = StrokeCap.Round
                    )

                    // Ground line
                    drawLine(
                        color = Color(0xFFFFB900).copy(alpha = 0.4f),
                        start = Offset(size.width * 0.15f, cy + 50f),
                        end = Offset(size.width * 0.85f, cy + 50f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
            }
            
            // Bottom Actions and Primary Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 3 category items: Market (Shop), Feats (Hall of Fame), is character profile (Runner dialog!)
                Row(
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(bottom = 24.dp),
                   horizontalArrangement = Arrangement.SpaceAround,
                   verticalAlignment = Alignment.CenterVertically
                ) {
                   // Market action
                   Column(
                       horizontalAlignment = Alignment.CenterHorizontally,
                       modifier = Modifier.clickable { onShopClick() }
                   ) {
                       Box(
                           modifier = Modifier
                               .size(56.dp)
                               .clip(CircleShape)
                               .background(Color(0xFF49454F))
                               .border(1.dp, Color(0xFF938F99), CircleShape)
                               .testTag("upgrades_shop_button"),
                           contentAlignment = Alignment.Center
                       ) {
                           Text("🛒", fontSize = 24.sp)
                       }
                       Spacer(modifier = Modifier.height(6.dp))
                       Text(
                           text = "MARKET",
                           fontSize = 10.sp,
                           fontWeight = FontWeight.Bold,
                           color = Color(0xFFCAC4D0)
                       )
                   }
                   
                   // Feats action
                   Column(
                       horizontalAlignment = Alignment.CenterHorizontally,
                       modifier = Modifier.clickable { onHighScoresClick() }
                   ) {
                       Box(
                           modifier = Modifier
                               .size(56.dp)
                               .clip(CircleShape)
                               .background(Color(0xFF49454F))
                               .border(1.dp, Color(0xFF938F99), CircleShape)
                               .testTag("leaderboards_button"),
                           contentAlignment = Alignment.Center
                       ) {
                           Text("🏆", fontSize = 24.sp)
                       }
                       Spacer(modifier = Modifier.height(6.dp))
                       Text(
                           text = "FEATS",
                           fontSize = 10.sp,
                           fontWeight = FontWeight.Bold,
                           color = Color(0xFFCAC4D0)
                       )
                   }
                   
                   // Character/Runner profile action
                   var showRunnerDialog by remember { mutableStateOf(false) }
                   Column(
                       horizontalAlignment = Alignment.CenterHorizontally,
                       modifier = Modifier.clickable { showRunnerDialog = true }
                   ) {
                       Box(
                           modifier = Modifier
                               .size(56.dp)
                               .clip(CircleShape)
                               .background(Color(0xFF49454F))
                               .border(1.dp, Color(0xFF938F99), CircleShape)
                               .testTag("profile_button"),
                           contentAlignment = Alignment.Center
                       ) {
                           Text("👤", fontSize = 24.sp)
                       }
                       Spacer(modifier = Modifier.height(6.dp))
                       Text(
                           text = "RUNNER",
                           fontSize = 10.sp,
                           fontWeight = FontWeight.Bold,
                           color = Color(0xFFCAC4D0)
                       )
                   }
                   
                   if (showRunnerDialog) {
                       AlertDialog(
                           onDismissRequest = { showRunnerDialog = false },
                           title = {
                               Text(
                                   "RUNNER IDENTITY",
                                   fontWeight = FontWeight.Black,
                                   fontFamily = FontFamily.Monospace,
                                   color = Color(0xFFFFB900)
                               )
                           },
                           text = {
                               Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                   Text("Explorer Profile: Captain Guy Dangerous", fontWeight = FontWeight.Bold)
                                   Text("Equipped Perks: Speed base enhancement, Magnetic attraction, Rechargeable shield generator.")
                                   Text("Current Season Status: Bronze Medallion Bearer")
                               }
                           },
                           confirmButton = {
                               Button(
                                   onClick = { showRunnerDialog = false },
                                   colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB900))
                               ) {
                                   Text("OK", color = Color(0xFF4F3700), fontWeight = FontWeight.Bold)
                               }
                           },
                           containerColor = Color(0xFF2B2930),
                           titleContentColor = Color.White,
                           textContentColor = Color(0xFFCAC4D0)
                       )
                   }
                }
               
               // Giant "Start Run" Play Button
               Button(
                   onClick = onPlayClick,
                   colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB900)),
                   shape = RoundedCornerShape(28.dp),
                   modifier = Modifier
                       .fillMaxWidth()
                       .height(80.dp)
                       .testTag("start_expedition_button"),
                   contentPadding = PaddingValues(horizontal = 24.dp)
               ) {
                   Row(
                       modifier = Modifier.fillMaxWidth(),
                       horizontalArrangement = Arrangement.SpaceBetween,
                       verticalAlignment = Alignment.CenterVertically
                   ) {
                       Text(
                           text = "START RUN",
                           fontSize = 28.sp,
                           fontWeight = FontWeight.Black,
                           fontStyle = FontStyle.Italic,
                           color = Color(0xFF4F3700),
                           letterSpacing = (-1).sp
                       )
                       
                       // Play arrow bubble indicator on right edge
                       Box(
                           modifier = Modifier
                               .size(40.dp)
                               .clip(CircleShape)
                               .background(Color(0xFF4F3700)),
                           contentAlignment = Alignment.Center
                       ) {
                           Icon(
                               imageVector = Icons.Default.PlayArrow,
                               contentDescription = "Start arrow link",
                               tint = Color.White,
                               modifier = Modifier.size(24.dp)
                           )
                       }
                   }
               }
               
               Spacer(modifier = Modifier.height(16.dp))
               
               // Season details footer text
               Text(
                   text = "season 4: the serpent's gate".uppercase(),
                   fontSize = 11.sp,
                   fontWeight = FontWeight.Medium,
                   color = Color(0xFF938F99),
                   letterSpacing = 1.5.sp
               )
           }
       }
   }
}

@Composable
fun GamePlayScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    var frameTick by remember { mutableStateOf(0L) }

    // Collect elements
    val score by viewModel.score.collectAsStateWithLifecycle()
    val coinsCollected by viewModel.coinsCollected.collectAsStateWithLifecycle()
    val distanceRun by viewModel.distanceRun.collectAsStateWithLifecycle()
    val runnerLane by viewModel.runnerLane.collectAsStateWithLifecycle()
    val targetLane by viewModel.targetLane.collectAsStateWithLifecycle()
    val runnerAction by viewModel.runnerAction.collectAsStateWithLifecycle()
    val jumpY by viewModel.jumpY.collectAsStateWithLifecycle()
    val upcomingTurn by viewModel.upcomingTurn.collectAsStateWithLifecycle()
    val spaceShake by viewModel.vibeShake.collectAsStateWithLifecycle()

    val obstacles by viewModel.obstacles.collectAsStateWithLifecycle()
    val coins by viewModel.coins.collectAsStateWithLifecycle()
    val powerups by viewModel.powerups.collectAsStateWithLifecycle()

    val magnetTime by viewModel.magnetActiveTime.collectAsStateWithLifecycle()
    val isShieldActive by viewModel.shieldActive.collectAsStateWithLifecycle()
    val boostTime by viewModel.boostActiveTime.collectAsStateWithLifecycle()
    val demonChase by viewModel.demonChaseDistance.collectAsStateWithLifecycle()

    // 60FPS Game Loop ticker
    LaunchedEffect(viewModel.isPlaying) {
        if (viewModel.isPlaying) {
            var lastTime = System.nanoTime()
            while (viewModel.isPlaying) {
                val now = System.nanoTime()
                val delta = now - lastTime
                lastTime = now
                viewModel.update(delta)
                frameTick++
                delay(16) // ~60fps refresh limit
            }
        }
    }

    // Drag / swipe controls listener
    var dragStartX by remember { mutableStateOf(0f) }
    var dragStartY by remember { mutableStateOf(0f) }
    var dragTriggered by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        dragStartX = offset.x
                        dragStartY = offset.y
                        dragTriggered = false
                    },
                    onDrag = { change, dragAmount ->
                        if (dragTriggered) return@detectDragGestures

                        val diffX = change.position.x - dragStartX
                        val diffY = change.position.y - dragStartY
                        val threshold = 70f

                        if (Math.abs(diffX) > threshold || Math.abs(diffY) > threshold) {
                            dragTriggered = true
                            if (Math.abs(diffX) > Math.abs(diffY)) {
                                if (diffX > 0) {
                                    viewModel.swipeRight()
                                } else {
                                    viewModel.swipeLeft()
                                }
                            } else {
                                if (diffY > 0) {
                                    viewModel.swipeDown()
                                } else {
                                    viewModel.swipeUp()
                                }
                            }
                        }
                    }
                )
            }
    ) {
        // High-Quality Canvas Render block
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_field_canvas")
        ) {
            val width = size.width
            val height = size.height

            // 1. Horizon projection math configuration
            val hx = width / 2f
            val hy = height * 0.35f // Horizon sits 35% down

            // Applying camera shake values
            val shakeOffsetX = (Random.nextFloat() - 0.5f) * spaceShake * 40f
            val shakeOffsetY = (Random.nextFloat() - 0.5f) * spaceShake * 40f

            translate(left = shakeOffsetX, top = shakeOffsetY) {
                // Background Layer (Deep ancient jungle gradient)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF071F14), Color(0xFF0F1412), Color(0xFF1B2D22))
                    ),
                    size = size
                )

                // Golden Jungle Stars/Sparks (sky decor)
                for (i in 1..25) {
                    val rndX = (hx * 2.3f * sin(i.toFloat() * 1.54f)) % width
                    val rndY = (hy * sin(i.toFloat() * 2.34f)) % hy
                    drawCircle(
                        color = Color(0x99DAA520),
                        radius = 2f + (i % 3f),
                        center = Offset(Math.abs(rndX), Math.abs(rndY))
                    )
                }

                // Silhouette mountains of the temple
                val pathMountains = Path().apply {
                    moveTo(0f, hy)
                    lineTo(width * 0.2f, hy - 40f)
                    lineTo(width * 0.35f, hy - 10f)
                    lineTo(width * 0.5f, hy - 70f)
                    lineTo(width * 0.7f, hy - 20f)
                    lineTo(width * 0.85f, hy - 50f)
                    lineTo(width, hy)
                    close()
                }
                drawPath(pathMountains, color = Color(0xFF0A130F))

                // 2. Draw Lane Roads in pseudo 3D Perspective
                val numGridLines = 15
                // Moving offset for highway tiles based on current run distance
                val moveOffset = (distanceRun * 1.8f) % 40f

                // Draw solid moss-colored path base
                val pathBase = Path().apply {
                    moveTo(hx - 15f, hy)
                    lineTo(hx + 15f, hy)
                    lineTo(width * 0.95f, height)
                    lineTo(width * 0.05f, height)
                    close()
                }
                drawPath(
                    path = pathBase,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF112519), Color(0xFF2E4031))
                    )
                )

                // Draw ancient brick dividing lines (Left lane, Center lane, Right lane guides)
                for (laneLine in -1..2) {
                    // Line runs from horizon down to bottom
                    val startHorizonX = hx + (laneLine * 10f)
                    val endBottomX = hx + (laneLine * (width * 0.28f))

                    drawLine(
                        color = Color(0xFFDAA520),
                        start = Offset(startHorizonX, hy),
                        end = Offset(endBottomX, height),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), moveOffset)
                    )
                }

                // Draw glowing stone side walls/pillars at the edge of the path
                val wallPathLeft = Path().apply {
                    moveTo(0f, height)
                    lineTo(width * 0.04f, height)
                    lineTo(hx - 15f, hy)
                    lineTo(0f, hy)
                    close()
                }
                drawPath(wallPathLeft, color = Color(0xFF0B1410))

                val wallPathRight = Path().apply {
                    moveTo(width, height)
                    lineTo(width * 0.96f, height)
                    lineTo(hx + 15f, hy)
                    lineTo(width, hy)
                    close()
                }
                drawPath(wallPathRight, color = Color(0xFF0B1410))

                // 3. Draw game entities (Coins, Powerups, Obstacles) ordered by distance descending (painter's algorithm)
                // Spawn items relative distance mapping: players can see up to ~100m ahead
                // Coordinate projection helper inside Canvas
                fun projectCoordinates(lane: Float, elementDistance: Float): Offset {
                    val relativeOffset = elementDistance - distanceRun
                    val maxView = 100f
                    val z = (relativeOffset / maxView).coerceIn(0f, 1f)
                    val t = 1f - z // t -> 1 means close to screen bottom, 0 means horizon

                    // Horizon focus scale modifier
                    val projectedY = hy + (height - hy) * (t * t) // Parabolic slope curves beautifully!
                    val centerAtY = hx + (lane * (width * 0.28f)) * (t * t)
                    return Offset(centerAtY, projectedY)
                }

                fun projectHeight(elementDistance: Float, heightUnits: Float): Float {
                    val relativeOffset = elementDistance - distanceRun
                    val z = (relativeOffset / 100f).coerceIn(0f, 1f)
                    val t = 1f - z
                    return heightUnits * 110f * t // Scales larger when closer
                }

                // 3.1 Draw Coins
                coins.sortedByDescending { it.distance }.forEach { coin ->
                    if (coin.distance >= distanceRun) {
                        val pos = projectCoordinates(coin.lane.toFloat(), coin.distance)
                        val coinScale = projectHeight(coin.distance, 1.2f).coerceAtLeast(4f)
                        
                        // Rotational spinning animation over system tick
                        val isRotatedOffset = sin((frameTick * 0.15f) + coin.id)
                        val squishedWidth = coinScale * Math.abs(isRotatedOffset)

                        // Glowing radial core
                        drawCircle(
                            color = Color(0x33DAA520),
                            radius = coinScale * 1.8f,
                            center = pos
                        )
                        // Outer rim
                        drawOval(
                            color = Color(0xFFDAA520),
                            topLeft = Offset(pos.x - squishedWidth / 2f, pos.y - coinScale / 2f - coin.height * coinScale),
                            size = Size(squishedWidth, coinScale),
                            style = Stroke(width = 3f)
                        )
                        // Golden filled face
                        drawOval(
                            color = Color(0xFFFFD700),
                            topLeft = Offset(pos.x - (squishedWidth * 0.7f) / 2f, pos.y - (coinScale * 0.7f) / 2f - coin.height * coinScale),
                            size = Size(squishedWidth * 0.7f, coinScale * 0.7f)
                        )
                    }
                }

                // 3.2 Draw Power-ups
                powerups.forEach { powerup ->
                    if (powerup.distance >= distanceRun) {
                        val pos = projectCoordinates(powerup.lane.toFloat(), powerup.distance)
                        val scale = projectHeight(powerup.distance, 1.5f).coerceAtLeast(6f)

                        // Outer glowing aura
                        val auraColor = when (powerup.type) {
                            PowerupType.MAGNET -> Color(0x55FF0066)
                            PowerupType.SHIELD -> Color(0x5533FFFF)
                            PowerupType.BOOST -> Color(0x55FFD700)
                        }
                        drawCircle(color = auraColor, radius = scale * 2f, center = pos)

                        // Draw detailed icon symbol inside Canvas
                        val mainColor = when (powerup.type) {
                            PowerupType.MAGNET -> Color(0xFFFF0055)
                            PowerupType.SHIELD -> Color(0xFF00FFFF)
                            PowerupType.BOOST -> Color(0xFFFFCC00)
                        }
                        
                        // Dynamic floating animation
                        val floatingY = sin(frameTick * 0.12f) * 6f

                        drawCircle(
                            color = mainColor,
                            radius = scale,
                            center = Offset(pos.x, pos.y - scale + floatingY)
                        )

                        // Symbol indicator representing power-up (inner detail)
                        drawCircle(
                            color = Color.Black,
                            radius = scale * 0.5f,
                            center = Offset(pos.x, pos.y - scale + floatingY)
                        )
                    }
                }

                // 3.3 Draw Obstacles
                obstacles.sortedByDescending { it.distance }.forEach { obs ->
                    if (obs.distance >= distanceRun) {
                        val pos = projectCoordinates(obs.lane.toFloat(), obs.distance)
                        val wScale = projectHeight(obs.distance, 2.5f).coerceAtLeast(10f)
                        val hScale = projectHeight(obs.distance, 1.8f).coerceAtLeast(8f)

                        when (obs.type) {
                            ObstacleType.LOW_OBSTACLE -> {
                                // 1. Fallen moss temple block
                                drawRect(
                                    color = Color(0xFF1E3725),
                                    topLeft = Offset(pos.x - wScale * 1.8f / 2f, pos.y - hScale * 0.4f),
                                    size = Size(wScale * 1.8f, hScale * 0.6f)
                                )
                                // Ancient warning runes etched in stone
                                drawLine(
                                    color = Color(0xFFFF3333),
                                    start = Offset(pos.x - wScale * 0.5f, pos.y - hScale * 0.1f),
                                    end = Offset(pos.x + wScale * 0.5f, pos.y - hScale * 0.1f),
                                    strokeWidth = 3f
                                )
                            }
                            ObstacleType.HIGH_OBSTACLE -> {
                                // 2. Stone arch / Spike branches
                                // Arch pillar left
                                drawRect(
                                    color = Color(0xFF0D1812),
                                    topLeft = Offset(pos.x - wScale * 1.5f, pos.y - hScale * 2f),
                                    size = Size(wScale * 0.3f, hScale * 2f)
                                )
                                // Arch pillar right
                                drawRect(
                                    color = Color(0xFF0D1812),
                                    topLeft = Offset(pos.x + wScale * 1.2f, pos.y - hScale * 2f),
                                    size = Size(wScale * 0.3f, hScale * 2f)
                                )
                                // Top lintel beam
                                drawRect(
                                    color = Color(0xFF132219),
                                    topLeft = Offset(pos.x - wScale * 1.5f, pos.y - hScale * 2.3f),
                                    size = Size(wScale * 3f, hScale * 0.4f)
                                )
                                // Hanging stalactite dangerous spikes
                                val spikePath = Path().apply {
                                    moveTo(pos.x - wScale * 0.8f, pos.y - hScale * 1.9f)
                                    lineTo(pos.x - wScale * 0.6f, pos.y - hScale * 1.2f)
                                    lineTo(pos.x - wScale * 0.4f, pos.y - hScale * 1.9f)

                                    moveTo(pos.x - wScale * 0.2f, pos.y - hScale * 1.9f)
                                    lineTo(pos.x, pos.y - hScale * 1.1f)
                                    lineTo(pos.x + wScale * 0.2f, pos.y - hScale * 1.9f)

                                    moveTo(pos.x + wScale * 0.4f, pos.y - hScale * 1.9f)
                                    lineTo(pos.x + wScale * 0.6f, pos.y - hScale * 1.2f)
                                    lineTo(pos.x + wScale * 0.8f, pos.y - hScale * 1.9f)
                                }
                                drawPath(spikePath, color = Color(0xFFFF5050))
                            }
                            ObstacleType.BOULDER_LEFT, ObstacleType.BOULDER_RIGHT, ObstacleType.WALL_CENTER -> {
                                // 3. Gigantic stone boulder or masonry block
                                val radius = wScale * 1.2f
                                drawCircle(
                                    color = Color(0xFF0C1310),
                                    radius = radius,
                                    center = Offset(pos.x, pos.y - radius * 0.8f)
                                )
                                // Cracked textures inside block
                                drawLine(
                                    color = Color(0xFF2E3E34),
                                    start = Offset(pos.x - radius * 0.4f, pos.y - radius * 0.6f),
                                    end = Offset(pos.x + radius * 0.3f, pos.y - radius * 0.2f),
                                    strokeWidth = 3f
                                )
                                // Glowing warning rune pattern
                                drawCircle(
                                    color = Color(0xFFFF3333),
                                    radius = radius * 0.2f,
                                    center = Offset(pos.x, pos.y - radius * 0.8f),
                                    style = Stroke(width = 2.5f)
                                )
                            }
                        }
                    }
                }

                // 4. Draw Active Player Character near the bottom (at fixed depth projection mapping)
                val pPos = projectCoordinates(targetLane.toFloat(), distanceRun + 3f)
                val characterScale = 36f

                // Visual translate for jumping action
                val runningHeightOffset = jumpY * 130f // Jump scaling height translation

                translate(left = 0f, top = -runningHeightOffset) {
                    // 4.1 Draw active powerup protective shields
                    if (isShieldActive) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2200FFFF), Color(0xBB00FFFF)),
                                center = Offset(pPos.x, pPos.y - characterScale * 0.9f)
                            ),
                            radius = characterScale * 2.2f,
                            center = Offset(pPos.x, pPos.y - characterScale * 0.9f)
                        )
                    }

                    if (boostTime > 0f) {
                        // Boost aura flames
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFFBB00), Color(0x11FF0055)),
                                center = Offset(pPos.x, pPos.y - characterScale * 0.9f)
                            ),
                            radius = characterScale * 2.9f,
                            center = Offset(pPos.x, pPos.y - characterScale * 0.9f)
                        )
                    }

                    // Shadow relative to player jump state
                    val shadowAlpha = (1f - (jumpY / 1.5f)).coerceIn(0.1f, 0.6f)
                    val shadowWidth = characterScale * 2f * (1f - (jumpY / 3f))
                    drawOval(
                        color = Color(0, 0, 0, (shadowAlpha * 255).toInt()),
                        topLeft = Offset(pPos.x - shadowWidth / 2f, pPos.y + runningHeightOffset - 5f),
                        size = Size(shadowWidth, 12f)
                    )

                    // 4.2 Draw main runner sprite body
                    if (runnerAction == RunnerAction.SLIDING) {
                        // Sliding pose (Squished long block)
                        drawRoundRect(
                            color = Color(0xFF00FF88),
                            topLeft = Offset(pPos.x - characterScale, pPos.y - characterScale * 0.4f),
                            size = Size(characterScale * 2f, characterScale * 0.5f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        // Adventurer explorer fedora hat
                        drawRect(
                            color = Color(0xFFDAA520),
                            topLeft = Offset(pPos.x - characterScale * 0.6f, pPos.y - characterScale * 0.65f),
                            size = Size(characterScale * 1.2f, characterScale * 0.25f)
                        )
                    } else if (runnerAction == RunnerAction.CRASHED) {
                        // Dead fallen pose
                        drawRoundRect(
                            color = Color(0xFFFF3333),
                            topLeft = Offset(pPos.x - characterScale * 1.2f, pPos.y - characterScale * 0.2f),
                            size = Size(characterScale * 2.4f, characterScale * 0.3f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                    } else {
                        // Running Active Pose (Ddrawn head, chest, active running legs)
                        val swingLeg = sin(frameTick * 0.35f) * characterScale * 0.6f

                        // Head
                        drawCircle(
                            color = Color(0xFF00FF88),
                            radius = characterScale * 0.3f,
                            center = Offset(pPos.x, pPos.y - characterScale * 1.4f)
                        )
                        // Fedora rim hats
                        drawRoundRect(
                            color = Color(0xFFDAA520),
                            topLeft = Offset(pPos.x - characterScale * 0.5f, pPos.y - characterScale * 1.75f),
                            size = Size(characterScale * 1f, characterScale * 0.15f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        drawRect(
                            color = Color(0xFFB8860B),
                            topLeft = Offset(pPos.x - characterScale * 0.3f, pPos.y - characterScale * 2.05f),
                            size = Size(characterScale * 0.6f, characterScale * 0.3f)
                        )

                        // Torso Jacket (Explorer Green jacket)
                        drawRoundRect(
                            color = Color(0xFF2E7D32),
                            topLeft = Offset(pPos.x - characterScale * 0.4f, pPos.y - characterScale * 1.15f),
                            size = Size(characterScale * 0.8f, characterScale * 0.7f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )

                        // Active swinging running limbs
                        // Leg 1
                        drawLine(
                            color = Color(0xFFDAA520),
                            start = Offset(pPos.x - 5f, pPos.y - characterScale * 0.45f),
                            end = Offset(pPos.x + swingLeg, pPos.y),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        // Leg 2
                        drawLine(
                            color = Color(0xFFDAA520),
                            start = Offset(pPos.x + 5f, pPos.y - characterScale * 0.45f),
                            end = Offset(pPos.x - swingLeg, pPos.y),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )

                        // Active arms swinging
                        drawLine(
                            color = Color(0xFF00FF88),
                            start = Offset(pPos.x - characterScale * 0.4f, pPos.y - characterScale * 1.0f),
                            end = Offset(pPos.x - characterScale * 0.7f - swingLeg * 0.3f, pPos.y - characterScale * 0.5f),
                            strokeWidth = 5f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFF00FF88),
                            start = Offset(pPos.x + characterScale * 0.4f, pPos.y - characterScale * 1.0f),
                            end = Offset(pPos.x + characterScale * 0.7f + swingLeg * 0.3f, pPos.y - characterScale * 0.5f),
                            strokeWidth = 5f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // 5. Drawing Demon Monkey Chasing beast (scary shadow at screen bottom behind player)
                if (demonChase < 25f) {
                    // Progressively scaling shadow climbing up behind current player
                    val shadowDistPercent = (25f - demonChase) / 25f // 0 to 1
                    val dAlpha = (0.05f + shadowDistPercent * 0.65f).coerceIn(0f, 0.75f)
                    
                    val dPos = projectCoordinates(targetLane.toFloat(), distanceRun - 6f + (shadowDistPercent * 4f))

                    // Huge gorilla-like shadow claws
                    drawCircle(
                        color = Color(0, 0, 0, (dAlpha * 255).toInt()),
                        radius = characterScale * 3.5f * shadowDistPercent,
                        center = dPos
                    )
                    
                    // Glowing scarlet demon beast eyes
                    if (demonChase < 16f) {
                        drawCircle(
                            color = Color(0xFFFF0000),
                            radius = 4f + 3f * shadowDistPercent,
                            center = Offset(dPos.x - 14f * shadowDistPercent, dPos.y - characterScale * shadowDistPercent)
                        )
                        drawCircle(
                            color = Color(0xFFFF0000),
                            radius = 4f + 3f * shadowDistPercent,
                            center = Offset(dPos.x + 14f * shadowDistPercent, dPos.y - characterScale * shadowDistPercent)
                        )
                    }
                }
            }
        }

        // Action HUD overlays
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Stats indicators and indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Score metric
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x99000000)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.border(1.dp, Color(0xFF2E7D32), RoundedCornerShape(8.dp))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("SCORE", fontSize = 10.sp, color = Color(0xFFA2B591), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = String.format("%06d", score),
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.testTag("score_hud")
                        )
                    }
                }

                // Coin collection and distance indicators
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0x99000000)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Star, contentDescription = "Coin icon", tint = Color(0xFFDAA520), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = coinsCollected.toString(),
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("coins_collected_hud")
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0x99000000)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Distance icon", tint = Color(0xFF00FF88), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${distanceRun.toInt()}m",
                                fontSize = 14.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Warning Banner for oncoming Sharp Turn! (Super exciting visual hint)
            if (upcomingTurn != "NONE") {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFCC3300))
                        .border(2.dp, Color(0xFFFFCC00), RoundedCornerShape(12.dp))
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .animateContentSize()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (upcomingTurn == "LEFT") Icons.Default.ArrowBack else Icons.Default.ArrowForward,
                            contentDescription = "Turn signal icon",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SWIPE $upcomingTurn NOW!",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "SHARP BEND IN ROAD AHEAD!",
                                fontSize = 10.sp,
                                color = Color(0xFFFFCCCC)
                            )
                        }
                    }
                }
            }

            // Bottom indicators (active power-ups bar)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Shield status active label
                if (isShieldActive) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x7700FFFF))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Shield bar icon", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SHIELD DEPLOYED : (PROTECTED)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // Magnet countdown running slider
                if (magnetTime > 0f) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("COIN MAGNET ACTIVE", fontSize = 11.sp, color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                            Text("${String.format("%.1f", magnetTime)}s", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { (magnetTime / 15f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = Color(0xFFFF5252),
                            trackColor = Color(0x33FFFFFF)
                        )
                    }
                }

                // Boost velocity bar slider
                if (boostTime > 0f) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("SUPER BOOST VELOCITY ACTIVE", fontSize = 11.sp, color = Color(0xFFFFD300), fontWeight = FontWeight.Bold)
                            Text("${String.format("%.1f", boostTime)}s", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { (boostTime / 12f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = Color(0xFFFFD300),
                            trackColor = Color(0x33FFFFFF)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameOverScreen(
    score: Int,
    coins: Int,
    distance: Int,
    onRestartClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1B1F))
            .drawBehind {
                // Ambient red-tint danger glow at top
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF3333).copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * 0.5f, 100f),
                        radius = size.width * 0.7f
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * 0.5f, 100f)
                )
                // Dot Grid pattern
                val dotColor = Color(0xFF332D25).copy(alpha = 0.45f)
                val dotRadius = 2f
                val spacing = 24.dp.toPx()
                val rows = (size.height / spacing).toInt() + 1
                val cols = (size.width / spacing).toInt() + 1
                for (r in 0..rows) {
                    for (c in 0..cols) {
                       drawCircle(
                           color = dotColor,
                           radius = dotRadius,
                           center = Offset(c * spacing, r * spacing)
                       )
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, Color(0xFFFF5252)), // Highlight Danger color
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Crashed warning icon",
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(64.dp)
                    )

                    Text(
                        text = "EXPEDITION CRASHED",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        color = Color.White,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "The ancient demon monkeys caught up with your explorer!",
                        fontSize = 13.sp,
                        color = Color(0xFFCAC4D0),
                        textAlign = TextAlign.Center
                    )

                    HorizontalDivider(color = Color(0xFF49454F))

                    // Score metrics display styled like Menu stats cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Score card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFF49454F)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "FINAL SCORE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFCAC4D0),
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%,d", score),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFFFB900)
                                )
                            }
                        }

                        // Coins card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFF49454F)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "COINS SECURED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFCAC4D0),
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = String.format(Locale.US, "%,d", coins),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF49454F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Distance Icon",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Distance Cleared: ${distance}m",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons Row styled beautifully
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = onMenuClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF49454F)),
                    border = BorderStroke(1.dp, Color(0xFF938F99)),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("game_over_menu_button"),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Default.Home, contentDescription = "Menu icon", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("MAIN MENU", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                }

                Button(
                    onClick = onRestartClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB900)),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(56.dp)
                        .testTag("game_over_restart_button"),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Restart icon", tint = Color(0xFF4F3700))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RUN AGAIN",
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        color = Color(0xFF4F3700),
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ShopScreen(
    progress: GameProgressEntity,
    viewModel: GameViewModel,
    onBackClick: () -> Unit
) {
    val purchaseStatus by viewModel.purchaseStatus.collectAsStateWithLifecycle()

    // Automatic clean notification banner timeout
    LaunchedEffect(purchaseStatus) {
        if (purchaseStatus != null) {
            delay(1800)
            viewModel.clearPurchaseStatus()
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2B2930)) // Premium dark slate header
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .background(Color(0x1BFFFFFF), CircleShape)
                            .testTag("shop_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back button", tint = Color.White)
                    }

                    Text(
                        text = "ANCIENT UPGRADE SHOP",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFFB900)
                    )

                    Spacer(modifier = Modifier.width(48.dp)) // Equalizer spacer
                }
            }
        },
        containerColor = Color(0xFF1C1B1F) // Theme matched
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Top Wallet status
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFF49454F)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TREASURE VAULT", fontSize = 11.sp, color = Color(0xFFCAC4D0), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("${progress.totalCoins} COINS", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        }
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Large coin icon",
                            tint = Color(0xFFFFB900),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                // Upgrades Items List
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Item 1: Coin Magnet
                    UpgradeItemRow(
                        title = "Coin Magnet Duration",
                        description = "Suck ancient gold coins magnetically from secondary lanes.",
                        currentLevel = progress.magnetLevel,
                        cost = viewModel.getUpgradeCost(progress.magnetLevel),
                        icon = Icons.Default.PlayArrow,
                        iconTint = Color(0xFFFF4081),
                        onUpgradeClick = { viewModel.purchaseMagnet() }
                    )

                    // Item 2: Shield Protector Charges
                    UpgradeItemRow(
                        title = "Mystic Shield Recharge",
                        description = "Deploy magic shields that handle crashing elements safely.",
                        currentLevel = progress.shieldLevel,
                        cost = viewModel.getUpgradeCost(progress.shieldLevel),
                        icon = Icons.Default.Check,
                        iconTint = Color(0xFF00E5FF),
                        onUpgradeClick = { viewModel.purchaseShield() }
                    )

                    // Item 3: Super Speed Base Runs
                    UpgradeItemRow(
                        title = "Explorer Super Velocity",
                        description = "Runs at higher base speed and triggers booster score multipliers.",
                        currentLevel = progress.speedLevel,
                        cost = viewModel.getUpgradeCost(progress.speedLevel),
                        icon = Icons.Default.PlayArrow,
                        iconTint = Color(0xFF00FF88),
                        onUpgradeClick = { viewModel.purchaseSpeed() }
                    )
                }
            }

            // Animated Overlay Purchase Status Alert
            AnimatedVisibility(
                visible = purchaseStatus != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { 80 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { 80 }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            ) {
                val bannerColor = if (purchaseStatus?.contains("upgrade") == true) Color(0xFF2E7D32) else Color(0xFFC62828)
                Card(
                    colors = CardDefaults.cardColors(containerColor = bannerColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = purchaseStatus ?: "",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun UpgradeItemRow(
    title: String,
    description: String,
    currentLevel: Int,
    cost: Int,
    icon: ImageVector,
    iconTint: Color,
    onUpgradeClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
        border = BorderStroke(1.dp, Color(0xFF49454F)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x11FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = "Upgrade icon", tint = iconTint, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lvl $currentLevel/5",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFFB900),
                        modifier = Modifier
                            .background(Color(0x22FFB900), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = description,
                    fontSize = 11.sp,
                    color = Color(0xFFCAC4D0),
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )

                // Level Dots progress indicator
                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 1..5) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (i <= currentLevel) Color(0xFFFFB900) else Color(0xFF49454F))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Purchase Button
            if (cost != -1) {
                Button(
                    onClick = onUpgradeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB900)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("upgrade_btn_${title.replace(" ", "_")}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("BUY", fontSize = 10.sp, color = Color(0xFF4F3700), fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF4F3700), modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(cost.toString(), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF4F3700))
                        }
                    }
                }
            } else {
                Text(
                    text = "MAXED",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
fun HighScoresScreen(
    highScores: List<HighScoreEntity>,
    onBackClick: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2B2930)) // Premium dark slate header
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .background(Color(0x1BFFFFFF), CircleShape)
                            .testTag("scores_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back button", tint = Color.White)
                    }

                    Text(
                        text = "LEADERBOARD TOME",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFFB900)
                    )

                    Spacer(modifier = Modifier.width(48.dp))
                }
            }
        },
        containerColor = Color(0xFF1C1B1F) // Theme matched
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B2930)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF49454F)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 16.dp)
            ) {
                if (highScores.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Info, contentDescription = "Empty icon", tint = Color(0xFF938F99), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No Runs log found in current history.", color = Color(0xFFCAC4D0), fontSize = 14.sp)
                            Text("Start a new run to claim your space!", color = Color(0xFF938F99), fontSize = 11.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(highScores.take(10)) { scoreItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF1C1B1F), RoundedCornerShape(12.dp))
                                    .border(BorderStroke(1.dp, Color(0xFF49454F)), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Runner tag icon",
                                        tint = Color(0xFFFFB900)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = scoreItem.playerName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(
                                            text = "Distance: ${scoreItem.distance}m  •  Coins: ${scoreItem.coins}",
                                            fontSize = 11.sp,
                                            color = Color(0xFFCAC4D0)
                                        )
                                    }
                                }

                                Text(
                                    text = String.format(Locale.US, "%,d", scoreItem.score),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFFB900),
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
