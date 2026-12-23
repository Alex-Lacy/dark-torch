package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.BinahMobs;
import darktorch.abyss.mob.Ferryman;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What Da'at's islands and the Ferryman's boat do underfoot. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class DaatGameTests {
    private DaatGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        // A development client can't be sent these; see DarkTorchGameTests.
        if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("daat"));
        add(event, env, "doubts_hold_nothing", DaatGameTests::doubts);
        add(event, env, "ferryman_boards", DaatGameTests::boards);
        add(event, env, "lost_ferryman_leaves", DaatGameTests::lost);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "daat_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static void doubts(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        for (var holder : java.util.List.of(AbyssBlocks.DOUBT_EARTH, AbyssBlocks.DOUBT_STONE, AbyssBlocks.DOUBT_LOG, AbyssBlocks.DOUBT_LEAVES, AbyssBlocks.DOUBT_PLANKS, AbyssBlocks.DOUBT_CHEST, AbyssBlocks.DOUBT_LANTERN, AbyssBlocks.DOUBT_BUSH)) {
            var block = holder.get();
            helper.setBlock(at, block);
            var pos = helper.absolutePos(at);
            check(helper, helper.getBlockState(at).getCollisionShape(helper.getLevel(), pos).isEmpty(), "a doubt is solid: " + block);
        }
        helper.succeed();
    }

    /** Anywhere but Binah he asks nothing. You're aboard, he casts off, and you can still change your mind. */
    private static void boards(GameTestHelper helper) {
        Ferryman f = helper.spawn(BinahMobs.FERRYMAN.get(), new BlockPos(1, 1, 1));
        f.moor(f.position(), 0);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(f.position().add(0, 0, -3));
        check(helper, f.canBeCollidedWith(player), "you can walk through the boat");
        f.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        check(helper, player.getVehicle() == f, "he didn't take a passenger");
        check(helper, f.state() == Ferryman.State.CAST_OFF, "he didn't cast off");
        player.stopRiding();
        check(helper, player.getVehicle() == null, "you couldn't get out before he rowed");
        helper.succeedWhen(() -> check(helper, f.state() == Ferryman.State.WAIT, "he rowed off empty"));
    }

    /** One who has no pier, such as one loaded out of a save, goes. */
    private static void lost(GameTestHelper helper) {
        Ferryman f = helper.spawn(BinahMobs.FERRYMAN.get(), new BlockPos(1, 1, 1));
        helper.succeedWhen(() -> check(helper, f.isRemoved(), "a boat with no pier stayed"));
    }
}
