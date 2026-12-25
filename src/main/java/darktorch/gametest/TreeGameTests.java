package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.BoughNestBlock;
import darktorch.abyss.HangingBlock;
import darktorch.abyss.ThornBlock;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What the Tree's boughs and roots are good for. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class TreeGameTests {
    private TreeGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("tree"));
        add(event, env, "comb_fills_a_bottle_once", TreeGameTests::comb);
        add(event, env, "stick_in_pitch_is_a_torch", TreeGameTests::pitch);
        add(event, env, "twig_falls_with_its_bough", TreeGameTests::twig);
        add(event, env, "cloth_knows_its_end", TreeGameTests::cloth);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "tree_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 100, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    @SuppressWarnings("removal")
    private static ItemStack use(GameTestHelper helper, BlockPos at, Item held) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        BlockPos there = helper.absolutePos(at);
        p.snapTo(there.getX() + 0.5, there.getY(), there.getZ() - 1);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(held));
        p.gameMode.useItemOn(p, helper.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(there), Direction.NORTH, there, false));
        ItemStack now = p.getMainHandItem().copy();
        p.discard();
        return now;
    }

    private static void comb(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at.above(), AbyssBlocks.MERCYWOOD_LOG.get());
        helper.setBlock(at, AbyssBlocks.BOUGH_NEST.get().defaultBlockState().setValue(BoughNestBlock.FULL, true));
        check(helper, use(helper, at, Items.GLASS_BOTTLE).is(Items.HONEY_BOTTLE), "a full comb should fill a bottle");
        check(helper, use(helper, at, Items.GLASS_BOTTLE).is(Items.GLASS_BOTTLE), "an empty one shouldn't");
        helper.succeed();
    }

    private static void pitch(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, AbyssBlocks.PITCH_ROOT.get());
        check(helper, use(helper, at, Items.STICK).is(Items.TORCH), "a stick dipped in pitch should be a torch");
        helper.succeed();
    }

    private static void twig(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, AbyssBlocks.EMBERWOOD_LOG.get());
        helper.setBlock(at.above(), AbyssBlocks.EMBER_TWIG.get().defaultBlockState().setValue(ThornBlock.FACING, Direction.UP));
        helper.setBlock(at, Blocks.AIR);
        helper.runAfterDelay(2, () -> {
            helper.assertBlockPresent(Blocks.AIR, at.above());
            helper.succeed();
        });
    }

    private static void cloth(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 3, 1);
        helper.setBlock(at, AbyssBlocks.EBONWOOD_LOG.get());
        helper.setBlock(at.below(), AbyssBlocks.GRAVE_CLOTH.get());
        helper.setBlock(at.below(2), AbyssBlocks.GRAVE_CLOTH.get());
        check(helper, !helper.getBlockState(at.below()).getValue(HangingBlock.TAIL) && helper.getBlockState(at.below(2)).getValue(HangingBlock.TAIL), "only the last length should be frayed");
        helper.setBlock(at.below(2), Blocks.AIR);
        check(helper, helper.getBlockState(at.below()).getValue(HangingBlock.TAIL), "and the one over it once that is gone");
        helper.succeed();
    }
}
