package app.lawnchair.allapps

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.android.launcher3.R
import java.lang.ref.WeakReference
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Draws graceful animated pastel butterflies that glide along curved paths over the app drawer
 * and randomly perch on visible app icons.
 */
class DrawerButterflyOverlay(private val host: View) {

    private enum class State { FLYING, PERCHED, RENDEZVOUS }

    private class Butterfly(
        val spriteIndex: Int,
        val sizePx: Float,
    ) {
        var state = State.FLYING
        var x = 0f
        var y = 0f
        var angleDeg = 0f
        var wingPhase = Random.nextFloat() * (2f * PI.toFloat())

        // Cubic Bezier flight parameters
        var startX = 0f
        var startY = 0f
        var ctrl1X = 0f
        var ctrl1Y = 0f
        var ctrl2X = 0f
        var ctrl2Y = 0f
        var targetX = 0f
        var targetY = 0f
        var flightElapsed = 0f
        var flightDuration = 3.0f
        var swayAmp = 0f
        var swayFreq = 2f
        var targetPerchAngle = 0f

        // Perching parameters
        var perchElapsed = 0f
        var perchDuration = 4.5f
        var perchedView: WeakReference<View>? = null
        var perchCornerRight = true
        var initialized = false

        // Rendezvous target offset around clicked icon (normalized to icon radius)
        var rendezvousOffsetX = 0f
        var rendezvousOffsetY = 0f

        // Magical trail emission accumulator (seconds)
        var trailEmitAccum = 0f
    }

    private class Sparkle {
        var alive = false
        var x = 0f
        var y = 0f
        var vx = 0f
        var vy = 0f
        var age = 0f
        var lifetime = 0.8f
        var baseRadius = 3f
        var color = Color.WHITE
        var isStar = true
        var twinklePhase = 0f
        var rotationDeg = 0f
        var rotationSpeed = 0f
    }

    private val density = host.resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val starPath = Path()
    private val matrix = Matrix()
    private val hostLoc = IntArray(2)
    private val childLoc = IntArray(2)
    private val candidateViews = ArrayList<View>(48)
    private val sparkles = Array(MAX_SPARKLES) { Sparkle() }
    private var sparkleCursor = 0

    private var sprites: Array<Bitmap?>? = null
    private val butterflies = ArrayList<Butterfly>(5)
    private var currentAppsContainer: ViewGroup? = null
    private var iconsCollectedThisFrame = false

    private fun randomButterflySizePx(): Float = (30f + Random.nextFloat() * 24f) * density

    private fun respawnButterflies() {
        butterflies.clear()
        clearSparkles()
        val count = Random.nextInt(2, 6) // 2..5 butterflies per drawer open
        val colorIndices = (0 until SPRITE_COUNT).shuffled()
        for (i in 0 until count) {
            butterflies.add(
                Butterfly(
                    spriteIndex = colorIndices[i % colorIndices.size],
                    sizePx = randomButterflySizePx(),
                ),
            )
        }
    }

    private var lastFrameTimeMs = 0L
    private var running = false
    private var pendingLaunchRunnable: Runnable? = null
    private var rendezvousRemainingMs = 0f
    private var needsResetOnResume = false

    private val frameRunnable = Runnable {
        if (!running) return@Runnable
        if (!host.isAttachedToWindow || host.visibility != View.VISIBLE || host.alpha <= 0.05f) {
            running = false
            lastFrameTimeMs = 0L
            pendingLaunchRunnable = null
            rendezvousRemainingMs = 0f
            return@Runnable
        }
        host.invalidate()
        scheduleNextFrame()
    }

    fun onVisibilityOrAttachmentChanged(active: Boolean) {
        if (active && !running) {
            running = true
            pendingLaunchRunnable = null
            rendezvousRemainingMs = 0f
            needsResetOnResume = false
            respawnButterflies()
            lastFrameTimeMs = SystemClock.uptimeMillis()
            scheduleNextFrame()
        } else if (!active && running) {
            running = false
            lastFrameTimeMs = 0L
            pendingLaunchRunnable = null
            rendezvousRemainingMs = 0f
            host.removeCallbacks(frameRunnable)
        }
    }

