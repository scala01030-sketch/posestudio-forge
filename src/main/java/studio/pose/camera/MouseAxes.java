package studio.pose.camera;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Properties;

public final class MouseAxes {
    public enum Axis { FLY_X, FLY_Y, ROTATE_X, ROTATE_Y, PAN_X, PAN_Y }
    public static final MouseAxes INSTANCE = new MouseAxes();
    private final EnumSet<Axis> inverted = EnumSet.noneOf(Axis.class);
    private Path file;

    public void load(Path game) {
        Path config = game.resolve("config/posestudio-mouse.properties");
        if (config.equals(file)) return;
        file = config;
        inverted.clear();
        if (!Files.exists(file)) return;
        Properties data = new Properties();
        try (var input = Files.newInputStream(file)) {
            data.load(input);
            for (Axis axis : Axis.values())
                if (Boolean.parseBoolean(data.getProperty(axis.name()))) inverted.add(axis);
        } catch (IOException | IllegalArgumentException e) {
            com.mojang.logging.LogUtils.getLogger().warn("Cannot read {}", file, e);
        }
    }

    public boolean enabled(Axis axis) { return inverted.contains(axis); }
    public double apply(Axis axis, double value) { return enabled(axis) ? -value : value; }

    public boolean toggle(Axis axis) {
        if (!inverted.remove(axis)) inverted.add(axis);
        Properties data = new Properties();
        for (Axis key : Axis.values()) data.setProperty(key.name(), Boolean.toString(enabled(key)));
        try {
            Files.createDirectories(file.getParent());
            try (var out = Files.newOutputStream(file)) { data.store(out, "Pose Studio mouse inversion"); }
            return true;
        } catch (IOException e) {
            com.mojang.logging.LogUtils.getLogger().warn("Cannot save {}", file, e);
            return false;
        }
    }
}
