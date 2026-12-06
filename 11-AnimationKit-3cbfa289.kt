// AnimationKit.kt - reusable animation and game-effects kit for the five learning apps.
// Pure Jetpack Compose (no extra libraries). Copy into each app, change the package line.
// NOT compiled here: drop in, build, and fix any import drift.
package com.example.app.anim

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Respect the system "Remove animations" setting. Every effect below checks this. */
@Composable
fun rememberReducedMotion(): Boolean {
    val ctx = LocalContext.current
    return remember {
        android.provider.Settings.Global.getFloat(
            ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) == 0f
    }
}

/** 1. Pop-in: scale 0.6 -> 1 with a springy overshoot. Use for cards, badges, chips. */
fun Modifier.popIn(visible: Boolean = true, delayMs: Int = 0): Modifier = composed {
    val reduced = rememberReducedMotion()
    val s = remember { Animatable(if (reduced || !visible) 1f else 0.6f) }
    LaunchedEffect(visible) {
        if (visible && !reduced) {
            delay(delayMs.toLong())
            s.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 380f))
        }
    }
    this.graphicsLayer { scaleX = s.value; scaleY = s.value; alpha = ((s.value - 0.6f) / 0.4f).coerceIn(0f, 1f) }
}

/** 2. Shake on wrong answer. Change [trigger] (e.g. a counter) to fire it. */
fun Modifier.shakeOn(trigger: Int): Modifier = composed {
    val reduced = rememberReducedMotion()
    val x = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger > 0 && !reduced) {
            for (v in listOf(-14f, 12f, -9f, 6f, -3f, 0f)) x.animateTo(v, tween(45, easing = LinearEasing))
        }
    }
    this.graphicsLayer { translationX = x.value }
}

/** 3. Correct-answer bounce. Change [trigger] to fire it. */
fun Modifier.bounceOn(trigger: Int): Modifier = composed {
    val reduced = rememberReducedMotion()
    val s = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger > 0 && !reduced) {
            s.animateTo(1.12f, tween(110))
            s.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 500f))
        }
    }
    this.graphicsLayer { scaleX = s.value; scaleY = s.value }
}

/** 4. Gentle idle float for mascots (up and down 6dp, slow). */
fun Modifier.idleFloat(amplitudeDp: Float = 6f, periodMs: Int = 2400): Modifier = composed {
    val reduced = rememberReducedMotion()
    if (reduced) return@composed this
    val t = rememberInfiniteTransition(label = "float")
    val y by t.animateFloat(
        -amplitudeDp, amplitudeDp,
        infiniteRepeatable(tween(periodMs, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y"
    )
    this.graphicsLayer { translationY = y * density }
}

/** 5. Soft pulse for a "tap me" hint, a streak flame, or the daily goal ring. */
fun Modifier.pulse(minScale: Float = 0.96f, maxScale: Float = 1.06f, periodMs: Int = 900): Modifier = composed {
    val reduced = rememberReducedMotion()
    if (reduced) return@composed this
    val t = rememberInfiniteTransition(label = "pulse")
    val s by t.animateFloat(
        minScale, maxScale,
        infiniteRepeatable(tween(periodMs, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "s"
    )
    this.scale(s)
}

/** 6. Staggered list entrance. Use inside LazyColumn items: Modifier.staggerIn(index). */
fun Modifier.staggerIn(index: Int, stepMs: Int = 45, maxSteps: Int = 8): Modifier = composed {
    val reduced = rememberReducedMotion()
    val a = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reduced) { delay((index.coerceAtMost(maxSteps) * stepMs).toLong()); a.animateTo(1f, tween(260)) }
    }
    this.graphicsLayer { alpha = a.value; translationY = (1f - a.value) * 24f * density }
}

/** 7. Count-up number (XP, coins, streak). */
@Composable
fun animatedCount(target: Int, durationMs: Int = 700): Int {
    val reduced = rememberReducedMotion()
    val v by animateIntAsState(target, if (reduced) snap() else tween(durationMs, easing = FastOutSlowInEasing), label = "count")
    return v
}

/** 8. Smooth progress (0..1) for bars and rings. */
@Composable
fun animatedProgress(target: Float, durationMs: Int = 600): Float {
    val reduced = rememberReducedMotion()
    val v by animateFloatAsState(target.coerceIn(0f, 1f), if (reduced) snap() else tween(durationMs, easing = FastOutSlowInEasing), label = "p")
    return v
}

private class Particle(
    val angle: Float, val speed: Float, val size: Float, val color: Color, val spin: Float, val gravity: Float
)

/**
 * 9. Confetti burst. Put this on top of a screen (inside a Box) and flip [fire] to true.
 * Colors: pass the app's brand palette (no yellow-dominant sets).
 */
@Composable
fun ConfettiBurst(
    fire: Boolean,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    count: Int = 70,
    durationMs: Int = 1600,
    onDone: () -> Unit = {}
) {
    val reduced = rememberReducedMotion()
    val progress = remember { Animatable(0f) }
    val particles = remember(fire) {
        List(count) {
            Particle(
                angle = Random.nextFloat() * 2f * PI.toFloat(), speed = 280f + Random.nextFloat() * 520f,
                size = 6f + Random.nextFloat() * 8f, color = colors[Random.nextInt(colors.size)],
                spin = Random.nextFloat() * 8f, gravity = 900f + Random.nextFloat() * 400f
            )
        }
    }
    LaunchedEffect(fire) {
        if (fire && !reduced) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMs, easing = LinearEasing))
            onDone()
        } else if (fire) onDone()
    }
    if (fire && progress.value in 0.001f..0.999f) {
        Canvas(modifier.fillMaxSize()) {
            val t = progress.value * durationMs / 1000f
            val origin = Offset(size.width / 2f, size.height * 0.35f)
            particles.forEach { p ->
                val x = origin.x + cos(p.angle) * p.speed * t
                val y = origin.y + sin(p.angle) * p.speed * t + 0.5f * p.gravity * t * t
                val a = (1f - progress.value).coerceIn(0f, 1f)
                androidx.compose.ui.graphics.drawscope.rotate(p.spin * t * 57f, Offset(x, y)) {
                    drawRect(p.color.copy(alpha = a), Offset(x - p.size / 2, y - p.size / 3), androidx.compose.ui.geometry.Size(p.size, p.size * 0.6f))
                }
            }
        }
    }
}