    /**
     * Resets butterflies back to fresh randomized count, sizes, and normal flying/perching
     * behavior (e.g. when returning to the app drawer after closing an app).
     */
    fun reset() {
        pendingLaunchRunnable = null
        rendezvousRemainingMs = 0f
        needsResetOnResume = false
        respawnButterflies()
        if (host.isAttachedToWindow && host.visibility == View.VISIBLE && host.alpha > 0.05f) {
            running = true
            lastFrameTimeMs = SystemClock.uptimeMillis()
            scheduleNextFrame()
            host.invalidate()
        } else {
            running = false
            lastFrameTimeMs = 0L
            host.removeCallbacks(frameRunnable)
        }
    }

    fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        if (hasWindowFocus && needsResetOnResume && host.visibility == View.VISIBLE && host.alpha > 0.05f) {
            reset()
        }
    }

    /**
     * Sends all butterflies gracefully converging onto [targetView], then runs [onComplete]
     * after they arrive and briefly settle on the clicked app icon.
     */
    fun rendezvousOnView(targetView: View, onComplete: Runnable) {
        if (!host.isAttachedToWindow || host.visibility != View.VISIBLE || host.alpha <= 0.05f) {
            onComplete.run()
            return
        }
        if (butterflies.isEmpty()) {
            respawnButterflies()
        }
        if (!running) {
            running = true
            lastFrameTimeMs = SystemClock.uptimeMillis()
            scheduleNextFrame()
        }

        // Distribute landing spots gracefully around the clicked icon's corners/edges
        val offsets = arrayOf(
            0.78f to -0.72f,  // top-right rim
            -0.78f to -0.72f, // top-left rim
            0.82f to 0.45f,   // bottom-right rim
            -0.82f to 0.45f,  // bottom-left rim
            0.0f to -0.88f,   // top-center rim
        )
        val angles = floatArrayOf(-34f, 34f, -145f, 145f, 0f)

        val flightDurationSec = 0.56f
        val settleBeatSec = 0.14f

        for ((idx, b) in butterflies.withIndex()) {
            val (ox, oy) = offsets[idx % offsets.size]
            b.state = State.RENDEZVOUS
            b.initialized = true
            b.flightElapsed = 0f
            b.flightDuration = flightDurationSec + (idx % 3) * 0.03f
            b.startX = b.x
            b.startY = b.y
            b.perchedView = WeakReference(targetView)
            b.rendezvousOffsetX = ox
            b.rendezvousOffsetY = oy
            b.targetPerchAngle = angles[idx % angles.size]

            computeIconPoint(targetView, ox, oy)
            b.targetX = tempPerchX
            b.targetY = tempPerchY

            val dist = hypot((b.targetX - b.startX).toDouble(), (b.targetY - b.startY).toDouble()).toFloat()
            val arcSpread = (dist * 0.32f).coerceIn(36f * density, 140f * density)
            val side = if (idx % 2 == 0) 1f else -1f
            val mx = (b.startX + b.targetX) / 2f
            val my = (b.startY + b.targetY) / 2f
            b.ctrl1X = (b.startX + mx) / 2f + side * arcSpread * 0.55f
            b.ctrl1Y = (b.startY + my) / 2f - arcSpread * 0.45f
            b.ctrl2X = (mx + b.targetX) / 2f + side * arcSpread * 0.25f
            b.ctrl2Y = (my + b.targetY) / 2f - arcSpread * 0.25f
            b.swayAmp = 5f * density
            b.swayFreq = 1.2f
        }

        pendingLaunchRunnable = onComplete
        rendezvousRemainingMs = (flightDurationSec + 0.06f + settleBeatSec) * 1000f
        host.invalidate()
    }

    fun draw(
        canvas: Canvas,
        panelLeft: Float,
        panelTop: Float,
        panelRight: Float,
        panelBottom: Float,
        appsRecyclerView: ViewGroup?,
    ) {
        if (host.visibility != View.VISIBLE || host.alpha <= 0.05f) {
            onVisibilityOrAttachmentChanged(false)
            return
        }
        if (!running && host.isAttachedToWindow) {
            onVisibilityOrAttachmentChanged(true)
        }

        val bitmaps = ensureSprites()
        val now = SystemClock.uptimeMillis()
        val dt = if (lastFrameTimeMs == 0L) {
            0.016f
        } else {
            ((now - lastFrameTimeMs) / 1000f).coerceIn(0.001f, 0.05f)
        }
        lastFrameTimeMs = now

        val minY = panelTop + 88f * density
        val maxY = panelBottom - 40f * density
        val minX = panelLeft + 24f * density
        val maxX = panelRight - 24f * density
        if (maxX <= minX || maxY <= minY) return

        currentAppsContainer = appsRecyclerView
        iconsCollectedThisFrame = false

        for (b in butterflies) {
            if (!b.initialized) {
                initButterfly(b, minX, minY, maxX, maxY)
            }
            updateButterfly(b, dt, minX, minY, maxX, maxY)
            emitTrailForButterfly(b, dt)
        }
        currentAppsContainer = null

        updateAndDrawSparkles(canvas, dt)

        for (b in butterflies) {
            drawButterfly(canvas, b, bitmaps)
        }

        val launch = pendingLaunchRunnable
        if (launch != null) {
            rendezvousRemainingMs -= dt * 1000f
            if (rendezvousRemainingMs <= 0f) {
                pendingLaunchRunnable = null
                rendezvousRemainingMs = 0f
                needsResetOnResume = true
                host.post(launch)
            }
        }
    }

    private fun ensureSprites(): Array<Bitmap?> {
        sprites?.let { return it }
        val res = host.resources
        val loaded = arrayOf(
            BitmapFactory.decodeResource(res, R.drawable.pastel_butterfly_pink),
            BitmapFactory.decodeResource(res, R.drawable.pastel_butterfly_lavender),
            BitmapFactory.decodeResource(res, R.drawable.pastel_butterfly_peach),
            BitmapFactory.decodeResource(res, R.drawable.pastel_butterfly_mint),
            BitmapFactory.decodeResource(res, R.drawable.pastel_butterfly_blue),
            BitmapFactory.decodeResource(res, R.drawable.pastel_butterfly_lilac),
        )
        sprites = loaded
        return loaded
    }

    private fun initButterfly(b: Butterfly, minX: Float, minY: Float, maxX: Float, maxY: Float) {
        b.initialized = true
        // Start gracefully near the upper or lower floral borders
        val fromLeft = Random.nextBoolean()
        b.x = if (fromLeft) minX + Random.nextFloat() * 40f * density else maxX - Random.nextFloat() * 40f * density
        b.y = minY + Random.nextFloat() * (maxY - minY) * 0.6f
        startNewFlight(b, minX, minY, maxX, maxY)
        // Stagger initial flight progress so butterflies aren't synchronized
        b.flightElapsed = Random.nextFloat() * b.flightDuration * 0.55f
    }

    private fun updateButterfly(
        b: Butterfly,
        dt: Float,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float,
    ) {
        when (b.state) {
            State.FLYING -> {
                b.flightElapsed += dt
                val rawT = (b.flightElapsed / b.flightDuration).coerceIn(0f, 1f)
                // Smooth cubic ease-in-out for delicate takeoff and landing
                val t = if (rawT < 0.5f) {
                    4f * rawT * rawT * rawT
                } else {
                    val f = -2f * rawT + 2f
                    1f - (f * f * f) / 2f
                }

                // Update target dynamically if perched target view is still visible
                val targetView = b.perchedView?.get()
                if (targetView != null && computePerchPoint(targetView, b.perchCornerRight, minX, minY, maxX, maxY)) {
                    b.targetX = tempPerchX
                    b.targetY = tempPerchY
                }

                val omt = 1f - t
                val bx = omt * omt * omt * b.startX +
                    3f * omt * omt * t * b.ctrl1X +
                    3f * omt * t * t * b.ctrl2X +
                    t * t * t * b.targetX
                val by = omt * omt * omt * b.startY +
                    3f * omt * omt * t * b.ctrl1Y +
                    3f * omt * t * t * b.ctrl2Y +
                    t * t * t * b.targetY

                // Subtle organic flutter bobbing (fades out cleanly at takeoff and landing)
                val envelope = sin(rawT * PI.toFloat())
                val sway = sin(rawT * 2f * PI.toFloat() * b.swayFreq) * b.swayAmp * envelope
                val nextX = bx
                val nextY = by + sway

                val dx = nextX - b.x
                val dy = nextY - b.y
                if (dx * dx + dy * dy > 0.04f) {
                    val desiredAngle = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat() + 90f
                    b.angleDeg = lerpAngle(b.angleDeg, desiredAngle, (dt * 7.5f).coerceAtMost(1f))
                }
                b.x = nextX
                b.y = nextY

                // Graceful wing flutter: faster mid-flight, gentler as it lands
                val flapHz = 4.8f + 2.2f * envelope
                b.wingPhase += dt * flapHz * 2f * PI.toFloat()

                if (rawT >= 1f) {
                    b.state = State.PERCHED
                    b.perchElapsed = 0f
                    b.perchDuration = 3.5f + Random.nextFloat() * 4.0f
                }
            }

            State.PERCHED -> {
                b.perchElapsed += dt
                // Gentle breathing wing motion while resting on the app icon
                b.wingPhase += dt * 0.65f * 2f * PI.toFloat()
                b.angleDeg = lerpAngle(b.angleDeg, b.targetPerchAngle, (dt * 4f).coerceAtMost(1f))

                val targetView = b.perchedView?.get()
                if (targetView != null) {
                    val stillVisible = computePerchPoint(targetView, b.perchCornerRight, minX, minY, maxX, maxY)
                    if (stillVisible) {
                        b.x = tempPerchX
                        b.y = tempPerchY
                    } else {
                        // App scrolled off-screen: gracefully flutter to a new icon
                        startNewFlight(b, minX, minY, maxX, maxY)
                        return
                    }
                }

                if (b.perchElapsed >= b.perchDuration) {
                    startNewFlight(b, minX, minY, maxX, maxY)
                }
            }

            State.RENDEZVOUS -> {
                b.flightElapsed += dt
                val rawT = (b.flightElapsed / b.flightDuration).coerceIn(0f, 1f)
                // Smooth cubic ease-out for lively swoop and soft landing on clicked app
                val inv = 1f - rawT
                val t = 1f - inv * inv * inv

                val targetView = b.perchedView?.get()
                if (targetView != null && targetView.isAttachedToWindow) {
                    computeIconPoint(targetView, b.rendezvousOffsetX, b.rendezvousOffsetY)
                    b.targetX = tempPerchX
                    b.targetY = tempPerchY
                }

                val omt = 1f - t
                val bx = omt * omt * omt * b.startX +
                    3f * omt * omt * t * b.ctrl1X +
                    3f * omt * t * t * b.ctrl2X +
                    t * t * t * b.targetX
                val by = omt * omt * omt * b.startY +
                    3f * omt * omt * t * b.ctrl1Y +
                    3f * omt * t * t * b.ctrl2Y +
                    t * t * t * b.targetY

                val envelope = sin(rawT * PI.toFloat())
                val sway = sin(rawT * 2f * PI.toFloat() * b.swayFreq) * b.swayAmp * envelope
                val nextX = bx
                val nextY = by + sway

                if (rawT < 0.85f) {
                    val dx = nextX - b.x
                    val dy = nextY - b.y
                    if (dx * dx + dy * dy > 0.04f) {
                        val desiredAngle = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat() + 90f
                        b.angleDeg = lerpAngle(b.angleDeg, desiredAngle, (dt * 12f).coerceAtMost(1f))
                    }
                } else {
                    b.angleDeg = lerpAngle(b.angleDeg, b.targetPerchAngle, (dt * 14f).coerceAtMost(1f))
                }
                b.x = nextX
                b.y = nextY

                val flapHz = if (rawT < 1f) 8.5f else 1.2f
                b.wingPhase += dt * flapHz * 2f * PI.toFloat()
            }
        }
    }

    private fun startNewFlight(b: Butterfly, minX: Float, minY: Float, maxX: Float, maxY: Float) {
        b.state = State.FLYING
        b.flightElapsed = 0f
        b.startX = b.x
        b.startY = b.y

        val chosen = pickRandomIcon(exclude = b.perchedView?.get(), minX = minX, minY = minY, maxX = maxX, maxY = maxY)
        b.perchedView = chosen?.let { WeakReference(it) }
        b.perchCornerRight = Random.nextBoolean()

        if (chosen != null && computePerchPoint(chosen, b.perchCornerRight, minX, minY, maxX, maxY)) {
            b.targetX = tempPerchX
            b.targetY = tempPerchY
        } else {
            b.targetX = minX + Random.nextFloat() * (maxX - minX)
            b.targetY = minY + Random.nextFloat() * (maxY - minY)
        }

        val dist = hypot((b.targetX - b.startX).toDouble(), (b.targetY - b.startY).toDouble()).toFloat()
        b.flightDuration = (2.2f + dist / (260f * density)).coerceIn(2.4f, 4.6f)

        // Sweeping graceful arc control points
        val arcSpread = (dist * 0.42f).coerceIn(70f * density, 220f * density)
        val side = if (Random.nextBoolean()) 1f else -1f
        val mx = (b.startX + b.targetX) / 2f
        val my = (b.startY + b.targetY) / 2f
        b.ctrl1X = ((b.startX + mx) / 2f + side * arcSpread * (0.4f + Random.nextFloat() * 0.6f)).coerceIn(minX, maxX)
        b.ctrl1Y = ((b.startY + my) / 2f - arcSpread * (0.3f + Random.nextFloat() * 0.5f)).coerceIn(minY, maxY)
        b.ctrl2X = ((mx + b.targetX) / 2f - side * arcSpread * (0.2f + Random.nextFloat() * 0.5f)).coerceIn(minX, maxX)
        b.ctrl2Y = ((my + b.targetY) / 2f - arcSpread * (0.2f + Random.nextFloat() * 0.4f)).coerceIn(minY, maxY)

        b.swayAmp = (8f + Random.nextFloat() * 10f) * density
        b.swayFreq = 1.5f + Random.nextFloat() * 1.2f
        // Tilt inward over the icon corner, matching natural resting posture
        b.targetPerchAngle = if (b.perchCornerRight) {
            -(28f + Random.nextFloat() * 12f)
        } else {
            28f + Random.nextFloat() * 12f
        }
    }

    private fun drawButterfly(canvas: Canvas, b: Butterfly, bitmaps: Array<Bitmap?>) {
        val bmp = bitmaps.getOrNull(b.spriteIndex) ?: return
        if (bmp.isRecycled) return

        val wingWave = 0.5f + 0.5f * sin(b.wingPhase)
        val wingScaleX = when (b.state) {
            State.FLYING -> 0.26f + 0.74f * wingWave
            State.RENDEZVOUS -> if (b.flightElapsed < b.flightDuration) {
                0.28f + 0.72f * wingWave
            } else {
                0.80f + 0.20f * wingWave
            }
            State.PERCHED -> 0.78f + 0.22f * wingWave
        }
        val baseScale = b.sizePx / bmp.width.toFloat()

        matrix.reset()
        matrix.postTranslate(-bmp.width / 2f, -bmp.height / 2f)
        matrix.postScale(baseScale * wingScaleX, baseScale)
        matrix.postRotate(b.angleDeg)
        matrix.postTranslate(b.x, b.y)

        paint.alpha = 240
        canvas.drawBitmap(bmp, matrix, paint)
    }

    private fun collectVisibleIcons(
        container: ViewGroup?,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float,
    ) {
        candidateViews.clear()
        if (container == null || !container.isShown) return
        host.getLocationInWindow(hostLoc)
        collectIconsRecursive(container, minX, minY, maxX, maxY)
    }

    private fun collectIconsRecursive(
        group: ViewGroup,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float,
    ) {
        for (i in 0 until group.childCount) {
            val child = group.getChildAt(i)
            if (child.visibility != View.VISIBLE || child.width <= 0 || child.height <= 0) continue
            if (child.id == R.id.icon) {
                child.getLocationInWindow(childLoc)
                val cx = (childLoc[0] - hostLoc[0]) + child.width / 2f
                val cy = (childLoc[1] - hostLoc[1]) + child.height * 0.35f
                if (cx in minX..maxX && cy in minY..maxY) {
                    candidateViews.add(child)
                }
            } else if (child is ViewGroup) {
                collectIconsRecursive(child, minX, minY, maxX, maxY)
            }
        }
    }

    private fun pickRandomIcon(
        exclude: View?,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float,
    ): View? {
        if (!iconsCollectedThisFrame) {
            collectVisibleIcons(currentAppsContainer, minX, minY, maxX, maxY)
            iconsCollectedThisFrame = true
        }
        if (candidateViews.isEmpty()) return null

        // Count unoccupied candidates without allocating temporary lists
        var unoccupiedCount = 0
        for (i in 0 until candidateViews.size) {
            val view = candidateViews[i]
            if (view != exclude && !isOccupied(view)) {
                unoccupiedCount++
            }
        }
        if (unoccupiedCount > 0) {
            var targetIdx = Random.nextInt(unoccupiedCount)
            for (i in 0 until candidateViews.size) {
                val view = candidateViews[i]
                if (view != exclude && !isOccupied(view)) {
                    if (targetIdx == 0) return view
                    targetIdx--
                }
            }
        }
        return candidateViews[Random.nextInt(candidateViews.size)]
    }

    private fun isOccupied(view: View): Boolean {
        for (i in 0 until butterflies.size) {
            if (butterflies[i].perchedView?.get() === view) return true
        }
        return false
    }

    private var tempPerchX = 0f
    private var tempPerchY = 0f

    private fun computeIconPoint(iconView: View, offsetXRadius: Float, offsetYRadius: Float) {
        host.getLocationInWindow(hostLoc)
        iconView.getLocationInWindow(childLoc)
        val left = (childLoc[0] - hostLoc[0]).toFloat()
        val top = (childLoc[1] - hostLoc[1]).toFloat()
        val w = iconView.width.toFloat()
        val h = iconView.height.toFloat()

        val topDrawable = (iconView as? TextView)?.compoundDrawables?.getOrNull(1)
        val iconSize = topDrawable?.bounds?.width()?.takeIf { it > 0 }?.toFloat()
            ?: (minOf(w, h) * 0.58f)
        val iconCenterX = left + w / 2f
        val iconCenterY = top + iconView.paddingTop + iconSize / 2f
        val radius = iconSize / 2f

        tempPerchX = iconCenterX + radius * offsetXRadius
        tempPerchY = iconCenterY + radius * offsetYRadius
    }

    private fun computePerchPoint(
        iconView: View,
        cornerRight: Boolean,
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float,
    ): Boolean {
        if (!iconView.isAttachedToWindow || iconView.visibility != View.VISIBLE || iconView.width <= 0) {
            return false
        }
        computeIconPoint(iconView, if (cornerRight) 0.78f else -0.78f, -0.72f)
        return tempPerchX in minX..maxX && tempPerchY in minY..maxY
    }

    private fun lerpAngle(fromDeg: Float, toDeg: Float, fraction: Float): Float {
        var diff = (toDeg - fromDeg) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return fromDeg + diff * fraction
    }

    private fun clearSparkles() {
        for (s in sparkles) {
            s.alive = false
        }
    }

    private fun emitTrailForButterfly(b: Butterfly, dt: Float) {
        val emitInterval = when (b.state) {
            State.RENDEZVOUS -> if (b.flightElapsed < b.flightDuration) 0.018f else 0.14f
            State.FLYING -> 0.036f
            State.PERCHED -> 0.42f
        }
        b.trailEmitAccum += dt
        while (b.trailEmitAccum >= emitInterval) {
            b.trailEmitAccum -= emitInterval
            spawnSparkle(b)
        }
    }

    private fun spawnSparkle(b: Butterfly) {
        val s = sparkles[sparkleCursor]
        sparkleCursor = (sparkleCursor + 1) % sparkles.size

        val jitter = (if (b.state == State.PERCHED) 14f else 7f) * density
        s.alive = true
        s.x = b.x + (Random.nextFloat() * 2f - 1f) * jitter
        s.y = b.y + (Random.nextFloat() * 2f - 1f) * jitter
        s.vx = (Random.nextFloat() * 2f - 1f) * 14f * density
        s.vy = (Random.nextFloat() * 16f - 4f) * density // gentle fairy-dust drift
        s.age = 0f
        s.lifetime = if (b.state == State.RENDEZVOUS) {
            0.55f + Random.nextFloat() * 0.35f
        } else {
            0.70f + Random.nextFloat() * 0.45f
        }
        s.baseRadius = (2.2f + Random.nextFloat() * 2.8f) * density
        val palette = TRAIL_PALETTES[b.spriteIndex % TRAIL_PALETTES.size]
        s.color = palette[Random.nextInt(palette.size)]
        s.isStar = Random.nextFloat() < 0.55f
        s.twinklePhase = Random.nextFloat() * (2f * PI.toFloat())
        s.rotationDeg = Random.nextFloat() * 45f
        s.rotationSpeed = (Random.nextFloat() * 2f - 1f) * 55f
    }

    private fun updateAndDrawSparkles(canvas: Canvas, dt: Float) {
        for (s in sparkles) {
            if (!s.alive) continue
            s.age += dt
            if (s.age >= s.lifetime) {
                s.alive = false
                continue
            }
            s.x += s.vx * dt
            s.y += s.vy * dt
            s.vx *= 0.96f
            s.vy *= 0.96f
            s.rotationDeg += s.rotationSpeed * dt

            val lifeFrac = s.age / s.lifetime
            val fadeIn = (lifeFrac / 0.15f).coerceIn(0f, 1f)
            val fadeOut = (1f - lifeFrac) * (1f - lifeFrac)
            val twinkle = 0.65f + 0.35f * sin(s.twinklePhase + s.age * 11f)
            val alphaFrac = fadeIn * fadeOut * twinkle
            if (alphaFrac <= 0.01f) continue

            val r = s.baseRadius * (0.45f + 0.55f * (1f - lifeFrac * 0.6f))

            // Soft luminous halo
            trailPaint.color = s.color
            trailPaint.alpha = (alphaFrac * 85f).toInt().coerceIn(0, 255)
            canvas.drawCircle(s.x, s.y, r * 2.1f, trailPaint)

            if (s.isStar) {
                // Delicate 4-point pastel star
                val outer = r * 1.9f
                val inner = r * 0.48f
                starPath.reset()
                starPath.moveTo(0f, -outer)
                starPath.lineTo(inner, -inner)
                starPath.lineTo(outer, 0f)
                starPath.lineTo(inner, inner)
                starPath.lineTo(0f, outer)
                starPath.lineTo(-inner, inner)
                starPath.lineTo(-outer, 0f)
                starPath.lineTo(-inner, -inner)
                starPath.close()

                canvas.save()
                canvas.translate(s.x, s.y)
                canvas.rotate(s.rotationDeg)
                trailPaint.color = s.color
                trailPaint.alpha = (alphaFrac * 225f).toInt().coerceIn(0, 255)
                canvas.drawPath(starPath, trailPaint)
                // Bright pearl center dot
                trailPaint.color = Color.WHITE
                trailPaint.alpha = (alphaFrac * 200f).toInt().coerceIn(0, 255)
                canvas.drawCircle(0f, 0f, r * 0.42f, trailPaint)
                canvas.restore()
            } else {
                // Soft glowing stardust orb
                trailPaint.color = s.color
                trailPaint.alpha = (alphaFrac * 205f).toInt().coerceIn(0, 255)
                canvas.drawCircle(s.x, s.y, r * 0.85f, trailPaint)
                trailPaint.color = Color.WHITE
                trailPaint.alpha = (alphaFrac * 185f).toInt().coerceIn(0, 255)
                canvas.drawCircle(s.x, s.y, r * 0.38f, trailPaint)
            }
        }
    }

    private fun scheduleNextFrame() {
        host.removeCallbacks(frameRunnable)
        host.postOnAnimation(frameRunnable)
    }

    companion object {
        private const val SPRITE_COUNT = 6
        private const val MAX_SPARKLES = 140

        private val TRAIL_PALETTES = arrayOf(
            intArrayOf(0xFFFFD1E6.toInt(), 0xFFFFF4D2.toInt(), 0xFFFFFFFF.toInt()), // Pink
            intArrayOf(0xFFE0CCFF.toInt(), 0xFFD2ECFF.toInt(), 0xFFFFFFFF.toInt()), // Lavender
            intArrayOf(0xFFFFE5B8.toInt(), 0xFFFFF7D6.toInt(), 0xFFFFFFFF.toInt()), // Peach
            intArrayOf(0xFFC6F6E4.toInt(), 0xFFE8FFF6.toInt(), 0xFFFFFFFF.toInt()), // Mint
            intArrayOf(0xFFC7E6FF.toInt(), 0xFFEAF6FF.toInt(), 0xFFFFFFFF.toInt()), // Sky Blue
            intArrayOf(0xFFEDC9FF.toInt(), 0xFFFDE8FF.toInt(), 0xFFFFFFFF.toInt()), // Lilac
        )
    }
}
