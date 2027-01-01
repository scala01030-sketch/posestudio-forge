package studio.pose.verification;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import studio.pose.client.*;
import top.theillusivec4.curios.api.CuriosApi;

final class CurioCheck {
    static void run(GameTestHelper test, FakePlayer player, ItemStack sample) {
        var slots=CuriosApi.getCuriosInventory(player).resolve().orElseThrow()
            .getStacksHandler("posecheck").orElseThrow().getStacks();
        test.assertTrue(slots.getSlots()==1 && slots.getStackInSlot(0).isEmpty(),"single free slot");
        var preview=new EquipmentPreview();
        test.assertTrue(!CurioSlots.select(player,preview,new ItemStack(Items.APPLE)),"invalid accessory denied");
        test.assertTrue(CurioSlots.select(player,preview,sample),"valid accessory accepted");
        test.assertTrue(!CurioSlots.select(player,preview,sample),"no duplicate preview");
        test.assertTrue(slots.getStackInSlot(0).isEmpty(),"preview never changes real slot");
        preview.clear();
        slots.setStackInSlot(0,sample.copyWithCount(1));
        test.assertTrue(!CurioSlots.select(player,preview,sample),"occupied slot protected");
        test.assertTrue(slots.getStackInSlot(0).is(sample.getItem()),"original accessory retained");
        System.out.println("POSE_CURIO_TEST passed");
    }
}
