package com.webswing.app.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.webswing.app.game.District
import com.webswing.app.game.GameEngine
import com.webswing.app.game.Vec2
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameScreen(onExit: () -> Unit) {
    val engine = remember { GameEngine() }
    var frame by remember { mutableStateOf(0L) }
    var showResults by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        engine.start(District.NEON_CORE)
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last == 0L) last = now
                val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.033f)
                last = now
                engine.update(dt)
                if (!engine.isAlive) showResults = true
                frame = now
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Game canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { offset ->
                            val left = offset.x < size.width / 2
                            engine.fireWeb(left)
                            tryAwaitRelease()
                            engine.releaseWeb(left)
                        }
                    )
                }
        ) {
            // Force recomposition via frame
            val _f = frame

            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.55f

            // Sky
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(engine.district.skyTop, engine.district.skyBottom)
                )
            )

            // Buildings
            for (b in engine.buildings) {
                val screenX = cx + (b.x - engine.playerPos.x) * 0.9f
                val screenY = cy + (b.height + engine.playerPos.y) * 0.9f // simplified projection
                val bh = b.height * 0.9f
                val bw = b.width * 0.9f
                if (screenX + bw > 0 && screenX < w) {
                    drawRect(
                        color = b.color,
                        topLeft = Offset(screenX, screenY - bh),
                        size = Size(bw, bh + 400f)
                    )
                    // Windows
                    val rows = (bh / 28).toInt().coerceAtMost(18)
                    val cols = (bw / 22).toInt().coerceAtMost(6)
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            drawRect(
                                color = Color(0x44FFFF88),
                                topLeft = Offset(screenX + 8f + c * 20f, screenY - bh + 10f + r * 26f),
                                size = Size(10f, 14f)
                            )
                        }
                    }
                }
            }

            // Webs
            fun drawWeb(web: com.webswing.app.game.WebLine, handOffset: Offset) {
                if (!web.active) return
                val ax = cx + (web.anchor.x - engine.playerPos.x) * 0.9f
                val ay = cy + (web.anchor.y - engine.playerPos.y) * 0.9f
                drawLine(
                    color = engine.armConfig.webColor.copy(alpha = 0.9f),
                    start = handOffset,
                    end = Offset(ax, ay),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
                // Anchor glow
                drawCircle(
                    color = engine.armConfig.webColor.copy(alpha = 0.5f),
                    radius = 8f,
                    center = Offset(ax, ay)
                )
            }

            val leftHand = Offset(cx - 70f, cy + 160f)
            val rightHand = Offset(cx + 70f, cy + 160f)

            drawWeb(engine.leftWeb, leftHand)
            drawWeb(engine.rightWeb, rightHand)

            // Arms (first person)
            drawArm(
                base = Offset(cx - 40f, h + 20f),
                hand = leftHand,
                color = engine.armConfig.primaryColor,
                secondary = engine.armConfig.secondaryColor,
                isLeft = true
            )
            drawArm(
                base = Offset(cx + 40f, h + 20f),
                hand = rightHand,
                color = engine.armConfig.primaryColor,
                secondary = engine.armConfig.secondaryColor,
                isLeft = false
            )

            // Speed lines when fast
            val speed = engine.playerVel.length()
            if (speed > 400f) {
                val alpha = ((speed - 400f) / 600f).coerceIn(0f, 0.45f)
                for (i in 0..8) {
                    val y = (i * h / 8f + (frame / 2_000_000f) % 80f) % h
                    drawLine(
                        color = Color.White.copy(alpha = alpha * 0.3f),
                        start = Offset(0f, y),
                        end = Offset(w, y + 30f),
                        strokeWidth = 1.5f
                    )
                }
            }
        }

        // HUD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SCORE ${engine.flowState.score}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                if (engine.flowState.inMomentumZone) {
                    Text(
                        text = "MOMENTUM ZONE",
                        color = Color(0xFFBB86FC),
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "x${String.format("%.1f", engine.flowState.multiplier)}",
                    color = Color(0xFF00E5FF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Flow meters
            MeterBar("FLOW", engine.flowState.flow, Color(0xFF00E5FF))
            MeterBar("EDGE", engine.flowState.danger, Color(0xFFFF6B35))
            MeterBar("GRACE", engine.flowState.elegance, Color(0xFFBB86FC))

            Spacer(modifier = Modifier.weight(1f))

            // Touch hints
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "◀ LEFT WEB",
                    color = Color.White.copy(alpha = 0.35f),
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "RIGHT WEB ▶",
                    color = Color.White.copy(alpha = 0.35f),
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
        }

        // Results overlay
        if (showResults || !engine.isAlive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "RUN COMPLETE",
                        color = Color(0xFF00E5FF),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ResultLine("Score", "${engine.flowState.score}")
                    ResultLine("Distance", "${engine.flowState.distance.toInt()} m")
                    ResultLine("Top Speed", "${engine.flowState.maxSpeed.toInt()}")
                    ResultLine("Perfect Releases", "${engine.flowState.perfectReleases}")
                    ResultLine("Best Chain", "${engine.flowState.longestChain}")
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = {
                            showResults = false
                            engine.start(engine.district)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                    ) {
                        Text("SWING AGAIN", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B263B))
                    ) {
                        Text("EXIT", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun MeterBar(label: String, value: Float, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 10.sp,
            modifier = Modifier.width(48.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((value / 100f).coerceIn(0f, 1f))
                    .background(color)
            )
        }
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Text(
        text = "$label  $value",
        color = Color.White.copy(alpha = 0.85f),
        fontSize = 16.sp,
        modifier = Modifier.padding(vertical = 2.dp)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawArm(
    base: Offset,
    hand: Offset,
    color: Color,
    secondary: Color,
    isLeft: Boolean
) {
    // Upper arm
    drawLine(
        color = color,
        start = base,
        end = Offset(
            (base.x + hand.x) / 2f + if (isLeft) -20f else 20f,
            (base.y + hand.y) / 2f
        ),
        strokeWidth = 28f,
        cap = StrokeCap.Round
    )
    // Forearm
    drawLine(
        color = secondary,
        start = Offset(
            (base.x + hand.x) / 2f + if (isLeft) -20f else 20f,
            (base.y + hand.y) / 2f
        ),
        end = hand,
        strokeWidth = 22f,
        cap = StrokeCap.Round
    )
    // Hand
    drawCircle(color = color, radius = 18f, center = hand)
    // Fingers hint
    val dir = if (isLeft) -1f else 1f
    for (i in 0..3) {
        drawLine(
            color = secondary,
            start = hand,
            end = Offset(hand.x + dir * (12f + i * 3f), hand.y - 14f - i * 2f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
    }
}
