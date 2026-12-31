package com.example.ui.backgrounds

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Hardware-accelerated offline procedural renderer for all 16 distinct caller ID themes.
 * Automatically pauses animation when [animate] is false or lifecycle is not RESUMED.
 */
@Composable
fun CallerBackgroundCanvas(
    backgroundId: String,
    animate: Boolean,
    modifier: Modifier = Modifier,
    isThumbnail: Boolean = false,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()
    val shouldAnimate = animate && !isThumbnail && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    val phase = if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "bg_$backgroundId")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "phase_$backgroundId",
        )
        value
    } else {
        1.15f
    }

    val particles = remember(backgroundId) {
        val rng = Random(backgroundId.hashCode())
        List(36) {
            ParticleSeed(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                r = 0.4f + rng.nextFloat() * 1.4f,
                speed = 0.5f + rng.nextFloat() * 1.5f,
                offset = rng.nextFloat() * (2f * PI).toFloat(),
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        when (backgroundId) {
            "aurora_borealis" -> drawAuroraBorealis(phase)
            "deep_galaxy" -> drawDeepGalaxy(phase, particles)
            "blue_ocean" -> drawBlueOcean(phase)
            "purple_dream" -> drawPurpleDream(phase)
            "dark_luxury" -> drawDarkLuxury(phase, particles)
            "neon_cyberpunk" -> drawNeonCyberpunk(phase)
            "abstract_blue_waves" -> drawAbstractBlueWaves(phase)
            "soft_pink_motion" -> drawSoftPinkMotion(phase)
            "forest_nature" -> drawForestNature(phase, particles)
            "golden_sunset" -> drawGoldenSunset(phase, particles)
            "crystal_glass" -> drawCrystalGlass(phase)
            "cosmic_particles" -> drawCosmicParticles(phase, particles)
            "midnight_stars" -> drawMidnightStars(phase, particles)
            "liquid_gradient" -> drawLiquidGradient(phase)
            "elegant_minimal" -> drawElegantMinimal(phase)
            "northern_lights" -> drawNorthernLights(phase, particles)
            else -> drawAuroraBorealis(phase)
        }
    }
}

private data class ParticleSeed(
    val x: Float,
    val y: Float,
    val r: Float,
    val speed: Float,
    val offset: Float,
)

private fun DrawScope.drawAuroraBorealis(t: Float) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF030B14), Color(0xFF062536), Color(0xFF04101C)),
        ),
    )
    val bands = listOf(
        Triple(0.28f, Color(0x8810B981), 1.0f),
        Triple(0.45f, Color(0x8806B6D4), -1.2f),
        Triple(0.62f, Color(0x6638BDF8), 0.8f),
    )
    bands.forEachIndexed { idx, (yFrac, color, freq) ->
        val path = Path()
        val steps = 20
        for (i in 0..steps) {
            val xf = i.toFloat() / steps
            val x = xf * size.width
            val y = size.height * yFrac +
                sin(xf * 5f + t * freq + idx) * size.height * 0.08f +
                cos(xf * 2.5f - t) * size.height * 0.04f
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = color.copy(alpha = 0.25f),
            style = Stroke(width = size.minDimension * 0.24f, cap = StrokeCap.Round),
        )
        drawPath(
            path = path,
            color = color.copy(alpha = 0.55f),
            style = Stroke(width = size.minDimension * 0.08f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawDeepGalaxy(t: Float, stars: List<ParticleSeed>) {
    drawRect(
        Brush.radialGradient(
            colors = listOf(Color(0xFF2E1065), Color(0xFF0F1035), Color(0xFF03030A)),
            center = Offset(size.width * 0.5f, size.height * 0.42f),
            radius = size.maxDimension * 0.8f,
        ),
    )
    rotate(degrees = t * 18f, pivot = Offset(size.width * 0.5f, size.height * 0.42f)) {
        for (arm in 0..2) {
            val armOffset = arm * (2f * PI / 3f).toFloat()
            val path = Path()
            for (i in 0..28) {
                val p = i / 28f
                val angle = p * 3.8f + armOffset
                val rad = p * size.minDimension * 0.52f
                val x = size.width * 0.5f + cos(angle) * rad
                val y = size.height * 0.42f + sin(angle) * rad * 0.65f
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = when (arm) {
                    0 -> Color(0x55818CF8)
                    1 -> Color(0x55C084FC)
                    else -> Color(0x4438BDF8)
                },
                style = Stroke(width = size.minDimension * 0.07f, cap = StrokeCap.Round),
            )
        }
    }
    drawCircle(
        Brush.radialGradient(
            listOf(Color(0xAAFFFFFF), Color(0x66A855F7), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.42f),
            radius = size.minDimension * 0.24f,
        ),
        radius = size.minDimension * 0.24f,
        center = Offset(size.width * 0.5f, size.height * 0.42f),
    )
    stars.forEach { s ->
        val twinkle = 0.35f + 0.65f * ((sin(t * s.speed * 2f + s.offset) + 1f) / 2f)
        drawCircle(
            color = Color.White.copy(alpha = twinkle * 0.85f),
            radius = s.r * size.minDimension * 0.0045f,
            center = Offset(s.x * size.width, s.y * size.height),
        )
    }
}

private fun DrawScope.drawBlueOcean(t: Float) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF021629), Color(0xFF04446B), Color(0xFF011B33)),
        ),
    )
    val layers = listOf(
        Triple(0.32f, Color(0x447DD3FC), 1.0f),
        Triple(0.48f, Color(0x550EA5E9), -1.3f),
        Triple(0.64f, Color(0x660284C7), 0.9f),
        Triple(0.80f, Color(0x880369A1), -1.1f),
    )
    layers.forEachIndexed { idx, (level, color, speed) ->
        val path = Path().apply {
            moveTo(0f, size.height)
            val steps = 18
            for (i in 0..steps) {
                val xf = i.toFloat() / steps
                val y = size.height * level +
                    sin(xf * 4.5f + t * speed + idx * 1.1f) * size.height * 0.045f
                lineTo(xf * size.width, y)
            }
            lineTo(size.width, size.height)
            close()
        }
        drawPath(path, color = color)
    }
    val glowX = size.width * (0.5f + 0.25f * sin(t * 0.7f))
    drawCircle(
        Brush.radialGradient(
            listOf(Color(0x44BAE6FD), Color.Transparent),
            center = Offset(glowX, size.height * 0.18f),
            radius = size.minDimension * 0.55f,
        ),
        radius = size.minDimension * 0.55f,
        center = Offset(glowX, size.height * 0.18f),
    )
}

