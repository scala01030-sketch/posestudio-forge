package studio.pose.client;

import java.util.EnumMap;
import java.util.function.Supplier;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;

// Only the current renderer sees the preview. Never install a stack on the entity.
public final class EquipmentPreview {
    private record Frame(Entity entity, EquipmentPreview preview) {}
    private static final ThreadLocal<Frame> CURRENT = new ThreadLocal<>();
    private final EnumMap<EquipmentSlot, ItemStack> gear = new EnumMap<>(EquipmentSlot.class);
    final java.util.Map<CurioSlot,ItemStack> accessories = new java.util.LinkedHashMap<>();
    public record CurioSlot(String id, int index) {}

    public static <T> T during(Entity entity, ActorState actor, Supplier<T> draw) {
        Frame previous = CURRENT.get();
        if (actor.equipment.gear.isEmpty() && previous == null) return draw.get();
        CURRENT.set(new Frame(entity, actor.equipment));
        try { return draw.get(); }
        finally {
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
    }

    public static ItemStack lookup(Object entity, EquipmentSlot slot) {
        Frame frame = CURRENT.get();
        if (frame == null || frame.entity != entity) return null;
        ItemStack stack = frame.preview.gear.get(slot);
        return stack == null ? null : stack.copy();
    }

    public void clear() {
        gear.clear();
        accessories.clear();
    }

    public Runnable snapshot() {
        var saved = new EnumMap<>(gear);
        var extras = new java.util.LinkedHashMap<>(accessories);
        return () -> {
            clear();
            gear.putAll(saved);
            accessories.putAll(extras);
        };
    }

    public static boolean compatible(LivingEntity entity, EquipmentSlot slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) return true;
        return stack.canEquip(slot, entity);
    }

    public boolean equip(LivingEntity entity, EquipmentSlot slot, ItemStack stack) {
        if (!compatible(entity,slot,stack)) return false;
        put(slot,stack);
        return true;
    }

    void put(EquipmentSlot slot, ItemStack stack) {
        gear.put(slot, stack.copyWithCount(1));
    }
}
