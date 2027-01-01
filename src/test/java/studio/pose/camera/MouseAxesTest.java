package studio.pose.camera;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static studio.pose.camera.MouseAxes.Axis.*;

class MouseAxesTest {
    @TempDir Path game;
    @Test void everyModeAndAxisIsIndependentAndPersists() {
        var axes = new MouseAxes();
        axes.load(game);
        for (var axis : values()) {
            assertEquals(2, axes.apply(axis, 2));
            assertTrue(axes.toggle(axis));
            var read = new MouseAxes();
            read.load(game);
            for (var other : values()) assertEquals(axis==other ? 4 : -4, read.apply(other,-4));
            assertTrue(axes.toggle(axis));
        }
    }

    @Test void freeLookAndPanUseSeparateSignsAndKeepPitchLimits() {
        var axes = MouseAxes.INSTANCE;
        axes.load(game);
        CameraController camera = new CameraController();
        camera.lookAdjusted(10,10);
        assertEquals(1.5f,camera.pitch);
        assertEquals(1.5f,camera.yaw);
        axes.toggle(FLY_X);
        axes.toggle(PAN_Y);
        camera.lookAdjusted(10,9999);
        assertEquals(0,camera.yaw);
        assertEquals(90,camera.pitch);
        camera.pitch=0;
        camera.pan(10,10);
        assertEquals(-0.2,camera.x,1e-6);
        assertEquals(-0.2,camera.y,1e-6);
        axes.toggle(PAN_X);
        axes.toggle(FLY_Y);
        camera.pan(10,-10);
        assertEquals(0,camera.x,1e-6);
        assertEquals(0,camera.y,1e-6);
        camera.lookAdjusted(0,9999);
        assertEquals(-90,camera.pitch);
        camera.zoom(2);
        assertEquals(66,camera.fov);
    }
}