private fun DrawScope.drawPurpleDream(t: Float) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF140726), Color(0xFF2E1065), Color(0xFF120624)),
        ),
    )
    val orbs = listOf(
        Triple(0.25f, 0.28f, Color(0x88A855F7)),
        Triple(0.76f, 0.38f, Color(0x88E879F9)),
        Triple(0.38f, 0.72f, Color(0x776366F1)),
        Triple(0.72f, 0.78f, Color(0x66C084FC)),
    )
    orbs.forEachIndexed { idx, (bx, by, col) ->
        val cx = size.width * (bx + 0.12f * sin(t + idx * 1.6f))
        val cy = size.height * (by + 0.08f * cos(t * 0.8f + idx * 2.1f))
        val rad = size.minDimension * (0.42f + 0.06f * sin(t + idx))
        drawCircle(
            Brush.radialGradient(listOf(col, Color.Transparent), Offset(cx, cy), rad),
            radius = rad,
            center = Offset(cx, cy),
        )
    }
}

private fun DrawScope.drawDarkLuxury(t: Float, dust: List<ParticleSeed>) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF070709), Color(0xFF17130C), Color(0xFF050506)),
        ),
    )
    val sweepX = size.width * (0.15f + 0.7f * ((sin(t * 0.6f) + 1f) / 2f))
    drawLine(
        brush = Brush.linearGradient(
            listOf(Color.Transparent, Color(0x55FACC15), Color(0x88FDE047), Color.Transparent),
            start = Offset(sweepX - size.width * 0.45f, 0f),
            end = Offset(sweepX + size.width * 0.35f, size.height),
        ),
        start = Offset(sweepX - size.width * 0.45f, 0f),
        end = Offset(sweepX + size.width * 0.35f, size.height),
        strokeWidth = size.minDimension * 0.22f,
    )
    val ringR = size.minDimension * (0.32f + 0.04f * sin(t))
    drawCircle(
        color = Color(0x44EAB308),
        radius = ringR,
        center = Offset(size.width * 0.5f, size.height * 0.4f),
        style = Stroke(width = 3f),
    )
    dust.forEach { p ->
        val x = p.x * size.width
        val y = ((p.y - t * 0.04f * p.speed) % 1f + 1f) % 1f * size.height
        val alpha = 0.25f + 0.65f * ((sin(t * 2f + p.offset) + 1f) / 2f)
        drawCircle(
            color = Color(0xFFFDE047).copy(alpha = alpha * 0.65f),
            radius = p.r * size.minDimension * 0.005f,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawNeonCyberpunk(t: Float) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF0A0319), Color(0xFF230738), Color(0xFF061626)),
        ),
    )
    // Glowing neon sun disk
    val sunCenter = Offset(size.width * 0.5f, size.height * 0.36f)
    drawCircle(
        Brush.verticalGradient(
            listOf(Color(0xFFF43F5E), Color(0xFFDB2777), Color(0xFF7C3AED)),
            startY = sunCenter.y - size.minDimension * 0.22f,
            endY = sunCenter.y + size.minDimension * 0.22f,
        ),
        radius = size.minDimension * 0.22f,
        center = sunCenter,
    )
    val horizonY = size.height * 0.54f
    // Perspective vertical lines
    for (i in -6..6) {
        drawLine(
            color = Color(0x6606B6D4),
            start = Offset(size.width * 0.5f + i * size.width * 0.04f, horizonY),
            end = Offset(size.width * 0.5f + i * size.width * 0.26f, size.height),
            strokeWidth = 2f,
        )
    }
    // Scrolling horizontal grid lines
    val progress = (t / (2f * PI.toFloat()))
    for (i in 0..8) {
        val raw = (i / 9f + progress) % 1f
        val eased = raw * raw
        val y = horizonY + eased * (size.height - horizonY)
        drawLine(
            color = Color(0xAA06B6D4).copy(alpha = 0.2f + eased * 0.7f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.5f + eased * 2.5f,
        )
    }
}

