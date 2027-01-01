package studio.pose.ui;

import java.nio.file.Path;
import net.minecraft.client.gui.components.Button;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import studio.pose.camera.MouseAxes;
import static org.junit.jupiter.api.Assertions.*;

class MouseScreenTest {
    @Test void buttonsUpdateTheMatchingAxis(@TempDir Path game) {
        MouseAxes.INSTANCE.load(game);
        MouseScreen screen = new MouseScreen(null);
        screen.init();
        assertEquals(7,screen.children().size());
        for (var axis : MouseAxes.Axis.values()) {
            Button button = (Button)screen.children().get(axis.ordinal());
            var before = button.getMessage();
            button.onPress();
            assertNotEquals(before,button.getMessage());
            MouseAxes saved = new MouseAxes();
            saved.load(game);
            for (var other : MouseAxes.Axis.values()) assertEquals(axis==other,saved.enabled(other));
            button.onPress();
            assertEquals(before,button.getMessage());
        }
    }
}
