package com.winlator.inputcontrols;

import android.view.MotionEvent;
import com.winlator.widget.XServerRendererView;
import com.winlator.winhandler.WinHandler;
import com.winlator.xserver.ScreenInfo;
import com.winlator.xserver.XServer;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = DirectStickRoutingTest.ShadowWinHandler.class, instrumentedPackages = "com.winlator.winhandler")
public class DirectStickRoutingTest {
    @Implements(value = WinHandler.class, isInAndroidSdk = false)
    public static class ShadowWinHandler {
        // Skip the Android-only evshim library. Routing does not use native notifications.
        @Implementation
        protected static void __staticInitializer__() {}
    }

    @Test public void xboxOnPlayerTwoCanMoveAndReleaseCursor() {
        XServer server = mock(XServer.class);
        when(server.getEffectiveScreenInfo()).thenReturn(new ScreenInfo(1601, 1001));
        DirectStickInputTest.attachPointer(server);
        WinHandler handler = new WinHandler(server, mock(XServerRendererView.class));
        assertNull(handler.getDirectSticks(1));
        handler.configureDirectSticks(true, false, .5f, .08f, false);
        for (int slot = 0; slot < WinHandler.MAX_PLAYERS; slot++) assertNotNull(handler.getDirectSticks(slot));

        MotionEvent xbox = mock(MotionEvent.class);
        when(xbox.getDeviceId()).thenReturn(79);
        when(xbox.getAxisValue(MotionEvent.AXIS_X)).thenReturn(-1f, 0f);
        GamepadState state = new GamepadState();
        handler.getDirectSticks(1).update(xbox, state);
        verify(server).injectPointerMove(550, 500);

        MotionEvent idle = mock(MotionEvent.class);
        when(idle.getDeviceId()).thenReturn(83);
        handler.getDirectSticks(0).update(idle, new GamepadState());
        verify(server, never()).injectPointerMove(800, 500);
        handler.getDirectSticks(1).update(xbox, state);
        verify(server).injectPointerMove(800, 500);
        handler.configureDirectSticks(false, false, .5f, .08f, false);
        assertNull(handler.getDirectSticks(1));
    }
}
