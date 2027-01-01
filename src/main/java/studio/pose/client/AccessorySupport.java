package studio.pose.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;

// Keep every type from the optional API behind the loader check.
public final class AccessorySupport {
    private AccessorySupport() {}
    public static boolean available() {
        return CuriosVersion.available();
    }
    static void install(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            if (event.getPlayerSkin(skin) instanceof PlayerRenderer player)
                player.addLayer(new CurioPreviewLayer(player));
        }
    }
    public static boolean tryPreview(LivingEntity entity, EquipmentPreview preview, ItemStack stack) {
        return available() && entity instanceof AbstractClientPlayer player &&
            CurioPreviewLayer.select(player,preview,stack);
    }
}
