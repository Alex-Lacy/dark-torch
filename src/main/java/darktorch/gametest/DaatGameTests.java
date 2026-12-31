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
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("daat"));
        add(event, env, "doubts_hold_nothing", DaatGameTests::doubts);
        add(event, env, "nothing_borrowed_is_there", DaatGameTests::borrowed);
        add(event, env, "a_real_trees_island_holds", DaatGameTests::sure);
        add(event, env, "long_falls_kill", DaatGameTests::falls);
        add(event, env, "one_tree_to_each", DaatGameTests::trees);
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

    /** The ground of an island whose tree is real can be stood on, though it looks like any other. */
    private static void sure(GameTestHelper helper) {
        for (var holder : java.util.List.of(AbyssBlocks.SURE_EARTH, AbyssBlocks.SURE_STONE, AbyssBlocks.SURE_LOG, AbyssBlocks.SURE_LEAVES)) {
            var state = holder.get().defaultBlockState();
            check(helper, state.isCollisionShapeFullBlock(helper.getLevel(), BlockPos.ZERO), "it isn't solid: " + state);
            check(helper, darktorch.abyss.Eden.doubt(state) == state, "it's doubted: " + state);
        }
        helper.succeed();
    }

    /** More than 64 blocks down onto the Deep kills, with a totem too. Less is left to the game. */
    private static void falls(GameTestHelper helper) {
        check(helper, !lands(helper, 60, false), "60 blocks killed");
        check(helper, lands(helper, 70, false), "70 blocks didn't kill");
        check(helper, lands(helper, 300, true), "a totem saved them from 300");
        // Climbing down a rope of blocks, holding on all the way, is no fall.
        var p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        p.connection.markClientLoaded();
        boolean dead = false;
        for (int y = 100; y >= 0; y--) {
            p.setPos(p.getX(), darktorch.abyss.Daat.DEEP_Y + 1 + y, p.getZ());
            p.setOnGround(true);
            dead |= darktorch.abyss.Daat.dropped(helper.getLevel(), p);
        }
        check(helper, !dead, "walking down killed");
        p.discard();
        helper.succeed();
    }

    private static boolean lands(GameTestHelper helper, int from, boolean kept) {
        var p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        p.connection.markClientLoaded();
        if (kept) p.setItemInHand(InteractionHand.OFF_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TOTEM_OF_UNDYING));
        double floor = darktorch.abyss.Daat.DEEP_Y + 1;
        p.setPos(p.getX(), floor + from, p.getZ());
        p.setOnGround(true);
        darktorch.abyss.Daat.dropped(helper.getLevel(), p);
        p.setOnGround(false);
        for (double y = from; y > 0; y -= 3) {
            p.setPos(p.getX(), floor + y, p.getZ());
            if (darktorch.abyss.Daat.dropped(helper.getLevel(), p)) return true;
        }
        p.setPos(p.getX(), floor, p.getZ());
        p.setOnGround(true);
        boolean dead = darktorch.abyss.Daat.dropped(helper.getLevel(), p);
        p.discard();
        return dead;
    }

    /** Whatever another floor's things are made of, what stands for it in Da'at can't be touched. */
    private static void borrowed(GameTestHelper helper) {
        for (var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
            if (block instanceof darktorch.abyss.Eden.Wood || block instanceof darktorch.abyss.DoubtBlock.Sure) continue;
            var seems = darktorch.abyss.Eden.doubt(block.defaultBlockState());
            check(helper, seems.getCollisionShape(helper.getLevel(), BlockPos.ZERO).isEmpty() && seems.getShape(helper.getLevel(), BlockPos.ZERO).isEmpty(), block + " is there as " + seems);
        }
        helper.succeed();
    }

    /** Whoever eats of one tree walks through the other, has what it gives and no second fruit, and can be made to forget. */
    private static void trees(GameTestHelper helper) {
        var p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
        var context = net.minecraft.world.phys.shapes.CollisionContext.of(p);
        var knowledge = AbyssBlocks.KNOWLEDGE_WOOD.get().defaultBlockState();
        var life = AbyssBlocks.LIFE_WOOD.get().defaultBlockState();
        check(helper, !knowledge.getCollisionShape(helper.getLevel(), at, context).isEmpty() && !life.getCollisionShape(helper.getLevel(), at, context).isEmpty(), "a real tree isn't there");
        var fruit = new net.minecraft.world.item.ItemStack(AbyssBlocks.FRUIT_OF_LIFE.get());
        fruit.getItem().finishUsingItem(fruit, helper.getLevel(), p);
        check(helper, knowledge.getCollisionShape(helper.getLevel(), at, context).isEmpty(), "the other tree is still there");
        check(helper, !life.getCollisionShape(helper.getLevel(), at, context).isEmpty(), "their own tree has gone");
        p.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(AbyssBlocks.FRUIT_OF_KNOWLEDGE.get()));
        check(helper, p.getMainHandItem().use(helper.getLevel(), p, InteractionHand.MAIN_HAND) == net.minecraft.world.InteractionResult.FAIL, "they could eat of the second");
        darktorch.abyss.Eden.forget(p);
        check(helper, !knowledge.getCollisionShape(helper.getLevel(), at, context).isEmpty(), "they didn't forget");
        p.discard();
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
