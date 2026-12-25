package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.ChainedDragon;
import darktorch.fight.ChainedDragon.Act;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/** The Chained Dragon: it's beaten by its own chains, and by nothing else. */
final class DragonTests {
    private DragonTests() {}

    private static void goes(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
    }

    private static void uses(ServerPlayer p, Prop what) {
        what.interact(p, InteractionHand.MAIN_HAND, what.position());
    }

    private static void strikes(ServerPlayer p, Prop what) {
        what.hurtServer((ServerLevel) p.level(), p.damageSources().playerAttack(p), 10);
    }

    /** Take up its chain, hook it, stand past the end of it, and be lunged at. */
    static void held(GameTestHelper helper) {
        int[] when = {0};
        ring(helper, FightMobs.CHAINED_DRAGON.get(), 38, (d, p, t) -> {
            p.hurtTime = 0;
            if (t == 5) d.does("RANGES");
            if (t < 12) return;
            Prop ring = d.ring(2, 0);
            if (t == 12) goes(p, d.chain(0).position());
            if (t == 14) uses(p, d.chain(0));
            if (t > 14 && t < 40) {
                goes(p, ring.position().add(0, -0.9, -1));
                check(helper, d.head(0).position().distanceTo(p.position()) < 24, "it shouldn't be so far from whoever has its chain");
            }
            if (t == 30) check(helper, d.chain(0).position().distanceTo(p.position()) < 2, "they should have the end of it");
            if (t == 40) uses(p, ring);
            // Round the corner, and past the end.
            if (t > 40 && d.links(0) == null) goes(p, d.home().add(17.5, 3, 6));
            if (t == 70) d.does("LUNGE");
            if (d.links(0) != null) {
                if (when[0] == 0) when[0] = t;
                Vec3 off = d.head(0).position().subtract(ring.position());
                check(helper, off.horizontalDistance() < 23.5, "its chain should have stopped it: " + off);
                goes(p, d.links(0).position().add(0, 0, 1));
                check(helper, d.links(0).getY() - d.home().y > 2.9, "the links should lie on the step");
                if (t > 73) strikes(p, d.links(0));
            }
            if (d.pinned() == 1) {
                check(helper, t - when[0] >= 30 && t - when[0] < 60, "three blows should take about two seconds: " + (t - when[0]));
                done(helper, d, p);
                return;
            }
            check(helper, t < 260, "it was never held: " + d.head(0).state() + " " + d.head(0).position().subtract(d.home()) + " " + d.links(0));
        });
    }

    static void bound(GameTestHelper helper) {
        ring(helper, FightMobs.CHAINED_DRAGON.get(), 38, (d, p, t) -> {
            p.hurtTime = 0;
            if (t < 10) return;
            if (t == 10 || t == 14) {
                goes(p, d.stand(0, 0));
                d.does("PIN");
            }
            if (t == 16) {
                check(helper, d.pinned() == 2 && d.form() == 1, "both should be pinned: " + d.pinned());
                d.does("FISTS");
            }
            if (t > 16 && d.collar() == null && d.act() != Act.HELD && d.act() != Act.BOUND) goes(p, d.stand(1, 12));
            if (d.collar() != null && d.act() == Act.FISTS && t < 200) {
                goes(p, d.ring(2, 0).position().add(0, -0.9, -1));
                if (t % 4 == 0) uses(p, d.collar());
                if (t > 105 && t % 4 == 2) uses(p, d.ring(2, 0));
            }
            if (d.act() == Act.HELD && d.links(-1) != null) {
                goes(p, d.links(-1).position().add(0, 0, 1));
                strikes(p, d.links(-1));
            }
            if (d.isRemoved()) {
                done(helper, d, p);
                return;
            }
            check(helper, t < 900, "he was never bound: " + d.act() + " " + d.collar());
        });
    }

    static void wounds(GameTestHelper helper) {
        ring(helper, FightMobs.CHAINED_DRAGON.get(), 38, (d, p, t) -> {
            p.hurtTime = 0;
            if (t < 10) return;
            goes(p, d.stand(2, 0));
            if (t == 10) d.does("PIN");
            if (t >= 20 && t < 180 && t % 16 == 0) strikes(p, d.head(0));
            if (t == 180) check(helper, d.notch(0) == 1, "ten blows in ten seconds should lift it one notch: " + d.notch(0));
            if (t == 185) strikes(p, d.stake(0));
            if (t == 186) check(helper, d.notch(0) == 0, "a hammer should put it back");
            if (t == 190) {
                check(helper, d.vermin() > 0 && d.vermin() <= 12, "there should be vermin, and no more than twelve: " + d.vermin());
                done(helper, d, p);
            }
        });
    }

