package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.ChesedStorms;
import darktorch.abyss.mob.ChesedMobs;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What lightning, bread and mercy do in Chesed. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class ChesedGameTests {
    private ChesedGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        // A development client can't be sent these; see DarkTorchGameTests.
        if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("chesed"));
        add(event, env, "bolts_charge", ChesedGameTests::charges);
        add(event, env, "bolts_hurt_others", ChesedGameTests::hurts);
        add(event, env, "manna_needs_ground", ChesedGameTests::manna);
        add(event, env, "sister_heals", ChesedGameTests::heals);
        add(event, env, "chashmal_silent_is_soft", ChesedGameTests::silent);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "chesed_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** A bolt doesn't hurt Chesed's own. It charges them, for good. */
    private static void charges(GameTestHelper helper) {
        var level = helper.getLevel();
        for (var type : java.util.List.of(ChesedMobs.ZOMBIE.get(), ChesedMobs.SKELETON.get(), ChesedMobs.STRAY.get(), ChesedMobs.SPIDER.get(), ChesedMobs.CREEPER.get())) {
            var mob = helper.spawnWithNoFreeWill(type, new BlockPos(1, 1, 1));
            float before = mob.getHealth();
            check(helper, !((ChesedMobs.Charged) mob).charged(), type + " spawned charged");
            ChesedStorms.jolt(level, mob, 9);
            check(helper, ((ChesedMobs.Charged) mob).charged() && mob.getHealth() == before, "a bolt didn't charge " + type);
            mob.discard();
        }
        helper.succeed();
    }

    private static void hurts(GameTestHelper helper) {
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
        float before = pig.getHealth();
        ChesedStorms.jolt(helper.getLevel(), pig, 5);
        check(helper, pig.getHealth() < before, "a bolt didn't hurt a pig");
        helper.succeed();
    }

    private static void manna(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 1, 1);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, AbyssBlocks.MANNA_BLOCK.get());
        helper.assertBlockPresent(AbyssBlocks.MANNA_BLOCK.get(), at);
        helper.setBlock(at.below(), Blocks.AIR);
        helper.succeedWhen(() -> helper.assertBlockNotPresent(AbyssBlocks.MANNA_BLOCK.get(), at));
    }

    private static void heals(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 0, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 0, 1), Blocks.STONE);
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(0, 1, 1));
        pig.setHealth(2);
        helper.spawn(ChesedMobs.SISTER.get(), new BlockPos(2, 1, 1));
        helper.succeedWhen(() -> check(helper, pig.getHealth() >= 8, "the Sister hasn't healed the pig"));
    }

    private static void silent(GameTestHelper helper) {
        var level = helper.getLevel();
        var quiet = helper.spawnWithNoFreeWill(ChesedMobs.CHASHMAL.get(), new BlockPos(0, 1, 0));
        var loud = helper.spawnWithNoFreeWill(ChesedMobs.CHASHMAL.get(), new BlockPos(2, 1, 2));
        loud.charge();
        quiet.hurtServer(level, level.damageSources().generic(), 5);
        loud.hurtServer(level, level.damageSources().generic(), 5);
        check(helper, quiet.getHealth() < loud.getHealth() - 3, "silence didn't cost the Chashmal: " + quiet.getHealth() + " and " + loud.getHealth());
        helper.succeed();
    }
}
