package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FightMobs;
import darktorch.fight.MillGiant;
import darktorch.fight.MillGiant.Act;
import darktorch.fight.Seat;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;

/** The Giant of the Great Mill. */
final class MillTests {
    private MillTests() {}

    private static void goes(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
    }

    private static void jumps(ServerPlayer p, boolean does) {
        p.setLastClientInput(new Input(false, false, false, false, does, false, false));
    }

    /** Swept up, let go at the top, twice the harm on its cap, and thrown off it after eight seconds. */
    static void rides(GameTestHelper helper) {
        int[] on = {0};
        ring(helper, FightMobs.MILL_GIANT.get(), 26, (g, p, t) -> {
            p.hurtTime = 0;
            if (t < 5) return;
            if (t == 5) g.does("STANDS");
            if (!p.isPassenger() && on[0] == 0) goes(p, g.swept());
            if (t == 70) g.does("CLOTH");
            if (p.getVehicle() instanceof Seat s && s.kind().equals("sail")) {
                p.setShiftKeyDown(true);
                jumps(p, p.getY() > g.getY() + 18.4);
            }
            if (p.getVehicle() instanceof Seat s && s.kind().equals("cap") && on[0] == 0) {
                on[0] = t;
                jumps(p, false);
                float had = g.left();
                wound(g, p, 50);
                check(helper, Math.abs(had - g.left() - 100 / 1950f) < 0.003, "it should be worth twice as much up there: " + (had - g.left()));
            }
            check(helper, t < 400, "they never got up there, or never came off: " + on[0] + " " + g.act() + " " + p.position().subtract(g.position()));
            if (on[0] > 0 && !p.isPassenger()) {
                check(helper, t - on[0] > 150, "that was too soon: " + (t - on[0]));
                check(helper, !g.open(), "it should have shut its housing");
                done(helper, g, p);
            }
        });
    }

    static void lattice(GameTestHelper helper) {
        ring(helper, FightMobs.MILL_GIANT.get(), 26, (g, p, t) -> {
            if (t < 5) return;
            if (t == 5) g.does("STANDS");
            goes(p, g.swept());
            if (t == 70) g.does("LATTICE");
            check(helper, !p.isPassenger(), "bare lattice doesn't carry anybody");
            if (t > 70 && p.hurtTime > 0) done(helper, g, p);
            check(helper, t < 260, "it should have struck by now");
        });
    }

    static void hands(GameTestHelper helper) {
        java.util.Set<String> had = new java.util.LinkedHashSet<>();
        ring(helper, FightMobs.MILL_GIANT.get(), 26, (g, p, t) -> {
            p.hurtTime = 0;
            if (t < 5) return;
            if (t == 5) g.does("GIANT");
            if (had.isEmpty()) goes(p, g.swept());
            if (t == 80) g.does("CLOTH");
            if (p.getVehicle() instanceof Seat s) had.add(s.kind());
            else if (!had.isEmpty()) {
                check(helper, had.toString().equals("[sail, cloth, sack, brake, free]"), "all four should have had them: " + had);
                done(helper, g, p);
            }
            check(helper, t < 400, "they were never caught, or never thrown: " + had + " " + g.act());
        });
    }

    static void chaff(GameTestHelper helper) {
        Vec3[] was = new Vec3[1];
        ring(helper, FightMobs.MILL_GIANT.get(), 26, (g, p, t) -> {
            if (t < 5) return;
            if (t == 5) g.does("STANDS");
            // Behind the granary, and then out in the open.
            Vec3 behind = g.home().add(13.6, -MillGiant.MOUND, 11), open = g.home().add(-10, -MillGiant.MOUND, 11);
            if (t < 74) goes(p, behind);
            if (t == 10) g.does("CHAFFS");
            if (t == 74) was[0] = p.position();
            if (t == 100) check(helper, p.position().distanceTo(was[0]) < 0.3 && p.getDeltaMovement().horizontalDistance() < 0.05, "it shouldn't blow behind the granary: " + p.getDeltaMovement());
            if (t > 100 && t < 280) goes(p, open);
            if (t == 220) g.does("CHAFFS");
            if (t == 290) {
                check(helper, p.getDeltaMovement().horizontalDistance() > 0.05, "it should blow out here: " + p.getDeltaMovement() + " " + g.act());
                done(helper, g, p);
            }
        });
    }

    private static void ends(GameTestHelper helper, boolean seen) {
        ring(helper, FightMobs.MILL_GIANT.get(), 26, (g, p, t) -> {
            if (t < 5) return;
            if (t == 5) g.does("GIANT");
            if (t < 70) return;
            Vec3 by = g.home().add(0, -MillGiant.MOUND, 18);
            goes(p, by);
            if (g.act() != Act.STOPS && g.act() != Act.FALLS && t % 5 == 0) wound(g, p, 900);
            Vec3 to = g.position().add(0, 20.5, 0).subtract(p.getEyePosition());
            p.setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)) + (seen ? 0 : 180));
            p.setXRot(seen ? (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())) : 0);
            if (g.act() == Act.FALLS) {
                check(helper, seen, "nobody saw him");
                done(helper, g, p);
            } else if (g.isRemoved()) {
                check(helper, !seen, "somebody saw him");
                check(helper, !helper.getLevel().getBlockState(BlockPos.containing(g.getX() + 4, g.getY(), g.getZ())).isAir(), "there should be a mill there");
                done(helper, g, p);
            }
            check(helper, t < 700, "it's still at it: " + g.act() + " " + g.left());
        });
    }

    static void seen(GameTestHelper helper) {
        ends(helper, true);
    }

    static void unseen(GameTestHelper helper) {
        ends(helper, false);
    }
}