    /** From the middle of a side of the lowest step, with a chain, up the nearest stair. */
    static void outrun(GameTestHelper helper) {
        ring(helper, FightMobs.CHAINED_DRAGON.get(), 38, (d, p, t) -> {
            if (t < 70) {
                if (t > 5) goes(p, d.stand(0, 5));
                return;
            }
            if (t == 70) d.does("HEAVES");
            // At a walk: five along to the stair, and six out and up it.
            double gone = Math.max(0, t - 80) * 0.2, along = Math.max(0.5, 5 - gone), out = Math.clamp(gone - 4.5, 0, 7);
            goes(p, d.stand(0, along).add(0, out < 3 ? 0 : out - 3, out));
            if (t < 70 + ChainedDragon.HEAVE + 16) return;
            check(helper, p.hurtTime == 0 && p.getHealth() == p.getMaxHealth(), "they should have got clear of it: " + p.position().subtract(d.home()));
            done(helper, d, p);
        });
    }

    static void worries(GameTestHelper helper) {
        int[] at = {0, 0};
        ring(helper, FightMobs.CHAINED_DRAGON.get(), 38, (d, p, t) -> {
            p.hurtTime = 0;
            if (t == 5) d.does("RANGES");
            if (t < 12) return;
            // Hooked to rings near and far in turn, with its foe out of its sight and out of its reach.
            Prop ring = d.ring(new int[] {2, 0, 3}[at[0]], new int[] {0, 2, 1}[at[0]]);
            if (at[1] == 0) {
                goes(p, d.chain(0).position());
                uses(p, d.chain(0));
                goes(p, ring.position().add(0, -0.9, 0));
                uses(p, ring);
                at[1] = t;
                return;
            }
            goes(p, d.home().add(0, 14, 0).add(ring.position().subtract(d.home()).multiply(-2.2, 0, -2.2)));
            if (t - at[1] == 2) d.does("RANGES");
            if (d.chain(0).position().distanceTo(ring.position()) > 1.5) {
                at[1] = 0;
                if (++at[0] == 3) done(helper, d, p);
                return;
            }
            check(helper, t - at[1] < 400, "it never got loose from ring " + at[0] + ": " + d.head(0).state() + " " + d.head(0).position().subtract(d.home()));
        });
    }

    static void niches(GameTestHelper helper) {
        ring(helper, FightMobs.CHAINED_DRAGON.get(), 38, (d, p, t) -> {
            if (t < 6) return;
            boolean open = t > 200;
            goes(p, open ? d.stand(0, 4) : d.stand(0, 0.5).add(0, 1, 3.6));
            if (t < 70) return;
            if (t == 70 || t == 230) d.does("SWEEP");
            if (t == 190) check(helper, p.getLastDamageSource() == null, "it shouldn't reach into a niche: " + p.getLastDamageSource());
            if (open && p.hurtTime > 0) done(helper, d, p);
            check(helper, t < 340, "it should have swept them off the step");
        });
    }

    /** Nothing moves till the Golden Chain has been in the groove. Then the three stakes come out, and it isn't spent. */
    static void sealed(GameTestHelper helper) {
        ring(helper, FightMobs.CHAINED_DRAGON.get(), 38, (d, p, t) -> {
            if (d.stakes().isEmpty()) return;
            Prop s = d.stakes().getFirst();
            goes(p, s.position().add(0, 0, 1));
            if (t < 60) {
                uses(p, s);
                check(helper, d.stakes().size() == 3 && s.state() == 0, "without the chain nothing should move");
                return;
            }
            p.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.GOLDEN_CHAIN.get()));
            uses(p, s);
            if (t == 60) check(helper, d.stakes().size() == 3 && s.state() == 1, "the chain should loosen them, and no more than that");
            if (d.act() != Act.UNDER) {
                check(helper, t > 180, "two seconds each: " + t);
                check(helper, !p.getMainHandItem().isEmpty(), "and the chain comes back");
                done(helper, d, p);
            }
            check(helper, t < 260, "he should be up by now");
        });
    }
}
