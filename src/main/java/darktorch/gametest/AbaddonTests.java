package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;

import darktorch.endgame.Abaddon;
import darktorch.endgame.Endgame;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Abaddon's behaviour: what it may choose, and that the second form of each move is answered the way its sign says. */
final class AbaddonTests {
    private AbaddonTests() {}

    interface Each {
        void tick(Abaddon boss, ServerPlayer p, int since);
    }

    /** A wide floor, Abaddon over the middle of it in some phase, and somebody ten blocks south who can't be killed. */
    private static void stage(GameTestHelper helper, int phase, Each each) {
        ServerPlayer p = TiferetGameTests.hall(helper);
        TiferetGameTests.hold(helper, 4);
        ServerLevel level = helper.getLevel();
        BlockPos o = BlockPos.containing(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-26, -1, -26), o.offset(26, 12, 26))) level.setBlock(q, q.getY() < o.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        Vec3 middle = Vec3.atBottomCenterOf(o);
        Abaddon[] boss = {null};
        int[] since = {-70}, ticked = {0};
        helper.onEachTick(() -> {
            if (p.isRemoved()) return;
            p.setHealth(p.getMaxHealth());
            if (boss[0] == null) {
                if (!level.isPositionEntityTicking(o) || helper.getTick() < 4) return;
                FightGameTests.alone(level, p);
                boss[0] = Endgame.ABADDON.get().create(level, EntitySpawnReason.TRIGGERED);
                boss[0].setPos(middle.add(0, 3, 0));
                boss[0].setSanctum(o);
                level.addFreshEntity(boss[0]);
                boss[0].forcePhase(phase);
            }
            // It goes by the boss's clock, because on a slow machine its ground can be late.
            if (boss[0].tickCount == ticked[0]) return;
            ticked[0] = boss[0].tickCount;
            // Nobody new can be hurt for their first few seconds, so it waits.
            if (since[0] < 0) {
                boss[0].forceAction(Abaddon.EXHAUSTED);
                to(p, middle.add(0, 0, 10));
            }
            if (since[0]++ >= 0) each.tick(boss[0], p, since[0]);
        });
    }

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
        p.clearFire();
    }

    /** Whether something has hurt them since this was last asked. */
    private static boolean hit(ServerPlayer p) {
        boolean was = p.hurtTime > 0;
        p.hurtTime = 0;
        return was;
    }

    private static void done(GameTestHelper helper, Abaddon b, ServerPlayer p) {
        for (var eye : b.watchers(helper.getLevel())) eye.discard();
        b.discard();
        p.discard();
        helper.succeed();
    }

    private static Vec3 middle(Abaddon b) {
        return Vec3.atBottomCenterOf(b.sanctum());
    }

    /** Nothing three times running, no second form before its plain one, and nothing that belongs to a later phase. */
    static void chooses(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (int phase = Abaddon.WHEELS; phase <= Abaddon.JUDGEMENT; phase++) {
            Abaddon b = Endgame.ABADDON.get().create(level, EntitySpawnReason.TRIGGERED);
            b.setPos(helper.absoluteVec(new Vec3(1, 3, 1)));
            b.forcePhase(phase);
            for (var eye : b.watchers(level)) eye.discard();
            List<Integer> all = b.choices(300);
            for (int k = 0; k < all.size(); k++) {
                int m = all.get(k);
                if (k > 1) check(helper, !(all.get(k - 1) == m && all.get(k - 2) == m), "nothing should come three times running");
                if (phase == Abaddon.WHEELS) check(helper, List.of(Abaddon.GAZE, Abaddon.SWEEP, Abaddon.EMBERS, Abaddon.LEVEL).contains(m), "the first phase shouldn't have " + m);
                if (phase == Abaddon.ECLIPSE) check(helper, m != Abaddon.SUNFALL && m != Abaddon.CORONA && m != Abaddon.PULL && m != Abaddon.CASTING, "the Eclipse shouldn't have " + m);
            }
            int[][] forms = {{Abaddon.GAZE, Abaddon.SWEEP}, {Abaddon.EMBERS, Abaddon.LEVEL}, {Abaddon.RISE, Abaddon.STOOP_RISE}, {Abaddon.SUNFALL, Abaddon.CORONA}, {Abaddon.PULL, Abaddon.CASTING}};
            for (int k = 0; k < (phase == Abaddon.WHEELS ? 2 : phase == Abaddon.ECLIPSE ? 3 : 5); k++) {
                int plain = all.indexOf(forms[k][0]), second = all.indexOf(forms[k][1]);
                check(helper, plain >= 0 && second > plain, "in phase " + phase + " move " + forms[k][1] + " should come, and after " + forms[k][0]);
            }
        }
        helper.succeed();
    }

    /** A Sweep burns somebody who stands there once, and not somebody who steps back through where it started. */
    static void sweeps(GameTestHelper helper) {
        int[] hurt = {0};
        stage(helper, Abaddon.WHEELS, (b, p, t) -> {
            Vec3 at = middle(b).add(0, 0, 10);
            int round = (t - 1) / 90, in = (t - 1) % 90 + 1;
            if (in == 1) {
                b.setPos(middle(b).add(0, 3, 0));
                b.forceAction(Abaddon.SWEEP);
                hurt[0] = 0;
            }
            if (in > 56) b.forceAction(Abaddon.EXHAUSTED);
            // The second time, out past the end it starts from, once it has settled where it's going.
            double x = round == 0 || in < 24 ? 0 : (b.gazeEye() == 0 ? 6 : -6);
            if (hit(p)) hurt[0]++;
            to(p, at.add(x, 0, 0));
            if (in == 60) check(helper, round == 0 ? hurt[0] == 1 : hurt[0] == 0, "the Sweep hurt them " + hurt[0] + " times in round " + round);
            if (t == 160) done(helper, b, p);
        });
    }

    /** The Level Wheel goes along the floor, and over it is the way past. */
    static void levels(GameTestHelper helper) {
        int[] hurt = {0};
        stage(helper, Abaddon.WHEELS, (b, p, t) -> {
            int round = (t - 1) / 80, in = (t - 1) % 80 + 1;
            if (in == 1) {
                b.forceAction(Abaddon.LEVEL);
                hurt[0] = 0;
            }
            if (in > 34) b.forceAction(Abaddon.EXHAUSTED);
            if (hit(p)) hurt[0]++;
            to(p, middle(b).add(0, round == 0 ? 0 : 1, 15));
            if (round == 1) p.setOnGround(false);
            if (in == 75) check(helper, round == 0 ? hurt[0] == 1 : hurt[0] == 0, "the ring hurt them " + hurt[0] + " times in round " + round);
            if (t == 160) done(helper, b, p);
        });
    }

    /** A fall lands where they were when the ring showed; a Stoop is straight back up again. */
    static void stoops(GameTestHelper helper) {
        boolean[] sat = {false, false};
        stage(helper, Abaddon.ECLIPSE, (b, p, t) -> {
            for (var eye : b.watchers(helper.getLevel())) eye.discard();
            int round = (t - 1) / 120, in = (t - 1) % 120 + 1;
            if (in == 1) b.forceAction(round == 0 ? Abaddon.RISE : Abaddon.STOOP_RISE);
            to(p, middle(b).add(in < 8 ? 0 : 9, 0, 10));
            if (b.action() == Abaddon.GROUNDED) {
                sat[round] = true;
                check(helper, b.position().distanceTo(middle(b).add(0, 0, 10)) < 1, "it should land where they were when the ring showed");
            }
            if (in == 118) {
                check(helper, sat[round] == (round == 0), "it should lie there after a fall and never after a Stoop; round " + round);
                b.forceAction(Abaddon.EXHAUSTED);
            }
            if (t == 240) done(helper, b, p);
        });
    }

    /** Inside a Corona is the safe place, and under a pillar of it isn't. */
    static void crowns(GameTestHelper helper) {
        int[] hurt = {0};
        stage(helper, Abaddon.JUDGEMENT, (b, p, t) -> {
            int round = (t - 1) / 70, in = (t - 1) % 70 + 1;
            if (in == 1) {
                b.setPos(middle(b).add(0, 3, 0));
                b.forceAction(Abaddon.CORONA);
                hurt[0] = 0;
            }
            if (hit(p)) hurt[0]++;
            to(p, middle(b).add(round == 0 || in < 5 ? 0 : 3, 0, 12));
            if (in == 55) check(helper, round == 0 ? hurt[0] == 0 : hurt[0] > 0, "the Corona hurt them " + hurt[0] + " times in round " + round);
            if (in == 41) check(helper, b.action() == Abaddon.EXHAUSTED || b.action() == Abaddon.CORONA, "it should be spent after it, not " + b.action());
            if (t == 140) done(helper, b, p);
        });
    }

    /** The Casting Out pushes from the middle, leaves the middle alone, and its wall holds people in and burns them. */
    static void casts(GameTestHelper helper) {
        int[] hurt = {0};
        stage(helper, Abaddon.JUDGEMENT, (b, p, t) -> {
            Vec3 m = middle(b);
            int round = (t - 1) / 100, in = (t - 1) % 100 + 1;
            if (in == 1) {
                b.forceAction(Abaddon.CASTING);
                hurt[0] = 0;
            }
            if (in > 92) b.forceAction(Abaddon.EXHAUSTED);
            Vec3 way = p.getDeltaMovement();
            if (hit(p)) hurt[0]++;
            if (in > 30 && in < 80) {
                if (round == 0) check(helper, way.z > 0.05, "it should push them outward, went " + way);
                if (round == 1) check(helper, way.horizontalDistance() < 0.01, "the middle should be left alone, went " + way);
                if (round == 2) check(helper, way.z < -0.2, "the wall should hold them in, went " + way);
            }
            if (in == 90) check(helper, round == 2 ? hurt[0] > 0 : hurt[0] == 0, "hurt them " + hurt[0] + " times in round " + round);
            to(p, m.add(0, 0, round == 0 ? 10 : round == 1 ? 1 : 21.5));
            if (t == 300) done(helper, b, p);
        });
    }

    /** Somebody who stands on one spot is found out: it turns on them. And the fight goes on by itself, with a beat between moods. */
    static void minds(GameTestHelper helper) {
        java.util.Set<Integer> did = new java.util.HashSet<>(), moods = new java.util.HashSet<>();
        stage(helper, Abaddon.WHEELS, (b, p, t) -> {
            if (t == 1) b.forceAction(Abaddon.IDLE);
            to(p, middle(b).add(0, 0, 10));
            did.add(b.action());
            moods.add(b.mood());
            check(helper, b.position().subtract(middle(b)).horizontalDistance() < Abaddon.LEASH + 2, "it should stay by its Sanctum");
            if (t == 1100) {
                check(helper, moods.contains(Abaddon.PUNISH), "it should have turned on them for standing still; moods " + moods);
                check(helper, did.contains(Abaddon.BEAT) && did.stream().filter(a -> a != Abaddon.BEAT && a != Abaddon.IDLE).count() >= 2, "it should have done more than " + did);
                done(helper, b, p);
            }
        });
    }
}
