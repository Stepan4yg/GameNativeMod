package com.winlator.inputcontrols;

import android.view.InputDevice;
import android.view.MotionEvent;
import com.winlator.xserver.Pointer;
import com.winlator.xserver.ScreenInfo;
import com.winlator.xserver.XServer;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DirectStickInputTest {
    private final XServer server = mock(XServer.class);

    static Pointer attachPointer(XServer server) {
        Pointer pointer = mock(Pointer.class);
        // Mockito bypasses the XServer constructor, including its final pointer field.
        try {
            java.lang.reflect.Field field = XServer.class.getField("pointer");
            field.setAccessible(true);
            field.set(server, pointer);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
        when(pointer.getClampedX()).thenReturn((short) 800);
        when(pointer.getClampedY()).thenReturn((short) 500);
        return pointer;
    }

    private final Pointer pointer = attachPointer(server);

    @Test public void capturesTouchpadPositionOncePerDeflectionAndClampsAtEdges() {
        DirectStickInput input = mouse(false, .08f, false);
        when(pointer.getClampedX()).thenReturn((short) 120, (short) 1100);
        when(pointer.getClampedY()).thenReturn((short) 300, (short) 950);
        input.move(.01f, 0);
        input.move(-1, 0);
        verify(server).injectPointerMove(0, 300);
        input.move(1, 0);
        verify(server).injectPointerMove(370, 300);
        input.move(0, 0);
        verify(server).injectPointerMove(120, 300);
        input.move(0, 1);
        verify(server).injectPointerMove(1100, 1000);
        input.reset(-1);
        verify(server).injectPointerMove(1100, 950);
        verify(pointer, times(2)).getClampedX();
        verify(pointer, times(2)).getClampedY();
    }

    private DirectStickInput mouse(boolean right, float zone, boolean invert) {
        when(server.getEffectiveScreenInfo()).thenReturn(new ScreenInfo(1601, 1001));
        return new DirectStickInput(server, right, .5f, zone, invert);
    }

    @Test public void holdingLeftDoesNotAccumulateAndReleaseCenters() {
        DirectStickInput input = mouse(false, 0, false);
        input.move(-1, 0);
        input.move(-1, 0);
        verify(server, times(2)).injectPointerMove(550, 500);
        input.move(-.5f, 0);
        verify(server).injectPointerMove(675, 500);
        input.move(0, 0);
        input.move(0, 0);
        verify(server).injectPointerMove(800, 500);
    }

    @Test public void radialZoneAndDiagonalLimit() {
        DirectStickInput input = mouse(false, .08f, false);
        input.move(.05f, .05f);
        verify(server, never()).injectPointerMove(anyInt(), anyInt());
        input.move(1, -1);
        verify(server).injectPointerMove(977, 323);
        input.move(.05f, .05f);
        verify(server).injectPointerMove(800, 500);
    }

    @Test public void onlySelectedStickIsConsumed() {
        DirectStickInput input = mouse(false, .08f, false);
        MotionEvent event = mock(MotionEvent.class);
        when(event.getDeviceId()).thenReturn(42);
        when(event.getAxisValue(MotionEvent.AXIS_X)).thenReturn(-1f);
        GamepadState state = new GamepadState();
        state.thumbLX = -1;
        state.thumbRX = .4f;
        input.update(event, state);
        verify(server).injectPointerMove(550, 500);
        assertEquals(0f, state.thumbLX, 0f);
        assertEquals(.4f, state.thumbRX, 0f);
        assertTrue(input.ownsAxis(1));
        assertFalse(input.ownsAxis(2));
        assertFalse(input.ownsAxis(4));
        input.reset(43);
        verify(server, never()).injectPointerMove(800, 500);
        input.reset(42);
        verify(server).injectPointerMove(800, 500);
    }

    @Test public void alternateRightStickAndInversion() {
        DirectStickInput input = mouse(true, .08f, true);
        MotionEvent event = mock(MotionEvent.class);
        InputDevice device = mock(InputDevice.class);
        InputDevice.MotionRange range = mock(InputDevice.MotionRange.class);
        when(event.getDeviceId()).thenReturn(42);
        when(event.getDevice()).thenReturn(device);
        when(device.getMotionRange(MotionEvent.AXIS_RX)).thenReturn(range);
        when(device.getMotionRange(MotionEvent.AXIS_RY)).thenReturn(range);
        when(event.getAxisValue(MotionEvent.AXIS_RY)).thenReturn(-1f);
        input.update(event, new GamepadState());
        verify(server).injectPointerMove(800, 750);
    }
}
