package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.MoltenCalf;
import darktorch.fight.MoltenCalf.Act;
import darktorch.fight.Prop;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The Molten Calf: what wakes it, whom a blow comes back on, what a gap in a set does to its aim, what's soft, and the mill that's the end of it. */
final class CalfTests {
    private CalfTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static @Nullable Prop find(ServerLevel level, MoltenCalf b, String kind) {
        for (Prop q : level.getEntitiesOfClass(Prop.class, b.getBoundingBox().inflate(40))) if (q.owner() == b && q.kind().equals(kind) && !q.isRemoved()) return q;
        return null;
    }

    private static void downs(ServerLevel level, MoltenCalf b, ServerPlayer p, int set, int place, float much) {
        Prop d = b.dancer(set, place);
        if (d != null) d.hurtServer(level, level.damageSources().playerAttack(p), much);
    }

    static void dish(GameTestHelper helper) {
        ring(helper, FightMobs.MOLTEN_CALF.get(), 24, (b, p, t) -> {
            to(p, b.home().add(0, 0, 13));
            if (t != 5) return;
            Prop dish = find(helper.getLevel(), b, "dish");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            dish.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, b.act() == Act.WAITS, "a stick isn't gold");
            downs(helper.getLevel(), b, p, 0, 2, 10);
            check(helper, b.act() == Act.WAITS, "nor does it mind for one of its dancers");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLD_NUGGET, 2));
            dish.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, b.act() == Act.STANDS && p.getMainHandItem().getCount() == 1, "gold does it: " + b.act());
            done(helper, b, p);
        });
    }

    static void echo(GameTestHelper helper) {
        ring(helper, FightMobs.MOLTEN_CALF.get(), 24, (b, p, t) -> {
            to(p, b.home().add(0, 0, 13));
            ServerLevel level = helper.getLevel();
            if (t == 4) {
                b.join(p);
                b.begins(level);
            }
            if (t == 10) {
                downs(level, b, p, 0, 3, 8);
                check(helper, b.dancer(0, 3) == null && b.whole(0), "one down, and the set's still whole");
            }
            // Whichever comes after it in the ring.
            if (t == 165) check(helper, b.dancer(1, 3) != null && b.dancer(2, 3) != null, "nobody else yet");
            if (t == 175) {
                check(helper, b.dancer(1, 3) == null ^ b.dancer(2, 3) == null, "eight seconds on it's one of the next set, in the same place");
                done(helper, b, p);
            }
        });
    }

    static void looks(GameTestHelper helper) {
        ring(helper, FightMobs.MOLTEN_CALF.get(), 24, (b, p, t) -> {
            to(p, b.home().add(0, 0, 12.5));
            ServerLevel level = helper.getLevel();
            if (t == 4) {
                b.join(p);
                b.begins(level);
            }
            if (t != 10) return;
            Vec3 at = p.position();
            check(helper, b.seen(MoltenCalf.HEAD, at).distanceTo(at) < 0.01, "all five see true");
            downs(level, b, p, MoltenCalf.HEAD, 1, 8);
            Vec3 one = b.seen(MoltenCalf.HEAD, at);
            check(helper, Math.abs(one.distanceTo(at) - 4) < 0.05, "with one gone they're four blocks out: " + one.distanceTo(at));
            check(helper, b.seen(MoltenCalf.LEGS, at).distanceTo(at) < 0.01, "but not the others");
            downs(level, b, p, MoltenCalf.HEAD, 5, 8);
            check(helper, b.whole(MoltenCalf.HEAD), "three are enough");
            downs(level, b, p, MoltenCalf.HEAD, 4, 8);
            check(helper, !b.whole(MoltenCalf.HEAD), "two aren't");
            downs(level, b, p, MoltenCalf.BODY, 0, 39);
            check(helper, b.whole(MoltenCalf.BODY), "its bearer stands up to that");
            downs(level, b, p, MoltenCalf.BODY, 0, 5);
            check(helper, !b.whole(MoltenCalf.BODY), "and kneels at forty");
            done(helper, b, p);
        });
    }

    static void parts(GameTestHelper helper) {
        float[] had = {1};
        ring(helper, FightMobs.MOLTEN_CALF.get(), 24, (b, p, t) -> {
            to(p, b.home().add(0, 0, 13));
            ServerLevel level = helper.getLevel();
            var by = level.damageSources().playerAttack(p);
            if (t == 4) {
                b.join(p);
                b.begins(level);
            }
            if (t == 10) for (int k = 1; k <= 3; k++) downs(level, b, p, MoltenCalf.HEAD, k, 8);
            if (t == 14) {
                check(helper, b.lit(MoltenCalf.LEGS) && !b.lit(MoltenCalf.HEAD), "two of the three are lit");
                b.struck(level, MoltenCalf.LEGS, by, 30);
                float soft = 1 - b.left();
                b.struck(level, MoltenCalf.HEAD, by, 30);
                float cold = 1 - soft - b.left();
                check(helper, soft > 0 && Math.abs(cold / soft - 0.33) < 0.03, "a dark part takes a third: " + cold / soft);
            }
            if (t > 14 && t % 42 == 0 && b.form() == 0) b.struck(level, MoltenCalf.LEGS, by, 400);
            check(helper, b.form() == 1 || b.left() >= 0.499, "it stops at half: " + b.left());
            had[0] = b.left();
            if (b.form() == 1) {
                check(helper, b.position().distanceTo(b.home()) > 10, "and it has got up at the edge of the floor");
                check(helper, b.act() == Act.SOFT && b.left() > 0.49, "all of it soft");
                done(helper, b, p);
            }
            check(helper, t < 700, "it never melted: " + b.act() + " " + b.left());
        });
    }

    static void ground(GameTestHelper helper) {
        double[] a = {0, 0, 0};
        ring(helper, FightMobs.MOLTEN_CALF.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (a[2] == 0) to(p, b.home().add(0, 0, 13));
            var by = level.damageSources().playerAttack(p);
            if (t == 4) {
                b.join(p);
                b.begins(level);
            }
            if (t == 6) {
                // As it is near its end.
                b.does("SETS");
            }
            if (t < 10) return;
            check(helper, t < 1500, "it was never ground: " + b.act() + " " + b.pushed());
            if (b.act() == Act.STILL) {
                b.struck(level, MoltenCalf.BODY, by, 500);
                check(helper, b.left() > 0.9, "it isn't to be killed any other way");
                Prop chock = find(level, b, "chock");
                if (chock != null) chock.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
                return;
            }
            if (b.act() != Act.GROUND) {
                if (a[2] > 0 && b.isDeadOrDying()) done(helper, b, p);
                return;
            }
            Prop handle = find(level, b, "handle");
            if (a[2] == 0) {
                Vec3 off = handle.position().subtract(b.home());
                a[0] = Math.atan2(off.z, off.x);
            }
            a[2]++;
            // First the way they danced, and then the other.
            a[0] += a[2] < 60 ? 0.018 : -0.018;
            to(p, b.home().add(Math.cos(a[0]) * 11, 0, Math.sin(a[0]) * 11));
            if (t % 4 == 0) handle.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            if (a[2] == 59) check(helper, b.pushed() == 0, "it won't go that way: " + b.pushed());
            if (b.isDeadOrDying()) {
                check(helper, a[2] > 330, "a whole turn of it: " + a[2]);
                done(helper, b, p);
            }
        });
    }
}
