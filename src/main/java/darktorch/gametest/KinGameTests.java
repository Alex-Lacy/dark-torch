package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Malkuth;
import darktorch.abyss.kin.MalkuthMobs;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The one trick of each reskinned creature (darktorch.abyss.kin). */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class KinGameTests {
    private KinGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("kin"));
        add(event, env, "snuffer_puts_lights_out", KinGameTests::snuffer);
        add(event, env, "pitch_creeper_leaves_fire", KinGameTests::pitch);
        add(event, env, "torch_eater_goes_for_the_torch", KinGameTests::eater);
        add(event, env, "blind_archer_shoots_the_torch_out", KinGameTests::archer);
        add(event, env, "lamp_bearer_carries_its_light", KinGameTests::bearer);
        add(event, env, "dark_walker_stops_in_the_light", KinGameTests::walker);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "kin_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 14), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static void floor(GameTestHelper helper, int r) {
        // The far corners can lie in chunks the test itself doesn't keep ticking.
        for (int x : new int[] {-r, r}) for (int z : new int[] {-r, r}) {
            BlockPos at = helper.absolutePos(new BlockPos(x, 0, z));
            helper.getLevel().setChunkForced(at.getX() >> 4, at.getZ() >> 4, true);
        }
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            for (int y = 1; y < 5; y++) helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
        }
    }

    private static BlockPos torch(GameTestHelper helper, int x, int z) {
        BlockPos at = new BlockPos(x, 1, z);
        helper.setBlock(at, Blocks.TORCH);
        Malkuth.light(helper.getLevel(), helper.absolutePos(at), 100000);
        return at;
    }

    private static void snuffer(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos near = torch(helper, 6, 0);
        helper.setBlock(new BlockPos(-5, 1, 2), Blocks.LANTERN);
        MalkuthMobs.Snuffer s = helper.spawn(MalkuthMobs.SNUFFER.get(), new BlockPos(0, 1, 0));
        s.ignite();
        helper.succeedWhen(() -> {
            check(helper, s.isRemoved(), "it should have gone");
            check(helper, helper.getBlockState(near).is(AbyssBlocks.SPENT_TORCH.get()), "the torch should be out");
            check(helper, helper.getBlockState(new BlockPos(-5, 1, 2)).isAir(), "the lantern should have dropped");
            check(helper, helper.getBlockState(new BlockPos(0, 0, 0)).is(Blocks.STONE), "it shouldn't have broken the ground");
        });
    }

    private static void pitch(GameTestHelper helper) {
        floor(helper, 5);
        MalkuthMobs.PitchCreeper s = helper.spawn(MalkuthMobs.PITCH_CREEPER.get(), new BlockPos(0, 1, 0));
        s.ignite();
        helper.succeedWhen(() -> {
            int n = 0;
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (helper.getBlockState(new BlockPos(x, 1, z)).is(AbyssBlocks.SPILT_PITCH.get())) n++;
            check(helper, n > 12, "only " + n + " of pitch");
        });
    }

    private static void eater(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos at = torch(helper, 6, 1);
        MalkuthMobs.TorchEater s = helper.spawn(MalkuthMobs.TORCH_EATER.get(), new BlockPos(-5, 1, 0));
        helper.succeedWhen(() -> {
            check(helper, helper.getBlockState(at).isAir(), "the torch is still there");
            check(helper, s.eaten() == 1, "it should have it inside it");
        });
    }

    private static void archer(GameTestHelper helper) {
        floor(helper, 7);
        BlockPos at = torch(helper, 6, 0);
        MalkuthMobs.BlindArcher s = helper.spawn(MalkuthMobs.BLIND_ARCHER.get(), new BlockPos(-6, 1, 0));
        s.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW));
        helper.succeedWhen(() -> check(helper, helper.getBlockState(at).is(AbyssBlocks.SPENT_TORCH.get()), "the torch still burns"));
    }

    private static boolean lit(GameTestHelper helper) {
        for (BlockPos p : BlockPos.betweenClosed(-4, 1, -4, 4, 4, 4)) if (helper.getBlockState(p).is(AbyssBlocks.PASSING_LIGHT.get())) return true;
        return false;
    }

    private static void bearer(GameTestHelper helper) {
        floor(helper, 4);
        MalkuthMobs.LampBearer s = helper.spawn(MalkuthMobs.LAMP_BEARER.get(), new BlockPos(0, 1, 0));
        s.setNoAi(true);
        helper.runAfterDelay(30, () -> {
            check(helper, lit(helper), "there should be a light by its face");
            s.discard();
            helper.succeedWhen(() -> check(helper, !lit(helper), "the light should have gone with it"));
        });
    }

    private static void walker(GameTestHelper helper) {
        floor(helper, 6);
        MalkuthMobs.DarkWalker s = helper.spawn(MalkuthMobs.DARK_WALKER.get(), new BlockPos(0, 1, 0));
        helper.runAfterDelay(5, () -> {
            check(helper, !s.caught(), "nothing's shining on it");
            helper.getLevel().setBlock(helper.absolutePos(new BlockPos(3, 1, 0)), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_ALL);
            helper.succeedWhen(() -> check(helper, s.caught(), "the light should have caught it"));
        });
    }
}
