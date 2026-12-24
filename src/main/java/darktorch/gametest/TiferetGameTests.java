package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.CityPlan;
import darktorch.abyss.mob.Malach;
import darktorch.abyss.mob.TiferetMobs;
import darktorch.abyss.mob.Twin;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Tiferet's statues and its pairs. Where a city stands and what's in it is {@code CityPlanTest}'s business. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class TiferetGameTests {
    private TiferetGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("tiferet"));
        add(event, env, "stone_angel_is_stone", TiferetGameTests::stone);
        add(event, env, "wrestled_angel_kneels", TiferetGameTests::kneels);
        add(event, env, "dioscuri_trade_places", TiferetGameTests::dioscuri);
        add(event, env, "hound_holds_on", TiferetGameTests::hound);
        add(event, env, "hierophant_wards_its_twin", TiferetGameTests::ward);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "tiferet_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static Malach angel(GameTestHelper helper, boolean living) {
        Malach m = helper.spawn(TiferetMobs.MALACH.get(), new BlockPos(1, 1, 1));
        m.set(CityPlan.Arms.SWORD, 0, living, 0, 0);
        return m;
    }

    /** Nothing breaks a statue, and it doesn't stir for that either. */
    private static void stone(GameTestHelper helper) {
        Malach m = angel(helper, false);
        ServerLevel level = helper.getLevel();
        helper.runAfterDelay(5, () -> {
            m.hurtServer(level, helper.makeMockPlayer(GameType.SURVIVAL).damageSources().generic(), 500);
            check(helper, m.isAlive() && m.getHealth() == m.getMaxHealth(), "the statue was hurt");
        });
        helper.runAfterDelay(20, () -> {
            check(helper, m.state() == Malach.State.STONE, "the statue woke up");
            helper.succeed();
        });
    }

    /** In a trial an angel is put on its knees and not killed, and afterwards it's as good as new. */
    private static void kneels(GameTestHelper helper) {
        Malach m = angel(helper, true);
        m.wrestle();
        helper.runAfterDelay(Malach.STIR + 5, () -> {
            check(helper, m.state() == Malach.State.AWAKE, "it never woke: " + m.state());
            m.hurtServer(helper.getLevel(), m.damageSources().generic(), 5000);
            check(helper, m.isAlive() && m.state() == Malach.State.KNEEL && m.beaten(), "it should be on its knees");
            m.rest(true);
            check(helper, m.getHealth() == 120 && m.state() == Malach.State.HOME, "it should be whole again and going home");
        });
        helper.runAfterDelay(Malach.STIR + 40, () -> {
            check(helper, m.state() == Malach.State.STONE, "it never went back to stone");
            helper.succeed();
        });
    }

    private static Twin[] pair(GameTestHelper helper, Twin.Role role) {
        Twin[] two = {helper.spawnWithNoFreeWill(TiferetMobs.TWINS.get(role).get(), new BlockPos(0, 1, 1)), helper.spawnWithNoFreeWill(TiferetMobs.TWINS.get(role).get(), new BlockPos(2, 1, 1))};
        two[0].with(two[1]);
        two[0].setNoAi(false);
        two[1].setNoAi(false);
        return two;
    }

    /** There's always one that can be hurt and one that can't, and they change places. */
    private static void dioscuri(GameTestHelper helper) {
        Twin[] two = pair(helper, Twin.Role.DIOSCURUS);
        boolean[] was = new boolean[1];
        helper.runAfterDelay(10, () -> {
            check(helper, two[0].safe() != two[1].safe(), "one should be stone and one warm");
            was[0] = two[0].safe();
        });
        helper.runAfterDelay(10 + Twin.TRADE, () -> {
            check(helper, two[0].safe() == !was[0] && two[1].safe() == was[0], "they should have changed places");
            Twin stone = two[0].safe() ? two[0] : two[1];
            stone.hurtServer(helper.getLevel(), stone.damageSources().generic(), 10);
            check(helper, stone.getHealth() == stone.getMaxHealth(), "the stone one was hurt");
            helper.succeed();
        });
    }

    /** It draws back, bites and hangs on, and then it lets go. */
    private static void hound(GameTestHelper helper) {
        Twin hound = helper.spawn(TiferetMobs.TWINS.get(Twin.Role.HOUND).get(), new BlockPos(0, 1, 1));
        var held = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityTypes.ARMADILLO, new BlockPos(2, 1, 1));
        hound.setTarget(held);
        boolean[] was = new boolean[1];
        helper.onEachTick(() -> {
            if (!hound.busy() || was[0]) return;
            was[0] = true;
            check(helper, held.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) && held.getHealth() < held.getMaxHealth(), "it has hold of nobody");
            helper.runAfterDelay(Twin.GRIP - 4, () -> check(helper, hound.busy(), "it let go early"));
            helper.runAfterDelay(Twin.GRIP + 4, () -> {
                check(helper, !hound.busy(), "it never let go");
                helper.succeed();
            });
        });
    }

    /** The first priest can't be touched until somebody hits the second. */
    private static void ward(GameTestHelper helper) {
        Twin[] two = pair(helper, Twin.Role.HIEROPHANT);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.runAfterDelay(10, () -> {
            check(helper, two[0].safe() && !two[1].safe(), "the first should be warded");
            two[1].hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 2);
        });
        helper.runAfterDelay(15, () -> {
            check(helper, !two[0].safe(), "the ward should have broken");
            helper.succeed();
        });
    }
}
