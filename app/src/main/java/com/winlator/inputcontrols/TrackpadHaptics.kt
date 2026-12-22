package com.winlator.inputcontrols

import android.content.Context
import android.media.AudioAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import org.json.JSONObject
import kotlin.math.roundToInt

data class TrackpadHaptics(
    val enabled: Boolean = false,
    val durationMs: Int = 10,
    val intensity: Int = 35,
) {
    fun writeTo(json: JSONObject) {
        if (this == DEFAULT) return
        json.put("trackpadVibration", enabled)
        json.put("trackpadDurationMs", durationMs)
        json.put("trackpadIntensity", intensity)
    }

    @Suppress("DEPRECATION")
    fun begin(context: Context, x: Float, y: Float): TrackpadPulse? {
        if (!enabled) return null
        val vibrator = context.getSystemService(Vibrator::class.java) ?: return null
        if (!vibrator.hasVibrator()) return null
        val amplitude = if (vibrator.hasAmplitudeControl()) {
            (intensity * 255f / 100f).roundToInt().coerceIn(1, 255)
        } else {
            VibrationEffect.DEFAULT_AMPLITUDE
        }
        val effect = VibrationEffect.createOneShot(durationMs.coerceIn(DURATION).toLong(), amplitude)
        return TrackpadPulse(x, y, context.resources.displayMetrics.density, durationMs) {
            vibrator.vibrate(effect, TOUCH_ATTRIBUTES)
        }
    }

    companion object {
        @JvmField val DEFAULT = TrackpadHaptics()
        val DURATION = 5..40
        val INTENSITY = 1..100
        private val TOUCH_ATTRIBUTES by lazy {
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        }

        @JvmStatic
        fun fromJson(json: JSONObject) = TrackpadHaptics(
            enabled = json.optBoolean("trackpadVibration", false),
            durationMs = json.optInt("trackpadDurationMs", DEFAULT.durationMs).coerceIn(DURATION),
            intensity = json.optInt("trackpadIntensity", DEFAULT.intensity).coerceIn(INTENSITY),
        )
    }
}

/** One gesture. Use screen distance so cursor acceleration and game resolution don't change the feel. */
class TrackpadPulse(
    private var anchorX: Float,
    private var anchorY: Float,
    density: Float,
    durationMs: Int,
    private val vibrate: () -> Unit,
) {
    private val spacing = 4f * density
    private val intervalMs = durationMs + 24L
    private var nextPulseMs = 0L

    fun move(x: Float, y: Float, nowMs: Long) {
        val dx = x - anchorX
        val dy = y - anchorY
        if (dx * dx + dy * dy < spacing * spacing) return
        // Drop excess steps during fast swipes. Never queue pulses after motion stops.
        anchorX = x
        anchorY = y
        if (nowMs < nextPulseMs) return
        nextPulseMs = nowMs + intervalMs
        vibrate()
    }
}
