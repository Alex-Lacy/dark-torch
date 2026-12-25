package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.abyss.ChesedStorms;
import darktorch.fight.Chashmalim;
import darktorch.fight.Chashmalim.Act;
import darktorch.fight.FightMobs;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** The greater Chashmal: whose turn it is, what they say together, and the last of them wanting to be heard. */
final class ChashmalimTests {
    private ChashmalimTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void strikes(GameTestHelper helper, Chashmalim b, ServerPlayer p, int k, float much) {
        b.knot(k).hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), much);
    }

    static void wakes(GameTestHelper helper) {
        ring(helper, FightMobs.CHASHMALIM.get(), 24, (b, p, t) -> {
            to(p, b.home());
            if (t == 20) {
                strikes(helper, b, p, (b.listener() + 1) % 3, 5);
                check(helper, b.act() == Act.SLEEPS && p.hasEffect(ChesedStorms.SHOCKED), "one that's crackling only shocks: " + b.act());
            }
            if (t == 100) {
                strikes(helper, b, p, b.listener(), 5);
                check(helper, b.act() == Act.CONVERSES && b.living().size() == 3, "the silent one opens them all: " + b.act());
                done(helper, b, p);
            }
        });
    }

    static void turns(GameTestHelper helper) {
        int[] was = {-2, 0, 0}, near = {0};
        ring(helper, FightMobs.CHASHMALIM.get(), 24, (b, p, t) -> {
            to(p, b.home());
            if (t == 5) b.begins(helper.getLevel());
            if (t < 6) return;
            if (b.act() != Act.CONVERSES) {
                check(helper, t > 700, "two rounds and a backward one before they say anything together: " + t);
                check(helper, was[2] >= 8, "and all of them had their turns: " + was[2]);
                check(helper, near[0] >= 6, "each let itself be reached: " + near[0]);
                done(helper, b, p);
                return;
            }
            check(helper, b.listener() >= 0, "of three, one always listens");
            was[1]++;
            if (b.listener() == was[0]) {
                if (was[1] == 70 && b.knot(b.listener()).position().distanceTo(p.position()) < 3.4) near[0]++;
                return;
            }
            check(helper, was[0] < 0 || was[2] == 0 || was[1] >= 79, "a silence is four seconds: " + was[1]);
            was[0] = b.listener();
            was[1] = 0;
            was[2]++;
        });
    }

    static void most(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.CHASHMALIM.get(), 24, (b, p, t) -> {
            to(p, b.home());
            if (t == 5) b.begins(helper.getLevel());
            if (t == 30) {
                int k = b.listener();
                double had = b.hp(k);
                strikes(helper, b, p, k, 10);
                check(helper, had - b.hp(k) == 20, "a listener takes double: " + (had - b.hp(k)));
                for (int n = 0; n < 9; n++) strikes(helper, b, p, k, 100);
                check(helper, had - b.hp(k) == 120, "and no more than so much in one silence: " + (had - b.hp(k)));
                int o = (k + 1) % 3;
                had = b.hp(o);
                strikes(helper, b, p, o, 10);
                check(helper, had - b.hp(o) == 10 && p.hasEffect(ChesedStorms.SHOCKED), "a speaker takes it once, and gives some back");
                b.hp(k, 1);
                seen[0] = k;
            }
            if (t < 31) return;
            if (b.act() == Act.CONVERSES && b.living().size() == 3 && b.listener() == seen[0] && b.hp(seen[0]) == 1 && t > 100) {
                strikes(helper, b, p, seen[0], 5);
                check(helper, b.act() == Act.HUSHED && b.living().size() == 2, "one goes out, and the others are hushed: " + b.act());
                seen[0] = 5;
            }
            if (seen[0] == 5 && b.act() == Act.CONVERSES) done(helper, b, p);
            check(helper, t < 700, "it never came to it: " + b.act());
        });
    }

    static void fence(GameTestHelper helper) {
        boolean[] seen = {false, false};
        ring(helper, FightMobs.CHASHMALIM.get(), 24, (b, p, t) -> {
            to(p, b.home());
            if (t == 5) b.begins(helper.getLevel());
            if (t == 70) p.hurtTime = 0;
            if (t < 71) return;
            if (b.act() == Act.FENCES) {
                if (!seen[0]) p.hurtTime = 0;
                seen[0] = true;
                seen[1] |= b.since() > Chashmalim.FENCE_WARNS && p.hasEffect(ChesedStorms.SHOCKED);
            }
            if (b.act() == Act.PAUSES) {
                check(helper, seen[0] && seen[1], "the fence crossed whoever stayed: " + seen[0] + " " + seen[1]);
                for (int k = 0; k < 3; k++) check(helper, b.silent(k), "and then they're all silent");
                done(helper, b, p);
            }
            check(helper, t < 1200, "it never ended: " + b.act());
        });
    }

    static void last(GameTestHelper helper) {
        int[] at = {0};
        ring(helper, FightMobs.CHASHMALIM.get(), 24, (b, p, t) -> {
            Vec3 stands = b.home().add(at[0] == 1 && b.act() == Act.ASKS && b.since() > 30 ? 3 : 0, 0, 0);
            to(p, stands);
            if (t == 5) {
                b.begins(helper.getLevel());
                b.hp(0, 0);
                b.hp(1, 0);
                b.does("HUSHED");
            }
            if (t < 6) return;
            check(helper, t < 1200, "it never came round: " + b.act() + " " + at[0]);
            if (at[0] == 0 && b.act() == Act.HANGS) {
                check(helper, b.silent(2), "heard out, it hangs open");
                at[0] = 1;
            } else if (at[0] == 1 && b.act() == Act.ASKS) at[0] = 2 - (b.since() > 30 ? 0 : 1);
            else if (at[0] == 1 && b.act() == Act.SPEAKS && b.since() == 1 && b.before() != null) at[0] = 1;
            if (at[0] == 2 && b.act() == Act.SPEAKS) {
                check(helper, p.hasEffect(ChesedStorms.SHOCKED), "walked away from, it snaps");
                at[0] = 3;
            }
            if (at[0] == 3 && b.act() == Act.ASKS) at[0] = 4;
            if (at[0] == 4 && b.act() == Act.HANGS) {
                b.hp(2, 3);
                strikes(helper, b, p, 2, 5);
                check(helper, b.act() == Act.OVER, "and that's the last word: " + b.act());
                at[0] = 5;
            }
            if (at[0] == 5 && b.isRemoved()) done(helper, b, p);
        });
    }

    /** Oil drops one, and rain washes it off again. */
    static void washed(GameTestHelper helper) {
        ring(helper, FightMobs.CHASHMALIM.get(), 24, (b, p, t) -> {
            to(p, b.home());
            if (t == 20) strikes(helper, b, p, b.listener(), 5);
            if (t == 60) {
                check(helper, b.act() == Act.CONVERSES || b.act() == Act.PAUSES || b.act() == Act.SPEAKS, "they should be up: " + b.act());
                b.oil(0);
            }
            if (t == 75) {
                check(helper, b.oiled(0), "oil lasts in the dry");
                b.rains = true;
            }
            if (t == 90) {
                check(helper, !b.oiled(0), "rain should have washed it off");
                done(helper, b, p);
            }
        });
    }
}
