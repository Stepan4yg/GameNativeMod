package app.gamenative.ui.screen.settings

import android.view.InputDevice
import android.view.MotionEvent
import android.view.Window
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import app.gamenative.PluviaApp
import app.gamenative.R
import app.gamenative.data.StickSettings
import app.gamenative.events.AndroidEvent
import com.winlator.inputcontrols.DirectStickInput
import kotlin.math.roundToInt

@Composable
internal fun StickResponseGraph(settings: StickSettings, onCurveChange: (Float) -> Unit) {
    var curve by remember(settings.curve) { mutableFloatStateOf(settings.curve) }
    val preview = remember(settings, curve) { settings.copy(curve = curve) }
    var input by remember(settings.useRight) { mutableFloatStateOf(0f) }
    var visible by remember { mutableStateOf(false) }
    if (visible) ObserveStick(settings.useRight) { input = it }

    val colors = MaterialTheme.colorScheme
    val output = preview.response(input)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.direct_curve, curve), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        TextButton(onClick = { onCurveChange(1f) }, enabled = curve != 1f) {
            Text(stringResource(R.string.reset))
        }
    }
    Slider(
        value = curve,
        onValueChange = { curve = (it * 10).roundToInt() / 10f },
        onValueChangeFinished = { onCurveChange(curve) },
        valueRange = 0.5f..3f,
        steps = 24,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(R.string.direct_curve_output, (output * 100).roundToInt()), style = MaterialTheme.typography.labelMedium)
        Text(
            stringResource(R.string.direct_curve_deadzone, (preview.deadZone * 100).roundToInt()),
            style = MaterialTheme.typography.labelMedium,
            color = colors.tertiary,
        )
    }
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(6.dp)
            .onGloballyPositioned { visible = it.boundsInWindow().height > it.size.height / 2f }
            .pointerInput(settings.useRight) {
                detectTapGestures { input = (it.x / size.width).coerceIn(0f, 1f) }
            }
            .pointerInput(settings.useRight) {
                detectHorizontalDragGestures { change, _ ->
                    input = (change.position.x / size.width).coerceIn(0f, 1f)
                }
            },
    ) {
        val w = size.width
        val h = size.height
        drawRect(colors.surfaceVariant.copy(alpha = 0.35f))
        drawRect(colors.tertiary.copy(alpha = 0.22f), size = Size(w * preview.deadZone, h))
        for (i in 0..4) {
            val x = w * i / 4f
            val y = h * i / 4f
            val grid = colors.onSurface.copy(alpha = 0.15f)
            drawLine(grid, Offset(x, 0f), Offset(x, h))
            drawLine(grid, Offset(0f, y), Offset(w, y))
        }
        val origin = Offset(w * preview.deadZone, h)
        drawLine(colors.onSurface.copy(alpha = 0.4f), origin, Offset(w, 0f), 1.dp.toPx())
        val path = Path().apply {
            moveTo(0f, h)
            lineTo(origin.x, h)
            for (i in 1..160) {
                val x = preview.deadZone + (1f - preview.deadZone) * i / 160f
                lineTo(w * x, h * (1f - preview.response(x)))
            }
        }
        drawPath(path, colors.primary, style = Stroke(width = 2.5.dp.toPx()))
        val point = Offset(w * input, h * (1f - output))
        drawLine(colors.primary, Offset(point.x, h), point)
        drawLine(colors.primary, Offset(0f, point.y), point)
        drawCircle(colors.surface, 6.dp.toPx(), point)
        drawCircle(colors.primary, 4.dp.toPx(), point)
    }
    Text(
        stringResource(R.string.direct_curve_input, (input * 100).roundToInt()),
        modifier = Modifier.fillMaxWidth(),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        style = MaterialTheme.typography.labelMedium,
    )
    Text(
        stringResource(R.string.direct_curve_hint),
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

// Dialog windows receive joystick events directly, bypassing MainActivity's event bus.
@Composable
private fun ObserveStick(right: Boolean, onInput: (Float) -> Unit) {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    DisposableEffect(window, right) {
        var activeDevice: Int? = null
        fun handle(event: MotionEvent): Boolean {
            if (!event.isFromSource(InputDevice.SOURCE_JOYSTICK) || event.actionMasked != MotionEvent.ACTION_MOVE) return false
            val length = DirectStickInput.previewLength(event, right)
            if (length == 0f && activeDevice != event.deviceId) return false
            activeDevice = if (length > 0f) event.deviceId else null
            onInput(length)
            // Keep D-pad navigation available even on controllers with stick drift.
            return event.getAxisValue(MotionEvent.AXIS_HAT_X) == 0f && event.getAxisValue(MotionEvent.AXIS_HAT_Y) == 0f
        }
        if (window == null) {
            val listener: (AndroidEvent.MotionEvent) -> Boolean = { it.event?.let(::handle) == true }
            PluviaApp.events.on<AndroidEvent.MotionEvent, Boolean>(listener)
            onDispose { PluviaApp.events.off<AndroidEvent.MotionEvent, Boolean>(listener) }
        } else {
            val original = window.callback
            val observer = object : Window.Callback by original {
                override fun dispatchGenericMotionEvent(event: MotionEvent) =
                    handle(event) || original.dispatchGenericMotionEvent(event)
            }
            window.callback = observer
            onDispose { if (window.callback === observer) window.callback = original }
        }
    }
}
