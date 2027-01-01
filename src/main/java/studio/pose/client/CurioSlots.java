package studio.pose.client;

import net.minecraft.world.item.ItemStack;
import studio.pose.client.EquipmentPreview.CurioSlot;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public final class CurioSlots {
    private CurioSlots() {}
    // Respect hidden slots and cosmetic items. Real stacks always take priority.
    static boolean vacant(ICurioStacksHandler slots, int i) {
        var cosmetic = slots.getCosmeticStacks();
        return i < slots.getSlots() && i < slots.getRenders().size() && slots.getRenders().get(i)
            && slots.getStacks().getStackInSlot(i).isEmpty()
            && (i >= cosmetic.getSlots() || cosmetic.getStackInSlot(i).isEmpty());
    }

    public static boolean select(net.minecraft.world.entity.LivingEntity player, EquipmentPreview preview, ItemStack stack) {
        if (stack.isEmpty()) return false;
        var inventory = CuriosApi.getCuriosInventory(player).resolve().orElse(null);
        if (inventory == null) return false;
        for (var entry : inventory.getCurios().entrySet()) {
            var slots = entry.getValue();
            for (int i=0; i<slots.getSlots(); i++) {
                var key = new CurioSlot(entry.getKey(),i);
                if (preview.accessories.containsKey(key) || !vacant(slots,i)) continue;
                var context = new SlotContext(key.id(),player,i,false,true);
                if (!CuriosApi.isStackValid(context,stack) || !slots.getStacks().isItemValid(i,stack)) continue;
                var curio = CuriosApi.getCurio(stack).resolve();
                if (curio.isPresent() && !curio.get().canEquip(context)) continue;
                preview.accessories.put(key,stack.copyWithCount(1));
                return true;
            }
        }
        return false;
    }
}
