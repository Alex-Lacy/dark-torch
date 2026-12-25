package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.WhiteKnight;
import darktorch.fight.WhiteKnight.Act;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.phys.Vec3;

/** The Knight of the White Moon: which lane is safe, which is the one to be in, and the terms. */
final class KnightTests {
    private KnightTests() {}

    private static void swings(ServerPlayer p) {
        p.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
    }

    private static boolean running(WhiteKnight b) {
        return switch (b.act()) {
            case RUNS, LEFT, ACROSS, RAISED, STRUCK -> true;
            default -> false;
        };
    }

    /** He takes the outermost sound lane on his right, turn about, and from the third course there's a cracked one beside it. */
    static void lanes(GameTestHelper helper) {
        int[] last = {0};
        int[] his = {0, 9, 1, 8};
        ring(helper, FightMobs.WHITE_KNIGHT.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) {
                b.challenge(helper.getLevel(), p);
                check(helper, b.nag().getPassengers().contains(p), "they should be up");
            }
            p.setYRot(b.nag().getZ() < b.home().z ? 0 : 180);
            if (!running(b)) return;
            if (b.course() != last[0]) {
                last[0] = b.course();
                check(helper, b.lane() == his[b.course()], "course " + b.course() + " in lane " + b.lane());
                check(helper, b.course() != 3 || b.isCracked(9) && !b.isCracked(8), "the ninth has been ridden");
            }
            // Clear of his lance twice, and then on his bare side.
            b.steers(b.course() < 3 ? 5 : 9);
            if (b.course() == 3) swings(p);
            check(helper, b.falls() == 0, "nobody should have been thrown");
            if (b.act() == Act.STRUCK) {
                check(helper, b.course() == 3 && b.touches() == 1, "a touch: " + b.touches());
                done(helper, b, p);
            }
            check(helper, b.course() < 4, "there should have been a touch");
        });
    }

    /** The lance has the lane on his left, and nobody gets a second chance after three falls. */
    static void thrown(GameTestHelper helper) {
        int[] last = {0};
        ring(helper, FightMobs.WHITE_KNIGHT.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) b.challenge(helper.getLevel(), p);
            if (t == 64) {
                b.counts(0, 1);
                b.does("COURSE");
            }
            if (b.act() == Act.LEFT || b.act() == Act.RAISED) b.steers(b.act() == Act.LEFT ? b.lane() - 1 : b.lane());
            if (b.falls() == 2 && last[0] == 0) {
                last[0] = t;
                check(helper, b.nag().getPassengers().isEmpty() && p.getVehicle() == null, "they should be off");
                check(helper, p.hurtTime > 0, "and hurt");
            }
            if (last[0] > 0 && t == last[0] + 5) b.does("COURSE");
            if (last[0] > 0 && t > last[0] + 6 && b.act() == Act.LEFT) check(helper, false, "after two falls he raises it");
            if (b.act() == Act.BOWS) check(helper, b.falls() == 3, "three of them");
            if (WhiteKnight.sane(p)) {
                check(helper, b.isRemoved() && b.falls() == 3, "he should have gone");
                done(helper, b, p);
            }
            check(helper, t < 1000, "it never ended: " + b.act() + " " + b.falls());
        });
    }

    /** The challenger's arrow is a foul and spoils the course. Out of one, he can be struck like anybody. */
    static void fouls(GameTestHelper helper) {
        ring(helper, FightMobs.WHITE_KNIGHT.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) b.challenge(helper.getLevel(), p);
            if (t == 66) {
                b.does("WAITS");
                float had = b.left();
                FightGameTests.wound(b, p, 10);
                check(helper, b.left() < had, "he can be killed: " + b.left());
                b.does("COURSE");
            }
            if (t == 90) {
                float had = b.left();
                FightGameTests.wound(b, p, 10);
                check(helper, b.left() == had && b.fouls() == 0, "but not in a course");
                Arrow a = new Arrow(helper.getLevel(), p, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
                b.hurtServer(helper.getLevel(), helper.getLevel().damageSources().arrow(a, p), 6);
                check(helper, b.fouls() == 1 && b.act() == Act.FOUL && b.left() == had, "a foul: " + b.act());
            }
            if (t < 92 || b.act() != Act.WAITS && b.act() != Act.SALUTES) return;
            check(helper, !b.isCracked(9) && b.course() == 0, "it counted for nothing");
            var under = helper.getLevel().getBlockState(net.minecraft.core.BlockPos.containing(b.lane(9), b.home().y - 0.5, b.home().z + 30));
            check(helper, !under.is(FightMobs.CRACKED_MOONSTONE.get()), "and the bridge is whole: " + under);
            done(helper, b, p);
        });
    }

    /** Three touches and he's down. */
    static void won(GameTestHelper helper) {
        ring(helper, FightMobs.WHITE_KNIGHT.get(), 62, (b, p, t) -> {
            if (t < 62) return;
            if (t == 62) b.challenge(helper.getLevel(), p);
            if (t == 64) {
                b.counts(2, 0);
                b.does("COURSE");
            }
            // With the lance raised either side will do.
            if (t == 64 + 60) b.does("RAISED");
            if (t > 64 + 60 && b.act() == Act.RAISED) {
                b.steers(b.lane() - 1);
                swings(p);
            }
            if (b.act() == Act.FALLS) check(helper, b.touches() == 3, "three: " + b.touches());
            if (!b.isRemoved()) return;
            var left = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, b.getBoundingBox().inflate(6));
            check(helper, !left.isEmpty(), "he should have left something");
            check(helper, p.getVehicle() == null, "and they're on their own feet");
            done(helper, b, p);
        });
    }
}
