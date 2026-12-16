package labs.fps

import android.app.Activity
import android.os.Build
import android.view.Choreographer
import android.view.WindowManager
import kotlin.math.roundToInt

/**
 * Android refresh-rate experiment.
 * Requests the highest refresh mode the display actually advertises.
 * This cannot exceed device/display capabilities or override system policy.
 */
class FrameRateLab(private val activity: Activity) : Choreographer.FrameCallback {
    private var lastFrameNanos = 0L
    private var frameCount = 0
    private var lastReportNanos = 0L

    fun requestHighestSupportedMode() {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        } ?: return

        val bestMode = display.supportedModes.maxByOrNull { it.refreshRate } ?: return
        val params = activity.window.attributes
        params.preferredDisplayModeId = bestMode.modeId
        params.preferredRefreshRate = bestMode.refreshRate
        activity.window.attributes = params
    }

    fun startMeasuring() {
        lastFrameNanos = 0L
        frameCount = 0
        lastReportNanos = System.nanoTime()
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stopMeasuring() {
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (lastFrameNanos != 0L) frameCount++
        lastFrameNanos = frameTimeNanos
        val elapsed = frameTimeNanos - lastReportNanos
        if (elapsed >= 1_000_000_000L) {
            val fps = frameCount * 1_000_000_000.0 / elapsed
            android.util.Log.d("FrameRateLab", "Measured FPS: ${fps.roundToInt()}")
            frameCount = 0
            lastReportNanos = frameTimeNanos
        }
        Choreographer.getInstance().postFrameCallback(this)
    }
}