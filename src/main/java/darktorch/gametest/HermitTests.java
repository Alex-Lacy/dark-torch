package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FightMobs;
import darktorch.fight.Hermit;
import darktorch.fight.Hermit.Act;
import darktorch.fight.Hermit.House;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** What the Great Hermit's fight stands on: it's fought from inside, it never walks off with anybody, and it leaves each house behind it. */
final class HermitTests {
    private HermitTests() {}

    private static void goes(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
    }

    static void sits(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_HERMIT.get(), 24, (h, p, t) -> {
            if (t == 3) h.does("STAGE_0");
            if (t < 4) return;
            check(helper, h.isRemoved() || h.house() == House.BATH, "it should be in the bathhouse");
            // In its east room, near the door, out of reach of the coil and of the squeeze's end of the room.
            if (t < 700) goes(p, h.place(7, 0, 1));
            if (t > 6 && t < 700) check(helper, h.down() && h.act() != Act.RISES && h.act() != Act.TURNS, "it got up with somebody inside: " + h.act() + " at " + t);
            if (t < 700) return;
            goes(p, h.place(7, 0, 9));
            if (h.act() == Act.RISES || h.act() == Act.TURNS) done(helper, h, p);
            check(helper, t < 880, "it never got up again: " + h.act());
        });
    }

    static void squeezes(GameTestHelper helper) {
        int[] hurt = {0, 0};
        ring(helper, FightMobs.GREAT_HERMIT.get(), 24, (h, p, t) -> {
            if (t == 3) h.does("STAGE_0");
            if (t < 5) return;
            boolean back = t < 75 + Hermit.SQUEEZE;
            goes(p, h.place(-7, 0, back ? -1 : 2));
            if (t == 70 || t == 200) h.does("SQUEEZES");
            // Not one of its own, in between.
            if (t > 125 && t < 200 && t % 30 == 0) h.does("HOLDS");
            if (p.hurtTime > 0) hurt[t < 200 ? 0 : 1]++;
            p.hurtTime = 0;
            if (t < 210 + Hermit.SQUEEZE) return;
            check(helper, hurt[0] > 0, "the squeeze should have hurt at the back of the room");
            check(helper, hurt[1] == 0, "nobody should be hurt in the doorway: " + p.getLastDamageSource() + " " + h.act());
            done(helper, h, p);
        });
    }

    static void claw(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_HERMIT.get(), 24, (h, p, t) -> {
            if (t == 3) h.does("STAGE_0");
            if (t < 5) return;
            if (t < 120) goes(p, h.place(0, 0, -1));
            if (t == 20) h.does("SHUTS");
            if (t == 20 + Hermit.SHUT + 4) {
                check(helper, h.claw() != null, "the door should be shut");
                check(helper, !helper.getLevel().getBlockState(net.minecraft.core.BlockPos.containing(h.place(0, 1, 2))).isAir(), "there should be something in the doorway");
                h.claw().hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 61);
                check(helper, h.claw() == null && helper.getLevel().getBlockState(net.minecraft.core.BlockPos.containing(h.place(0, 1, 2))).isAir(), "sixty should open it");
                done(helper, h, p);
            }
        });
    }

    static void tail(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_HERMIT.get(), 24, (h, p, t) -> {
            if (t == 3) h.does("STAGE_0");
            if (t < 6) return;
            goes(p, h.place(7, 0, 0));
            if (t == 10) {
                float had = h.left();
                h.parts().getFirst().hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 50);
                float tail = had - h.left();
                had = h.left();
                wound(h, p, 50);
                float shell = had - h.left();
                check(helper, Math.abs(tail - 2 * shell) < 0.003 && tail > 0.02, "its tail should be worth twice its shell: " + tail + " " + shell);
                done(helper, h, p);
            }
        });
    }

    static void houses(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.GREAT_HERMIT.get(), 52, (h, p, t) -> {
            if (t == 3) h.does("STAGE_4");
            if (t < 4) return;
            goes(p, h.home().add(20, 0, 12));
            seen[0] |= 1 << h.house().ordinal();
            if (h.act() == Act.KEPT) {
                check(helper, seen[0] == 60, "it should have been in every shell: " + seen[0]);
                check(helper, !helper.getLevel().getBlockState(net.minecraft.core.BlockPos.containing(h.home().add(10, 1, 0))).isAir(), "the bathhouse should still be there");
                done(helper, h, p);
                return;
            }
            if (t % 5 == 0 && h.act() != Act.HOUSES) for (int k = 0; k < 3; k++) wound(h, p, 900);
            check(helper, t < 890, "it's still at it: " + h.act() + " " + h.form() + " " + h.left());
        });
    }

    static void raps(GameTestHelper helper) {
        ring(helper, FightMobs.GREAT_HERMIT.get(), 52, (h, p, t) -> {
            if (t < 3) return;
            Vec3 in = h.home().add(1, 0, 38);
            if (h.act() != Act.HOUSES && h.house() != House.TOWER) goes(p, in);
            if (h.form() == 0 && t % 41 == 0) wound(h, p, 900);
            if (h.house() != House.TOWER) {
                check(helper, t < 890, "it never got into the tower: " + h.act());
                return;
            }
            check(helper, p.position().distanceTo(in) > 5, "it went in with somebody still there");
            done(helper, h, p);
        });
    }
}
