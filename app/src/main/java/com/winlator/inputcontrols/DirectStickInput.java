package com.winlator.inputcontrols;

import android.view.InputDevice;
import android.view.MotionEvent;
import app.gamenative.data.StickReturnMode;
import app.gamenative.data.StickSettings;
import com.winlator.xserver.ScreenInfo;
import com.winlator.xserver.XServer;

/** Maps stick deflection to a displacement from a fixed or gesture-specific return point. */
public final class DirectStickInput {
    private final XServer server;
    private final StickSettings settings;
    private final boolean right;
    private final boolean invert;
    private int deviceId = -1;
    private int axisX, axisY;
    private int originX, originY;
    private boolean displaced;

    public DirectStickInput(XServer server, StickSettings settings) {
        this.server = server;
        this.settings = settings;
        right = settings.getUseRight();
        invert = right ? settings.getInvertRight() : settings.getInvertLeft();
    }

    private void moveFromOrigin(ScreenInfo screen, int dx, int dy) {
        // Resolve fixed points against the current game resolution, even if it changed mid-gesture.
        int x = originX;
        int y = originY;
        if (settings.getReturnMode() == StickReturnMode.CENTER) {
            x = screen.width / 2;
            y = screen.height / 2;
        } else if (settings.getReturnMode() == StickReturnMode.CUSTOM) {
            x = Math.round((screen.width - 1) * settings.getReturnX());
            y = Math.round((screen.height - 1) * settings.getReturnY());
        }
        server.injectPointerMove(
                Math.max(0, Math.min(screen.width - 1, x + dx)),
                Math.max(0, Math.min(screen.height - 1, y + dy)));
    }

    private void restoreCursor() {
        moveFromOrigin(server.getEffectiveScreenInfo(), 0, 0);
        displaced = false;
    }

    public void reset(int id) {
        if (id != -1 && deviceId != id) return;
        if (displaced) restoreCursor();
        deviceId = -1;
    }

    private static boolean pair(InputDevice device, int a, int b) {
        return device != null && device.getMotionRange(a) != null && device.getMotionRange(b) != null;
    }

    private static boolean alternateRightAxes(InputDevice device) {
        return !pair(device, MotionEvent.AXIS_Z, MotionEvent.AXIS_RZ)
                && pair(device, MotionEvent.AXIS_RX, MotionEvent.AXIS_RY);
    }

    private static int horizontalAxis(boolean right, boolean alternate) {
        return !right ? MotionEvent.AXIS_X : alternate ? MotionEvent.AXIS_RX : MotionEvent.AXIS_Z;
    }

    private static int verticalAxis(boolean right, boolean alternate) {
        return !right ? MotionEvent.AXIS_Y : alternate ? MotionEvent.AXIS_RY : MotionEvent.AXIS_RZ;
    }

    public static float previewLength(MotionEvent event, boolean right) {
        boolean alternate = right && alternateRightAxes(event.getDevice());
        float x = event.getAxisValue(horizontalAxis(right, alternate));
        float y = event.getAxisValue(verticalAxis(right, alternate));
        return Math.min(1f, (float) Math.hypot(x, y));
    }

    public boolean ownsAxis(int index) {
        return index / 2 == (right ? 1 : 0);
    }

    public void update(MotionEvent event, GamepadState state) {
        // The pad that moved the shared cursor owns it until release or disconnect.
        // Idle axes from another pad must not recenter it or change the cached axis map.
        if (displaced && deviceId != event.getDeviceId()) return;
        if (deviceId != event.getDeviceId()) {
            deviceId = event.getDeviceId();
            boolean alternate = right && alternateRightAxes(event.getDevice());
            axisX = horizontalAxis(right, alternate);
            axisY = verticalAxis(right, alternate);
        }
        // Consume only the selected stick. The other stick and hat keep their usual bindings.
        if (right) state.thumbRX = state.thumbRY = 0;
        else state.thumbLX = state.thumbLY = 0;
        move(event.getAxisValue(axisX), event.getAxisValue(axisY));
    }

    void move(float x, float y) {
        float length = (float) Math.hypot(x, y);
        if (length <= settings.getDeadZone()) {
            // Unrelated button/hat events must not pull a manually moved cursor back.
            if (displaced) restoreCursor();
            return;
        }
        ScreenInfo screen = server.getEffectiveScreenInfo();
        // Capture once, before injecting movement. Re-reading on every event would accumulate offsets.
        if (!displaced && settings.getReturnMode() == StickReturnMode.FREE) {
            originX = server.pointer.getClampedX();
            originY = server.pointer.getClampedY();
        }
        float pixels = ((Math.min(screen.width, screen.height) - 1) / 2) * settings.getRadius();
        float scale = pixels * settings.response(length) / length;
        moveFromOrigin(screen, Math.round(x * scale), Math.round((invert ? -y : y) * scale));
        displaced = true;
    }
}
