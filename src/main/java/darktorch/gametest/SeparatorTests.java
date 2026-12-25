package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.Separator;
import darktorch.fight.Separator.Act;
import darktorch.fight.Tally;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.phys.Vec3;

/** The Bridge of the Separator: which side it shows to whom, what that side bears, and who's on it. */
final class SeparatorTests {
    private SeparatorTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    /** Where they step up, and a place so far from the middle. */
    private static Vec3 along(Separator b, double z) {
        return b.home().add(0, 0, z);
    }

    private static boolean solid(ServerLevel level, Separator b, int x, int z) {
        BlockPos p = BlockPos.containing(b.home().add(x, -1, z));
        return !level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    static void sides(GameTestHelper helper) {
        ring(helper, FightMobs.SEPARATOR.get(), 30, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t < 2 || t > 40 && t < 44) to(p, along(b, -26));
            if (t == 2) Tally.clear(p);
            if (t >= 2 && t < 20) to(p, along(b, -Separator.HALF - 0.6));
            if (t == 19) {
                check(helper, b.side() == Separator.WIDE && b.act() == Act.WALKS, "somebody with nothing on them has it flat: " + b.side() + " " + b.act());
                check(helper, solid(level, b, 1, 0) && solid(level, b, -1, 5), "three wide");
            }
            // They go home, and come back with more on them.
            if (t >= 20 && t < 100) to(p, along(b, -Separator.HALF - 20));
            if (t == 99) check(helper, b.act() == Act.EMPTY, "it should be nobody's: " + b.act());
            if (t == 100) Tally.set(p, 10);
            if (t >= 100 && t < 130) to(p, along(b, -Separator.HALF - 0.6));
            if (t == 129) {
                check(helper, b.side() == Separator.NARROW && b.act() == Act.TURNED, "ten is its narrow side: " + b.side() + " " + b.act());
                check(helper, solid(level, b, 0, 0) && !solid(level, b, 1, 0), "one wide");
            }
            if (t >= 130 && t < 260) to(p, along(b, Math.min(Separator.HALF + 2, -Separator.HALF + (t - 130) * 0.4)));
            if (t == 259) {
                check(helper, b.across() && b.act() == Act.OPEN, "they're over: " + b.act());
                Tally.clear(p);
                done(helper, b, p);
            }
        });
    }

    static void falls(GameTestHelper helper) {
        ring(helper, FightMobs.SEPARATOR.get(), 30, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t < 2) to(p, along(b, -26));
            if (t == 2) Tally.set(p, 21);
            if (t >= 2 && t < 20) to(p, along(b, -Separator.HALF - 0.6));
            if (t == 20) {
                check(helper, b.side() == Separator.EDGE && b.brands() == 21 && Math.abs(b.pool() - 420) < 1, "twenty-one brands: " + b.brands() + ", " + b.pool());
                to(p, along(b, -10));
                var under = p.getBoundingBox().move(0, -0.2, 0);
                p.setShiftKeyDown(false);
                check(helper, level.noCollision(p, under), "it shouldn't bear a heavy step");
                p.setShiftKeyDown(true);
                check(helper, !level.noCollision(p, under), "it should bear a soft one");
                p.setShiftKeyDown(false);
            }
            if (t == 21) to(p, along(b, -10).add(0.8, -5, 0));
            if (t == 23) {
                check(helper, p.getZ() < b.home().z - Separator.HALF && Tally.of(p) == 22, "put back with one more: " + Tally.of(p));
                check(helper, b.brands() == 22, "and so has it: " + b.brands());
                Tally.clear(p);
                done(helper, b, p);
            }
        });
    }

    static void foul(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.SEPARATOR.get(), 30, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t < 2) to(p, along(b, -26));
            if (t == 2) Tally.set(p, 25);
            if (t >= 2 && t < 20) to(p, along(b, -Separator.HALF - 0.6));
            if (t == 25) {
                to(p, along(b, -12));
                Arrow a = new Arrow(level, p, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), null);
                b.hurtServer(level, level.damageSources().arrow(a, p), 40);
                check(helper, b.brands() == 26 && b.left() > 0.99, "a shot from there is only another brand: " + b.brands() + ", " + b.left());
            }
            if (t < 26 || seen[0] > 0) return;
            to(p, along(b, -3));
            if (t % 12 == 0) {
                b.damageCooldownTime = 0;
                b.hurtServer(level, level.damageSources().playerAttack(p), 30);
            }
            if (b.act() == Act.SINKS && b.since() > 40) {
                check(helper, b.side() == Separator.NARROW, "it should lie on its side again");
                check(helper, solid(level, b, 0, -19), "and bear them");
                seen[0] = 1;
                Tally.clear(p);
                done(helper, b, p);
            }
            check(helper, t < 1400, "it should have gone out: " + b.left() + " " + b.act());
        });
    }

    /** What it turns over is what's under them when it kneels, and it's put back. */
    static void turns(GameTestHelper helper) {
        int[] from = {-1};
        ring(helper, FightMobs.SEPARATOR.get(), 30, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t < 2) to(p, along(b, -26));
            if (t == 2) Tally.set(p, 25);
            if (t >= 2 && t < 20) to(p, along(b, -Separator.HALF - 0.6));
            if (t < 20) return;
            if (t < 40) to(p, along(b, Math.min(-4, -20 + (t - 20) * 3)));
            if (t == 30) b.does("KNEELS");
            if (t >= 40) to(p, along(b, t < 50 ? -4 : -7.5));
            BlockPos under = BlockPos.containing(b.home().add(0, -1, -4));
            if (t == 30 + Separator.KNEEL + 4) {
                for (int k = -1; k <= 1; k++) check(helper, level.getBlockState(under.offset(0, 0, k)).isAir(), "it should have turned over at " + k + ": " + level.getBlockState(under.offset(0, 0, k)) + " " + b.act() + " " + b.since() + " " + b.side() + " " + p.position().subtract(b.home()));
                check(helper, !level.getBlockState(under.offset(0, 0, -2)).isAir() && !level.getBlockState(under.offset(0, 0, 2)).isAir(), "and only there");
                check(helper, p.hurtTime == 0, "they had crept off it");
            }
            if (t == 30 + Separator.KNEEL + Separator.GONE + 4) {
                check(helper, !level.getBlockState(under).isAir(), "it should be back");
                Tally.clear(p);
                done(helper, b, p);
            }
        });
    }
}
