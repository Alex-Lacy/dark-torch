package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Faces;
import darktorch.fight.FaceOfTheDeep;
import darktorch.fight.FaceOfTheDeep.Act;
import darktorch.fight.FaceOfTheDeep.Lid;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Face of the Deep: what wakes it, what it's hurt by, and that nobody's caught who has done what there was to do. */
final class FaceTests {
    private FaceTests() {}

    /** The ring, with the Deep for a floor as it has at home. */
    private static void deep(GameTestHelper helper, FightGameTests.Each<FaceOfTheDeep> each) {
        ring(helper, FightMobs.FACE_OF_THE_DEEP.get(), 52, (b, p, t) -> {
            BlockPos o = BlockPos.containing(b.home());
            if (t == 0) for (BlockPos q : BlockPos.betweenClosed(o.offset(-52, -1, -52), o.offset(52, -1, 52))) if (helper.getLevel().getBlockState(q).is(Blocks.DIRT)) helper.getLevel().setBlock(q, AbyssBlocks.DEEP.get().defaultBlockState(), 2);
            each.tick(b, p, t);
        });
    }

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
        p.fallDistance = 0;
    }

    private static Vec3 eye(FaceOfTheDeep b, int which) {
        return b.home().add((which * 2 - 1) * FaceOfTheDeep.EYES, 0, FaceOfTheDeep.EYE_Z);
    }

    private static BlockPos under(FaceOfTheDeep b, Vec3 at) {
        return BlockPos.containing(at.x, b.home().y - 0.5, at.z);
    }

    /** Somebody strikes a lid from as far down as that, with their hand or in the last of a fall. */
    private static void blow(FaceOfTheDeep b, ServerPlayer p, int which) {
        for (Prop t : p.level().getEntitiesOfClass(Prop.class, p.getBoundingBox().inflate(9), t -> t.kind().equals("target") && t.distanceToSqr(eye(b, which)) < 25)) {
            t.hurtServer(p.level(), p.damageSources().playerAttack(p), 8);
            return;
        }
    }

    private static double cuts(FaceOfTheDeep b, ServerPlayer p, Prop what, double worth) {
        if (what == null) return 0;
        b.damageCooldownTime = 0;
        float had = b.left();
        what.hurtServer(p.level(), p.damageSources().playerAttack(p), (float) worth);
        return (had - b.left()) * b.pool();
    }

    /** Somebody in the Hollow Crown need only knock. */
    static void knocked(GameTestHelper helper) {
        deep(helper, (b, p, t) -> {
            if (t < 3) return;
            at(p, eye(b, 1));
            if (t == 4) {
                blow(b, p, 1);
                check(helper, b.act() == Act.SLEEPS, "a knock is nothing to it: " + b.act());
                darktorch.relic.Relics.putOn(p, new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.HOLLOW_CROWN.get()));
            }
            if (t == 12) blow(b, p, 1);
            if (t < 14) return;
            check(helper, b.act() == Act.WAKES, "with the crown on it should have been woken: " + b.act());
            done(helper, b, p);
        });
    }

    /** Nothing gentle wakes it, nor a long fall that's broken. A blow in a long one that's lived through does. */
    static void woken(GameTestHelper helper) {
        deep(helper, (b, p, t) -> {
            Vec3 e = eye(b, 1);
            if (t == 2) check(helper, b.act() == Act.SLEEPS, "it should be asleep: " + b.act());
            if (t < 3) return;
            if (t < 20) {
                at(p, e);
                blow(b, p, 1);
                check(helper, b.act() == Act.SLEEPS, "a blow from the ground woke it");
                return;
            }
            // Down 16, then into water from 30, then down 26 with nothing under them.
            double[] from = {16, 30, 26};
            int k = (t - 20) / 60, n = (t - 20) % 60;
            if (k > 2) {
                check(helper, false, "it's still asleep after a long dive: " + b.act());
                return;
            }
            if (n < 30) {
                double left = Math.max(0, from[k] - n);
                p.snapTo(e.x, b.home().y + left, e.z);
                p.setOnGround(left == 0);
                p.fallDistance = left == 0 ? 0 : k == 1 && left < 2 ? 0 : from[k] - left;
                if (left == 1) blow(b, p, 1);
            } else at(p, e.add(12, 0, 0));
            if (k < 2) check(helper, b.act() == Act.SLEEPS, (k == 0 ? "a fall of sixteen" : "a fall that was broken") + " woke it");
            else if (b.act() == Act.WAKES) done(helper, b, p);
        });
    }

    /** Its eye opens and can be hurt, more in the pupil, and no blow takes more than a sixtieth of it. */
    static void counted(GameTestHelper helper) {
        deep(helper, (b, p, t) -> {
            Vec3 e = eye(b, 1);
            if (t == 1) b.does("WAKES");
            if (t < 2) return;
            if (b.act() == Act.WAKES) {
                at(p, e.add(0, 1, 0));
                return;
            }
            if (b.lid(1) == Lid.OPEN || b.lid(0) == Lid.OPEN) {
                b.does("RESTS");
                int k = b.lid(1) == Lid.OPEN ? 1 : 0;
                check(helper, helper.getLevel().getBlockState(under(b, eye(b, k)).below()).is(FightMobs.DEEP_EYE.get()), "there's a ball under its lids");
                at(p, eye(b, k).add(-4, -1, 0));
                p.setXRot(0);
                double plain = cuts(b, p, b.soft(k), 20);
                check(helper, Math.abs(plain - 20) < 0.2, "a blow on the white is what it is: " + plain);
                at(p, b.pupilOf(k).position());
                p.setXRot(90);
                double pupil = cuts(b, p, b.soft(k), 20);
                check(helper, Math.abs(pupil - 30) < 0.3, "one on the pupil is half as much again: " + pupil);
                double most = cuts(b, p, b.soft(k), 900);
                check(helper, Math.abs(most - b.pool() / 60) < 0.5, "and no one blow is more than a sixtieth: " + most);
                done(helper, b, p);
            } else at(p, e.add(0, 1, 0));
        });
    }

    /** Whoever climbs out in time isn't hurt by its lids, and whoever stays is, and is thrown out on top of them. */
    static void blinks(GameTestHelper helper) {
        int[] k = {-1}, n = {0};
        deep(helper, (b, p, t) -> {
            if (t == 1) {
                b.does("WAKES");
                b.does("RESTS");
                b.does("SEAM");
            }
            if (t < 3) return;
            if (k[0] < 0) {
                at(p, b.home().add(0, 2, 0));
                if (b.lid(0) == Lid.OPEN || b.lid(1) == Lid.OPEN) {
                    k[0] = b.lid(0) == Lid.OPEN ? 0 : 1;
                    b.does("LASHES");
                }
                return;
            }
            n[0]++;
            if (n[0] == 5) p.setHealth(p.getMaxHealth());
            if (n[0] < 8) at(p, eye(b, k[0]).add(0, -1, 0));
            if (b.lid(k[0]) == Lid.SHUT) {
                check(helper, p.getY() > b.home().y - 0.1, "they should be out of it: " + (p.getY() - b.home().y));
                check(helper, p.getLastDamageSource() != null, "and hurt");
                for (int x = -1; x <= 1; x++) check(helper, helper.getLevel().getBlockState(under(b, eye(b, k[0]).add(x, 0, 0)).above()).is(FightMobs.DEEP_FOLD.get()), "its lid should bulge");
                done(helper, b, p);
            } else check(helper, n[0] < 60, "it never shut");
        });
    }

    /** What's built on it makes it frown, its brows come up, and the skin under a pillar throws it off. */
    static void pillar(GameTestHelper helper) {
        deep(helper, (b, p, t) -> {
            Vec3 foot = b.home().add(10.0, 0, 22.0);
            if (t == 1) {
                b.does("WAKES");
                b.does("RESTS");
            }
            at(p, foot.add(0, 10, 0));
            if (t < 30) return;
            if (t == 30) for (int y = 0; y < 10; y++) {
                BlockPos q = BlockPos.containing(foot).above(y);
                var snap = net.neoforged.neoforge.common.util.BlockSnapshot.create(helper.getLevel().dimension(), helper.getLevel(), q);
                helper.getLevel().setBlockAndUpdate(q, Blocks.COBBLESTONE.defaultBlockState());
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent(snap, Blocks.AIR.defaultBlockState(), p));
            }
            if (t == 31) check(helper, b.built() == 10, "it knows what's on it: " + b.built());
            if (t == 60) {
                check(helper, b.mood() == FaceOfTheDeep.Mood.FROWNING, "it should frown: " + b.mood());
                check(helper, helper.getLevel().getBlockState(BlockPos.containing(b.home().add(16, 1, FaceOfTheDeep.EYE_Z - 8))).is(FightMobs.DEEP_FOLD.get()), "its brows should be up");
                b.does("TWITCHES");
            }
            if (t == 60 + FaceOfTheDeep.HUM + 8) {
                for (int y = 0; y < 10; y++) check(helper, helper.getLevel().getBlockState(BlockPos.containing(foot).above(y)).isAir(), "the pillar should be down, at " + y);
                done(helper, b, p);
            }
        });
    }

    /** Behind its nose there's no wind. Out in front of it there is, and it takes a lamp's image with it. */
    static void gale(GameTestHelper helper) {
        deep(helper, (b, p, t) -> {
            if (t == 1) {
                b.does("WAKES");
                b.does("RESTS");
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LANTERN));
            }
            boolean first = t < 200;
            int n = first ? t - 50 : t - 200;
            Vec3 stands = first ? b.home().add(0, 0, -8.5) : b.home().add(9, 0, 2);
            if (n < FaceOfTheDeep.BREATH + FaceOfTheDeep.PULL) at(p, stands);
            if (n == 0) b.does("GALE");
            if (n != FaceOfTheDeep.BREATH + FaceOfTheDeep.PULL + 6) return;
            check(helper, b.dark(p) != first, first ? "the wind found them behind its nose" : "the wind missed them");
            if (!first) done(helper, b, p);
        });
    }

    /** A puff for each word that was typed on it, up to three, and the lips are soft for as long. */
    static void words(GameTestHelper helper) {
        int[] puffs = {0};
        deep(helper, (b, p, t) -> {
            if (t == 1) {
                b.does("WAKES");
                b.does("RESTS");
            }
            at(p, b.home().add(20, 0, 8));
            if (t < 50) return;
            if (t == 50) {
                check(helper, !FaceOfTheDeep.hears(p, "one two three four five"), "awake, it doesn't give it straight back");
                b.does("SPEAKS");
            }
            int n = t - 50 - FaceOfTheDeep.BREATH;
            if (n == 3) check(helper, b.tongue().size() == 9, "its lips should be parted: " + b.tongue().size());
            if (n == 3) check(helper, cuts(b, p, b.tongue().getFirst(), 20) > 19, "and soft");
            if (n == 40) check(helper, b.act() == Act.SPEAKS, "three puffs, not one: " + b.act());
            if (n == 60) check(helper, b.act() == Act.WATCHES, "nor five: " + b.act());
            if (n == 130) {
                check(helper, b.tongue().isEmpty(), "they should have met again");
                done(helper, b, p);
            }
        });
    }

    /** Hurt to the last it doesn't die. Its eyes stay open and lit, whoever fought it is known, and what rose has gone down. */
    static void opened(GameTestHelper helper) {
        deep(helper, (b, p, t) -> {
            if (t == 1) {
                b.does("WAKES");
                b.does("RESTS");
                b.does("MOOD_FROWNING");
                b.does("SEAM");
            }
            at(p, b.home().add(20, 0, 8));
            int k = b.lid(0) == Lid.OPEN ? 0 : 1;
            if (t < 60 || b.lid(k) != Lid.OPEN) return;
            if (b.act() != Act.LIT) {
                b.setHealth(2);
                cuts(b, p, b.soft(k), 60);
                check(helper, b.isAlive() && b.act() == Act.LIT, "it should have been opened: " + b.act());
                check(helper, Faces.known(p), "the Deep should know them");
                return;
            }
            if (t < 140) return;
            for (int e = 0; e < 2; e++) check(helper, helper.getLevel().getBlockState(under(b, eye(b, e)).below()).getLightEmission() == 15, "there should be light in both its eyes");
            check(helper, helper.getLevel().getBlockState(BlockPos.containing(b.home().add(16, 0, FaceOfTheDeep.EYE_Z - 8))).isAir(), "its brows should be down");
            done(helper, b, p);
        });
    }

    /** Whether all of it is as it was. Water runs where it likes in the land under a test. */
    private static void as(GameTestHelper helper, java.util.Map<BlockPos, Block> was, BlockPos from) {
        for (var e : was.entrySet()) {
            var now = helper.getLevel().getBlockState(e.getKey());
            check(helper, now.is(e.getValue()) || !now.getFluidState().isEmpty() || !e.getValue().defaultBlockState().getFluidState().isEmpty(), "it isn't as it was at " + e.getKey().subtract(from) + ": " + now);
        }
    }

    /** Left alone it goes back to how it was, all of it, and mends. Hurt, any blow wakes it. */
    static void sinks(GameTestHelper helper) {
        java.util.Map<BlockPos, Block> was = new java.util.HashMap<>();
        deep(helper, (b, p, t) -> {
            BlockPos o = BlockPos.containing(b.home());
            if (t == 1) {
                for (BlockPos q : BlockPos.betweenClosed(o.offset(-47, -2, -35), o.offset(47, 4, 35))) was.put(q.immutable(), helper.getLevel().getBlockState(q).getBlock());
                b.does("WAKES");
                b.does("RESTS");
                b.does("MOOD_FROWNING");
                b.does("SEAM");
            }
            at(p, b.home().add(20, 0, 8));
            if (t == 70) {
                b.setHealth(b.getMaxHealth() * 0.7f);
                b.does("SINKS");
            }
            if (t < 80 + FaceOfTheDeep.SINK) return;
            check(helper, b.act() == Act.SLEEPS || b.act() == Act.WAKES, "it should be asleep: " + b.act());
            if (b.act() == Act.WAKES) {
                done(helper, b, p);
                return;
            }
            as(helper, was, o);
            at(p, eye(b, 0));
            blow(b, p, 0);
            check(helper, b.act() == Act.WAKES, "hurt, it should have been woken by that: " + b.act());
        });
    }

    /** Half hurt, it can't be hurt while water carries whoever's on it up and sets them down. Then its great eyes are frozen, and are only skin. */
    static void changes(GameTestHelper helper) {
        double[] high = {0}, again = {-1}, up = {0};
        deep(helper, (b, p, t) -> {
            if (t == 1) {
                b.does("WAKES");
                b.does("RESTS");
                b.does("SEAM");
                at(p, b.home().add(12, 0, 6));
            }
            int k = b.lid(0) == Lid.OPEN ? 0 : 1;
            if (!b.second()) {
                at(p, b.home().add(12, 0, 6));
                if (b.lid(k) != Lid.OPEN) return;
                b.setHealth(b.getMaxHealth() * 0.405f);
                cuts(b, p, b.soft(k), 60);
                check(helper, b.act() == Act.CHANGES, "at half its health it should change: " + b.act());
                return;
            }
            if (b.act() == Act.CHANGES) {
                // Nobody's at the other end of a player in a test, so it's moved from here.
                Vec3 v = p.getDeltaMovement();
                p.snapTo(p.getX() + v.x, Math.max(b.home().y, p.getY() + v.y), p.getZ() + v.z);
                high[0] = Math.max(high[0], p.getY() - b.home().y);
                // Whoever jumps out of the top of it and comes back to its foot stays on the ground.
                if (high[0] > 29 && ++up[0] == 20) {
                    p.snapTo(p.getX(), b.home().y, p.getZ());
                    p.setDeltaMovement(Vec3.ZERO);
                    again[0] = 0;
                } else if (again[0] >= 0) again[0] = Math.max(again[0], p.getY() - b.home().y);
                check(helper, p.getLastDamageSource() == null, "it hurts nobody");
                return;
            }
            check(helper, high[0] > 25, "they should have been carried up: " + high[0]);
            check(helper, again[0] >= 0 && again[0] < 4.5, "but only once: " + again[0]);
            check(helper, p.getY() < b.home().y + 2, "and set down: " + (p.getY() - b.home().y));
            for (int e = 0; e < 2; e++) {
                check(helper, b.lid(e) == Lid.FROZEN && b.soft(e) == null, "its eyes should be frozen");
                check(helper, helper.getLevel().getBlockState(under(b, eye(b, e)).above(2)).is(FightMobs.DEEP_EYE.get()), "in a dome");
            }
            done(helper, b, p);
        });
    }

    /** A lamp that's put away isn't called. One that stays lit is, and an eye opens where it was, not where it is. */
    static void calls(GameTestHelper helper) {
        Vec3[] was = {null};
        int[] n = {-1};
        deep(helper, (b, p, t) -> {
            if (t == 1) {
                b.does("WAKES");
                b.does("SECOND");
            }
            Vec3 stands = b.home().add(12, 0, 6);
            if (t == 20 || t == 90) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LANTERN));
                b.does("REGARDS");
            }
            if (t == 60) {
                check(helper, b.calls(p) > 0 && b.calls(p) < 1, "it should be looking at it: " + b.calls(p));
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
            if (t == 64) check(helper, b.calls(p) == 0 && b.act() == Act.WATCHES, "a lamp that's gone can't be called");
            if (t == 160) check(helper, b.calls(p) >= 1, "it should have called it: " + b.calls(p));
            if (t < 165) {
                at(p, stands);
                return;
            }
            n[0]++;
            if (n[0] == 0) {
                was[0] = p.position();
                b.does("CALLS");
            }
            if (n[0] < FaceOfTheDeep.AHEAD - 2) {
                at(p, stands.add(6, 0, 6));
                check(helper, b.lesser().isEmpty(), "not before its time");
                return;
            }
            if (n[0] == FaceOfTheDeep.AHEAD + 4) {
                check(helper, b.lesser().size() == 1 && b.lesser().getFirst().position().subtract(was[0]).horizontalDistance() < 1.5, "an eye should be open where they were: " + b.lesser());
                double first = cuts(b, p, b.lesser().getFirst(), 20);
                check(helper, Math.abs(first - 30) < 0.3, "at first it's hurt by half as much again: " + first);
            }
            if (n[0] == FaceOfTheDeep.AHEAD + 40) {
                double then = cuts(b, p, b.lesser().getFirst(), 20);
                check(helper, Math.abs(then - 20) < 0.3, "and then by what a blow is: " + then);
                p.setHealth(p.getMaxHealth());
            }
            if (n[0] > FaceOfTheDeep.AHEAD + 40 && !b.lesser().isEmpty()) at(p, b.lesser().getFirst().position());
            if (n[0] <= FaceOfTheDeep.AHEAD + 90) return;
            check(helper, b.lesser().isEmpty() && p.getLastDamageSource() != null, "it should have shut on them");
            check(helper, p.getY() > b.home().y - 0.1, "and put them out");
            for (int x = -2; x <= 2; x++) check(helper, helper.getLevel().getBlockState(under(b, was[0].add(x, 0, 0))).is(AbyssBlocks.DEEP.get()), "and be skin again");
            done(helper, b, p);
        });
    }

    /** From its second form too, and with an eye open in its cheek, it goes back to how it was asleep. */
    static void sunk(GameTestHelper helper) {
        java.util.Map<BlockPos, Block> was = new java.util.HashMap<>();
        deep(helper, (b, p, t) -> {
            BlockPos o = BlockPos.containing(b.home());
            at(p, b.home().add(20, 0, 8));
            if (t == 1) {
                for (BlockPos q : BlockPos.betweenClosed(o.offset(-35, -2, -47), o.offset(35, 4, 47))) was.put(q.immutable(), helper.getLevel().getBlockState(q).getBlock());
                b.does("WAKES");
                b.does("SECOND");
            }
            if (t == 40) b.does("CALLS_TWICE");
            if (t == 40 + FaceOfTheDeep.AHEAD + 10) {
                check(helper, b.lesser().size() == 2, "there should be two of them: " + b.lesser().size());
                b.does("SINKS");
                check(helper, b.lesser().isEmpty(), "and none now");
            }
            if (t < 60 + FaceOfTheDeep.AHEAD + FaceOfTheDeep.SINK) return;
            check(helper, b.act() == Act.SLEEPS && !b.second(), "it should be asleep: " + b.act());
            as(helper, was, o);
            done(helper, b, p);
        });
    }

    /** There's one here and there, far from every trunk, with nothing hanging over it. */
    static void places(GameTestHelper helper) {
        AbyssMap map = new AbyssMap(7);
        var all = Faces.near(map, 0, 0, 5000);
        check(helper, all.size() > 6 && all.size() < 50, "there should be some, and not many: " + all.size());
        for (Faces.Face f : all) {
            AbyssMap.Trunk t = map.trunk(AbyssMap.DAAT, darktorch.abyss.Daat.DEEP_Y + 2, f.x(), f.z(), 2000);
            check(helper, t == null || Math.hypot(t.x() - f.x(), t.z() - f.z()) - t.r() >= 300, "it's too near a trunk");
        }
        check(helper, all.equals(Faces.near(new AbyssMap(7), 0, 0, 5000)), "and always in the same places");
        helper.succeed();
    }
}
