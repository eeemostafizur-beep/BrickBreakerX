package com.mostafiz.brickbreakerx.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mostafiz.brickbreakerx.audio.SfxType
import com.mostafiz.brickbreakerx.audio.SoundManager
import com.mostafiz.brickbreakerx.data.GameRepository
import com.mostafiz.brickbreakerx.data.SavedGameData
import com.mostafiz.brickbreakerx.engine.GameEngine
import com.mostafiz.brickbreakerx.engine.GameEventListener
import com.mostafiz.brickbreakerx.engine.GameRenderer
import com.mostafiz.brickbreakerx.model.GameMode
import com.mostafiz.brickbreakerx.model.GameStatus
import com.mostafiz.brickbreakerx.ui.components.ArcadeButton
import com.mostafiz.brickbreakerx.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun GamePlayScreen(
    mode: GameMode,
    startLevel: Int,
    savedData: SavedGameData,
    repository: GameRepository,
    soundManager: SoundManager,
    onExitToMenu: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val renderer = remember { GameRenderer() }
    val engine = remember {
        GameEngine(object : GameEventListener {
            override fun onWallHit() = soundManager.playSfx(SfxType.WALL)
            override fun onPaddleHit() {
                soundManager.playSfx(SfxType.PADDLE)
                soundManager.vibrate(14L)
            }
            override fun onBrickBreak(isMetal: Boolean) = soundManager.playSfx(if (isMetal) SfxType.METAL else SfxType.BRICK)
            override fun onExplosion() {
                soundManager.playSfx(SfxType.EXPLOSION)
                soundManager.vibrate(45L)
            }
            override fun onPowerUpCollect() {
                soundManager.playSfx(SfxType.POWER_UP)
                soundManager.vibrate(20L)
            }
            override fun onExtraLife() {
                soundManager.playSfx(SfxType.EXTRA_LIFE)
                soundManager.vibrate(35L)
            }
            override fun onLaserShoot() = soundManager.playSfx(SfxType.LASER)
            override fun onLevelComplete(level: Int, score: Int, stars: Int, bricks: Int, powerUps: Int) {
                soundManager.playSfx(SfxType.LEVEL_COMPLETE)
                scope.launch { repository.recordLevelComplete(mode, level, score, stars, bricks, powerUps) }
            }
            override fun onGameOver(score: Int, bricks: Int, powerUps: Int) {
                soundManager.playSfx(SfxType.GAME_OVER)
                scope.launch { repository.recordGameOver(mode, score, bricks, powerUps) }
            }
        })
    }

    LaunchedEffect(Unit) {
        engine.configure(savedData.settings.difficulty, savedData.settings.controlSensitivity, savedData.stats.highScoreFor(mode))
        engine.startLevel(startLevel, mode, resetScore = true)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) engine.pause()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(savedData.settings.tiltControlEnabled) {
        if (!savedData.settings.tiltControlEnabled) return@DisposableEffect onDispose {}
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val tiltX = -event.values[0]
                if (kotlin.math.abs(tiltX) > 0.4f) engine.movePaddleByDelta(tiltX * 9.5f)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (accel != null) sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    var frameTick by remember { mutableLongStateOf(0L) }
    var lastDt by remember { mutableFloatStateOf(0.016f) }
    var hud by remember { mutableStateOf(engine.snapshotHud()) }

    LaunchedEffect(Unit) {
        var prevNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (prevNanos != 0L) {
                    val dt = ((now - prevNanos) / 1_000_000_000f).coerceIn(0.001f, 0.033f)
                    lastDt = dt
                    engine.update(dt)
                    hud = engine.snapshotHud()
                }
                prevNanos = now
                frameTick = now
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures(onTap = { engine.launchBall() }) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        engine.movePaddleByDelta(renderer.screenDeltaToVirtualX(dragAmount))
                    }
                }
        ) {
            @Suppress("UNUSED_EXPRESSION")
            frameTick
            drawIntoCanvas { canvas ->
                renderer.render(canvas.nativeCanvas, size.width.toInt(), size.height.toInt(), engine, lastDt)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 12.dp, vertical = 10.dp),
            color = Color.White.copy(alpha = 0.92f),
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            text = if (mode == GameMode.TIME_ATTACK) s.timeLabel(hud.timeRemainingSec.toInt()) else s.levelHud(hud.levelNumber, hud.worldName),
                            fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569)
                        )
                        Text(s.scoreHud(hud.score), fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(hud.lives.coerceAtMost(5)) {
                            Icon(Icons.Default.Favorite, null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = { engine.pause() }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Pause, contentDescription = s.paused)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(progress = { hud.progress }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Color(0xFF0284C7), trackColor = Color(0xFFE2E8F0))
                if (hud.activePowerUps.isNotEmpty() || hud.shieldActive) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (hud.shieldActive) AssistChip(onClick = {}, label = { Text(s.shield, fontSize = 11.sp, fontWeight = FontWeight.Bold) })
                        hud.activePowerUps.take(3).forEach { active ->
                            AssistChip(onClick = {}, label = { Text("${active.type.code} ${active.remainingSec.toInt()}s", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
                        }
                    }
                }
            }
        }

        if (hud.status == GameStatus.READY) {
            Surface(modifier = Modifier.align(Alignment.Center), color = Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(20.dp), shadowElevation = 4.dp) {
                Text(s.tapToLaunch, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            }
        }

        if (hud.status == GameStatus.PAUSED) {
            OverlayCard(title = s.paused) {
                ArcadeButton(s.resume, { engine.resume() }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                ArcadeButton(s.restartLevel, { engine.startLevel(hud.levelNumber, mode, resetScore = false) }, Modifier.fillMaxWidth(), Color(0xFFF97316))
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(s.settings, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onExitToMenu) { Text(s.mainMenu) }
            }
        }

        if (hud.status == GameStatus.LEVEL_COMPLETE) {
            OverlayCard(title = s.levelComplete) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { idx ->
                        Icon(Icons.Default.Star, null, tint = if (idx < hud.starsEarned) Color(0xFFF59E0B) else Color(0xFFCBD5E1), modifier = Modifier.size(38.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(s.scoreHud(hud.score), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                if (hud.levelNumber < 100) {
                    ArcadeButton(s.nextLevel(hud.levelNumber + 1), { engine.startLevel(hud.levelNumber + 1, mode, resetScore = false) }, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                }
                OutlinedButton(onClick = { engine.startLevel(hud.levelNumber, mode, resetScore = false) }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(s.replay, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onExitToMenu) { Text(s.mainMenu) }
            }
        }

        if (hud.status == GameStatus.GAME_OVER) {
            OverlayCard(title = s.gameOver) {
                Text(s.finalScore(hud.score), fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text(s.highestScore(hud.highScore), fontSize = 15.sp, color = Color(0xFF475569))
                Spacer(Modifier.height(18.dp))
                ArcadeButton(s.retry, { engine.startLevel(hud.levelNumber, mode, resetScore = true) }, Modifier.fillMaxWidth(), Color(0xFFF97316))
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onExitToMenu) { Text(s.mainMenu) }
            }
        }
    }
}

@Composable
private fun OverlayCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0x880F172A)), contentAlignment = Alignment.Center) {
        Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp), shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 10.dp) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                Spacer(Modifier.height(16.dp))
                content()
            }
        }
    }
}