private fun DrawScope.drawAbstractBlueWaves(t: Float) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF07132E), Color(0xFF0F2C67), Color(0xFF050E21)),
        ),
    )
    val waveColors = listOf(Color(0x662563EB), Color(0x773B82F6), Color(0x5560A5FA), Color(0x4493C5FD))
    waveColors.forEachIndexed { idx, col ->
        val path = Path()
        for (i in 0..24) {
            val xf = i / 24f
            val y = size.height * (0.22f + idx * 0.16f) +
                sin(xf * 6f + t + idx * 0.9f) * size.height * 0.07f
            if (i == 0) path.moveTo(xf * size.width, y) else path.lineTo(xf * size.width, y)
        }
        drawPath(
            path = path,
            color = col,
            style = Stroke(width = size.minDimension * 0.14f, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawSoftPinkMotion(t: Float) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF2B0D1D), Color(0xFF5A1636), Color(0xFF240B1A)),
        ),
    )
    val spheres = listOf(
        Triple(0.22f, 0.25f, Color(0x77F472B6)),
        Triple(0.78f, 0.30f, Color(0x77FDA4AF)),
        Triple(0.55f, 0.56f, Color(0x66FB7185)),
        Triple(0.28f, 0.78f, Color(0x66F9A8D4)),
        Triple(0.80f, 0.82f, Color(0x55FBCFE8)),
    )
    spheres.forEachIndexed { idx, (bx, by, col) ->
        val cx = size.width * (bx + 0.09f * cos(t + idx * 1.3f))
        val cy = size.height * (by + 0.08f * sin(t + idx * 1.9f))
        val rad = size.minDimension * (0.28f + 0.05f * sin(t * 1.2f + idx))
        drawCircle(
            Brush.radialGradient(listOf(col, Color.Transparent), Offset(cx, cy), rad),
            radius = rad,
            center = Offset(cx, cy),
        )
    }
}

