package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.Astrologer;
import darktorch.fight.Astrologer.Act;
import darktorch.fight.DistantProxy;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The Astrologer: his stars fall, and one of each fall can be put out. */
final class AstrologerTests {
    private AstrologerTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static Vec3 way(Astrologer a, double angle, double r) {
        double g = Math.toRadians(angle);
        return a.homeAt().add(Math.cos(g) * r, 0, Math.sin(g) * r);
    }

    private static void begins(Astrologer a, ServerPlayer p, int t) {
        if (t == 2) {
            a.join(p);
            a.begins((ServerLevel) a.level());
            a.does("RESTS");
        }
    }

    static void cup(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 3) return;
            at(p, a.homeAt().add(3, 0, 12));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(t == 3 ? Items.STICK : Items.LAVA_BUCKET));
            if (t == 3) {
                wound(a, p, 50);
                a.cup().interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, a.act() == Act.STANDS && a.left() == 1, "a stick shouldn't light it, and he's harmless and unharmed till then: " + a.act());
                return;
            }
            a.cup().interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            check(helper, a.act() == Act.WAKES, "lava should light it: " + a.act());
            check(helper, p.getMainHandItem().is(Items.BUCKET), "and the bucket's empty");
            done(helper, a, p);
        });
    }

    /** All three of them sink. The one that's broken is out, the others go back up, and that's all he loses for that fall. */
    static void star(GameTestHelper helper) {
        int[] at = {0};
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            p.hurtTime = 0;
            if (at[0] == 0) at(p, way(a, 75, 13));
            if (t == 5) a.does("BELT");
            if (t > 5 && at[0] == 0 && a.lowStar(0) && a.lowStar(1) && a.lowStar(2)) at[0] = t;
            if (at[0] == 0) {
                check(helper, t < 200, "they never sank: " + a.act());
                return;
            }
            if (t != at[0] + 30) return;
            Prop s = a.star(2);
            check(helper, s.getY() - a.homeAt().y < 4.6, "it should be low enough to hit: " + (s.getY() - a.homeAt().y));
            for (int i = 0; i < 3; i++) s.hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 9);
            check(helper, a.outStar(2) && a.litStars() == 17, "one should be out: " + a.litStars());
            a.star(1).hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 40);
            check(helper, !a.lowStar(1) && a.litStars() == 17, "and only one: " + a.litStars());
            done(helper, a, p);
        });
    }

    /** Where a star's out, nothing comes down. Where one isn't, it does. */
    static void belt(GameTestHelper helper) {
        boolean[] hit = {false, false};
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            if (t < 65) {
                at(p, way(a, 90, 13));
                return;
            }
            if (t == 65) {
                a.loses(2);
                a.reached();
                a.does("DRAWS");
            }
            // The first time, under the hole. The second, under what's left.
            boolean second = t > 160;
            if (t == 160) a.does("DRAWS");
            at(p, way(a, (second ? 180 : 0) + a.skyAt(), 11));
            if (p.hurtTime > 0) hit[second ? 1 : 0] = true;
            if (t < 230) return;
            check(helper, !hit[0], "nothing should come down where the star's out");
            check(helper, hit[1], "and it should where it isn't");
            done(helper, a, p);
        });
    }

    static void lost(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            at(p, way(a, 90, 14));
            if (t == 5) {
                a.loses(1);
                a.does("DRAWS");
            }
            if (t == 30) check(helper, a.act() == Act.LOST, "he should have reached for it and found nothing: " + a.act());
            if (t == 110) a.does("DRAWS");
            if (t == 130) {
                check(helper, a.act() == Act.DRAWS, "but only the first time: " + a.act());
                done(helper, a, p);
            }
        });
    }

    static void rakes(GameTestHelper helper) {
        boolean[] hit = {false};
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            boolean up = t < 130;
            at(p, way(a, 90, 8).add(0, up ? 6 : 0, 0));
            if (t == 65 || t == 130) a.does("TURNS");
            if (t == 100 || t == 129) p.hurtTime = t == 129 ? 0 : p.hurtTime;
            if (up && p.hurtTime > 0) hit[0] = true;
            if (!up) check(helper, p.hurtTime == 0, "on the floor it goes over them");
            if (t < 180) return;
            check(helper, hit[0], "up there it should rake them");
            done(helper, a, p);
        });
    }

    /** With one star of it out, there's somewhere in each figure a player can stand. */
    static void gaps(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 5) return;
            for (Astrologer.Figure f : Astrologer.Figure.values()) check(helper, a.gap(f) > 1.2, f + " leaves too little room: " + a.gap(f));
            done(helper, a, p);
        });
    }

    // ---- What gets up out of him ----

    private interface Then {
        void at(Astrologer a, DistantProxy b, ServerPlayer p, int t);
    }

    /** He dies with so many of his stars out, and it stands up. */
    private static void rises(GameTestHelper helper, int out, Then then) {
        int[] from = {-1};
        DistantProxy[] was = {null};
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            if (t < 2) return;
            begins(a, p, t);
            if (t == 4) {
                a.does("LOOSE");
                for (int i = 0; i < out; i++) a.loses(i);
            }
            if (t == 5) a.does("FALLS");
            var b = a.heir();
            if (from[0] < 0) {
                at(p, way(a, 90, 13));
                check(helper, p.hurtTime == 0, "nobody's hurt while he changes");
                check(helper, t < 260, "it never stood up: " + a.act());
                if (b == null) return;
                was[0] = b;
                wound(b, p, 50);
                check(helper, b.act() != DistantProxy.Act.RISES || b.left() == 1, "nor is it");
                if (b.act() == DistantProxy.Act.RISES) return;
                from[0] = t;
                // It flares as it stands up. See flare().
                p.clearFire();
            }
            p.hurtTime = 0;
            then.at(a, was[0], p, t - from[0]);
        });
    }

    private static void breaks(GameTestHelper helper, Prop star, ServerPlayer p) {
        for (int i = 0; i < 3; i++) star.hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 9);
    }

    /** All the stars he had left go round it, lit or dark; one that's struck goes into it, and it's a tenth the worse. And only one at a time. */
    static void feeds(GameTestHelper helper) {
        rises(helper, 7, (a, b, p, t) -> {
            at(p, way(a, 90, 15));
            if (t == 0) {
                check(helper, b.lit() == 11 && b.darkStars() == 7, "eleven lit and seven dark: " + b.lit() + ", " + b.darkStars());
                b.does("STANDS");
                Prop star = b.near();
                breaks(helper, star, p);
                breaks(helper, b.near() == star ? b.kept() : b.near(), p);
                check(helper, !b.hungry(), "it can't be fed two at once");
            }
            if (t != 24) return;
            check(helper, b.act() == DistantProxy.Act.LADEN, "it should be weighed down by it: " + b.act());
            check(helper, Math.abs(b.left() - 0.9f) < 0.01 && b.lit() == 10, "by a tenth, and one star the fewer: " + b.left() + ", " + b.lit());
            float had = b.left();
            wound(b, p, 30);
            check(helper, had - b.left() > 0.015, "and a blow counts now: " + (had - b.left()));
            b.does("STANDS");
            had = b.left();
            wound(b, p, 30);
            check(helper, had - b.left() < 0.004, "but not when it isn't: " + (had - b.left()));
            done(helper, a, p);
        });
    }

    /** From above it's a hole, and whoever drops in is under the bottom of the world. Beside it, and on it before it opens, they're all right. */
    static void hole(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            ServerLevel level = helper.getLevel();
            var o = net.minecraft.core.BlockPos.containing(a.homeAt()).below().offset(5, 0, 5);
            Vec3 over = Vec3.atBottomCenterOf(o.above());
            if (t == 2) {
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                at(p, over);
                darktorch.fight.VoidHoleBlock.opens(level, o);
                check(helper, p.position().subtract(over).horizontalDistance() > 1 && p.getY() > o.getY() + 0.9, "whoever's standing there is moved off it: " + p.position().subtract(over));
                level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, over.x, over.y + 0.5, over.z, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK), 0, 0, 0));
            }
            if (t < 30) return;
            if (t == 30) {
                check(helper, p.getY() > o.getY(), "beside it is safe");
                check(helper, level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(over, over).inflate(1.5), i -> i.getItem().is(net.minecraft.world.item.Items.STICK)).isEmpty(), "a stick dropped in is gone");
                at(p, over.add(0, -0.8, 0));
                level.getBlockState(o).entityInside(level, o, p, net.minecraft.world.entity.InsideBlockEffectApplier.NOOP, true);
                check(helper, p.getY() < level.getMinY() - 64, "and somebody in it is under the world: " + p.getY());
                done(helper, a, p);
            }
        });
    }

    /** Ten of them and not a blow, and it's on its knees; and then the last one ends it. Hardly any left, or all of them, it can be done. */
    static void starves(GameTestHelper helper) {
        int[] fed = {0, 0};
        rises(helper, 14, (a, b, p, t) -> {
            // Always on the move, so nothing it throws finds them.
            at(p, way(a, 90 + t * 2, 14));
            if (t == 0) check(helper, b.lit() == 4 && b.darkStars() == 14, "four left: " + b.lit());
            if (b.isRemoved()) {
                check(helper, a.isRemoved(), "and he goes with it");
                check(helper, fed[0] >= 10, "ten of them: " + fed[0]);
                var o = net.minecraft.core.BlockPos.containing(a.homeAt()).below();
                boolean hole = false;
                for (var q : net.minecraft.core.BlockPos.betweenClosed(o.offset(-16, 0, -16), o.offset(16, 0, 16))) hole |= helper.getLevel().getBlockState(q).is(FightMobs.VOID_HOLE.get());
                check(helper, hole, "it leaves a hole");
                var loot = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(a.homeAt(), a.homeAt()).inflate(20));
                check(helper, !loot.isEmpty(), "and what he had is beside it, not down it");
                check(helper, loot.stream().anyMatch(i -> i.getItem().is(darktorch.relic.Relics.MAZZAROTH_ASTROLABE.get())), "and his Astrolabe with it, every time");
                done(helper, a, p);
                return;
            }
            check(helper, t < 1300, "it never ended: " + b.act() + ", " + b.left() + ", lit " + b.lit() + ", fed " + fed[0]);
            if (b.act() == DistantProxy.Act.KNEELS) {
                if (++fed[1] == 40) breaks(helper, b.kept(), p);
                return;
            }
            // What it throws and misses with lights again.
            if (b.near() == null) {
                if (b.act() == DistantProxy.Act.STANDS || b.act() == DistantProxy.Act.LADEN) b.does("THROWS");
                return;
            }
            if (b.act() == DistantProxy.Act.LADEN) b.does("STANDS");
            b.does("FEED");
            fed[0]++;
        });
    }

    /** The floor under the chart, which there isn't any of here. */
    private static void bed(GameTestHelper helper, Astrologer a) {
        var m = net.minecraft.core.BlockPos.containing(a.homeAt()).below(2);
        for (var q : net.minecraft.core.BlockPos.betweenClosed(m.offset(-17, 0, -17), m.offset(17, 0, 17))) helper.getLevel().setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
    }

    private static int gaps(GameTestHelper helper, Astrologer a) {
        int n = 0;
        var m = net.minecraft.core.BlockPos.containing(a.homeAt()).below();
        for (var q : net.minecraft.core.BlockPos.betweenClosed(m.offset(-16, 0, -16), m.offset(16, 0, 16))) if (Math.hypot(q.getX() - m.getX(), q.getZ() - m.getZ()) < 15.5 && helper.getLevel().getBlockState(q).isAir()) n++;
        return n;
    }

    private static net.minecraft.world.entity.item.ItemEntity lies(GameTestHelper helper, Vec3 at, net.minecraft.world.item.Item what) {
        var i = new net.minecraft.world.entity.item.ItemEntity(helper.getLevel(), at.x, at.y + 0.2, at.z, new ItemStack(what, 3));
        i.setNeverPickUp();
        helper.getLevel().addFreshEntity(i);
        return i;
    }

    private static int count(GameTestHelper helper, Astrologer a, net.minecraft.world.item.Item what) {
        return helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(a.homeAt(), a.homeAt()).inflate(18), i -> i.getItem().is(what)).stream().mapToInt(i -> i.getItem().getCount()).sum();
    }

    /** The tide takes him first, and whoever isn't by a wall, and tiles out of the floor. When it's over the floor's whole. */
    static void tide(GameTestHelper helper) {
        rises(helper, 3, (a, b, p, t) -> {
            if (t == 0) {
                bed(helper, a);
                b.does("TIDE");
                b.setPos(a.homeAt());
                at(p, way(a, 90, 15.4));
            }
            if (t == 80) {
                check(helper, p.getDeltaMovement().horizontalDistance() < 0.05, "nothing pulls at whoever's by the wall");
                at(p, way(a, 90, 9));
            }
            if (t == 82) {
                Vec3 to = b.position().subtract(p.position());
                check(helper, p.getDeltaMovement().horizontalDistance() > 0.1 && p.getDeltaMovement().dot(to) > 0, "it pulls whoever isn't: " + p.getDeltaMovement());
                at(p, way(a, 90, 15.4));
            }
            if (t < 125) return;
            check(helper, a.taken() > 0, "he should have gone into it");
            int n = gaps(helper, a);
            check(helper, n >= 4 && n <= 8, "it should have torn a few tiles out: " + n);
            b.discard();
            check(helper, gaps(helper, a) == 0, "and they're back once it's gone: " + gaps(helper, a));
            done(helper, a, p);
        });
    }

    /** What lies about goes to it with no tide at all, and is gone; but not what somebody died with, nor what there's only one of. */
    static void eats(GameTestHelper helper) {
        net.minecraft.world.entity.projectile.arrow.Arrow[] shot = {null};
        float[] had = {0};
        rises(helper, 3, (a, b, p, t) -> {
            var level = helper.getLevel();
            at(p, way(a, 90, 14));
            p.clearFire();
            b.does("LADEN");
            if (t == 0) {
                b.setPos(a.homeAt());
                lies(helper, a.homeAt().add(3, 0, -2), Items.DIAMOND);
                var died = List.of(lies(helper, a.homeAt().add(-3, 0, -2), Items.EMERALD));
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingDropsEvent(p, p.damageSources().generic(), new ArrayList<>(died), true));
                lies(helper, a.homeAt().add(0, 0, 3), darktorch.relic.Relics.RING_OF_POLYCRATES.get());
            }
            if (t == 5) {
                had[0] = b.left();
                // Past it, not at it.
                shot[0] = new net.minecraft.world.entity.projectile.arrow.Arrow(level, p, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
                Vec3 from = a.homeAt().add(1.1, 1, 6);
                shot[0].snapTo(from.x, from.y, from.z);
                shot[0].setDeltaMovement(0, 0.05, -1.2);
                level.addFreshEntity(shot[0]);
            }
            if (t == 30) {
                check(helper, shot[0].isRemoved(), "it should have had the arrow: " + shot[0].position().subtract(b.position()));
                check(helper, b.left() == had[0], "and not been hurt by it: " + had[0] + " to " + b.left());
            }
            if (t < 140) return;
            check(helper, count(helper, a, Items.DIAMOND) + count(helper, a, Items.EMERALD) == 0, "all of it should be gone: " + count(helper, a, Items.DIAMOND) + ", " + count(helper, a, Items.EMERALD));
            b.discard();
            check(helper, count(helper, a, Items.DIAMOND) == 0, "for good");
            check(helper, count(helper, a, Items.EMERALD) == 3, "but not what somebody died with: " + count(helper, a, Items.EMERALD));
            check(helper, count(helper, a, darktorch.relic.Relics.RING_OF_POLYCRATES.get()) > 0, "nor the only one there is");
            done(helper, a, p);
        });
    }

    /** It goes dark when it's fed; and when its light comes back it burns whoever it can see, and nobody behind a wall. */
    static void flare(GameTestHelper helper) {
        float[] least = {1};
        rises(helper, 3, (a, b, p, t) -> {
            var level = helper.getLevel();
            if (t == 0) {
                check(helper, b.shine() > 0.9, "it should be shining: " + b.shine());
                b.setPos(a.homeAt());
                b.does("LADEN");
            }
            b.setPos(a.homeAt());
            at(p, way(a, 90, 9));
            least[0] = Math.min(least[0], b.shine());
            if (b.act() == DistantProxy.Act.LADEN) {
                p.clearFire();
                return;
            }
            check(helper, least[0] == 0, "it should have gone right out: " + least[0]);
            check(helper, p.isOnFire() && b.shine() > 1, "it can see them: " + b.shine());
            p.clearFire();
            // A wall between them.
            var w = net.minecraft.core.BlockPos.containing(way(a, 90, 6));
            for (var q : net.minecraft.core.BlockPos.betweenClosed(w.offset(-3, 0, -1), w.offset(3, 3, 1))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            b.does("FLARE");
            check(helper, !p.isOnFire(), "and now it can't");
            done(helper, a, p);
        });
    }

    /** What's thrown goes where they were. If it breaks on stone it lights again. */
    static void thrown(GameTestHelper helper) {
        int[] most = {0};
        rises(helper, 5, (a, b, p, t) -> {
            if (t < 13) at(p, way(a, 90, 12));
            else at(p, way(a, 40, 12));
            if (t == 0) b.does("THROWS");
            if (t == 70) check(helper, p.getHealth() == p.getMaxHealth(), "they'd gone by then");
            most[0] = Math.max(most[0], b.lit());
            if (t < 170) return;
            check(helper, most[0] == 14, "it should have lit again: " + b.lit() + " lit, " + b.darkStars() + " dark");
            done(helper, a, p);
        });
    }

    /** Three houses go down a step, and come back up. */
    static void stamps(GameTestHelper helper) {
        var o = new net.minecraft.core.BlockPos[1];
        rises(helper, 5, (a, b, p, t) -> {
            Vec3 at = way(a, 15, 9);
            if (t == 0) {
                var m = net.minecraft.core.BlockPos.containing(a.homeAt()).below(2);
                for (var q : net.minecraft.core.BlockPos.betweenClosed(m.offset(-17, 0, -17), m.offset(17, 0, 17))) helper.getLevel().setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                b.setPos(way(a, 15, 7));
                b.does("STAMPS");
                o[0] = net.minecraft.core.BlockPos.containing(at).below();
            }
            at(p, t < 32 ? way(a, 200, 9) : t < 40 ? at.add(0, -1, 0) : p.position());
            if (t == 34) check(helper, helper.getLevel().getBlockState(o[0]).isAir(), "the floor should have gone down");
            if (t < 34 + 90) return;
            check(helper, !helper.getLevel().getBlockState(o[0]).isAir(), "and come back");
            check(helper, p.getY() > a.homeAt().y - 0.1, "with whoever was in it: " + (p.getY() - a.homeAt().y));
            done(helper, a, p);
        });
    }

    /** It never does one thing three times running, however often it has to choose. */
    static void thrice(GameTestHelper helper) {
        List<DistantProxy.Act> did = new ArrayList<>();
        rises(helper, 0, (a, b, p, t) -> {
            // Only what it chooses is wanted, so it's made to choose again at once. With a light, so that it isn't hungry, and nothing for it to throw.
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
            for (int i = 0; i < 20; i++) {
                at(p, way(a, 90, 15.4));
                b.does("STANDS");
                b.tickCount += 40;
                b.tick();
                switch (b.act()) {
                    case WALKS, STAMPS, THROWS, LOBS, HANDS -> did.add(b.act());
                    // Something else came between.
                    case GATHERS -> {
                        did.add(null);
                        b.does("TIDE");
                        b.tick();
                    }
                    default -> did.add(null);
                }
                int n = did.size();
                check(helper, n < 3 || did.get(n - 1) == null || did.get(n - 1) != did.get(n - 2) || did.get(n - 2) != did.get(n - 3), "three times running: " + did);
            }
            if (t < 20) return;
            check(helper, did.stream().filter(java.util.Objects::nonNull).count() > 60, "it hardly did anything: " + did);
            done(helper, a, p);
        });
    }

    /** However hard it is, one blow takes sixty of what either's worth. */
    static void blows(GameTestHelper helper) {
        rises(helper, 5, (a, b, p, t) -> {
            at(p, way(a, 90, 15));
            if (t == 0) b.does("FEED");
            if (b.act() != DistantProxy.Act.LADEN) {
                check(helper, t < 60, "it was never weighed down: " + b.act());
                return;
            }
            float had = b.left();
            wound(b, p, 5000);
            check(helper, Math.abs((had - b.left()) * 1500 - 60) < 1, "sixty off it: " + (had - b.left()) * 1500);
            done(helper, a, p);
        });
    }

    /** Nor off him, before it. */
    static void struck(GameTestHelper helper) {
        ring(helper, FightMobs.ASTROLOGER.get(), 19, (a, p, t) -> {
            begins(a, p, t);
            if (t < 4) return;
            at(p, way(a, 90, 13));
            wound(a, p, 5000);
            check(helper, Math.abs((1 - a.left()) * 1700 - 60) < 1, "sixty off him: " + (1 - a.left()) * 1700);
            done(helper, a, p);
        });
    }

    /** Everybody goes, and he's whole again, at his lens. */
    static void leaves(GameTestHelper helper) {
        rises(helper, 5, (a, b, p, t) -> {
            if (t == 0) p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            check(helper, t < 900, "he never went back: " + a.act());
            if (a.act() != Act.STANDS) return;
            check(helper, b.isRemoved() && a.left() == 1 && a.form() == 0 && a.taken() == 0, "all as it was");
            if (a.star(0) == null) return;
            check(helper, a.litStars() == 18, "with all his stars: " + a.litStars());
            done(helper, a, p);
        });
    }

    /** The last of them dies and comes back later. Nothing there ran in the meantime, and it's all to do again. */
    static void stoodStill(GameTestHelper helper) {
        rises(helper, 5, (a, b, p, t) -> {
            if (t == 0) {
                a.stoodStill(700);
                b.stoodStill(700);
                return;
            }
            check(helper, t < 5, "they've come back to the middle of it: " + a.act());
            if (a.act() != Act.STANDS) return;
            check(helper, b.isRemoved() && a.left() == 1 && a.form() == 0 && !a.joined(p), "all as it was");
            done(helper, a, p);
        });
    }

    /** What it throws out in the ebb isn't what it swallows, or it would never do anything else. */
    static void ebbs(GameTestHelper helper) {
        int[] ebbs = {0, 0};
        rises(helper, 9, (a, b, p, t) -> {
            p.setHealth(p.getMaxHealth());
            if (t == 0) b.does("EBB");
            boolean now = b.act() == DistantProxy.Act.EBB;
            if (now && ebbs[1] == 0) ebbs[0]++;
            ebbs[1] = now ? 1 : 0;
            check(helper, ebbs[0] < 2, "it ebbed again, with nothing in it");
            if (t > 420) done(helper, a, p);
        });
    }
}
