package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.Lilith;
import darktorch.fight.Lilith.Act;
import darktorch.fight.Prop;
import darktorch.fight.Watch;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Lilith: only what's lit can be hurt, and she puts the lights out. */
final class LilithTests {
    private LilithTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void torch(ServerPlayer p) {
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
    }

    /** Hits one of her parts, past whatever would stop a second blow in the same moment. Returns how much it took. */
    private static double cuts(Lilith b, ServerPlayer p, int part, double worth) {
        if (b.part(part) == null) return 0;
        b.damageCooldownTime = 0;
        float had = b.left();
        b.part(part).hurtServer(p.level(), p.damageSources().playerAttack(p), (float) worth);
        return (had - b.left()) * b.pool();
    }

    /** The Handmaid can be hurt by whoever brings a light to her, and not by anybody in the dark or by a torch on the ground. */
    static void counted(GameTestHelper helper) {
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            Vec3 by = b.home().add(0, 0, 3);
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("SITS");
            }
            if (t < 2) return;
            at(p, by);
            if (t == 4) {
                check(helper, !b.lit(b.position()), "she isn't lit by nothing");
                float had = b.left();
                FightGameTests.wound(b, p, 20);
                check(helper, b.left() == had, "nobody hurts her in the dark");
                BlockPos g = BlockPos.containing(by).east();
                helper.getLevel().setBlockAndUpdate(g, net.minecraft.world.level.block.Blocks.TORCH.defaultBlockState());
            }
            if (t == 6) {
                check(helper, !b.lit(b.position()), "nor lit by a torch on the ground");
                torch(p);
            }
            if (t == 9) {
                check(helper, b.lit(b.position()), "she's lit by one in a hand");
                float had = b.left();
                FightGameTests.wound(b, p, 20);
                check(helper, Math.abs((had - b.left()) * b.pool() - 20) < 0.1, "and hurt: " + (had - b.left()) * b.pool());
                done(helper, b, p);
            }
        });
    }

    /** A hard blow slips her crown over her eyes, and nobody finishes a meal beside her. */
    static void minds(GameTestHelper helper) {
        boolean[] seen = {false};
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("SITS");
                torch(p);
            }
            if (t < 2) return;
            at(p, b.home().add(0, 0, 3));
            if (t == 5) {
                FightGameTests.wound(b, p, 8);
                check(helper, b.slipped() > 50, "a light blow doesn't move it");
            }
            if (t == 20) FightGameTests.wound(b, p, 20);
            if (t == 22) {
                check(helper, b.slipped() < 5, "a hard one does: " + b.slipped());
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                b.does("SITS");
                p.getFoodData().setFoodLevel(5);
                p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.APPLE));
                p.startUsingItem(InteractionHand.OFF_HAND);
                check(helper, p.isUsingItem(), "they should be eating");
            }
            if (t > 22 && t < 40 && b.act() == Act.PINCHES) seen[0] = true;
            if (t < 26 + Lilith.PINCH) return;
            check(helper, seen[0], "she should have reached for it: " + b.act());
            check(helper, !p.isUsingItem(), "and there's no more eating");
            seen[0] = false;
            done(helper, b, p);
        });
    }

    /** She points at the light, and whoever steps between gives up their own flame for it. The last candle she leaves. */
    static void points(GameTestHelper helper) {
        int[] stage = {0};
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("CANDLES1");
                b.does("SITS");
            }
            if (t < 2) return;
            at(p, b.home().add(0, 0, 12));
            if (t == 3) {
                check(helper, b.candlesLit() == 1, "one candle");
                b.does("POINTS");
            }
            if (stage[0] == 0 && t == 10) {
                check(helper, b.act() == Act.SITS && b.candlesLit() == 1, "she leaves the last candle: " + b.act());
                torch(p);
                stage[0] = 1;
            }
            if (t == 14) b.does("POINTS");
            if (t == 14 + Lilith.POINT - 4) check(helper, b.burning(p), "not before the line has been there for a second");
            if (t == 14 + Lilith.POINT + 3) {
                check(helper, !b.burning(p), "and then the flame's out");
                check(helper, Lilith.snuffed(p), "for everybody to see");
                done(helper, b, p);
            }
        });
    }

    /** An owl takes the shield out of the other hand and drops it twenty blocks off, unless it's struck first. */
    static void owl(GameTestHelper helper) {
        boolean[] saved = {false};
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("SITS");
                p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
            }
            if (t < 2) return;
            at(p, b.home().add(0, 0, 12));
            if (t == 3 || t == 100) b.does("BECKONS");
            if (t > 3 && t < 100 && !saved[0]) for (Prop o : helper.getLevel().getEntitiesOfClass(Prop.class, p.getBoundingBox().inflate(3), o -> o.kind().equals("owl"))) {
                check(helper, o.hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 4), "one blow");
                saved[0] = true;
            }
            if (t == 99) {
                check(helper, saved[0] && p.getOffhandItem().is(Items.SHIELD), "struck, it leaves the shield alone");
                b.does("SITS");
            }
            if (t > 100 && p.getOffhandItem().isEmpty()) {
                var dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(40), e -> e.getItem().is(Items.SHIELD));
                check(helper, dropped.size() == 1, "it's on the ground: " + dropped.size());
                check(helper, dropped.getFirst().position().distanceTo(p.position()) > 10, "and not near: " + dropped.getFirst().position().distanceTo(p.position()));
                done(helper, b, p);
            }
            check(helper, t < 200, "nothing took it");
        });
    }

    /** Three insults, each a different way, and then she's up: at 88 in the hundred, no sooner and no further. */
    static void stands(GameTestHelper helper) {
        int[] sent = {0}, was = {-1};
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("SITS");
                torch(p);
            }
            if (t < 2) return;
            // Whatever she puts out is lit again, so that this is only about the blows.
            if (!b.burning(p) && b.form() == 0) b.lights(helper.getLevel(), b.home().add(0, 0, 3));
            if (b.form() == 0) at(p, b.home().add(0, 0, 3));
            if (b.act() == Act.DISMISSES && was[0] != b.variant()) {
                was[0] = b.variant();
                sent[0]++;
            }
            if (t % 12 == 0 && b.act() == Act.SITS) FightGameTests.wound(b, p, 40);
            if (b.act() == Act.UNVEILS) {
                check(helper, Math.abs(b.left() - 0.88) < 0.001, "she stops at 88: " + b.left());
                FightGameTests.wound(b, p, 200);
                check(helper, Math.abs(b.left() - 0.88) < 0.001, "until she has stood");
            }
            if (b.form() == 1) {
                check(helper, sent[0] == 3, "three ways of being sent off: " + sent[0]);
                check(helper, b.getBbHeight() == 6, "six blocks of her");
                done(helper, b, p);
            }
            check(helper, t < 1500, "she never stood: " + b.left() + " " + b.act());
        });
    }

    /** Only the lit parts of the Mother are there. Her crown takes three candles, or two blocks underfoot. */
    static void parts(GameTestHelper helper) {
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("MOTHER");
                torch(p);
            }
            if (t < 2) return;
            if (t < 30) at(p, b.position().add(0, 0, 4));
            if (t == 6) {
                check(helper, b.shows(Lilith.SKIRT), "her skirt's lit");
                check(helper, !b.shows(Lilith.HEAD), "her head isn't");
                check(helper, Math.abs(cuts(b, p, Lilith.SKIRT, 40) - 20) < 0.1, "half of it on the skirt");
                check(helper, cuts(b, p, Lilith.HEAD, 40) == 0, "nothing on what isn't lit");
                float had = b.left();
                FightGameTests.wound(b, p, 40);
                check(helper, b.left() == had, "and nothing on the whole of her");
                b.does("CANDLES3");
            }
            if (t == 12) {
                check(helper, b.shows(Lilith.HEAD), "with three candles it is: " + b.tall());
                double took = cuts(b, p, Lilith.HEAD, 40);
                check(helper, Math.abs(took - 80) < 0.2, "and twice as much on it: " + took);
                done(helper, b, p);
            }
        });
    }

    /** Her hem: safe at her feet, safe past nine blocks, and everything between loses its light. */
    static void sweep(GameTestHelper helper) {
        int[] stage = {0}, from = {0};
        double[] off = {1.6, 11, 6};
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("MOTHER");
                torch(p);
            }
            if (t < 2) return;
            Vec3 stands = b.position().add(0, 0, off[stage[0]]);
            at(p, stands);
            if (from[0] == 0) {
                from[0] = t;
                b.does("SWEEPS");
                p.hurtTime = 0;
                return;
            }
            if (t == from[0] + Lilith.SWEEP + 4) {
                boolean hit = !b.burning(p);
                check(helper, hit == (stage[0] == 2), off[stage[0]] + " blocks out: " + (hit ? "swept" : "missed"));
                if (stage[0]++ == 2) done(helper, b, p);
                from[0] = 0;
            }
        });
    }

    /** She falls where her gem lay for a second and a half, and nowhere else, and then she's within reach. */
    static void stoop(GameTestHelper helper) {
        int[] from = {0};
        Vec3[] was = {null};
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("MONARCH");
            }
            if (t < 2) return;
            if (was[0] == null) at(p, b.middle().add(6, 0, 0));
            if (b.act() == Act.STOOPS && from[0] == 0) {
                from[0] = t;
                was[0] = p.position();
                p.hurtTime = 0;
            }
            if (from[0] == 0) {
                check(helper, t < 400, "she never came down");
                return;
            }
            if (t < from[0] + Lilith.STRIP - 3) check(helper, p.hurtTime == 0 && !b.low(), "nothing before the strip's done: " + (t - from[0]));
            // Out of the way at the last.
            if (t == from[0] + Lilith.STRIP - 6) at(p, was[0].add(0, 0, 9));
            if (t == from[0] + Lilith.STRIP + 8) {
                check(helper, p.hurtTime == 0, "nobody's hit who has gone");
                check(helper, b.low(), "her head's down");
                check(helper, b.part(Lilith.HEAD).position().distanceTo(was[0]) < 9, "where she fell: " + b.part(Lilith.HEAD).position().distanceTo(was[0]));
                check(helper, cuts(b, p, Lilith.HEAD, 40) > 39, "and can be struck");
                done(helper, b, p);
            }
        });
    }

    /** Her gem goes once round from the back of the throne. Whoever it finds is spat at, and there's a light where it lands. */
    static void turn(GameTestHelper helper) {
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("MONARCH");
            }
            if (t < 2) return;
            at(p, b.middle().add(0, 0, 6));
            if (t == 3) b.does("PERCHES");
            if (b.act() == Act.PELLETS) at(p, b.middle().add(12, 0, 6));
            var stubs = helper.getLevel().getEntitiesOfClass(Prop.class, p.getBoundingBox().inflate(40), o -> o.kind().equals("stub"));
            if (!stubs.isEmpty()) {
                check(helper, stubs.getFirst().position().distanceTo(b.middle().add(0, 0, 6)) < 1, "it lands where the look stopped");
                check(helper, t > 40, "after it has come round");
                done(helper, b, p);
            }
            check(helper, t < 300, "it never found them: " + b.act());
        });
    }

    /** A solved board gives her back a tenth. They wait three minutes for each other, and the fifth does nothing. */
    static void boards(GameTestHelper helper) {
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("MOTHER");
                b.setHealth(b.getMaxHealth() * 0.5f);
                for (int k = 0; k < 4; k++) check(helper, b.board(), "four of them count");
                check(helper, !b.board(), "the fifth doesn't");
            }
            if (t < 2) return;
            at(p, b.middle().add(0, 0, 20));
            if (t == 6) {
                check(helper, b.boards() == 1, "one at a time: " + b.boards());
                check(helper, Math.abs(b.left() - 0.6) < 0.001, "a tenth: " + b.left());
                check(helper, b.form() == 1, "and she's who she was");
                done(helper, b, p);
            }
        });
    }

    /** Whoever offered one of their own and runs is killed for it; whoever offered a sheep isn't. */
    static void runs(GameTestHelper helper) {
        ServerPlayer p = TiferetGameTests.hall(helper);
        TiferetGameTests.hold(helper, 8);
        Lilith.End[] how = {null};
        Lilith[] her = {null};
        int[] round = {0}, from = {0};
        helper.onEachTick(() -> {
            if (p.isRemoved() || helper.getTick() < 5) return;
            Vec3 seat = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
            if (her[0] == null) {
                FightGameTests.alone(helper.getLevel(), p);
                p.setHealth(p.getMaxHealth());
                p.snapTo(seat.x, seat.y, seat.z + 6);
                how[0] = null;
                her[0] = Lilith.called(helper.getLevel(), seat, 0, 0, p, round[0] == 0 ? Lilith.Offering.SHEEP : Lilith.Offering.PLAYER, true, (level, l, end, by) -> how[0] = end);
                check(helper, her[0] != null, "she comes when she's called");
                check(helper, Lilith.called(helper.getLevel(), seat, 0, 0, p, Lilith.Offering.SHEEP, true, (level, l, end, by) -> {}) == null, "there's only ever one of her");
                from[0] = (int) helper.getTick();
                return;
            }
            p.snapTo(seat.x, seat.y + 40, seat.z + 100);
            if (how[0] == null) {
                check(helper, helper.getTick() - from[0] < 260, "running never counted");
                return;
            }
            check(helper, how[0] == Lilith.End.FLED && her[0].isRemoved(), "she lets them go: " + how[0]);
            if (round[0]++ == 0) {
                check(helper, p.isAlive(), "nobody dies over a sheep");
                her[0] = null;
                return;
            }
            check(helper, !p.isAlive(), "but they do for a player");
            p.discard();
            helper.succeed();
        });
    }

    /** Somebody who stood by is a light at the rim, and afterwards they're back where they stood, as they were. */
    static void friend(GameTestHelper helper) {
        ServerPlayer[] other = {null};
        Vec3[] stood = {null};
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 0) {
                other[0] = helper.makeMockServerPlayerInLevel();
                other[0].setGameMode(GameType.SURVIVAL);
                stood[0] = b.home().add(4, 0, 8);
                other[0].snapTo(stood[0].x, stood[0].y, stood[0].z);
                return;
            }
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("SITS");
            }
            at(p, b.home().add(0, 0, 12));
            if (t == 5) {
                check(helper, b.candlesLit() == 1, "a candle for them: " + b.candlesLit());
                check(helper, other[0].gameMode.getGameModeForPlayer() == GameType.SPECTATOR && Watch.watches(other[0]), "and they look on");
                b.flare(other[0].getUUID(), true);
            }
            if (t == 8) {
                var c = helper.getLevel().getEntitiesOfClass(Prop.class, p.getBoundingBox().inflate(60), o -> o.kind().equals("candle"));
                check(helper, c.size() == 1 && (c.getFirst().state() & 3) == Lilith.FLARES, "it flares when they ask");
                b.discard();
            }
            if (t == 8) {
                check(helper, !Watch.watches(other[0]) && other[0].gameMode.getGameModeForPlayer() == GameType.SURVIVAL, "it lets them go");
                check(helper, other[0].position().distanceTo(stood[0]) < 0.1, "back where they stood");
                other[0].discard();
                done(helper, b, p);
            }
        });
    }

    /** All of it, against somebody who does what they're shown: nothing gets stuck, and there's an end. */
    static void whole(GameTestHelper helper) {
        java.util.Set<Act> seen = java.util.EnumSet.noneOf(Act.class);
        boolean[] over = {false};
        ring(helper, FightMobs.LILITH.get(), 40, (b, p, t) -> {
            if (t == 1) {
                b.begins(helper.getLevel());
                b.does("CANDLES3");
                torch(p);
            }
            if (t < 2) return;
            seen.add(b.act());
            if (b.deathTime == 0) {
                if (!b.burning(p) && b.form() < 2 && t % 60 == 0) b.lights(helper.getLevel(), p.position());
                Vec3 off = b.form() == 0 ? b.home().add(0, 0, 4) : b.form() == 1 ? b.position().add(b.middle().subtract(b.position()).normalize().scale(4)) : b.middle().add(5, 0, 0);
                if (t % 5 == 0) at(p, new Vec3(off.x, b.floorY(), off.z));
                if (t % 10 == 0) {
                    if (b.form() == 0) FightGameTests.wound(b, p, 30);
                    else for (int k = 4; k >= 0; k--) if (cuts(b, p, k, 34) > 0) break;
                }
            }
            if (b.deathTime > Lilith.DYING) over[0] = true;
            if (t > 30 && b.isRemoved() || over[0]) {
                check(helper, over[0], "she went off without dying");
                for (Act a : new Act[] {Act.SITS, Act.DISMISSES, Act.CROWNS, Act.UNVEILS, Act.WALKS, Act.LABOURS, Act.CHANGES, Act.CIRCLES, Act.STOOPS}) check(helper, seen.contains(a), "she never " + a);
                done(helper, b, p);
            }
            check(helper, t < 1580, "still at it: form " + b.form() + ", " + b.act() + ", " + b.left());
        });
    }
}
