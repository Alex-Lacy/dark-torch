package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FightMobs;
import darktorch.fight.Smith;
import darktorch.fight.Smith.Act;
import darktorch.fight.Smith.Blade;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** What the Smith's fight stands on. */
final class SmithTests {
    private SmithTests() {}

    private static void at(Smith s, ServerPlayer p, Vec3 middle, double x, double z) {
        p.snapTo(middle.x + x, middle.y, middle.z + z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static Vec3 middle(GameTestHelper helper) {
        return helper.absoluteVec(new Vec3(1.5, 1, 1.5));
    }

    /** Somebody keeps his anvil between them all the while: his blade breaks on it, and never sooner than the glow lets it. */
    static void cracks(GameTestHelper helper) {
        Vec3 m = middle(helper);
        int[] seen = {0, -200};
        ring(helper, FightMobs.SMITH.get(), 22, (b, p, t) -> {
            if (t == 2) {
                b.begins(helper.getLevel());
                b.act(Act.PROVES);
            }
            if (t < 3) return;
            // Always straight across the anvil from him.
            Vec3 off = m.subtract(b.position()).multiply(1, 0, 1).normalize();
            at(b, p, m, off.x * 2.4, off.z * 2.4);
            if (b.act() == Act.PROVES && b.position().distanceTo(m) < 4.5) b.does("STRAIGHT");
            int n = b.pieces().size() * 3 + b.cracks();
            if (n > seen[0]) {
                check(helper, n == seen[0] + 1, "more than one crack at once: " + n);
                check(helper, t - seen[1] >= 155, "two cracks " + (t - seen[1]) + " ticks apart");
                seen[0] = n;
                seen[1] = t;
            }
            check(helper, t < 860, "it never broke: " + n + " " + b.act() + " " + b.position().subtract(m));
            if (b.pieces().size() == 1) {
                check(helper, b.act() == Act.READS, "he should be forging another: " + b.act());
                done(helper, b, p);
            }
        });
    }

    static void spoils(GameTestHelper helper) {
        Vec3 m = middle(helper);
        ring(helper, FightMobs.SMITH.get(), 22, (b, p, t) -> {
            at(b, p, m, 10, 0);
            if (t == 2) {
                b.begins(helper.getLevel());
                b.does("FORGES");
            }
            // Three pumps while it's in the fire, and then as many blows on it as you like.
            if (b.act() == Act.HEATS) for (int k = 0; k < 2; k++) p.interactOn(b.prop("bellows"), net.minecraft.world.InteractionHand.MAIN_HAND, Vec3.ZERO);
            if (b.act() == Act.HAMMERS && b.prop("bar") != null) b.prop("bar").hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 10);
            if (t > 10 && b.act() == Act.PROVES) {
                check(helper, b.spoiled() && b.cracks() == 1 && b.white(), "it should be born with one crack: " + b.cracks() + " " + b.spoiled());
                check(helper, b.form() == 1, "a full forging should bring on the next form: " + b.form());
                done(helper, b, p);
            }
        });
    }

    static void share(GameTestHelper helper) {
        Vec3 m = middle(helper);
        ring(helper, FightMobs.SMITH.get(), 22, (b, p, t) -> {
            at(b, p, m, 0, 6);
            if (t == 2) {
                b.begins(helper.getLevel());
                b.act(Act.PROVES);
                wound(b, p, 5000);
                check(helper, Math.abs((1 - b.left()) * b.pool() - 100) < 2, "one blow took " + (1 - b.left()) * b.pool());
                wound(b, p, 5000);
                wound(b, p, 5000);
                check(helper, Math.abs((1 - b.left()) * b.pool() - 200) < 2, "three took " + (1 - b.left()) * b.pool());
            }
            if (t < 4) return;
            // From off his floor, nothing.
            at(b, p, m, 0, 40);
            float had = b.getHealth();
            wound(b, p, 50);
            check(helper, b.getHealth() == had, "it was hurt from off the floor");
            done(helper, b, p);
        });
    }

    static void door(GameTestHelper helper) {
        Vec3 m = middle(helper);
        ring(helper, FightMobs.SMITH.get(), 22, (b, p, t) -> {
            if (t < 2) return;
            at(b, p, m, 0, 14);
            if (t == 2) {
                b.begins(helper.getLevel());
                b.does("FORGES");
            }
            if (b.form() == 1 && b.act() == Act.HAMMERS) for (int k = 0; k < 2; k++) wound(b, p, 30);
            if (b.form() == 1 && b.act() == Act.PROVES && b.pieces().isEmpty() && b.blade() == Blade.PLAIN) {
                b.does("BLADE_PLAIN");
                b.does("FORGES_SHORT");
            }
            if (b.blade() == Blade.DOOR) {
                var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(net.minecraft.world.entity.EntityTypes.ARROW, helper.getLevel());
                arrow.setOwner(p);
                arrow.setPos(b.position().add(Vec3.directionFromRotation(0, b.getYRot()).scale(3)));
                b.act(Act.PROVES);
                float had = b.getHealth();
                b.hurtServer(helper.getLevel(), helper.getLevel().damageSources().arrow(arrow, p), 20);
                check(helper, b.getHealth() == had, "the door should turn an arrow from the front");
                done(helper, b, p);
            }
            check(helper, t < 860, "he never made it: " + b.blade() + " " + b.act());
        });
    }

    static void master(GameTestHelper helper) {
        ring(helper, FightMobs.SMITH.get(), 22, (b, p, t) -> {
            if (t == 2) {
                b.begins(helper.getLevel());
                for (String k : new String[] {"REACH", "PLAIN", "HOT"}) {
                    b.does("BLADE_" + k);
                    b.does("BREAKS");
                }
                b.does("SECOND");
                b.does("FORGES");
            }
            if (t < 10 || b.act() != Act.PROVES) return;
            check(helper, b.blade() == Blade.MASTER, "it should be the last one: " + b.blade());
            check(helper, b.band(Blade.REACH) && b.band(Blade.HOT) && !b.band(Blade.DOOR) && !b.band(Blade.DARTS), "it should have in it only what was broken");
            done(helper, b, p);
        });
    }

    /** Each of his strokes, seen coming, can be stepped out of by somebody who only walks. */
    static void safe(GameTestHelper helper) {
        Vec3 m = middle(helper);
        String[] all = {"STRAIGHT", "CUTS", "UPSETS", "THRUSTS", "SLAMS"};
        int[] k = {-1, 0};
        Vec3[] way = new Vec3[1];
        ring(helper, FightMobs.SMITH.get(), 22, (b, p, t) -> {
            if (t == 2) b.begins(helper.getLevel());
            if (t < 3) return;
            if (k[0] < 0 || k[1]++ > 45) {
                if (++k[0] >= all.length) {
                    done(helper, b, p);
                    return;
                }
                k[1] = 0;
                b.teleportTo(m.x + 6, m.y, m.z);
                at(b, p, m, 6, 6);
                b.turn(0);
                b.does(all[k[0]]);
                way[0] = new Vec3(all[k[0]].equals("CUTS") ? 0 : 0.215, 0, all[k[0]].equals("CUTS") ? 0.215 : 0);
            }
            // Somebody who sees the mark, takes six ticks to believe it, and walks.
            int fixed = switch (all[k[0]]) { case "STRAIGHT" -> 20; case "CUTS", "UPSETS" -> 12; default -> 18; };
            if (k[1] > fixed + (all[k[0]].equals("CUTS") ? 2 : 3) && k[1] < 32) p.setPos(p.position().add(way[0].scale(1.3)));
            else p.setDeltaMovement(Vec3.ZERO);
            check(helper, p.getHealth() >= p.getMaxHealth(), all[k[0]] + " couldn't be stepped out of");
        });
    }
}
