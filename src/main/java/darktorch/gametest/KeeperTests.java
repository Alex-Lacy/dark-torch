package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.Keeper;
import darktorch.fight.Keeper.Act;
import darktorch.fight.Prop;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** What the Keeper's fight stands on: it does what it showed, and what's struck in its ghost it feels. */
final class KeeperTests {
    private KeeperTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    static void shows(GameTestHelper helper) {
        Vec3[] said = new Vec3[3];
        int[] seen = {0};
        ring(helper, FightMobs.HORN_GATE.get(), 22, (k, p, t) -> {
            Vec3 o = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
            if (t < 4) {
                to(p, o.add(-8, 0, 4));
                return;
            }
            if (t == 4) {
                k.does("CHAIN");
                var all = k.ghosts();
                check(helper, all.size() == 3, "three ghosts, not " + all.size());
                for (int i = 0; i < 3; i++) said[i] = all.get(i).position();
                to(p, o.add(-14, 0, -10));
            }
            Act a = k.act();
            if (t > 5 && k.ghosts().size() == 2 - seen[0] && seen[0] < 3) {
                check(helper, k.position().distanceTo(said[seen[0]]) < 0.01, "it isn't where it said, at " + seen[0]);
                check(helper, a == new Act[] {Act.CROSSES, Act.CLOSES, Act.ALIGHTS}[seen[0]], "nor doing what it said: " + a);
                seen[0]++;
            }
            if (a == Act.OPENS) {
                check(helper, seen[0] == 3 && t >= 4 + 90 && t < 4 + 115, "the gate opened at " + t);
                done(helper, k, p);
            }
            check(helper, t < 130, "it never opened: " + a);
        });
    }

    static void keeps(GameTestHelper helper) {
        ring(helper, FightMobs.HORN_GATE.get(), 22, (k, p, t) -> {
            ServerLevel level = helper.getLevel();
            Vec3 o = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
            if (t < 4) to(p, o.add(-8, 0, 4));
            if (t == 4) k.does("LIGHT");
            if (t == 5) to(p, o.add(8, 0, -9));
            if (t >= 20 && t < 40 && t % 4 == 0) k.ghosts().getFirst().hurtServer(level, level.damageSources().playerAttack(p), t == 20 ? 500 : 10);
            if (t == 45) check(helper, k.left() == 1, "nothing should have landed yet");
            if (t == 58) {
                double lost = (1 - k.left()) * k.pool();
                check(helper, Math.abs(lost - 60) < 2, "forty and ten and ten, and no more: " + lost);
                done(helper, k, p);
            }
        });
    }

    /** Somebody who stands wherever each blow lands. */
    static void costs(GameTestHelper helper) {
        float[] lost = {0};
        ring(helper, FightMobs.HORN_GATE.get(), 22, (k, p, t) -> {
            Vec3 o = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
            if (t < 4) to(p, o.add(-8, 0, 4));
            if (t == 4) k.does("CHAIN");
            if (t > 4 && !k.ghosts().isEmpty()) {
                Prop g = k.ghosts().getFirst();
                to(p, g.position().add(Vec3.directionFromRotation(0, g.getYRot()).scale(k.ghosts().size() == 3 ? -2 : 1)));
            }
            if (k.act() == Act.OPENS) {
                int hits = k.hits(p);
                check(helper, hits == 2, "a third blow should go through them: " + hits);
                done(helper, k, p);
            }
            check(helper, t < 130, "it never opened");
        });
    }

    static void lies(GameTestHelper helper) {
        int[] seen = {0, 0, 0, -1};
        // It's only the odd run that finds it hurt, so this says when and by what.
        double[] had = {-1};
        List<String> hurt = new ArrayList<>();
        ring(helper, FightMobs.HORN_GATE.get(), 22, (k, p, t) -> {
            ServerLevel level = helper.getLevel();
            Vec3 o = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
            to(p, o.add(-14, 9, -10));
            if (had[0] > k.left()) hurt.add((had[0] - k.left()) * k.pool() + " at " + t + " by " + k.getLastDamageSource() + " while it " + k.act());
            had[0] = k.left();
            if (t == 2) k.turns(level);
            if (t < 3 || t % 130 >= 20) return;
            int n = t % 130;
            if (n == 3) k.does("CHAIN");
            for (Prop g : k.ghosts()) if ((g.state() & 7) == Keeper.GATE) {
                boolean lie = (g.state() & Keeper.FALSE) != 0;
                if (n == 4) check(helper, !lie, "a false one should come a beat late");
                if (n == 19) seen[lie ? 1 : 0]++;
                if (n == 19 && lie && seen[2]++ == 0) {
                    k.ghosts().getFirst().hurtServer(level, level.damageSources().playerAttack(p), 30);
                    g.hurtServer(level, level.damageSources().playerAttack(p), 30);
                    check(helper, !k.ghosts().contains(g), "a false one that's struck should be gone");
                    seen[3] = t + 60;
                }
            }
            if (n == 19 && seen[0] + seen[1] == 6) {
                check(helper, seen[0] == 2, "one in three should be true: " + seen[0] + " of 6");
                check(helper, k.left() > 0.499, "what was left on a true one should have gone with the lie: " + k.left() + " of " + k.getMaxHealth() + ", after " + java.util.Arrays.toString(seen) + ", hurt " + hurt);
                done(helper, k, p);
            }
        });
    }

    static void asleep(GameTestHelper helper) {
        ServerPlayer p = TiferetGameTests.hall(helper);
        TiferetGameTests.hold(helper, 4);
        ServerLevel level = helper.getLevel();
        BlockPos cot = BlockPos.containing(helper.absoluteVec(new Vec3(1.5, 1, 1.5)));
        String temple = "test/" + cot;
        int[] t = {0};
        helper.onEachTick(() -> {
            if (p.isRemoved() || !level.isPositionEntityTicking(cot)) return;
            if (t[0]++ == 0) {
                // The hall of another test may still be hanging over this one.
                for (BlockPos q : BlockPos.betweenClosed(cot.offset(-26, 18, -26), cot.offset(26, 62, 26))) if (!level.getBlockState(q).isAir()) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                p.snapTo(cot.getX() + 0.5, cot.getY() + 0.5, cot.getZ() + 0.5);
                check(helper, Keeper.dream(level, p, cot, temple), "nobody should be stopping them: " + Keeper.why(level, cot, temple));
            }
            Keeper k = Keeper.of(temple);
            if (t[0] == 70) {
                check(helper, k.dreaming(p) && p.getY() > cot.getY() + 20, "they should be in the hall");
                check(helper, level.getBlockState(BlockPos.containing(p.position()).below()).isSolid(), "and it should have a floor");
                p.snapTo(k.getX() + 30, k.getY(), k.getZ());
            }
            if (t[0] == 75) {
                check(helper, p.position().distanceTo(Vec3.atCenterOf(cot)) < 2, "going out of it should wake them");
                check(helper, level.isEmptyBlock(cot.above(23)), "and it should be gone");
                check(helper, Keeper.of(temple) == null, "and its Keeper");
                p.discard();
                helper.succeed();
            }
        });
    }
}
