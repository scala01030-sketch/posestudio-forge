package studio.pose.verification;

import studio.pose.server.FreezeService;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;

public final class PlayerEquipmentCheck {
    public static void run(GameTestHelper test, FakePlayer player, ItemStack main, ItemStack off) {
        var inventory=player.getInventory();
        inventory.selected=3;
        inventory.setItem(3,main.copy());
        inventory.setItem(40,off.copy());
        inventory.setItem(4,new ItemStack(Items.APPLE,12));
        inventory.setItem(39,new ItemStack(Items.IRON_HELMET));
        var before=inventory.save(new net.minecraft.nbt.ListTag());
        test.getLevel().addNewPlayer(player);
        test.assertTrue(FreezeService.begin(player).isEmpty(),"fake player session");
        test.assertTrue(FreezeService.acquire(player,player.getUUID()).isEmpty(),"player freeze");
        test.assertTrue(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty(),"player hands detached");
        inventory.selected=4;
        FreezeService.end(player.getUUID());
        FreezeService.end(player.getUUID());
        test.assertTrue(before.equals(inventory.save(new net.minecraft.nbt.ListTag())),"player inventory restored exactly once");
    }
}
