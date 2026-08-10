package com.webswing.app.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec2(var x: Float = 0f, var y: Float = 0f) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(s: Float) = Vec2(x * s, y * s)
    fun length() = sqrt(x * x + y * y)
    fun normalized(): Vec2 {
        val len = length()
        return if (len > 0.0001f) Vec2(x / len, y / len) else Vec2()
    }
    fun set(other: Vec2) {
        x = other.x
        y = other.y
    }
}

data class WebLine(
    var active: Boolean = false,
    var anchor: Vec2 = Vec2(),
    var length: Float = 0f
)

data class ArmConfig(
    var primaryColor: Color = Color(0xFFE53935),
    var secondaryColor: Color = Color(0xFFB71C1C),
    var material: ArmMaterial = ArmMaterial.SUIT,
    var webColor: Color = Color(0xFF00E5FF),
    var handStyle: HandStyle = HandStyle.GLOVED
)

enum class ArmMaterial { SUIT, METAL, CARBON, ENERGY, BIO }
enum class HandStyle { GLOVED, BARE, CLAWED, ARMORED }

enum class District(val displayName: String, val skyTop: Color, val skyBottom: Color) {
    NEON_CORE("Neon Core", Color(0xFF0A0E17), Color(0xFF1A237E)),
    OLD_TOWN("Old Town", Color(0xFF1A120B), Color(0xFF3E2723)),
    IRON_DOCKS("Iron Docks", Color(0xFF0D1117), Color(0xFF212121)),
    GLASSWATER("Glasswater", Color(0xFF0A1628), Color(0xFF01579B))
}

data class Building(
    val x: Float,
    val width: Float,
    val height: Float,
    val color: Color
)

data class FlowState(
    var flow: Float = 0f,
    var precision: Float = 0f,
    var danger: Float = 0f,
    var elegance: Float = 0f,
    var multiplier: Float = 1f,
    var inMomentumZone: Boolean = false,
    var score: Long = 0L,
    var maxSpeed: Float = 0f,
    var distance: Float = 0f,
    var perfectReleases: Int = 0,
    var nearMisses: Int = 0,
    var longestChain: Int = 0,
    var currentChain: Int = 0
)

class GameEngine {

    val playerPos = Vec2(0f, -400f)
    val playerVel = Vec2(0f, 0f)
    val leftWeb = WebLine()
    val rightWeb = WebLine()

    var armConfig = ArmConfig()
    var district = District.NEON_CORE
    var flowState = FlowState()

    var cameraY = 0f
    var isAlive = true
    var isPlaying = false

    val buildings = mutableListOf<Building>()

    private val gravity = 1800f
    private val airDrag = 0.998f
    private val webStiffness = 25f

    fun start(district: District = District.NEON_CORE) {
        this.district = district
        playerPos.set(Vec2(0f, -500f))
        playerVel.set(Vec2(120f, 0f))
        leftWeb.active = false
        rightWeb.active = false
        flowState = FlowState()
        isAlive = true
        isPlaying = true
        generateBuildings()
    }

    private fun generateBuildings() {
        buildings.clear()
        val colors = listOf(
            Color(0xFF1A237E), Color(0xFF283593), Color(0xFF0D47A1),
            Color(0xFF1565C0), Color(0xFF1B263B), Color(0xFF263238),
            Color(0xFF37474F), Color(0xFF455A64)
        )
        var x = -1800f
        while (x < 1800f) {
            val w = 80f + (Math.random() * 140).toFloat()
            val h = 200f + (Math.random() * 700).toFloat()
            buildings.add(
                Building(
                    x = x,
                    width = w,
                    height = h,
                    color = colors.random()
                )
            )
            x += w + 40f + (Math.random() * 80).toFloat()
        }
    }

    fun fireWeb(left: Boolean, screenAnchorHint: Offset? = null) {
        if (!isPlaying || !isAlive) return

        val web = if (left) leftWeb else rightWeb
        // Find nearest building rooftop / side in the forward-up direction
        val target = findBestAnchor(preferLeft = left)
        if (target != null) {
            web.active = true
            web.anchor = target
            web.length = (target - playerPos).length() * 0.92f
        }
    }

    fun releaseWeb(left: Boolean) {
        val web = if (left) leftWeb else rightWeb
        if (web.active) {
            // Perfect release detection
            val toAnchor = web.anchor - playerPos
            val speed = playerVel.length()
            val angle = atan2(playerVel.y, playerVel.x) - atan2(toAnchor.y, toAnchor.x)
            if (kotlin.math.abs(angle) < 0.45f && speed > 350f) {
                flowState.perfectReleases++
                flowState.currentChain++
                if (flowState.currentChain > flowState.longestChain) {
                    flowState.longestChain = flowState.currentChain
                }
                // Boost
                val dir = playerVel.normalized()
                playerVel.x += dir.x * 180f
                playerVel.y += dir.y * 180f
            } else {
                flowState.currentChain = 0
            }
            web.active = false
        }
    }

