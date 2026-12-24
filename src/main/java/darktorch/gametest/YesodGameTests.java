package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Lashes;
import darktorch.abyss.MoonBlock;
import darktorch.abyss.mob.Dulcinea;
import darktorch.abyss.mob.YesodMobs;
import java.util.List;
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
import net.minecraft.world.entity.ExperienceOrb;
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

/** Yesod's creatures and its dew. There's no Abyss on the test server, so what only the Moon decides is in MoonTest. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class YesodGameTests {
    private YesodGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("yesod"));
        add(event, env, "crabs_make_a_bridge", YesodGameTests::bridge);
        add(event, env, "crabs_queue", YesodGameTests::queue);
        add(event, env, "broken_shell_has_a_crab_in_it", YesodGameTests::broken);
        add(event, env, "dew_is_scraped_off_with_a_bottle", YesodGameTests::dew);
        add(event, env, "mare_gives_back_what_it_took", YesodGameTests::mare);
        add(event, env, "dulcinea_borrows_and_pays_back", YesodGameTests::dulcinea);
        add(event, env, "moonstone_is_ordinary_elsewhere", YesodGameTests::elsewhere);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "yesod_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 400, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    @SuppressWarnings("removal")
    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        BlockPos at = helper.absolutePos(new BlockPos(0, 1, 0));
        p.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        return p;
    }

    private static List<YesodMobs.Crab> crabs(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(YesodMobs.Crab.class, helper.getBounds().inflate(4));
    }

    /** Six obols against an apron, once. Nothing back until the last lash, and then all of it, once. */
    private static void dulcinea(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        Dulcinea d = helper.spawn(YesodMobs.DULCINEA.get(), new BlockPos(1, 1, 1));
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.OBOL.get(), 5));
        Lashes.asked(p, d);
        check(helper, has(p, AbyssBlocks.OBOL.get()) == 5 && has(p, AbyssBlocks.APRON.get()) == 0, "five obols aren't six");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.OBOL.get(), 14));
        for (int k = 0; k < 2; k++) Lashes.asked(p, d);
        check(helper, has(p, AbyssBlocks.OBOL.get()) == 8 && has(p, AbyssBlocks.APRON.get()) == 1, "she should have six obols and I her apron, not " + has(p, AbyssBlocks.OBOL.get()) + " and " + has(p, AbyssBlocks.APRON.get()));
        // One huge blow is only worth so much.
        Lashes.take(p, 1000);
        Lashes.asked(p, d);
        check(helper, has(p, AbyssBlocks.DULCINEAS_FAVOUR.get()) == 0, "one blow shouldn't free her");
        for (int k = 0; k < Lashes.ALL / Lashes.WORTH; k++) Lashes.take(p, 1);
        for (int k = 0; k < 2; k++) Lashes.asked(p, d);
        check(helper, has(p, AbyssBlocks.OBOL.get()) == 14 && has(p, AbyssBlocks.APRON.get()) == 0 && has(p, AbyssBlocks.DULCINEAS_FAVOUR.get()) == 1, "she should have paid me back, once");
        p.discard();
        helper.succeed();
    }

    private static int has(ServerPlayer p, net.minecraft.world.item.Item what) {
        return p.getInventory().countItem(what);
    }

    /** Only the test's own chunk is sure to be ticking, so whatever is long goes the way that stays inside it. */
    private static Direction way(GameTestHelper helper) {
        return (helper.absolutePos(BlockPos.ZERO).getX() & 15) < 8 ? Direction.EAST : Direction.WEST;
    }

    /** A place so far along that way, counted from -3. */
    private static BlockPos at(GameTestHelper helper, int along, int y) {
        return new BlockPos((along + 3) * way(helper).getStepX(), y, 1);
    }

    /** Two crabs one behind the other, and a gap of two: each fills a block of it, and the way over is whole. */
    private static void bridge(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // High up, clear of the test's own floor.
        int y = 8;
        for (int x = -3; x <= 4; x++) if (x < 1 || x > 2) helper.setBlock(at(helper, x, y), Blocks.STONE);
        for (int x = -2; x <= -1; x++) {
            helper.setBlock(at(helper, x, y + 1), AbyssBlocks.HERMIT_CRAB_SHELL.get());
            YesodMobs.Crab.rise(level, helper.absolutePos(at(helper, x, y + 1)), way(helper), x == -1 ? 0 : 5);
        }
        check(helper, helper.getBlockState(at(helper, -1, y + 1)).isAir(), "the stone should have got up");
        helper.succeedWhen(() -> {
            for (int x = 1; x <= 2; x++) check(helper, helper.getBlockState(at(helper, x, y)).is(AbyssBlocks.HERMIT_CRAB_SHELL.get()), "no crab in the gap at " + x + ": " + crabs(helper).stream().map(c -> c.position().subtract(Vec3.atLowerCornerOf(helper.absolutePos(BlockPos.ZERO))) + " " + c.marching() + " " + c.getHealth()).toList());
            for (int x = -3; x <= 4; x++) helper.setBlock(at(helper, x, y), Blocks.AIR);
        });
    }

    /** Two crabs and a wall: the one behind waits for the one in front to become a stone, and nobody is left standing about. */
    private static void queue(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int y = 8;
        for (int x = -3; x <= 2; x++) helper.setBlock(at(helper, x, y), Blocks.STONE);
        for (int up = 1; up <= 3; up++) helper.setBlock(at(helper, 2, y + up), Blocks.STONE);
        for (int x = -2; x <= -1; x++) {
            helper.setBlock(at(helper, x, y + 1), AbyssBlocks.HERMIT_CRAB_SHELL.get());
            YesodMobs.Crab.rise(level, helper.absolutePos(at(helper, x, y + 1)), way(helper), 0);
        }
        helper.succeedWhen(() -> {
            check(helper, crabs(helper).isEmpty(), "still about: " + crabs(helper).stream().map(c -> c.position().subtract(Vec3.atLowerCornerOf(helper.absolutePos(BlockPos.ZERO))) + " " + c.does()).toList());
            check(helper, helper.getBlockState(at(helper, 1, y + 1)).is(AbyssBlocks.HERMIT_CRAB_SHELL.get()), "no crab at the foot of the wall");
            for (int x = -3; x <= 2; x++) for (int up = 0; up <= 3; up++) helper.setBlock(at(helper, x, y + up), Blocks.AIR);
        });
    }

    private static void broken(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.setBlock(new BlockPos(1, 1, 1), AbyssBlocks.HERMIT_CRAB_SHELL.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        // The test player counts as creative, and nothing comes out for them; this is what breaking it in survival calls.
        var shell = helper.getBlockState(new BlockPos(1, 1, 1));
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
        shell.getBlock().playerDestroy(helper.getLevel(), p, at, shell, null, p.getMainHandItem());
        check(helper, crabs(helper).size() == 1, "there should be one crab out, and there are " + crabs(helper).size());
        crabs(helper).getFirst().discard();
        p.discard();
        helper.succeed();
    }

    private static void dew(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        BlockPos stone = new BlockPos(1, 1, 1), lamp = new BlockPos(2, 1, 1);
        helper.setBlock(stone, AbyssBlocks.MOONSTONE.get().defaultBlockState().setValue(MoonBlock.Bright.DEW, true));
        ItemStack bottles = new ItemStack(Items.GLASS_BOTTLE, 3);
        p.setItemInHand(InteractionHand.MAIN_HAND, bottles);
        for (int k = 0; k < 2; k++) p.gameMode.useItemOn(p, helper.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(stone)), Direction.UP, helper.absolutePos(stone), false));
        check(helper, p.getInventory().countItem(AbyssBlocks.MOONDEW.get()) == 1 && p.getInventory().countItem(Items.GLASS_BOTTLE) == 2, "one bottle should have filled, once");
        helper.setBlock(lamp, AbyssBlocks.DEW_LANTERN.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.MOONDEW.get()));
        p.gameMode.useItemOn(p, helper.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(lamp)), Direction.UP, helper.absolutePos(lamp), false));
        check(helper, helper.getBlockState(lamp).getValue(darktorch.abyss.DewLanternBlock.LIT) && p.getMainHandItem().getItem() != AbyssBlocks.MOONDEW.get(), "the lantern should have taken it");
        p.discard();
        helper.succeed();
    }

    private static void mare(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        p.giveExperiencePoints(300);
        int before = p.totalExperience;
        YesodMobs.Mare.on(level, p);
        int took = before - p.totalExperience;
        check(helper, took > 20 && took < before, "it took " + took + " of " + before);
        p.discard();
        List<YesodMobs.Mare> all = level.getEntitiesOfClass(YesodMobs.Mare.class, helper.getBounds().inflate(4));
        check(helper, all.size() == 1, "there should be one mare");
        all.getFirst().hurtServer(level, level.damageSources().generic(), 1000);
        List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, helper.getBounds().inflate(6));
        check(helper, orbs.stream().mapToInt(ExperienceOrb::getValue).sum() >= took * 0.6, "it gave back too little of " + took);
        orbs.forEach(ExperienceOrb::discard);
        helper.succeed();
    }

    /** In any other world both stones are always there. */
    private static void elsewhere(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        for (var b : List.of(AbyssBlocks.MOONSTONE.get(), AbyssBlocks.SHADOWSTONE.get())) {
            helper.setBlock(at, b);
            check(helper, !helper.getBlockState(at).getCollisionShape(helper.getLevel(), helper.absolutePos(at)).isEmpty(), b + " should be solid here");
        }
        helper.succeed();
    }
}