private fun DrawScope.drawForestNature(t: Float, fireflies: List<ParticleSeed>) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF041C12), Color(0xFF073B27), Color(0xFF03140D)),
        ),
    )
    for (i in 0..3) {
        val sx = size.width * (0.1f + i * 0.28f + 0.04f * sin(t + i))
        drawLine(
            brush = Brush.verticalGradient(
                listOf(Color(0x3386EFAC), Color(0x1122C55E), Color.Transparent),
            ),
            start = Offset(sx, 0f),
            end = Offset(sx - size.width * 0.22f, size.height * 0.9f),
            strokeWidth = size.minDimension * 0.14f,
        )
    }
    fireflies.forEach { p ->
        val x = (p.x + 0.04f * sin(t * p.speed + p.offset)) * size.width
        val y = ((p.y - t * 0.03f * p.speed) % 1f + 1f) % 1f * size.height
        val alpha = 0.25f + 0.75f * ((sin(t * 2.5f + p.offset) + 1f) / 2f)
        drawCircle(
            color = Color(0xFFBBF7D0).copy(alpha = alpha * 0.7f),
            radius = p.r * size.minDimension * 0.008f,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawGoldenSunset(t: Float, motes: List<ParticleSeed>) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF260911), Color(0xFF7C2D12), Color(0xFFEA580C), Color(0xFF1F0A0A)),
        ),
    )
    val sunY = size.height * (0.56f + 0.025f * sin(t))
    val sunCenter = Offset(size.width * 0.5f, sunY)
    drawCircle(
        Brush.radialGradient(
            listOf(Color(0xFFFDE047), Color(0x88FB923C), Color.Transparent),
            center = sunCenter,
            radius = size.minDimension * 0.52f,
        ),
        radius = size.minDimension * 0.52f,
        center = sunCenter,
    )
    motes.take(20).forEach { m ->
        val x = m.x * size.width
        val y = m.y * size.height * 0.75f + 12f * sin(t + m.offset)
        drawCircle(
            color = Color(0xFFFEF08A).copy(alpha = 0.45f),
            radius = m.r * size.minDimension * 0.006f,
            center = Offset(x, y),
        )
    }
}

private fun DrawScope.drawCrystalGlass(t: Float) {
    drawRect(
        Brush.linearGradient(
            listOf(Color(0xFF0F172A), Color(0xFF1E3A5F), Color(0xFF0B1120)),
        ),
    )
    val cx = size.width * 0.5f
    val cy = size.height * 0.42f
    for (i in 0..4) {
        rotate(degrees = t * (8f + i * 3f) * if (i % 2 == 0) 1f else -1f, pivot = Offset(cx, cy)) {
            val s = size.minDimension * (0.20f + i * 0.11f)
            val path = Path().apply {
                moveTo(cx, cy - s)
                lineTo(cx + s * 0.85f, cy)
                lineTo(cx, cy + s)
                lineTo(cx - s * 0.85f, cy)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    listOf(Color(0x33E2E8F0), Color(0x1160A5FA), Color(0x22FFFFFF)),
                ),
            )
            drawPath(
                path = path,
                color = Color(0x55BFDBFE),
                style = Stroke(width = 2f),
            )
        }
    }
}

private fun DrawScope.drawCosmicParticles(t: Float, particles: List<ParticleSeed>) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF050412), Color(0xFF17133B), Color(0xFF05111F)),
        ),
    )
    val positions = particles.map { p ->
        val px = ((p.x + 0.05f * cos(t * 0.8f + p.offset)) % 1f + 1f) % 1f * size.width
        val py = ((p.y + 0.05f * sin(t * 0.8f + p.offset)) % 1f + 1f) % 1f * size.height
        Offset(px, py)
    }
    for (i in positions.indices) {
        for (j in i + 1 until minOf(i + 4, positions.size)) {
            val a = positions[i]
            val b = positions[j]
            val dx = a.x - b.x
            val dy = a.y - b.y
            val distSq = dx * dx + dy * dy
            val maxD = size.minDimension * 0.34f
            if (distSq < maxD * maxD) {
                val alpha = (1f - distSq / (maxD * maxD)) * 0.35f
                drawLine(Color(0xFF7DD3FC).copy(alpha = alpha), a, b, strokeWidth = 1.6f)
            }
        }
    }
    positions.forEachIndexed { idx, pos ->
        val seed = particles[idx]
        drawCircle(
            color = if (idx % 3 == 0) Color(0xFFA5F3FC) else Color(0xFFC4B5FD),
            radius = seed.r * size.minDimension * 0.008f,
            center = pos,
        )
    }
}