    private fun findBestAnchor(preferLeft: Boolean): Vec2? {
        var best: Vec2? = null
        var bestScore = -1f

        for (b in buildings) {
            // Try rooftop center and corners
            val candidates = listOf(
                Vec2(b.x + b.width * 0.5f, -b.height),
                Vec2(b.x + 10f, -b.height),
                Vec2(b.x + b.width - 10f, -b.height),
                Vec2(b.x + b.width * 0.5f, -b.height * 0.7f)
            )
            for (c in candidates) {
                val dx = c.x - playerPos.x
                val dy = c.y - playerPos.y
                val dist = sqrt(dx * dx + dy * dy)
                if (dist < 80f || dist > 900f) continue
                // Prefer upward and somewhat forward
                var score = 1000f - dist
                if (dy < 0) score += 300f
                if (preferLeft && dx < 0) score += 120f
                if (!preferLeft && dx > 0) score += 120f
                if (score > bestScore) {
                    bestScore = score
                    best = c
                }
            }
        }
        return best
    }

    fun update(dt: Float) {
        if (!isPlaying || !isAlive) return

        // Gravity
        playerVel.y += gravity * dt

        // Web constraints
        applyWeb(leftWeb, dt)
        applyWeb(rightWeb, dt)

        // Drag
        playerVel.x *= airDrag
        playerVel.y *= airDrag

        // Integrate
        playerPos.x += playerVel.x * dt
        playerPos.y += playerVel.y * dt

        // Camera follows with slight lag
        cameraY += (playerPos.y - cameraY) * 0.12f

        // Stats
        val speed = playerVel.length()
        if (speed > flowState.maxSpeed) flowState.maxSpeed = speed
        flowState.distance += speed * dt * 0.01f

        // FLOWSTATE meters
        updateFlowState(dt, speed)

        // Ground / death
        if (playerPos.y > 50f) {
            isAlive = false
            isPlaying = false
        }

        // Soft building collision (push out of rooftops)
        for (b in buildings) {
            if (playerPos.x > b.x && playerPos.x < b.x + b.width) {
                if (playerPos.y > -b.height && playerPos.y < -b.height + 40f) {
                    // Landing on roof
                    playerPos.y = -b.height
                    playerVel.y = minOf(playerVel.y, 0f)
                    flowState.currentChain = 0
                }
            }
        }
    }

    private fun applyWeb(web: WebLine, dt: Float) {
        if (!web.active) return
        val toAnchor = web.anchor - playerPos
        val dist = toAnchor.length()
        if (dist > web.length) {
            val n = toAnchor.normalized()
            val excess = dist - web.length
            // Pull player toward anchor
            playerPos.x += n.x * excess * 0.85f
            playerPos.y += n.y * excess * 0.85f
            // Remove outward velocity
            val radialVel = playerVel.x * n.x + playerVel.y * n.y
            if (radialVel > 0) {
                playerVel.x -= n.x * radialVel * 0.9f
                playerVel.y -= n.y * radialVel * 0.9f
            }
            // Slight swing force
            playerVel.x += -n.y * excess * webStiffness * dt * 0.15f
            playerVel.y += n.x * excess * webStiffness * dt * 0.15f
        }
    }

    private fun updateFlowState(dt: Float, speed: Float) {
        val fs = flowState

        // Flow increases with continuous airtime + speed
        if (speed > 200f && playerPos.y < -50f) {
            fs.flow = (fs.flow + dt * 18f).coerceAtMost(100f)
        } else {
            fs.flow = (fs.flow - dt * 12f).coerceAtLeast(0f)
        }

        // Precision from perfect releases
        fs.precision = (fs.perfectReleases * 12f).coerceAtMost(100f)

        // Danger from near misses and low altitude high speed
        if (playerPos.y > -180f && speed > 400f) {
            fs.danger = (fs.danger + dt * 25f).coerceAtMost(100f)
            fs.nearMisses++
        } else {
            fs.danger = (fs.danger - dt * 8f).coerceAtLeast(0f)
        }

        // Elegance from chain + airtime
        fs.elegance = (fs.currentChain * 15f + fs.flow * 0.3f).coerceAtMost(100f)

        // Multiplier
        fs.multiplier = 1f + (fs.flow + fs.precision + fs.danger + fs.elegance) / 200f

        // Momentum Zone
        fs.inMomentumZone = fs.flow > 70f && fs.elegance > 50f && speed > 450f

        // Score
        fs.score += (speed * dt * 0.08f * fs.multiplier).toLong()
    }

    fun dive() {
        playerVel.y += 320f
        playerVel.x *= 1.05f
    }

    fun stall() {
        playerVel.y -= 180f
        playerVel.x *= 0.92f
    }
}
