package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.court.Bailiff;
import darktorch.court.Court;
import darktorch.court.Stake;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Bailiff (gevurah-boss-trial.md sections 1 and 5): his aim, the prisoner rule, the chain and the ways out of it. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class BailiffGameTests {
    private BailiffGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("bailiff"));
        add(event, env, "aim_is_fixed", BailiffGameTests::aim);
        add(event, env, "husk_in_the_line", BailiffGameTests::prisoner);
        add(event, env, "chain_shortens", BailiffGameTests::ratchet);
        add(event, env, "stake_breaks", BailiffGameTests::breaks);
        add(event, env, "bail", BailiffGameTests::bail);
        add(event, env, "hauls_on_the_chain", BailiffGameTests::haul);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "bailiff_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 600, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static Bailiff bailiff(SeraphGameTests.Floor f, double x, double z) {
        Bailiff b = f.add(Court.BAILIFF.get().create(f.level(), EntitySpawnReason.TRIGGERED), x, 0, z);
        b.hold(true);
        return b;
    }

    /** The test's own stand-in for a chain, so it needn't wait on a throw. */
    private static Stake chain(SeraphGameTests.Floor f, Bailiff b, net.minecraft.world.entity.LivingEntity who) {
        Stake s = b.chainNow(who);
        s.addTag(f.tag());
        return s;
    }

    /** Looks again each tick until he has hauled, since on a busy server he can start late, and checks once the pull is spent. */
    private static void hauled(GameTestHelper helper, SeraphGameTests.Floor f, Bailiff b, int left, Runnable checks) {
        f.after(3, false, () -> {
            if (b.hauls() > 0) f.after(12, true, checks);
            else {
                check(helper, left > 0, "he never hauled: his action " + b.action() + ", removed: " + b.getRemovalReason());
                hauled(helper, f, b, left - 3, checks);
            }
        });
    }

    /** The haul: the one his stake holds is yanked about 3 blocks toward him, and takes no harm from it. */
    static void haul(GameTestHelper helper) {
        SeraphGameTests.Floor.at(helper, 11, f -> {
            // A pig, tied up so it doesn't wander: it moves only when it is pulled.
            var held = f.add(EntityTypes.PIG.create(f.level(), EntitySpawnReason.TRIGGERED), 0, 0, 6);
            held.setSpeed(0);
            held.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
            Bailiff b = bailiff(f, 0, 0);
            b.setTarget(held);
            chain(f, b, held);
            double[] before = new double[2];
            f.after(2, false, () -> {
                before[0] = held.distanceTo(b);
                before[1] = held.getHealth();
                b.haulNow();
            });
            hauled(helper, f, b, 60, () -> {
                double now = held.distanceTo(b);
                check(helper, now < before[0] - 1.5, "the haul should bring the prisoner in: " + before[0] + " -> " + now + ", his action " + b.action() + ", hauls " + b.hauls());
                check(helper, held.getHealth() == before[1], "the haul itself should do no harm");
            });
        });
    }

    /** His aim doesn't move in the last 0.3 s of the whirl. */
    static void aim(GameTestHelper helper) {
        SeraphGameTests.Floor.at(helper, 14, f -> {
            ServerPlayer p = f.player(0, 10);
            Bailiff b = bailiff(f, 0, 0);
            b.setTarget(p);
            b.whirlNow();
            Vec3[] fixed = new Vec3[1];
            f.after(Bailiff.FIX + 1, false, () -> {
                fixed[0] = b.aim();
                check(helper, fixed[0] != null, "his aim should be fixed at 0.7 s");
                // The target steps aside: too late.
                Vec3 to = f.spot(4, 0, 10);
                p.connection.teleport(to.x, to.y, to.z, 0, 0);
            });
            f.after(Bailiff.WHIRL - 1, true, () -> check(helper, b.aim() != null && b.aim().equals(fixed[0]),
                    "his aim should not move after the stamp: " + fixed[0] + " then " + b.aim()));
        });
    }

    /** A hook with a husk in the line takes the husk; he throws at nobody until it dies or 10 s pass. */
    static void prisoner(GameTestHelper helper) {
        SeraphGameTests.Floor.at(helper, 9, f -> {
            ServerPlayer p = f.player(0, 14);
            Zombie husk = f.add(EntityTypes.ZOMBIE.create(f.level(), EntitySpawnReason.TRIGGERED), 0, 0, 6);
            husk.setNoAi(true);
            Bailiff b = bailiff(f, 0, 0);
            b.setTarget(p);
            b.whirlNow();
            b.hold(false);
            int[] whirls = {0};
            for (int t = Bailiff.WHIRL + 2; t < Bailiff.WHIRL + 100; t++)
                helper.runAfterDelay(t, () -> { if (b.action() == Bailiff.WHIRLING) whirls[0]++; });
            f.after(Bailiff.WHIRL + 30, false, () -> {
                check(helper, b.prisoner() == husk, "the husk in the line should be his prisoner, not " + b.prisoner() + "; action " + b.action());
                check(helper, Stake.holding(f.level(), husk) != null, "the husk should be chained");
                check(helper, Stake.holding(f.level(), p) == null, "the player behind it should not be");
            });
            f.after(Bailiff.WHIRL + 100, true, () -> check(helper, whirls[0] == 0, "he should throw at nobody while his prisoner lives"));
        });
    }

    /** Held at 8 blocks, then 6, then 4, at 3 s steps; and pulled back from beyond. */
    static void ratchet(GameTestHelper helper) {
        SeraphGameTests.Floor.at(helper, 10, f -> {
            ServerPlayer p = f.player(0, 3);
            Bailiff b = bailiff(f, 0, 0);
            Stake s = chain(f, b, p);
            f.after(2, false, () -> check(helper, Math.abs(s.length() - 8) < 0.01, "the chain should start at 8, not " + s.length()));
            f.after(Stake.RATCHET + 2, false, () -> check(helper, Math.abs(s.length() - 6) < 0.01, "after 3 s it should be 6, not " + s.length()));
            f.after(Stake.RATCHET * 2 + 2, false, () -> {
                check(helper, Math.abs(s.length() - 4) < 0.01, "after 6 s it should be 4, not " + s.length());
                Vec3 far = f.spot(0, 0, 12);
                p.connection.teleport(far.x, far.y, far.z, 0, 0);
            });
            f.after(Stake.RATCHET * 2 + 5, false, () -> {
                double d = p.position().add(0, p.getBbHeight() * 0.5, 0).distanceTo(s.anchor());
                check(helper, d <= 4 + 1.6, "a prisoner 12 blocks off should be pulled back within the chain: " + d);
            });
            f.after(Stake.RATCHET * 4, true, () -> check(helper, Math.abs(s.length() - 4) < 0.01, "it should go no shorter than 4: " + s.length()));
        });
    }

    /** Three sword blows on the stake free you, and you can't be chained again for 5 s. */
    static void breaks(GameTestHelper helper) {
        SeraphGameTests.Floor.at(helper, 13, f -> {
            ServerPlayer p = f.player(0, 3);
            Bailiff b = bailiff(f, 0, 0);
            Stake s = chain(f, b, p);
            f.after(2, false, () -> {
                // A netherite sword with Sharpness V: 11 a blow.
                for (int i = 0; i < 3; i++) s.hurtServer(f.level(), f.level().damageSources().playerAttack(p), 11);
                check(helper, s.isRemoved(), "three sword blows should break the stake: " + s.health() + " left");
                check(helper, !Stake.chainable(f.level(), p), "freed, they shouldn't be chained again at once");
            });
            f.after(2 + Stake.FREE_TICKS + 2, true, () -> check(helper, Stake.chainable(f.level(), p), "after 5 s they can be chained again"));
        });
    }

    /** Hold use on the stake for a second and pay 2 hearts: free at once. */
    static void bail(GameTestHelper helper) {
        SeraphGameTests.Floor.at(helper, 12, f -> {
            ServerPlayer p = f.player(0, 3);
            Bailiff b = bailiff(f, 0, 0);
            Stake s = chain(f, b, p);
            float before = p.getHealth();
            for (int t = 2; t <= 2 + Stake.BAIL_TICKS + 4; t += 4) helper.runAfterDelay(t, () -> { if (!s.isRemoved()) s.interact(p, InteractionHand.MAIN_HAND, s.position()); });
            f.after(8, false, () -> check(helper, !s.isRemoved(), "a moment's hold shouldn't be enough"));
            f.after(2 + Stake.BAIL_TICKS + 6, true, () -> {
                check(helper, s.isRemoved(), "a second's hold should post bail");
                check(helper, Math.abs(before - p.getHealth() - Stake.BAIL_HEALTH) < 0.01, "bail should cost 2 hearts: " + before + " to " + p.getHealth());
            });
        });
    }
}
