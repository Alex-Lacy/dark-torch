package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.abyss.mob.BinahMobs;
import darktorch.fight.Coverer;
import darktorch.fight.Coverer.Act;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.Vec3;

/** The Coverer: a shell game with twelve mounds. */
final class CovererTests {
    private CovererTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void shoots(ServerPlayer p, Prop at) {
        ServerLevel level = (ServerLevel) p.level();
        var arrow = EntityTypes.ARROW.create(level, EntitySpawnReason.TRIGGERED);
        at.hurtServer(level, p.damageSources().arrow(arrow, p), 6);
    }

    /** The one nobody mourns that isn't it falls flat, one with a dead man in it lets him out, and its own throws it out. */
    static void pulls(GameTestHelper helper) {
        ring(helper, FightMobs.COVERER.get(), 15, (b, p, t) -> {
            at(p, b.home().add(0, 0, -5));
            if (t < 30) return;
            if (t == 30) {
                check(helper, b.up() == Coverer.MOUNDS && b.unwatched() == 4, "twelve mounds, and four nobody mourns: " + b.up() + ", " + b.unwatched());
                Prop dead = b.mound(false, true);
                check(helper, !b.uses(p, dead, 12), "a pall takes a second to pull");
                check(helper, b.uses(p, dead, Coverer.PULL), "and then it comes away");
                check(helper, !b.level().getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Zombie.class, b.getBoundingBox().inflate(30), z -> z.getType() == BinahMobs.ZOMBIE.get()).isEmpty(), "with somebody under it");
                check(helper, b.act() == Act.SHIFTS, "and it all begins to move: " + b.act());
            }
            if (b.act() == Act.SHIFTS) return;
            if (b.act() == Act.LIES) {
                check(helper, b.uses(p, b.mound(false, false), Coverer.PULL) && b.act() == Act.LIES, "an empty one is only empty");
                check(helper, b.uses(p, b.mound(true, false), Coverer.PULL) && b.act() == Act.STUNS, "and its own throws it out: " + b.act());
                float had = b.left();
                wound(b, p, 20);
                check(helper, b.left() < had, "where it can be hit");
                done(helper, b, p);
            }
            check(helper, t < 300, "it never lay still: " + b.act());
        });
    }

    /** An arrow lets out what's under a mourned one, and any other sets them all moving. */
    static void arrows(GameTestHelper helper) {
        ring(helper, FightMobs.COVERER.get(), 15, (b, p, t) -> {
            at(p, b.home().add(0, 0, -5));
            if (t == 30) {
                b.begins((ServerLevel) b.level());
                b.does("LIES");
            }
            if (t != 45) return;
            int up = b.up();
            shoots(p, b.mound(false, true));
            check(helper, b.up() == up - 1 && b.act() == Act.LIES, "a mourned one opens: " + b.up() + " " + b.act());
            shoots(p, b.mound(false, false));
            check(helper, b.up() == up - 1 && b.act() == Act.SHIFTS, "another starts the shuffle: " + b.act());
            done(helper, b, p);
        });
    }

    /** At a third it stops, goes under, and covers the whole field again, with four still unwatched. */
    static void marks(GameTestHelper helper) {
        int[] was = {0};
        ring(helper, FightMobs.COVERER.get(), 15, (b, p, t) -> {
            at(p, b.home().add(0, 0, -5));
            if (t == 30) b.begins((ServerLevel) b.level());
            if (t < 31) return;
            check(helper, b.left() >= 0.666f - b.form() * 0.3335f || b.form() > was[0], "nothing goes past a mark: " + b.left());
            if (b.act() == Act.FOLDS) was[0] = 1;
            if (was[0] == 0) {
                if (b.act() == Act.SHIFTS || b.act() == Act.LIES) b.does("CATCH");
                else if (b.act() == Act.BACKS || b.act() == Act.STUNS) {
                    b.does("STUNS");
                    if (t % 4 == 0) wound(b, p, 60);
                }
            } else if (b.act() == Act.SHIFTS) {
                check(helper, b.form() == 1, "it should be at the second pall");
                check(helper, b.up() == Coverer.MOUNDS && b.unwatched() == 4, "everything covered again: " + b.up() + ", " + b.unwatched());
                done(helper, b, p);
            }
            check(helper, t < 700, "it never went under: " + b.left() + " " + b.act());
        });
    }

    /** A pall thrown on somebody covers something of theirs, and on the ground it's one more mound. */
    static void casts(GameTestHelper helper) {
        int[] from = {0, 0};
        ring(helper, FightMobs.COVERER.get(), 15, (b, p, t) -> {
            Vec3 stands = b.home().add(0, 0, -5);
            if (t == 30) {
                b.begins((ServerLevel) b.level());
                b.does("CATCH");
                b.does("CASTS");
                from[1] = b.up();
            }
            at(p, stands);
            if (t < 31) return;
            int n = t - 30;
            if (n == Coverer.CAST + Coverer.FLIES + 5) {
                check(helper, b.draped(p), "it should have something of theirs covered");
                b.does("CASTS");
            }
            if (n > Coverer.CAST + Coverer.FLIES + 9) at(p, stands.add(6, 0, 0));
            if (n == 2 * (Coverer.CAST + Coverer.FLIES) + 12) {
                check(helper, b.up() == from[1] + 1, "a miss should be another mound: " + b.up() + " after " + from[1]);
                done(helper, b, p);
            }
        });
    }

    /** Whoever crowds it is smothered, and somebody four blocks off isn't. */
    static void smothers(GameTestHelper helper) {
        ring(helper, FightMobs.COVERER.get(), 15, (b, p, t) -> {
            boolean second = t >= 110;
            if (t < 40) {
                at(p, b.home().add(0, 0, -5));
                return;
            }
            if (t == 40) {
                b.begins((ServerLevel) b.level());
                b.does("CATCH");
            }
            at(p, b.position().add(0, 0, second ? -4 : -2));
            if (t == 41 || t == 110) {
                p.removeAllEffects();
                b.does("SMOTHERS");
            }
            if (t == 41 + Coverer.SMOTHER + 4) check(helper, p.hasEffect(MobEffects.BLINDNESS), "it should have come down over them");
            if (t == 110 + Coverer.SMOTHER + 4) {
                check(helper, !p.hasEffect(MobEffects.BLINDNESS), "four blocks away is out from under it");
                done(helper, b, p);
            }
        });
    }

    /** It doesn't die. It lies there until somebody takes the pall off, and there's nothing under it. */
    static void ends(GameTestHelper helper) {
        ring(helper, FightMobs.COVERER.get(), 15, (b, p, t) -> {
            if (t < 30) return;
            if (t == 30) {
                b.begins((ServerLevel) b.level());
                b.does("ENDS");
            }
            if (t == 35) {
                check(helper, b.hem() != null, "there should be a hem to take hold of");
                check(helper, !b.uses(p, b.hem(), 20) && b.uses(p, b.hem(), 40), "it takes two seconds");
                check(helper, b.act() == Act.GOES, "and then it comes away: " + b.act());
            }
            // The clock of this test is its own, so it's looked at just before it's gone.
            if (t == 35 + Coverer.GO - 6) {
                check(helper, b.up() == 0 || b.act() == Act.GOES, "everything's going");
                done(helper, b, p);
            }
        });
    }
}
