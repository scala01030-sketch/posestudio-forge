package studio.pose.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

final class CurioPreviewLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final PlayerRenderer parent;
    CurioPreviewLayer(PlayerRenderer parent) {
        super(parent);
        this.parent = parent;
    }

    static boolean select(AbstractClientPlayer player, EquipmentPreview preview, ItemStack stack) {
        return CuriosRendererRegistry.getRenderer(stack.getItem()).isPresent()
            && CurioSlots.select(player,preview,stack);
    }

    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                  float swing, float amount, float partial, float age, float yaw, float pitch) {
        var s = StudioState.INSTANCE;
        if (!s.active) return;
        var actor = s.actors.get(player.getUUID());
        if (actor==null || !actor.frozen || actor.equipment.accessories.isEmpty()) return;
        var entries = actor.equipment.accessories.entrySet().iterator();
        while (entries.hasNext()) {
            var entry = entries.next();
            var key = entry.getKey();
            try {
                var inventory = CuriosApi.getCuriosInventory(player).resolve().orElse(null);
                if (inventory==null) continue;
                var slots = inventory.getCurios().get(key.id());
                if (slots==null || !CurioSlots.vacant(slots,key.index())) continue;
                var context = new SlotContext(key.id(),player,key.index(),false,true);
                var stack = entry.getValue().copy();
                var renderer = CuriosRendererRegistry.getRenderer(stack.getItem());
                if (renderer.isEmpty() || !CuriosApi.isStackValid(context,stack)) continue;
                pose.pushPose();
                try {
                    renderer.get().render(stack,context,pose,parent,buffers,light,swing,amount,partial,age,yaw,pitch);
                } finally { pose.popPose(); }
            } catch (RuntimeException | LinkageError error) {
                entries.remove();
                com.mojang.logging.LogUtils.getLogger().warn("Curio preview failed at {}",key,error);
                s.message=net.minecraft.network.chat.Component.translatable("posestudio.equip.failed");
            }
        }
    }
}