/**
 * 10. Coin burst: coins (your coin PNG) fly up and out of a point and fade.
 * Pass the app's coin bitmap (e.g. ImageBitmap.imageResource(R.drawable.coin)).
 */
@Composable
fun CoinBurst(fire: Boolean, coin: ImageBitmap, modifier: Modifier = Modifier, count: Int = 12, durationMs: Int = 1100) {
    val reduced = rememberReducedMotion()
    val progress = remember { Animatable(0f) }
    val seeds = remember(fire) { List(count) { Random.nextFloat() to Random.nextFloat() } }
    LaunchedEffect(fire) {
        if (fire && !reduced) { progress.snapTo(0f); progress.animateTo(1f, tween(durationMs, easing = FastOutSlowInEasing)) }
    }
    if (fire && progress.value in 0.001f..0.999f) {
        Canvas(modifier.fillMaxSize()) {
            val p = progress.value
            seeds.forEachIndexed { i, (r1, r2) ->
                val ang = (-PI.toFloat() * 0.9f) + r1 * PI.toFloat() * 0.8f
                val dist = (160f + r2 * 280f) * p
                val x = size.width / 2f + cos(ang) * dist
                val y = size.height * 0.5f + sin(ang) * dist + 220f * p * p
                val s = (0.5f + r2 * 0.5f) * (1f - p * 0.3f)
                androidx.compose.ui.graphics.drawscope.scale(s, Offset(x, y)) {
                    drawImage(coin, Offset(x - coin.width / 2f, y - coin.height / 2f), alpha = (1f - p).coerceIn(0f, 1f))
                }
            }
        }
    }
}

/** 11. Level-up rings: 3 expanding translucent rings behind the mascot. */
@Composable
fun LevelUpRings(fire: Boolean, color: Color, modifier: Modifier = Modifier, durationMs: Int = 1400) {
    val reduced = rememberReducedMotion()
    val p = remember { Animatable(0f) }
    LaunchedEffect(fire) { if (fire && !reduced) { p.snapTo(0f); p.animateTo(1f, tween(durationMs, easing = LinearOutSlowInEasing)) } }
    if (fire && p.value in 0.001f..0.999f) {
        Canvas(modifier.fillMaxSize()) {
            for (i in 0..2) {
                val q = ((p.value - i * 0.18f) / 0.64f).coerceIn(0f, 1f)
                if (q > 0f) drawCircle(color.copy(alpha = (1f - q) * 0.45f), radius = size.minDimension * 0.15f + size.minDimension * 0.45f * q,
                    center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10f * (1f - q) + 2f))
            }
        }
    }
}

/**
 * 12. Mascot stage: shows one of the six pose images and swaps with a squash-and-stretch pop.
 * poses: map pose-name -> painter (Idle, Celebrating, Thinking, Oops, Streak, LevelUp).
 * Set [pose]; the stage crossfades, pops, and (for Idle/Thinking) floats.
 */
@Composable
fun MascotStage(pose: String, poses: Map<String, Painter>, modifier: Modifier = Modifier) {
    val reduced = rememberReducedMotion()
    val pop = remember { Animatable(1f) }
    LaunchedEffect(pose) {
        if (!reduced) { pop.snapTo(0.82f); pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 420f)) }
    }
    val floating = pose == "Idle" || pose == "Thinking"
    Box(modifier.let { if (floating) it.idleFloat() else it }) {
        Crossfade(targetState = pose, animationSpec = tween(if (reduced) 0 else 180), label = "pose") { p ->
            poses[p]?.let { Image(it, null, Modifier.fillMaxSize().graphicsLayer { scaleX = pop.value; scaleY = 2f - pop.value }) }
        }
    }
}

/** 13. Streak flame flicker for a flame icon/painter: slight scale and tilt loop. */
fun Modifier.flameFlicker(): Modifier = composed {
    val reduced = rememberReducedMotion()
    if (reduced) return@composed this
    val t = rememberInfiniteTransition(label = "flame")
    val s by t.animateFloat(0.94f, 1.08f, infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "s")
    val r by t.animateFloat(-4f, 4f, infiniteRepeatable(tween(780, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "r")
    this.graphicsLayer { scaleX = s; scaleY = s; rotationZ = r }
}

/** 14. Page transitions: use in NavHost enter/exit or Crossfade between screens. */
object AppTransitions {
    val enter = androidx.compose.animation.slideInHorizontally(tween(260)) { it / 6 } + androidx.compose.animation.fadeIn(tween(260))
    val exit = androidx.compose.animation.slideOutHorizontally(tween(200)) { -it / 8 } + androidx.compose.animation.fadeOut(tween(200))
}
