package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FightMobs;
import darktorch.fight.Ziz;
import darktorch.fight.Ziz.Act;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Ziz: nobody dies of being saved, and a rod under its wing burns one feather, once. */
final class ZizTests {
    private ZizTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    /** Twice it puts back whoever strays from the nest. The third time it gets up. */
    static void strays(GameTestHelper helper) {
        int[] back = {0};
        ring(helper, FightMobs.ZIZ.get(), 14, (z, p, t) -> {
            if (t < 5) return;
            if (p.isPassenger()) {
                back[0]++;
                return;
            }
            if (z.act() == Act.LIFTS) {
                check(helper, back[0] > 40, "it should have put them back twice first: " + back[0]);
                done(helper, z, p);
                return;
            }
            check(helper, z.act() == Act.BROODS, "it does nobody any harm till then: " + z.act());
            at(p, z.homeAt().add(t % 20 < 10 ? 3 : 8, 0, 0));
            check(helper, t < 300, "it never lost its patience");
        });
    }

    /** Falling off isn't the end of anybody. */
    static void falls(GameTestHelper helper) {
        int[] was = {0};
        ring(helper, FightMobs.ZIZ.get(), 14, (z, p, t) -> {
            if (t < 5) return;
            if (t == 5) z.does("CIRCLES");
            if (t == 6) {
                p.snapTo(z.homeAt().x + 16, z.homeAt().y - 4, z.homeAt().z);
                p.setOnGround(false);
            }
            if (t >= 6 && was[0] == 0 && !p.isPassenger()) {
                p.setOnGround(false);
                p.setDeltaMovement(0, -0.8, 0);
                p.snapTo(p.getX(), p.getY() - 0.8, p.getZ());
            }
            if (p.isPassenger()) was[0]++;
            if (was[0] > 0 && !p.isPassenger()) {
                check(helper, was[0] > 90, "it let go too soon: " + was[0]);
                check(helper, p.position().distanceTo(z.homeAt()) < 6, "they should be in the nest: " + p.position().subtract(z.homeAt()));
                check(helper, p.getHealth() == p.getMaxHealth(), "and none the worse");
                done(helper, z, p);
            }
            check(helper, t < 260, "nobody caught them: " + z.act());
        });
    }

    /** A rod under it takes the bolt through a feather: a twentieth of it, and the rod's gone. */
    static void rods(GameTestHelper helper) {
        float[] had = {0};
        ring(helper, FightMobs.ZIZ.get(), 14, (z, p, t) -> {
            p.hurtTime = 0;
            BlockPos rod = BlockPos.containing(z.homeAt().add(6, 0, 0));
            if (t < 5) return;
            if (t == 5) {
                z.does("COVERING");
                at(p, z.homeAt().add(9, 0, 0));
            }
            if (t == 8) {
                helper.getLevel().setBlock(rod, Blocks.LIGHTNING_ROD.weathering().unaffected().defaultBlockState(), 3);
                had[0] = z.left();
                z.does("BOLTS");
            }
            if (t < 70) return;
            check(helper, z.burnt() == 1, "one feather should be gone: " + z.burnt());
            check(helper, helper.getLevel().getBlockState(rod).isAir(), "and the rod with it");
            check(helper, Math.abs(had[0] - z.left() - 0.05) < 0.002, "for a twentieth: " + (had[0] - z.left()));
            done(helper, z, p);
        });
    }

    /** Settling on somebody nearly dead takes nothing from them. */
    static void settles(GameTestHelper helper) {
        ring(helper, FightMobs.ZIZ.get(), 14, (z, p, t) -> {
            if (t < 70) return;
            if (t == 70) z.does("SETTLES");
            p.setHealth(5);
            at(p, z.homeAt().add(3, 0, 0));
            if (z.act() != Act.TENDS) {
                check(helper, t < 200, "it never came down: " + z.act());
                return;
            }
            check(helper, p.getHealth() >= 4 && p.isPassenger(), "it should have them, and leave them two hearts: " + p.getHealth() + " " + p.isPassenger());
            done(helper, z, p);
        });
    }

    /** Sixty to its foot and it lets go, and it's the one lying there. */
    static void foot(GameTestHelper helper) {
        ring(helper, FightMobs.ZIZ.get(), 14, (z, p, t) -> {
            p.hurtTime = 0;
            if (t < 5) return;
            if (t == 5) {
                z.does("COVERING");
                at(p, z.homeAt().add(8, 0, 0));
                z.does("DELIVERS");
            }
            if (t > 5 && !p.isPassenger() && z.act() == Act.DELIVERS) p.setHealth(6);
            check(helper, t < 200, "it never took them, or never let go: " + z.act() + " " + z.since());
            if (z.act() == Act.DELIVERS && p.isPassenger() && z.getY() > z.homeAt().y + 8) {
                wound(z, p, 35);
                wound(z, p, 35);
            }
            if (z.act() != Act.STUNNED || z.since() < 12) return;
            check(helper, !p.isPassenger() && p.getY() < z.homeAt().y + 3 && z.getY() < z.homeAt().y + 1, "both of them should be on the ledge");
            done(helper, z, p);
        });
    }
}
