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

/** The Face of the Deep: how it comes and goes, what it's hurt by, and that nobody's caught who has done what there was to do. */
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

    private static double cuts(FaceOfTheDeep b, ServerPlayer p, Prop what, double worth) {
        if (what == null) return 0;
        b.damageCooldownTime = 0;
        float had = b.left();
        what.hurtServer(p.level(), p.damageSources().playerAttack(p), (float) worth);
        return (had - b.left()) * b.pool();
    }

    /** It comes up out of the Deep, and only when it has lain back is it the ground. Nothing can be done to it until then. */
    static void rises(GameTestHelper helper) {
        deep(helper, (b, p, t) -> {
            at(p, b.home().add(0, 0, 60));
            if (t == 1) {
                b.does("RISES");
                check(helper, b.act() == Act.RISES && !b.awake(), "it should be on its way: " + b.act());
                check(helper, !helper.getLevel().getEntitiesOfClass(Prop.class, b.getBoundingBox().inflate(3), k -> k.kind().equals("rises")).isEmpty(), "and be seen coming");
            }
            if (t > 1 && t < FaceOfTheDeep.RISE - 2) check(helper, b.act() == Act.RISES, "it isn't there yet: " + b.act());
            if (t < FaceOfTheDeep.RISE + 6) return;
            check(helper, b.act() == Act.WAKES, "it should be the ground by now: " + b.act());
            check(helper, helper.getLevel().getEntitiesOfClass(Prop.class, b.getBoundingBox().inflate(3), k -> k.kind().equals("rises")).isEmpty(), "and there should be only one of it");
            done(helper, b, p);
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
                double plain = cuts(b, p, b.soft(k), 14);
                check(helper, Math.abs(plain - 14) < 0.2, "a blow on the white is what it is: " + plain);
                at(p, b.pupilOf(k).position());
                p.setXRot(90);
                double pupil = cuts(b, p, b.soft(k), 14);
                check(helper, Math.abs(pupil - 21) < 0.3, "one on the pupil is half as much again: " + pupil);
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
                FaceOfTheDeep.hears(p, "one two three four five");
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

    /** Beaten, it sinks, and there's nothing there afterwards to say that there ever was a face. */
    static void opened(GameTestHelper helper) {
        BlockPos[] o = {null};
        deep(helper, (b, p, t) -> {
            if (t == 1) {
                o[0] = BlockPos.containing(b.home());
                b.does("WAKES");
                b.does("RESTS");
                b.does("MOOD_FROWNING");
                b.does("SEAM");
            }
            at(p, b.home().add(20, 0, 8));
            int k = b.lid(0) == Lid.OPEN ? 0 : 1;
            if (b.act() == Act.SINKS || b.isRemoved()) {
                if (!b.isRemoved()) return;
                bare(helper, o[0]);
                done(helper, b, p);
                return;
            }
            check(helper, t < 300, "it never went: " + b.act());
            if (t < 60 || b.lid(k) != Lid.OPEN) return;
            b.setHealth(2);
            cuts(b, p, b.soft(k), 60);
            check(helper, b.isAlive() && b.act() == Act.SINKS, "beaten, it should go straight back down: " + b.act());
            check(helper, Faces.known(p), "the Deep should know them");
        });
    }

    /** Whether there's nothing of it anywhere. */
    private static void bare(GameTestHelper helper, BlockPos o) {
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-37, -3, -49), o.offset(37, 5, 49))) {
            Block now = helper.getLevel().getBlockState(q).getBlock();
            check(helper, now != FightMobs.DEEP_LID.get() && now != FightMobs.DEEP_EYE.get() && now != FightMobs.DEEP_FOLD.get() && now != FightMobs.DEEP_FLESH.get() && now != FightMobs.DEEP_LASH.get(), "it has left " + now + " at " + q.subtract(o));
        }
        for (int x = -10; x <= 10; x++) check(helper, helper.getLevel().getBlockState(o.offset(x, -1, FaceOfTheDeep.MOUTH_Z)).is(AbyssBlocks.DEEP.get()), "its mouth should be the Deep again");
    }

    /** Left alone it goes, all of it. */
    static void sinks(GameTestHelper helper) {
        BlockPos[] o = {null};
        deep(helper, (b, p, t) -> {
            if (t == 1) {
                o[0] = BlockPos.containing(b.home());
                b.does("WAKES");
                b.does("RESTS");
                b.does("MOOD_FROWNING");
                b.does("SEAM");
            }
            at(p, b.home().add(20, 0, 8));
            if (t == 70) b.does("SINKS");
            if (t < 80 + FaceOfTheDeep.SINK) return;
            check(helper, b.isRemoved(), "it should be gone: " + b.act());
            bare(helper, o[0]);
            done(helper, b, p);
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
                double first = cuts(b, p, b.lesser().getFirst(), 14);
                check(helper, Math.abs(first - 21) < 0.3, "at first it's hurt by half as much again: " + first);
            }
            if (n[0] == FaceOfTheDeep.AHEAD + 40) {
                double then = cuts(b, p, b.lesser().getFirst(), 14);
                check(helper, Math.abs(then - 14) < 0.3, "and then by what a blow is: " + then);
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

    /** From its second form too, and with an eye open in its cheek, all of it goes. */
    static void sunk(GameTestHelper helper) {
        BlockPos[] o = {null};
        deep(helper, (b, p, t) -> {
            at(p, b.home().add(20, 0, 8));
            if (t == 1) {
                o[0] = BlockPos.containing(b.home());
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
            check(helper, b.isRemoved(), "it should be gone: " + b.act());
            bare(helper, o[0]);
            done(helper, b, p);
        });
    }

    /** Wherever somebody comes down a trunk, there's somewhere near it for a face to come up, and never in its roots. */
    static void places(GameTestHelper helper) {
        AbyssMap map = new AbyssMap(7);
        int feet = 0, some = 0;
        for (int x = -4000; x <= 4000; x += 1000) for (int z = -4000; z <= 4000; z += 1000) {
            AbyssMap.Trunk t = map.trunk(AbyssMap.DAAT, darktorch.abyss.Daat.DEEP_Y + 2, x, z, 2000);
            if (t == null) continue;
            check(helper, !Faces.clear(map, t.x() + t.r() + 40, t.z(), 48), "that's in its roots");
            feet++;
            boolean any = false;
            for (int k = 0; k < 24; k++) any |= Faces.clear(map, t.x() + Math.sin(k * Math.PI / 12) * (t.r() + 100), t.z() + Math.cos(k * Math.PI / 12) * (t.r() + 100), 86);
            if (any) some++;
        }
        check(helper, feet > 20 && some >= feet * 0.95, "too few have room by them: " + some + " of " + feet);
        helper.succeed();
    }
}
