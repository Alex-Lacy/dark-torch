package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Backstabber;
import darktorch.abyss.mob.ChokmahMobs;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What the Backstabber may and may not do to somebody. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class BackstabberTests {
    private BackstabberTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("backstabber"));
        add(event, env, "comes_from_behind", BackstabberTests::behind);
        add(event, env, "waits_for_whoever_is_in_the_air", BackstabberTests::waits);
        add(event, env, "is_brought_out_by_a_blow", BackstabberTests::struck);
        add(event, env, "never_kills_the_unhurt", BackstabberTests::spares);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "backstabber_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 2000, 0, true, Rotation.NONE, false, 1, 1, false, 20), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static Backstabber after(GameTestHelper helper, LivingEntity who) {
        var b = helper.spawn(ChokmahMobs.BACKSTABBER.get(), new BlockPos(1, 1, -6));
        b.targetSelector.removeAllGoals(g -> true);
        b.setTarget(who);
        return b;
    }

    /** Somebody who stands looking at where it starts from, with the block that runs the test in front of them and not behind. */
    private static LivingEntity somebody(GameTestHelper helper, int y) {
        // It walks out of the chunk the test is in, and has to go on thinking there.
        ChunkPos mid = ChunkPos.containing(helper.absolutePos(new BlockPos(1, 1, 1)));
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) helper.getLevel().setChunkForced(mid.x() + x, mid.z() + z, true);
        for (int x = -7; x <= 9; x++) for (int z = -7; z <= 9; z++) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            // The test's own walls stand in its way, and in its sight.
            for (int up = 1; up <= 4; up++) if (helper.getBlockState(new BlockPos(x, up, z)).is(Blocks.BARRIER)) helper.setBlock(new BlockPos(x, up, z), Blocks.AIR);
        }
        var cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(1, y, 2));
        cow.setNoGravity(y > 1);
        cow.setYRot(180);
        cow.setYHeadRot(180);
        cow.setYBodyRot(180);
        return cow;
    }

    private static void behind(GameTestHelper helper) {
        var who = somebody(helper, 1);
        var b = after(helper, who);
        int[] was = {Backstabber.SEEN}, when = {0}, shown = {0};
        helper.onEachTick(() -> {
            int now = b.act();
            if (now == was[0]) return;
            int took = b.tickCount - when[0];
            if (now == Backstabber.RAISED) {
                Vec3 to = b.position().subtract(who.position()).normalize();
                check(helper, to.dot(Vec3.directionFromRotation(0, who.getYHeadRot())) < 0, "it raised its knife in plain view");
                check(helper, b.seen(1) >= 0 && took >= 50, "it was only gone for " + took);
                check(helper, who.getHealth() == who.getMaxHealth(), "it hurt somebody before its knife was up");
            }
            if (was[0] == Backstabber.RAISED) check(helper, took >= 19 && took <= 21, "its knife was up for " + took);
            if (was[0] == Backstabber.AFTER) {
                check(helper, took >= 24 && took <= 26, "it stayed in sight for " + took);
                check(helper, now == Backstabber.FADED, "it didn't fade again");
                check(helper, who.getHealth() < who.getMaxHealth(), "it never stabbed");
                b.discard();
                who.discard();
                helper.succeed();
            }
            was[0] = now;
            when[0] = b.tickCount;
        });
    }

    /** By its own ticks: the ground it walks onto may still be loading, and it stands still until that's done. */
    private static void once(GameTestHelper helper, Backstabber b, int ticks, Runnable then) {
        boolean[] done = {false};
        helper.onEachTick(() -> {
            if (done[0] || b.tickCount < ticks) return;
            done[0] = true;
            then.run();
        });
    }

    private static void waits(GameTestHelper helper) {
        var who = somebody(helper, 2);
        var b = after(helper, who);
        helper.onEachTick(() -> check(helper, b.act() <= Backstabber.FADED, "it went for somebody in the air"));
        once(helper, b, 300, () -> {
            check(helper, b.act() == Backstabber.FADED && b.distanceTo(who) < 4, "it isn't waiting for them: " + b.act() + " at " + helper.relativeVec(b.position()));
            b.discard();
            who.discard();
            helper.succeed();
        });
    }

    private static void struck(GameTestHelper helper) {
        var who = somebody(helper, 1);
        var b = after(helper, who);
        once(helper, b, 50, () -> {
            check(helper, b.act() == Backstabber.FADED, "it hasn't faded");
            b.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(who), 2);
            check(helper, b.act() == Backstabber.AFTER, "the blow didn't bring it out");
            b.discard();
            who.discard();
            helper.succeed();
        });
    }

    private static void spares(GameTestHelper helper) {
        var who = somebody(helper, 1);
        var b = after(helper, who);
        b.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(100);
        b.stab(helper.getLevel(), who);
        check(helper, who.isAlive() && who.getHealth() <= 1, "one stab left somebody unhurt with " + who.getHealth());
        // A harder blow than the last gets through the moment after it.
        b.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(200);
        b.stab(helper.getLevel(), who);
        check(helper, !who.isAlive(), "the second did nothing");
        b.discard();
        helper.succeed();
    }
}
