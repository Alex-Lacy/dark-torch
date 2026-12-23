package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.GateBlock;
import darktorch.endgame.Endgame;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The way into the Abyss: what makes a ring, what lights it and what puts it out. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class GateGameTests {
    private static final int[][] RING = {{3, -1}, {3, 0}, {3, 1}, {-3, -1}, {-3, 0}, {-3, 1}, {-1, 3}, {0, 3}, {1, 3}, {-1, -3}, {0, -3}, {1, -3}, {2, 2}, {2, -2}, {-2, 2}, {-2, -2}};

    private GateGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        // A development client can't be sent these; see DarkTorchGameTests.
        if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("gates"));
        add(event, env, "opens_and_goes_out", GateGameTests::opens);
        add(event, env, "needs_a_whole_ring", GateGameTests::broken);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "gate_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    @SuppressWarnings("removal")
    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.connection.markClientLoaded();
        p.setGameMode(GameType.SURVIVAL);
        p.snapTo(helper.absoluteVec(new Vec3(1.5, 3, -2.5)));
        return p;
    }

    /** A floor with a ring laid on it, all but the last few stones. */
    private static BlockPos ring(GameTestHelper helper, int missing) {
        BlockPos middle = helper.absolutePos(new BlockPos(1, 2, 1));
        ServerLevel level = helper.getLevel();
        for (BlockPos p : BlockPos.betweenClosed(middle.offset(-4, -1, -4), middle.offset(4, -1, 4))) level.setBlock(p, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
        for (BlockPos p : BlockPos.betweenClosed(middle.offset(-4, 0, -4), middle.offset(4, 1, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        for (int i = missing; i < RING.length; i++) level.setBlock(middle.offset(RING[i][0], 0, RING[i][1]), Blocks.CRYING_OBSIDIAN.defaultBlockState(), Block.UPDATE_ALL);
        return middle;
    }

    /** Right-clicks the floor inside the ring, off its middle. */
    private static void use(ServerPlayer p, BlockPos middle, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos floor = middle.offset(1, -1, 0);
        p.gameMode.useItemOn(p, p.level(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
    }

    private static int gates(ServerLevel level, BlockPos middle) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(middle.offset(-2, 0, -2), middle.offset(2, 0, 2))) if (level.getBlockState(p).is(AbyssBlocks.GATE.get())) n++;
        return n;
    }

    private static void broken(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        BlockPos middle = ring(helper, 1);
        ItemStack core = new ItemStack(Endgame.ANGEL_CORE.get());
        use(p, middle, core);
        check(helper, core.getCount() == 1 && helper.getLevel().getBlockState(middle).isAir(), "a ring with a stone missing shouldn't take the core");
        // Whole when the core goes in, broken before it's struck.
        ring(helper, 0);
        use(p, middle, core);
        check(helper, core.isEmpty() && helper.getLevel().getBlockState(middle).is(AbyssBlocks.SET_CORE.get()), "a whole ring should take the core");
        helper.getLevel().removeBlock(middle.offset(3, 0, 0), false);
        use(p, middle, new ItemStack(ModBlocks.ABYSSAL_STRIKER.get()));
        check(helper, gates(helper.getLevel(), middle) == 0 && helper.getLevel().getBlockState(middle).is(AbyssBlocks.SET_CORE.get()), "a broken ring shouldn't light, or cost the core");
        p.level().getServer().getPlayerList().remove(p);
        helper.succeed();
    }

    private static void opens(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        ServerLevel level = helper.getLevel();
        BlockPos middle = ring(helper, 0);
        use(p, middle, new ItemStack(Endgame.ANGEL_CORE.get()));
        ItemStack striker = new ItemStack(ModBlocks.ABYSSAL_STRIKER.get());
        use(p, middle, striker);
        // The test server has no Abyss, so there's nowhere for it to lead.
        check(helper, level.getServer().getLevel(Abyss.LEVEL) == null, "this test expects a server without the Abyss");
        check(helper, level.getBlockState(middle).is(AbyssBlocks.SET_CORE.get()) && striker.getDamageValue() == 0, "with nowhere to lead, lighting it should cost nothing");
        p.level().getServer().getPlayerList().remove(p);
        GateBlock.SetCore.fill(level, middle);
        check(helper, gates(level, middle) == 21, "the whole opening should fill: " + gates(level, middle) + " of 21");
        level.removeBlock(middle.offset(0, 0, 3), false);
        helper.runAfterDelay(20, () -> {
            check(helper, gates(level, middle) == 0, "breaking the ring should put it all out: " + gates(level, middle) + " left");
            helper.succeed();
        });
    }
}
