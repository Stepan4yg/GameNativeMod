package com.winlator.inputcontrols;

import android.view.InputDevice;
import android.view.MotionEvent;
import com.winlator.xserver.ScreenInfo;
import com.winlator.xserver.XServer;

/** Maps a physical stick to an absolute position relative to the cursor at the start of each deflection. */
public final class DirectStickInput {
    private final XServer server;
    private final boolean right;
    private final float radius;
    private final float zone;
    private final boolean invert;
    private int deviceId = -1;
    private int axisX, axisY;
    private int originX, originY;
    private boolean displaced;

    public DirectStickInput(XServer server, boolean right, float radius, float zone, boolean invert) {
        this.server = server;
        this.right = right;
        this.radius = radius;
        this.zone = zone;
        this.invert = invert;
    }

    private void restoreCursor() {
        server.injectPointerMove(originX, originY);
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

    public boolean ownsAxis(int index) {
        return index / 2 == (right ? 1 : 0);
    }

    public void update(MotionEvent event, GamepadState state) {
        // The pad that moved the shared cursor owns it until release or disconnect.
        // Idle axes from another pad must not recenter it or change the cached axis map.
        if (displaced && deviceId != event.getDeviceId()) return;
        if (deviceId != event.getDeviceId()) {
            deviceId = event.getDeviceId();
            InputDevice device = event.getDevice();
            boolean alternate = right && !pair(device, MotionEvent.AXIS_Z, MotionEvent.AXIS_RZ)
                    && pair(device, MotionEvent.AXIS_RX, MotionEvent.AXIS_RY);
            axisX = !right ? MotionEvent.AXIS_X : alternate ? MotionEvent.AXIS_RX : MotionEvent.AXIS_Z;
            axisY = !right ? MotionEvent.AXIS_Y : alternate ? MotionEvent.AXIS_RY : MotionEvent.AXIS_RZ;
        }
        // Consume only the selected stick. The other stick and hat keep their usual bindings.
        if (right) state.thumbRX = state.thumbRY = 0;
        else state.thumbLX = state.thumbLY = 0;
        move(event.getAxisValue(axisX), event.getAxisValue(axisY));
    }

    void move(float x, float y) {
        float length = (float) Math.hypot(x, y);
        if (length <= zone) {
            // Unrelated button/hat events must not pull a manually moved cursor back.
            if (displaced) restoreCursor();
            return;
        }
        ScreenInfo screen = server.getEffectiveScreenInfo();
        // Capture once, before injecting movement. Re-reading on every event would accumulate offsets.
        if (!displaced) {
            originX = server.pointer.getClampedX();
            originY = server.pointer.getClampedY();
        }
        float pixels = ((Math.min(screen.width, screen.height) - 1) / 2) * radius;
        float scale = pixels * (Math.min(length, 1f) - zone) / (1f - zone) / length;
        int targetX = originX + Math.round(x * scale);
        int targetY = originY + Math.round((invert ? -y : y) * scale);
        server.injectPointerMove(
                Math.max(0, Math.min(screen.width - 1, targetX)),
                Math.max(0, Math.min(screen.height - 1, targetY)));
        displaced = true;
    }
}
