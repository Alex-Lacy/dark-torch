package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Paradise;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The door out of Malkuth, and what the garden behind it does. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class ParadiseGameTests {
    private ParadiseGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("paradise"));
        add(event, env, "door_is_open_to_one", ParadiseGameTests::door);
        add(event, env, "everything_grows", ParadiseGameTests::soil);
        add(event, env, "marble_is_not_water", ParadiseGameTests::marble);
        add(event, env, "a_vault_opens_for_a_slip", ParadiseGameTests::vault);
        add(event, env, "cut_the_shoots", ParadiseGameTests::shoots);
        add(event, env, "the_bell_is_there_to_see", ParadiseGameTests::bell);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "paradise_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        return p;
    }

    private static void door(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1), pos = helper.absolutePos(at);
        helper.setBlock(at, AbyssBlocks.SHUT_DOOR_LEAF.get());
        ServerPlayer in = player(helper), out = player(helper);
        Paradise.open(in);
        var leaf = helper.getBlockState(at);
        check(helper, leaf.getCollisionShape(helper.getLevel(), pos, CollisionContext.of(in)).isEmpty(), "the door is shut to whoever opened it");
        check(helper, !leaf.getCollisionShape(helper.getLevel(), pos, CollisionContext.of(out)).isEmpty(), "the door is open to somebody else");
        check(helper, !leaf.getCollisionShape(helper.getLevel(), pos).isEmpty(), "the door is open to everything");
        helper.succeed();
    }

    /** A bell is drawn by what's in it, and a chunk that's only now made has to say there's something in it. */
    private static void bell(GameTestHelper helper) {
        var chunk = darktorch.abyss.GardenGenerator.made(helper.getLevel(), "paradise_little_bell");
        int bells = 0;
        for (BlockPos pos : BlockPos.betweenClosed(chunk.getPos().getMinBlockX(), 0, chunk.getPos().getMinBlockZ(), chunk.getPos().getMaxBlockX(), 255, chunk.getPos().getMaxBlockZ())) {
            BlockState state = chunk.getBlockState(pos);
            if (state.is(Blocks.BELL)) bells++;
            if (state.hasBlockEntity()) check(helper, chunk.getBlockEntityNbt(pos) != null, state + " is made with nothing in it");
            else check(helper, chunk.getBlockEntityNbt(pos) == null, state + " is made with something in it");
        }
        check(helper, bells == 1, "there are " + bells + " bells");
        helper.succeed();
    }

    private static void soil(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1), up = helper.absolutePos(at.above());
        helper.setBlock(at, AbyssBlocks.GARDEN_TURF.get());
        for (Block b : new Block[] {Blocks.WHEAT, Blocks.NETHER_WART, Blocks.CACTUS, Blocks.SUGAR_CANE, Blocks.OAK_SAPLING, Blocks.CRIMSON_FUNGUS, Blocks.WITHER_ROSE, Blocks.BAMBOO, Blocks.RED_MUSHROOM, Blocks.SWEET_BERRY_BUSH, Blocks.CHORUS_FLOWER, Blocks.DEAD_BUSH})
            check(helper, b.defaultBlockState().canSurvive(helper.getLevel(), up), b + " won't grow");
        helper.succeed();
    }

    /** One of Hod's vaults: shut to a hand, and all of its door open to a slip. */
    private static void vault(GameTestHelper helper) {
        BlockState door = AbyssBlocks.VAULT_DOOR.get().defaultBlockState();
        for (int x = 0; x < 3; x++) for (int y = 1; y < 4; y++) helper.setBlock(new BlockPos(x, y, 1), door.setValue(darktorch.abyss.VaultDoorBlock.SLOT, x == 1 && y == 2));
        ServerPlayer p = player(helper);
        BlockPos slot = new BlockPos(1, 2, 1);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PAPER));
        helper.useBlock(slot, p);
        helper.assertBlockPresent(AbyssBlocks.VAULT_DOOR.get(), slot);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.VAULT_SLIP.get()));
        helper.useBlock(slot, p);
        for (int x = 0; x < 3; x++) for (int y = 1; y < 4; y++) helper.assertBlockPresent(Blocks.AIR, new BlockPos(x, y, 1));
        check(helper, p.getMainHandItem().isEmpty(), "it gave the slip back");
        helper.succeed();
    }

    private static void marble(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at, AbyssBlocks.CLEAR_MARBLE.get());
        ServerPlayer p = player(helper);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        helper.useBlock(at, p);
        check(helper, p.getMainHandItem().isEmpty(), "the bucket didn't break");
        // Laid on more of itself it's one stone, with one surface and one bed.
        helper.setBlock(at.above(), AbyssBlocks.CLEAR_MARBLE.get());
        BlockState low = helper.getBlockState(at);
        check(helper, low.getValue(Paradise.ClearMarbleBlock.UP) && !low.getValue(Paradise.ClearMarbleBlock.DOWN), "two of them are still two: " + low);
        helper.succeed();
    }

    /** Break one of the first saplings and your name is Other, until something you've planted has grown. */
    private static void shoots(GameTestHelper helper) {
        BlockPos ground = new BlockPos(1, 1, 1), at = ground.above();
        helper.setBlock(ground, AbyssBlocks.GARDEN_TURF.get());
        helper.setBlock(at, AbyssBlocks.FIRST_SHOOT.get());
        ServerPlayer p = player(helper);
        p.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 2, 3.5)));
        Paradise.standIn = helper.getLevel();
        try {
            p.gameMode.destroyBlock(helper.absolutePos(at));
            check(helper, Paradise.isOther(p) && p.getDisplayName().getString().contains("Other"), "still called " + p.getDisplayName().getString());
            helper.setBlock(at, Blocks.AIR);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_SAPLING));
            BlockPos on = helper.absolutePos(ground);
            p.gameMode.useItemOn(p, helper.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(on).add(0, 0.5, 0), net.minecraft.core.Direction.UP, on, false));
            check(helper, helper.getBlockState(at).is(Blocks.OAK_SAPLING), "didn't plant it");
            for (int n = 0; n < 60 && Paradise.isOther(p); n++) if (helper.getBlockState(at).getBlock() instanceof net.minecraft.world.level.block.SaplingBlock s) s.advanceTree(helper.getLevel(), helper.absolutePos(at), helper.getBlockState(at), helper.getLevel().getRandom());
            check(helper, !Paradise.isOther(p), "it grew, and the name is still gone");
        } finally {
            Paradise.standIn = null;
        }
        helper.succeed();
    }
}
