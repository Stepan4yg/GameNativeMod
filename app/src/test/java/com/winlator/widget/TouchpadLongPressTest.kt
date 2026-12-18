package com.winlator.widget

import android.app.Activity
import android.os.Looper
import android.view.MotionEvent
import app.gamenative.data.TouchGestureConfig
import com.winlator.xserver.Pointer
import com.winlator.xserver.ScreenInfo
import com.winlator.xserver.XServer
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class TouchpadLongPressTest {
    private val server = mock<XServer>()

    @Test
    fun rightDragRequiresOptInAndSurvivesReload() {
        assertFalse(TouchGestureConfig().longPressRightDragEnabled)
        assertFalse(TouchGestureConfig.fromJson("{}").longPressRightDragEnabled)
        val saved = TouchGestureConfig(longPressEnabled = true, longPressRightDragEnabled = true)
        val config = TouchGestureConfig.fromJson(saved.toJson())
        assertTrue(config.longPressRightDragEnabled)
        drag(config, waitForHold = true)
        inOrder(server) {
            verify(server).injectPointerButtonPress(Pointer.Button.BUTTON_RIGHT)
            verify(server).injectPointerMove(120, 100)
            verify(server).injectPointerButtonRelease(Pointer.Button.BUTTON_RIGHT)
        }
        verify(server, never()).injectPointerButtonPress(Pointer.Button.BUTTON_LEFT)
    }

    @Test
    fun defaultHoldKeepsCursorStill() {
        drag(TouchGestureConfig(longPressEnabled = true), waitForHold = true)
        verify(server).injectPointerButtonPress(Pointer.Button.BUTTON_RIGHT)
        verify(server, never()).injectPointerMove(120, 100)
        verify(server).injectPointerButtonRelease(Pointer.Button.BUTTON_RIGHT)
    }

    @Test
    fun earlyMovementStillDragsWithLeftButton() {
        drag(TouchGestureConfig(longPressEnabled = true, longPressRightDragEnabled = true), waitForHold = false)
        verify(server).injectPointerButtonPress(Pointer.Button.BUTTON_LEFT)
        verify(server).injectPointerButtonRelease(Pointer.Button.BUTTON_LEFT)
        verify(server, never()).injectPointerButtonPress(Pointer.Button.BUTTON_RIGHT)
    }

    private fun drag(config: TouchGestureConfig, waitForHold: Boolean) {
        whenever(server.effectiveScreenInfo).thenReturn(ScreenInfo(320, 240))
        whenever(server.renderer).thenReturn(mock())
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val view = TouchpadView(activity, server, false)
        activity.setContentView(view)
        view.setTouchscreenMode(true)
        view.gestureConfig = config
        fun touch(action: Int, x: Float) {
            val event = MotionEvent.obtain(0L, 0L, action, x, 100f, 0)
            try {
                view.onTouchEvent(event)
            } finally {
                event.recycle()
            }
        }
        touch(MotionEvent.ACTION_DOWN, 20f)
        if (waitForHold) shadowOf(Looper.getMainLooper()).idleFor(config.longPressDelay.toLong(), TimeUnit.MILLISECONDS)
        view.layout(0, 0, 320, 240)
        touch(MotionEvent.ACTION_MOVE, 120f)
        touch(MotionEvent.ACTION_UP, 120f)
    }
}
