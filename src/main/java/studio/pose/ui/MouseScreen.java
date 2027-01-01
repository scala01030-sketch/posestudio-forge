package studio.pose.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import studio.pose.camera.MouseAxes;
import studio.pose.camera.MouseAxes.Axis;

public final class MouseScreen extends Screen {
    private final Screen parent;
    private final MouseAxes axes = MouseAxes.INSTANCE;
    private boolean saved = true;

    public MouseScreen(Screen parent) {
        super(Component.translatable("posestudio.mouse.title"));
        this.parent = parent;
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override protected void init() {
        int x = width/2, y = height/2-48;
        for (Axis axis : Axis.values()) {
            int index = axis.ordinal();
            addRenderableWidget(Button.builder(label(axis), b -> {
                saved = axes.toggle(axis);
                b.setMessage(label(axis));
            }).bounds(x+index%2*68, y+index/2*25, 65, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
            .bounds(x-55, y+100, 110, 20).build());
    }
    private Component label(Axis axis) {
        return Component.literal(axis.name().endsWith("X") ? "X  " : "Y  ")
            .append(Component.translatable(axes.enabled(axis) ? "options.on" : "options.off"));
    }
    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = width/2, y = height/2-48;
        g.fill(x-150,y-34,x+150,y+126,0xf218202c);
        g.drawCenteredString(font,title,x,y-23,0xffffd878);
        String[] modes = {"fly","rotate","pan"};
        for (int i=0; i<3; i++) g.drawString(font,Component.translatable("posestudio.mouse."+modes[i]),x-138,y+6+i*25,0xffeeeeee,false);
        g.drawCenteredString(font,Component.translatable(saved ? "posestudio.mouse.note" : "posestudio.mouse.error"),x,y+80,0xffbdd5ef);
        super.render(g,mx,my,delta);
    }
}