private fun DrawScope.drawMidnightStars(t: Float, stars: List<ParticleSeed>) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF020617), Color(0xFF0A1938), Color(0xFF02040D)),
        ),
    )
    stars.forEach { s ->
        val twinkle = 0.25f + 0.75f * ((sin(t * 3f + s.offset) + 1f) / 2f)
        drawCircle(
            color = Color(0xFFE0F2FE).copy(alpha = twinkle),
            radius = s.r * size.minDimension * 0.0055f,
            center = Offset(s.x * size.width, s.y * size.height),
        )
    }
    // Two gentle shooting stars
    for (i in 0..1) {
        val progress = ((t / (2f * PI.toFloat())) + i * 0.5f) % 1f
        val sx = size.width * (0.1f + progress * 0.9f)
        val sy = size.height * (0.12f + i * 0.25f + progress * 0.32f)
        val tailLen = size.minDimension * 0.22f
        drawLine(
            brush = Brush.linearGradient(
                listOf(Color.Transparent, Color(0xCCFFFFFF)),
                start = Offset(sx - tailLen, sy - tailLen * 0.4f),
                end = Offset(sx, sy),
            ),
            start = Offset(sx - tailLen, sy - tailLen * 0.4f),
            end = Offset(sx, sy),
            strokeWidth = 3f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawLiquidGradient(t: Float) {
    drawRect(Color(0xFF0B1020))
    val blobs = listOf(
        Triple(0.3f, 0.25f, Color(0xBB2563EB)),
        Triple(0.75f, 0.38f, Color(0xAA7C3AED)),
        Triple(0.35f, 0.72f, Color(0x9906B6D4)),
        Triple(0.7f, 0.80f, Color(0x883B82F6)),
    )
    blobs.forEachIndexed { idx, (bx, by, col) ->
        val cx = size.width * (bx + 0.18f * sin(t + idx * 1.4f))
        val cy = size.height * (by + 0.14f * cos(t * 0.9f + idx * 1.8f))
        val rad = size.minDimension * (0.58f + 0.08f * sin(t + idx))
        drawCircle(
            Brush.radialGradient(listOf(col, Color.Transparent), Offset(cx, cy), rad),
            radius = rad,
            center = Offset(cx, cy),
        )
    }
}

private fun DrawScope.drawElegantMinimal(t: Float) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF0F1218), Color(0xFF161E31), Color(0xFF0C0E12)),
        ),
    )
    val center = Offset(size.width * 0.5f, size.height * 0.38f)
    for (i in 0..3) {
        val pulse = 0.94f + 0.08f * sin(t + i * 0.9f)
        val rad = size.minDimension * (0.18f + i * 0.12f) * pulse
        drawCircle(
            color = Color(0xFF8AA7FF).copy(alpha = (0.36f - i * 0.07f).coerceAtLeast(0.05f)),
            radius = rad,
            center = center,
            style = Stroke(width = 3f),
        )
    }
}

private fun DrawScope.drawNorthernLights(t: Float, stars: List<ParticleSeed>) {
    drawRect(
        Brush.verticalGradient(
            listOf(Color(0xFF020B12), Color(0xFF05242B), Color(0xFF0B142C)),
        ),
    )
    stars.take(22).forEach { s ->
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = s.r * size.minDimension * 0.004f,
            center = Offset(s.x * size.width, s.y * size.height * 0.55f),
        )
    }
    val curtains = 14
    for (i in 0 until curtains) {
        val xf = i.toFloat() / (curtains - 1)
        val x = xf * size.width
        val topY = size.height * (0.06f + 0.08f * sin(xf * 5f + t))
        val bottomY = size.height * (0.58f + 0.14f * cos(xf * 4f - t))
        drawLine(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, Color(0x55A78BFA), Color(0x7734D399), Color.Transparent),
                startY = topY,
                endY = bottomY,
            ),
            start = Offset(x, topY),
            end = Offset(x + size.width * 0.05f * sin(t + i), bottomY),
            strokeWidth = size.width / (curtains - 2f),
        )
    }
}
