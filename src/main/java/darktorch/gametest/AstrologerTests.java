package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.Astrologer;
import darktorch.fight.Astrologer.Act;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The Astrologer: his stars fall, and one of each fall can be put out. */
final class AstrologerTests {
    private AstrologerTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static Vec3 way(Astrologer a, double angle, double r) {
        double g = Math.toRadians(angle);
        return a.homeAt().add(Math.cos(g) * r, 0, Math.sin(g) * r);
    }

    private static void begins(Astrologer a, ServerPlayer p, int t) {
        if (t == 2) {
            a.join(p);
            a.begins((ServerLevel) a.level());
            a.does("RESTS");
        }
    }

    static void cup(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 3) return;
            at(p, a.homeAt().add(3, 0, 12));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(t == 3 ? Items.STICK : Items.LAVA_BUCKET));
            if (t == 3) {
                wound(a, p, 50);
                a.cup().interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, a.act() == Act.STANDS && a.left() == 1, "a stick shouldn't light it, and he's harmless and unharmed till then: " + a.act());
                return;
            }
            a.cup().interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, a.act() == Act.WAKES, "lava should light it: " + a.act());
            check(helper, p.getMainHandItem().is(Items.BUCKET), "and the bucket's empty");
            done(helper, a, p);
        });
    }

    /** All three of them sink. The one that's broken is out, the others go back up, and that's all he loses for that fall. */
    static void star(GameTestHelper helper) {
        int[] at = {0};
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            p.hurtTime = 0;
            if (at[0] == 0) at(p, way(a, 75, 13));
            if (t == 5) a.does("BELT");
            if (t > 5 && at[0] == 0 && a.lowStar(0) && a.lowStar(1) && a.lowStar(2)) at[0] = t;
            if (at[0] == 0) {
                check(helper, t < 200, "they never sank: " + a.act());
                return;
            }
            if (t != at[0] + 30) return;
            Prop s = a.star(2);
            check(helper, s.getY() - a.homeAt().y < 4.6, "it should be low enough to hit: " + (s.getY() - a.homeAt().y));
            for (int i = 0; i < 3; i++) s.hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 9);
            check(helper, a.outStar(2) && a.litStars() == 17, "one should be out: " + a.litStars());
            a.star(1).hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 40);
            check(helper, !a.lowStar(1) && a.litStars() == 17, "and only one: " + a.litStars());
            done(helper, a, p);
        });
    }

    /** Where a star's out, nothing comes down. Where one isn't, it does. */
    static void belt(GameTestHelper helper) {
        boolean[] hit = {false, false};
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            if (t < 65) {
                at(p, way(a, 90, 13));
                return;
            }
            if (t == 65) {
                a.loses(2);
                a.reached();
                a.does("DRAWS");
            }
            // The first time, under the hole. The second, under what's left.
            boolean second = t > 160;
            if (t == 160) a.does("DRAWS");
            at(p, way(a, (second ? 180 : 0) + a.skyAt(), 11));
            if (p.hurtTime > 0) hit[second ? 1 : 0] = true;
            if (t < 230) return;
            check(helper, !hit[0], "nothing should come down where the star's out");
            check(helper, hit[1], "and it should where it isn't");
            done(helper, a, p);
        });
    }

    static void lost(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            at(p, way(a, 90, 14));
            if (t == 5) {
                a.loses(1);
                a.does("DRAWS");
            }
            if (t == 30) check(helper, a.act() == Act.LOST, "he should have reached for it and found nothing: " + a.act());
            if (t == 110) a.does("DRAWS");
            if (t == 130) {
                check(helper, a.act() == Act.DRAWS, "but only the first time: " + a.act());
                done(helper, a, p);
            }
        });
    }

    static void rakes(GameTestHelper helper) {
        boolean[] hit = {false};
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            boolean up = t < 130;
            at(p, way(a, 90, 8).add(0, up ? 6 : 0, 0));
            if (t == 65 || t == 130) a.does("TURNS");
            if (t == 100 || t == 129) p.hurtTime = t == 129 ? 0 : p.hurtTime;
            if (up && p.hurtTime > 0) hit[0] = true;
            if (!up) check(helper, p.hurtTime == 0, "on the floor it goes over them");
            if (t < 180) return;
            check(helper, hit[0], "up there it should rake them");
            done(helper, a, p);
        });
    }

    /** With one star of it out, there's somewhere in each figure a player can stand. */
    static void gaps(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 5) return;
            for (Astrologer.Figure f : Astrologer.Figure.values()) check(helper, a.gap(f) > 1.2, f + " leaves too little room: " + a.gap(f));
            done(helper, a, p);
        });
    }

    /** He can't be left without any, and he ends as a stone, with what's left still lit. */
    static void ends(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            if (t < 200 || a.isAlive()) at(p, way(a, 90, 14));
            if (t == 5) {
                a.does("LOOSE");
                for (int i = 0; i < 17; i++) a.loses(i);
            }
            if (t == 6) a.does("ENDS");
            if (a.isAlive()) {
                check(helper, t < 200, "he should have ended: " + a.act());
                return;
            }
            var o = net.minecraft.core.BlockPos.containing(a.homeAt());
            int n = 0;
            for (var q : net.minecraft.core.BlockPos.betweenClosed(o.offset(-16, 6, -16), o.offset(16, 16, 16))) if (helper.getLevel().getBlockState(q).is(net.minecraft.world.level.block.Blocks.SEA_LANTERN)) n++;
            check(helper, n == 1, "the last one should stay lit: " + n);
            check(helper, !helper.getLevel().getBlockState(o.above()).isAir(), "and he should stay too");
            done(helper, a, p);
        });
    }
}
