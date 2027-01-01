package studio.pose.verification;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.*;
import studio.pose.client.*;
import studio.pose.data.ActorTransform;
import studio.pose.server.FreezeService;
import static net.minecraft.world.entity.EquipmentSlot.*;

@GameTestHolder("posefixtures")
@PrefixGameTestTemplate(false)
public final class EquipmentRun {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS,"posefixtures");
    private static final RegistryObject<Item> PROP = ITEMS.register("sample",()->new Item(new Item.Properties()));

    @GameTest(template="wardrobe")
    public static void wardrobe(GameTestHelper test) {
        var level=test.getLevel();
        var stand=test.spawn(EntityType.ARMOR_STAND,1,1,1);
        var owner=new FakePlayer(level,new GameProfile(UUID.randomUUID(),"StudioTest")) {
            @Override public boolean hasPermissions(int required) {return required<=2;}
        };
        owner.setPos(stand.position());
        var guest=new FakePlayer(level,new GameProfile(UUID.randomUUID(),"GuestTest")) {
            @Override public boolean hasPermissions(int required) {return false;}
        };
        test.assertTrue(!FreezeService.begin(guest).isEmpty(),"guest denied");
        test.assertTrue(FreezeService.begin(owner).isEmpty(),"operator entry");
        ItemStack main=new ItemStack(PROP.get(),7);
        main.getOrCreateTag().putString("variant","sample");
        ItemStack off=new ItemStack(Items.SHIELD);
        off.setDamageValue(17);
        stand.setItemSlot(MAINHAND,main.copy());
        stand.setItemSlot(OFFHAND,off.copy());
        stand.setItemSlot(HEAD,new ItemStack(Items.IRON_HELMET));
        var id=stand.getUUID();
        var actor=new ActorState(id,new ActorTransform(stand.getX(),stand.getY(),stand.getZ(),0,0));
        actor.frozen=true;
        var entry=SceneCatalog.itemEntry(main);
        for (int pass=0;pass<2;pass++) {
            test.assertTrue(FreezeService.acquire(owner,id).isEmpty(),"freeze actor");
            test.assertTrue(stand.getMainHandItem().isEmpty() && stand.getOffhandItem().isEmpty(),"detached hands");
            test.assertTrue(FreezeService.placedEntries(owner).size()==2,"two original props");
            var preview=actor.equipment;
            test.assertTrue(preview.equip(stand,MAINHAND,entry.source().stack()),"mod stack");
            test.assertTrue(preview.equip(stand,OFFHAND,off),"off hand");
            var undo=preview.snapshot();
            test.assertTrue(preview.equip(stand,HEAD,new ItemStack(Items.DIAMOND_HELMET)),"helmet");
            test.assertTrue(!preview.equip(stand,FEET,new ItemStack(Items.DIAMOND_HELMET)),"wrong slot rejected");
            EquipmentPreview.during(stand,actor,()->{
                ItemStack copy=EquipmentPreview.lookup(stand,MAINHAND);
                test.assertTrue(copy.getCount()==1 && "sample".equals(copy.getTag().getString("variant")),"mod variant");
                copy.shrink(1);
                test.assertTrue(EquipmentPreview.lookup(stand,MAINHAND).getCount()==1,"copy isolation");
                test.assertTrue(EquipmentPreview.lookup(stand,HEAD).is(Items.DIAMOND_HELMET),"preview armor");
                test.assertTrue(EquipmentPreview.lookup(stand,OFFHAND).getDamageValue()==17,"offhand data");
                test.assertTrue(EquipmentPreview.lookup(owner,HEAD)==null,"isolated by actor");
                return null;
            });
            undo.run();
            try {
                EquipmentPreview.during(stand,actor,()->{
                    test.assertTrue(EquipmentPreview.lookup(stand,HEAD)==null,"undo");
                    throw new IllegalStateException("test renderer");
                });
            } catch (IllegalStateException expected) { if (!"test renderer".equals(expected.getMessage())) throw expected; }
            test.assertTrue(EquipmentPreview.lookup(stand,MAINHAND)==null,"renderer cleanup");
            test.assertTrue(stand.getMainHandItem().isEmpty() && stand.getItemBySlot(HEAD).is(Items.IRON_HELMET),"original slots isolated");
            preview.clear();
            if (pass==0) FreezeService.release(owner,id);
            else FreezeService.end(owner.getUUID());
            test.assertTrue(!FreezeService.frozen(stand) && FreezeService.placedEntries(owner).isEmpty(),"props removed");
            test.assertTrue(ItemStack.matches(stand.getMainHandItem(),main) && ItemStack.matches(stand.getOffhandItem(),off),"full hand restoration");
            test.assertTrue(owner.getInventory().isEmpty(),"no inventory copies");
        }
        PlayerEquipmentCheck.run(test,owner,main,off);
        boolean curios=net.minecraftforge.fml.ModList.get().isLoaded("curios");
        test.assertTrue(curios==Boolean.getBoolean("posestudio.curiosTest"),"expected Curios load state");
        test.assertTrue(CuriosVersion.available()==curios,"Curios integration gate");
        if (curios) CurioCheck.run(test,owner,main);
        test.succeed();
    }
}
