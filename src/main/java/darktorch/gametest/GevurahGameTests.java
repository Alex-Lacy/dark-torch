package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.BladeBlock;
import darktorch.abyss.Gevurah;
import darktorch.abyss.mob.GevurahMobs;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Hot ground, hot air, blades, blood chests and what gets up again in Gevurah. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class GevurahGameTests {
    private GevurahGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        // A development client can't be sent these; see DarkTorchGameTests.
        if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("gevurah"));
        add(event, env, "brimstone_waits", GevurahGameTests::brimstone);
        add(event, env, "air_lifts", GevurahGameTests::lifts);
        add(event, env, "blade_point_pierces", GevurahGameTests::pierces);
        add(event, env, "blood_chest_shuts_out_hoppers", GevurahGameTests::hopper);
        add(event, env, "golachab_drops_nothing", GevurahGameTests::golachab);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "gevurah_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** Two seconds on the crust are free. The third isn't. */
    private static void brimstone(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 0, 1), AbyssBlocks.BRIMSTONE.get());
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
        helper.runAfterDelay(30, () -> check(helper, pig.getHealth() == pig.getMaxHealth(), "the crust burnt at once"));
        helper.runAfterDelay(90, () -> {
            check(helper, pig.getHealth() < pig.getMaxHealth(), "the crust never burnt");
            helper.succeed();
        });
    }

    /** What hot air does settles at the speed it's meant to, whatever is in it. */
    private static void lifts(GameTestHelper helper) {
        for (var type : java.util.List.of(EntityTypes.PIG, EntityTypes.CHICKEN, EntityTypes.VILLAGER)) {
            var e = helper.spawnWithNoFreeWill(type, new BlockPos(1, 1, 1));
            double v = -1;
            for (int i = 0; i < 60; i++) {
                e.setDeltaMovement(0, v, 0);
                Gevurah.lift(e);
                double up = e.getDeltaMovement().y;
                if (i == 59) check(helper, Math.abs(up - Gevurah.RISE) < 0.01, type + " rises at " + up);
                v = (up - e.getGravity()) * 0.98;
            }
            e.discard();
        }
        helper.succeed();
    }

    private static void pierces(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 0, 1);
        helper.setBlock(at, AbyssBlocks.BLADE.get().defaultBlockState().setValue(BladeBlock.TIP, true));
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
        var level = helper.getLevel();
        BlockPos real = helper.absolutePos(at);
        level.getBlockState(real).getBlock().fallOn(level, level.getBlockState(real), real, pig, 5);
        check(helper, pig.getHealth() <= pig.getMaxHealth() - 6, "the point only did " + (pig.getMaxHealth() - pig.getHealth()));
        helper.succeed();
    }

    private static void hopper(GameTestHelper helper) {
        BlockPos chest = new BlockPos(1, 2, 1), below = new BlockPos(1, 1, 1);
        helper.setBlock(chest, AbyssBlocks.BLOOD_CHEST.get());
        helper.setBlock(below, Blocks.HOPPER);
        ((net.minecraft.world.Container) helper.getLevel().getBlockEntity(helper.absolutePos(chest))).setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
        helper.runAfterDelay(30, () -> {
            check(helper, ((HopperBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(below))).isEmpty(), "a hopper got in without paying");
            helper.succeed();
        });
    }

    /** What gets up again burns without being hurt by it, and leaves nothing the second time. */
    private static void golachab(GameTestHelper helper) {
        var level = helper.getLevel();
        var at = net.minecraft.world.phys.Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1)));
        var m = Gevurah.rise(level, GevurahMobs.HUSK.get(), at, 0);
        check(helper, m != null && Gevurah.burner(m), "nothing got up");
        m.setNoAi(true);
        m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
        m.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 2);
        m.kill(level);
        helper.runAfterDelay(25, () -> {
            helper.assertEntityNotPresent(EntityTypes.ITEM);
            helper.succeed();
        });
    }
}
