package app.gamenative.data

import app.gamenative.PrefManager
import kotlin.math.pow

enum class StickReturnMode { CENTER, CUSTOM, FREE }

data class StickSettings(
    val useRight: Boolean = PrefManager.directUseRight,
    val radius: Float = PrefManager.directRadius,
    val enabled: Boolean = PrefManager.directSticks,
    val left: Float = PrefManager.directLeftZone,
    val right: Float = PrefManager.directRightZone,
    val invertLeft: Boolean = PrefManager.directInvertLeft,
    val invertRight: Boolean = PrefManager.directInvertRight,
    val returnMode: StickReturnMode = PrefManager.directReturnMode,
    val returnX: Float = PrefManager.directReturnX,
    val returnY: Float = PrefManager.directReturnY,
    val curve: Float = PrefManager.directCurve,
) {
    val deadZone: Float get() = if (useRight) right else left

    /** Fraction of the configured cursor radius, before clipping against the game window. */
    fun response(length: Float): Float {
        val zone = deadZone
        if (length <= zone) return 0f
        val normalized = (length.coerceAtMost(1f) - zone) / (1f - zone)
        return if (curve == 1f) normalized else normalized.pow(curve)
    }
}
