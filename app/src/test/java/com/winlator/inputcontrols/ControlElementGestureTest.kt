package com.winlator.inputcontrols

import android.content.res.Resources
import androidx.test.core.app.ApplicationProvider
import com.winlator.widget.InputControlsView
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import io.mockk.verifyOrder
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ControlElementGestureTest {
    private val view = mockk<InputControlsView>(relaxed = true)
    private val release = slot<Runnable>()
    private val timer = slot<Runnable>()

    private fun button() = ControlElement(view).apply {
        every { view.snappingSize } returns 10
        every { view.resources } returns Resources.getSystem()
        every { view.postDelayed(capture(timer), 300L) } returns true
        every { view.postDelayed(capture(release), 50L) } returns true
        setX(50)
        setY(50)
        setBindingAt(0, Binding.KEY_A)
        setBindingAt(1, Binding.KEY_B)
    }

    @Test
    fun legacyActionsStillPressTogetherOnDown() {
        val button = button()
        assertTrue(button.handleTouchDown(1, 50f, 50f))
        verify { view.handleInputEvent(Binding.KEY_A, true) }
        verify { view.handleInputEvent(Binding.KEY_B, true) }
        button.handleTouchUp(1)
    }

    @Test
    fun tapWaitsForReleaseAndIgnoresStaleTimer() {
        val button = button()
        button.setBindingAt(ControlElement.BUTTON_LONG_PRESS, Binding.KEY_C)
        button.handleTouchDown(1, 50f, 50f)
        verify(exactly = 0) { view.handleInputEvent(Binding.KEY_A, true) }
        button.handleTouchUp(1)
        timer.captured.run()
        release.captured.run()
        verifyOrder {
            view.handleInputEvent(Binding.KEY_A, true)
            view.handleInputEvent(Binding.KEY_B, true)
            view.handleInputEvent(Binding.KEY_A, false)
            view.handleInputEvent(Binding.KEY_B, false)
        }
        verify(exactly = 0) { view.handleInputEvent(Binding.KEY_C, true) }
    }

    @Test
    fun holdWinsOverLaterSwipeAndReleasesOnCancel() {
        val button = button()
        button.setBindingAt(ControlElement.BUTTON_LONG_PRESS, Binding.KEY_C)
        button.setBindingAt(ControlElement.BUTTON_SWIPE_RIGHT, Binding.KEY_D)
        button.handleTouchDown(1, 50f, 50f)
        timer.captured.run()
        button.handleTouchMove(1, 500f, 50f)
        verify(exactly = 1) { view.handleInputEvent(Binding.KEY_C, true) }
        button.cancelTouch()
        verify(exactly = 1) { view.handleInputEvent(Binding.KEY_C, false) }
        verify(exactly = 0) { view.handleInputEvent(Binding.KEY_A, true) }
        verify(exactly = 0) { view.handleInputEvent(Binding.KEY_D, true) }
    }

    @Test
    fun cancellationAndUnassignedSwipeConsumePendingTap() {
        val button = button()
        button.setBindingAt(ControlElement.BUTTON_LONG_PRESS, Binding.KEY_C)
        button.setBindingAt(ControlElement.BUTTON_SWIPE_RIGHT, Binding.KEY_D)
        button.handleTouchDown(1, 50f, 50f)
        button.cancelTouch()
        val cancelled = timer.captured
        button.handleTouchDown(1, 50f, 50f)
        cancelled.run()
        button.handleTouchMove(1, -500f, 50f)
        timer.captured.run()
        button.handleTouchUp(1)
        verify(exactly = 0) { view.handleInputEvent(any<Binding>(), true) }
    }

    @Test
    fun sparseGamepadSwipeLoadsFromProfile() {
        every { view.maxWidth } returns 1000
        every { view.maxHeight } returns 1000
        val button = button()
        button.setBindingAt(ControlElement.BUTTON_SWIPE_LEFT, Binding.GAMEPAD_BUTTON_A)
        val profile = ControlsProfile(ApplicationProvider.getApplicationContext(), 1)
        profile.loadElementsFromJson(view, JSONObject().put("elements", JSONArray().put(button.toJSONObject())))
        assertTrue(profile.isVirtualGamepad)
        val loaded = profile.elements.single()
        assertEquals(Binding.KEY_B, loaded.getBindingAt(1))
        assertEquals(Binding.KEY_B, BindingCombo.fromJsonValue(loaded.toJSONObject().getJSONArray("bindings").get(1)).primaryBinding)
        assertEquals(Binding.GAMEPAD_BUTTON_A, loaded.getBindingAt(ControlElement.BUTTON_SWIPE_LEFT))
        loaded.handleTouchDown(1, 50f, 50f)
        loaded.handleTouchUp(1, -500f, 50f)
        verify { view.handleInputEvent(Binding.GAMEPAD_BUTTON_A, true) }
        loaded.cancelTouch()
        verify { view.handleInputEvent(Binding.GAMEPAD_BUTTON_A, false) }
    }

    @Test
    fun eachSwipeLocksItsDirectionAndSurvivesSerialization() {
        val button = button()
        button.setBindingAt(ControlElement.BUTTON_LONG_PRESS, Binding.KEY_C)
        val keys = listOf(Binding.KEY_D, Binding.KEY_E, Binding.KEY_F, Binding.KEY_G)
        keys.forEachIndexed { index, key -> button.setBindingAt(ControlElement.BUTTON_SWIPE_UP + index, key) }
        val saved = button.toJSONObject(1000, 1000).getJSONArray("bindings")
        listOf(50f to -500f, 500f to 50f, 50f to 500f, -500f to 50f).forEachIndexed { index, (x, y) ->
            val key = keys[index]
            assertEquals(key, BindingCombo.fromJsonValue(saved.get(ControlElement.BUTTON_SWIPE_UP + index)).primaryBinding)
            button.handleTouchDown(1, 50f, 50f)
            button.handleTouchMove(2, 500f, 50f)
            button.handleTouchMove(1, x, y)
            timer.captured.run()
            verify(exactly = 1) { view.handleInputEvent(key, true) }
            button.handleTouchUp(1, 50f, 500f)
            verify(exactly = 1) { view.handleInputEvent(key, false) }
        }
        verify(exactly = 0) { view.handleInputEvent(Binding.KEY_A, true) }
        verify(exactly = 0) { view.handleInputEvent(Binding.KEY_C, true) }
    }
}
