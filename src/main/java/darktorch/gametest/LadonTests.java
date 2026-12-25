package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.Ladon;
import darktorch.fight.Ladon.Act;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/** Ladon: how many apples somebody gets away with. */
final class LadonTests {
    private LadonTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static int has(ServerPlayer p) {
        return p.getInventory().countItem(FightMobs.EVENING_APPLE.get());
    }

    /** Beside a sleeper, sneaking, for ten seconds: nobody wakes. Then one step without it, and somebody does. */
    static void sneaks(GameTestHelper helper) {
        ring(helper, FightMobs.LADON.get(), 22, (b, p, t) -> {
            // Only the one with the watch, and it's looking another way.
            if (t < 2) return;
            int far = (b.watch(0) + 4) % Ladon.HEADS;
            Vec3 by = b.heads(far).position().subtract(b.home()).multiply(1, 0, 1).normalize();
            boolean loud = t > 200;
            p.setShiftKeyDown(!loud);
            at(p, b.heads(far).position().add(by.scale(1.6)).multiply(1, 0, 1).add(by.z * (t % 2) * 0.4, b.home().y, -by.x * (t % 2) * 0.4));
            p.setKnownMovement(new Vec3(0.1, 0, 0.1));
            if (!loud) check(helper, b.awake() == 1, "one's awake, and that's the watch: " + b.awake() + " on tick " + t);
            if (t < 205) return;
            check(helper, b.awake() == 2, "it should have heard that: " + b.awake());
            done(helper, b, p);
        });
    }

    /** Held for a second and a half each, seven come away, and each wakes its own head and no other. */
    static void seven(GameTestHelper helper) {
        ring(helper, FightMobs.LADON.get(), 22, (b, p, t) -> {
            if (t == 0) p.getInventory().clearContent();
            if (t < 2) return;
            p.setShiftKeyDown(true);
            p.setKnownMovement(Vec3.ZERO);
            // Out of their sight, and at arm's length all the same.
            at(p, b.home().add(0, 0, 19));
            int k = (t - 2) / 40, into = (t - 2) % 40;
            if (k < 7) {
                if (into % 4 == 0 && b.apples(k) != null) p.interactOn(b.apples(k), InteractionHand.MAIN_HAND, Vec3.ZERO);
                if (into == 39) check(helper, has(p) == k + 1 && b.awake() == k + 1, "as many awake as are gone: " + has(p) + " and " + b.awake() + " at " + (k + 1));
                return;
            }
            check(helper, b.act() == Act.WATCHES && has(p) == 7 && !b.shutTo(p), "seven's allowed: " + b.act() + " " + has(p));
            done(helper, b, p);
        });
    }

    /** The eighth is never allowed: they all go dull, and the garden's shut. */
    static void eighth(GameTestHelper helper) {
        ring(helper, FightMobs.LADON.get(), 22, (b, p, t) -> {
            if (t == 0) p.getInventory().clearContent();
            if (t < 2) return;
            p.setShiftKeyDown(true);
            p.setKnownMovement(Vec3.ZERO);
            if (t < 100) at(p, b.home().add(0, 0, 13));
            // One snatched wakes its own head and one more besides.
            if (t == 4) p.interactOn(b.apples(0), InteractionHand.MAIN_HAND, Vec3.ZERO);
            if (t == 14) {
                check(helper, has(p) == 1 && b.awake() == 2, "snatched, it wakes two: " + has(p) + " " + b.awake());
                b.does("WAKE_7");
            }
            if (t >= 16 && t < 60 && t % 4 == 0 && b.apples(7) != null) p.interactOn(b.apples(7), InteractionHand.MAIN_HAND, Vec3.ZERO);
            if (t == 60) check(helper, b.act() == Act.CLOSES, "all eight are awake: " + b.act() + " " + b.awake());
            if (t < 60 + Ladon.SHUTS + 6) return;
            check(helper, has(p) == 0 && p.getInventory().countItem(FightMobs.DULL_APPLE.get()) == 2, "both should have gone dull: " + has(p));
            check(helper, b.shutTo(p) && p.getZ() > b.home().z + 15, "and they're outside: " + p.position().subtract(b.home()));
            check(helper, b.act() == Act.WATCHES, "and it's settled: " + b.act());
            done(helper, b, p);
        });
    }

    /** A second in front of the one that's watching, and it tells another. */
    static void sees(GameTestHelper helper) {
        ring(helper, FightMobs.LADON.get(), 22, (b, p, t) -> {
            if (t < 2) return;
            p.setShiftKeyDown(true);
            p.setKnownMovement(Vec3.ZERO);
            int k = b.watch(3);
            Vec3 way = Vec3.directionFromRotation(0, (float) (Ladon.yaw(k) + b.looks(k))), eye = b.heads(k).position();
            at(p, new Vec3(eye.x, b.home().y, eye.z).add(way.scale(4)));
            if (t == 10) check(helper, b.awake() == 1, "not at once: " + b.awake());
            if (t < 30) return;
            check(helper, b.awake() == 2, "a second's enough: " + b.awake());
            done(helper, b, p);
        });
    }
}
