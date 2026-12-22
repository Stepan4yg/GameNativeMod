package com.winlator.inputcontrols

import android.content.Context
import android.content.ContextWrapper
import android.media.AudioAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.test.core.app.ApplicationProvider
import com.winlator.widget.InputControlsView
import com.winlator.widget.TouchpadView
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TrackpadHapticsTest {
    private val vibrator = mock<Vibrator>()
    private val context = object : ContextWrapper(ApplicationProvider.getApplicationContext<Context>()) {
        override fun getSystemService(name: String): Any? =
            if (name == Context.VIBRATOR_SERVICE) vibrator else super.getSystemService(name)
    }

    @Test
    fun movementRequiresDistanceAndTimeAndDoesNotQueuePulses() {
        var pulses = 0
        val tracker = TrackpadPulse(100f, 100f, 2f, 10) { pulses++ }
        tracker.move(100f, 100f, 0)
        tracker.move(105f, 105f, 100)
        assertEquals(0, pulses)
        tracker.move(106f, 106f, 101)
        tracker.move(180f, 106f, 110)
        tracker.move(180f, 106f, 500)
        assertEquals(1, pulses)
        tracker.move(180f, 98f, 501)
        assertEquals(2, pulses)
    }

    @Test
    fun missingMotorAndDisabledSettingsSkipFeedback() {
        assertNull(TrackpadHaptics.DEFAULT.begin(context, 0f, 0f))
        verify(vibrator, never()).hasVibrator()
        assertNull(TrackpadHaptics(enabled = true).begin(context, 0f, 0f))
    }

    @Test
    fun fixedStrengthMotorUsesDefaultAmplitude() {
        whenever(vibrator.hasVibrator()).thenReturn(true)
        val gesture = requireNotNull(TrackpadHaptics(true, 12, 50).begin(context, 0f, 0f))
        gesture.move(100f, 0f, 10)
        verify(vibrator).vibrate(eq(VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE)), any<AudioAttributes>())
    }

    @Test
    fun onlyMovingTheOwningFingerVibratesAndCancelEndsTheGesture() {
        whenever(vibrator.hasVibrator()).thenReturn(true)
        whenever(vibrator.hasAmplitudeControl()).thenReturn(true)
        val view = mock<InputControlsView>()
        val touchpad = mock<TouchpadView>()
        whenever(view.context).thenReturn(context)
        whenever(view.snappingSize).thenReturn(10)
        whenever(view.touchpadView).thenReturn(touchpad)
        whenever(touchpad.computeDeltaPoint(any(), any(), any(), any())).thenReturn(floatArrayOf(0f, 0f))
        val pad = ControlElement(view).apply {
            setType(ControlElement.Type.TRACKPAD)
            setX(100)
            setY(100)
            trackpadHaptics = TrackpadHaptics(true, 15, 50)
        }
        assertTrue(pad.handleTouchDown(1, 100f, 100f))
        pad.handleTouchMove(2, 170f, 100f)
        pad.handleTouchMove(1, 100f, 100f)
        verify(vibrator, never()).vibrate(any<VibrationEffect>(), any<AudioAttributes>())
        pad.handleTouchMove(1, 170f, 100f)
        pad.cancelTouch()
        pad.handleTouchMove(1, 200f, 100f)
        verify(vibrator).vibrate(eq(VibrationEffect.createOneShot(15, 128)), any<AudioAttributes>())
    }

    @Test
    fun profilePreservesEachTrackpadAndDefaultsOldLayoutsToOff() {
        val view = mock<InputControlsView>()
        whenever(view.maxWidth).thenReturn(1000)
        whenever(view.maxHeight).thenReturn(1000)
        whenever(view.snappingSize).thenReturn(10)
        val pad = ControlElement(view).apply { setType(ControlElement.Type.TRACKPAD) }
        val old = pad.toJSONObject()
        assertFalse(old.has("trackpadVibration"))
        val custom = TrackpadHaptics(true, 18, 60)
        pad.trackpadHaptics = custom
        val saved = JSONArray().put(old).put(pad.toJSONObject())
        pad.trackpadHaptics = custom.copy(enabled = false)
        saved.put(pad.toJSONObject())
        val profile = ControlsProfile(context, 1)
        profile.loadElementsFromJson(view, JSONObject().put("elements", saved))
        assertEquals(listOf(TrackpadHaptics.DEFAULT, custom, custom.copy(enabled = false)), profile.elements.map { it.trackpadHaptics })
    }
}
