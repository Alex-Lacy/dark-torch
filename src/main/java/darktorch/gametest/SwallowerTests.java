package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import darktorch.fight.Swallower;
import darktorch.fight.Swallower.Act;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Swallower: what's done to him goes down, and comes back up where it was done from. */
final class SwallowerTests {
    private SwallowerTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void uses(ServerPlayer p, Prop what) {
        what.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
    }

    private static void wakes(Swallower s, ServerPlayer p, int t) {
        if (t == 2) uses(p, s.bell());
        if (t == 3) s.does("SITS");
    }

    /** Twenty blows from one place make one mark, nine across, and he's lost nothing yet. */
    static void marks(GameTestHelper helper) {
        ring(helper, FightMobs.SWALLOWER.get(), 15, (s, p, t) -> {
            if (t < 2) return;
            wakes(s, p, t);
            p.hurtTime = 0;
            at(p, s.homeAt().add(0, 0, 4));
            if (t < 5) return;
            if (t % 9 == 0 && t < 185) {
                if (s.act() != Act.SITS) s.does("SITS");
                wound(s, p, 12);
                check(helper, s.marks() == 1, "one place, one mark: " + s.marks());
            }
            if (t < 100) return;
            check(helper, s.widest() == 4, "and it should be as wide as they get: " + s.widest());
            check(helper, s.left() == 1, "he hasn't lost anything yet: " + s.left());
            done(helper, s, p);
        });
    }

    /** It comes up under whoever stayed there, and he pays for it. */
    static void heaves(GameTestHelper helper) {
        float[] low = {99};
        ring(helper, FightMobs.SWALLOWER.get(), 15, (s, p, t) -> {
            if (t < 2) return;
            wakes(s, p, t);
            at(p, s.homeAt().add(0, 0, 4));
            low[0] = Math.min(low[0], p.hurtTime > 0 ? 1 : 99);
            if (t == 70) {
                wound(s, p, 90);
                s.does("HEAVES");
            }
            if (t < 170) return;
            check(helper, Math.abs(1 - s.left() - 90 / 3000f) < 0.002, "he should have paid for it: " + (1 - s.left()) * 3000);
            check(helper, low[0] == 1, "and it should have come up under them");
            done(helper, s, p);
        });
    }

    /** With a stone down after it, it never gets where it was going, and he gags. */
    static void stone(GameTestHelper helper) {
        boolean[] did = {false, false};
        ring(helper, FightMobs.SWALLOWER.get(), 15, (s, p, t) -> {
            if (t < 2) return;
            wakes(s, p, t);
            at(p, s.homeAt().add(0, 0, 3));
            p.setYRot(180);
            p.setXRot(0);
            if (t == 70) {
                p.hurtTime = 0;
                s.does("SITS");
                wound(s, p, 90);
                uses(p, s.stones().getFirst());
            }
            if (t == 84) {
                s.does("SITS");
                p.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            }
            if (t == 100) {
                check(helper, s.stones().size() == 2, "the stone should be down him: " + s.stones().size());
                p.hurtTime = 0;
                s.does("HEAVES");
            }
            if (t > 100) check(helper, p.hurtTime == 0, "what went in before the stone shouldn't come back at anybody");
            if (s.act() == Act.GAGS && !did[0]) {
                did[0] = true;
                float had = s.left();
                check(helper, Math.abs(1 - had - 0.03) < 0.002, "he should still have paid for it: " + (1 - had));
                wound(s, p, 40);
                check(helper, Math.abs(had - s.left() - 0.02) < 0.002, "and now a blow lands, half as much again: " + (had - s.left()));
                done(helper, s, p);
                return;
            }
            check(helper, t < 240, "he never gagged: " + s.act());
        });
    }

    /** Eaten, they come up again if they ring a bell in there. */
    static void inside(GameTestHelper helper) {
        int[] in = {0, 0};
        ring(helper, FightMobs.SWALLOWER.get(), 15, (s, p, t) -> {
            if (t < 2) return;
            wakes(s, p, t);
            p.hurtTime = 0;
            if (t < 70) {
                at(p, s.homeAt().add(0, 0, 3));
                return;
            }
            if (t == 70) {
                wound(s, p, 5);
                s.does("DEVOURS");
            }
            if (s.holds(p)) {
                in[0]++;
                check(helper, p.getY() < s.homeAt().y - 4, "they should be inside him: " + p.position().subtract(s.homeAt()));
                if (in[0] == 90) uses(p, s.bells().getFirst());
            } else if (in[0] > 0) {
                check(helper, in[0] >= 89 && p.getY() > s.homeAt().y - 1, "and out again: " + in[0] + " " + p.position().subtract(s.homeAt()));
                done(helper, s, p);
                return;
            } else at(p, s.homeAt().add(0, 0, 3));
            check(helper, t < 300, "he never ate them: " + s.act());
        });
    }

    static void back(GameTestHelper helper) {
        ring(helper, FightMobs.SWALLOWER.get(), 15, (s, p, t) -> {
            if (t < 2) return;
            wakes(s, p, t);
            if (t < 5) return;
            if (t == 5) s.does("STOOPS");
            if (t < 7) return;
            at(p, s.position().add(0, 0, -5));
            float had = s.left();
            wound(s, p, 60);
            check(helper, Math.abs(had - s.left() - 0.02) < 0.002 && s.marks() == 0, "it should land at once: " + (had - s.left()) + " " + s.marks());
            at(p, s.position().add(0, 0, 6));
            had = s.left();
            wound(s, p, 60);
            check(helper, had == s.left() && s.marks() == 1, "and from in front it goes down him");
            done(helper, s, p);
        });
    }

    static void draught(GameTestHelper helper) {
        ring(helper, FightMobs.SWALLOWER.get(), 15, (s, p, t) -> {
            if (t < 2) return;
            wakes(s, p, t);
            if (t < 5) return;
            if (t == 5) s.does("DRAUGHT");
            if (t < 30) at(p, s.homeAt().add(3, 0, 8));
            if (t == 30) {
                uses(p, s.cup());
                uses(p, s.trough());
                check(helper, s.cup().state() == 1, "the cup should be full");
            }
            if (t == 32) {
                at(p, s.homeAt().add(0, 0, 3));
                s.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            }
            if (t == 45) check(helper, s.act() == Act.GIVES, "he should have drunk it: " + s.act());
            if (t > 45 && !s.isAlive()) {
                int n = 0;
                for (var q : net.minecraft.core.BlockPos.betweenClosed(net.minecraft.core.BlockPos.containing(s.homeAt()).offset(-12, 21, -12), net.minecraft.core.BlockPos.containing(s.homeAt()).offset(12, 21, 12))) if (helper.getLevel().getBlockState(q).is(Blocks.BELL)) n++;
                check(helper, n == 6, "six bells in six frames: " + n);
                done(helper, s, p);
            }
            check(helper, t < 400, "it never ended: " + s.act());
        });
    }
}
