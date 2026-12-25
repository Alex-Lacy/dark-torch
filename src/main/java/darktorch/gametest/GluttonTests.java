package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.abyss.AbyssBlocks;
import darktorch.fight.FightMobs;
import darktorch.fight.Glutton;
import darktorch.fight.Glutton.Act;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The Glutton: feed it, or don't; and all it ate that was worth anything is still in there. */
final class GluttonTests {
    private GluttonTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static float hits(Glutton b, GameTestHelper helper, ServerPlayer p, darktorch.fight.Prop what, float worth) {
        float had = b.left();
        what.hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), worth);
        return (float) ((had - b.left()) * b.pool());
    }

    private static Vec3 before(Glutton b) {
        return b.home().add(0, 0, -7);
    }

    /** Bread in its mouth goes down, and is one thing more unless somebody puts it out on the way. */
    static void feeds(GameTestHelper helper) {
        ring(helper, FightMobs.GLUTTON.get(), 14, (b, p, t) -> {
            if (t == 1) b.does("LEAN");
            if (t < 4) return;
            at(p, before(b));
            if (t == 4) {
                wound(b, p, 4);
                b.does("PLEA");
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD, 2));
            }
            if (t == 30) {
                check(helper, b.head().position().distanceTo(p.position()) < 3.2, "its mouth should be right there: " + b.head().position().distanceTo(p.position()));
                p.interactOn(b.head(), InteractionHand.MAIN_HAND, Vec3.ZERO);
                check(helper, b.act() == Act.SWALLOW && p.getMainHandItem().getCount() == 1, "it should take one: " + b.act() + " " + p.getMainHandItem());
            }
            if (t == 30 + Glutton.swallows(0) + 2) {
                check(helper, Math.round(b.left() * 30) == 11 && b.act() == Act.THRASH, "that's one thing more: " + b.left() * 30 + " " + b.act());
                b.does("SWALLOW");
            }
            if (t == 85) {
                check(helper, b.lump() != null, "there should be a lump going down");
                float took = hits(b, helper, p, b.lump(), 32);
                check(helper, took > 44, "it's worth half as much again: " + took);
            }
            if (t == 72 + Glutton.swallows(0) + 4) check(helper, b.left() * 30 < 11, "put out, it's worth nothing: " + b.left() * 30);
            if (t > 72 + Glutton.swallows(0) + 4 && b.act() != Act.THRASH) {
                check(helper, b.act() == Act.STANDS, "and there's nothing to wash down: " + b.act());
                done(helper, b, p);
            }
        });
    }

    /** Refused, it comes down where it was asking; and the neck takes four times what the belly does. */
    static void refused(GameTestHelper helper) {
        ring(helper, FightMobs.GLUTTON.get(), 14, (b, p, t) -> {
            if (t == 1) b.does("LEAN");
            if (t < 62) return;
            if (t < 90) at(p, before(b));
            if (t == 62) {
                float belly = b.left();
                wound(b, p, 20);
                belly = (float) ((belly - b.left()) * b.pool());
                check(helper, Math.abs(belly - 5) < 0.5, "its belly's thick: " + belly);
                b.does("PLEA");
            }
            if (t == 89) {
                check(helper, b.act() == Act.PLEA, "it should be asking: " + b.act());
                float neck = hits(b, helper, p, b.head(), 20);
                check(helper, neck > 19, "and its neck isn't: " + neck);
                check(helper, b.act() == Act.FLOP, "struck on the mouth it comes down at once: " + b.act());
            }
            if (t == 89 + Glutton.flops(0) + 1) {
                check(helper, p.getHealth() < p.getMaxHealth() || p.hurtTime > 0, "on whoever was there");
                check(helper, b.head().getY() < b.getY() + 2, "with its neck on the ground: " + (b.head().getY() - b.getY()));
                done(helper, b, p);
            }
        });
    }

    /** It takes food off the ground, but nothing a player had when they died. */
    static void snatches(GameTestHelper helper) {
        ring(helper, FightMobs.GLUTTON.get(), 14, (b, p, t) -> {
            if (t == 1) b.does("LEAN");
            if (t < 4) return;
            at(p, b.home().add(7, 0, 0));
            if (t == 4) {
                wound(b, p, 4);
                b.does("STANDS");
                for (int k = 0; k < 2; k++) {
                    ItemEntity i = new ItemEntity(helper.getLevel(), b.getX() + k * 2, b.getY(), b.getZ() - 5, new ItemStack(k == 0 ? Items.COOKED_BEEF : Items.APPLE), 0, 0, 0);
                    i.setPickUpDelay(4000);
                    if (k == 1) i.getPersistentData().putBoolean("darktorch_kept", true);
                    helper.getLevel().addFreshEntity(i);
                }
            }
            if (t > 6 && t < 200 && b.act() != Act.SWALLOW) return;
            if (t < 7) return;
            check(helper, b.act() == Act.SWALLOW, "it should have taken it: " + b.act());
            var left = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(b.position(), b.position()).inflate(12));
            check(helper, left.size() == 1 && left.getFirst().getItem().is(Items.APPLE), "and only that: " + left);
            left.getFirst().discard();
            done(helper, b, p);
        });
    }

    /** It sags once at each size, and can't be hurt past it before that. */
    static void sizes(GameTestHelper helper) {
        int[] sobs = {0};
        ring(helper, FightMobs.GLUTTON.get(), 14, (b, p, t) -> {
            if (t == 1) b.does("GORGED");
            if (t < 4) return;
            at(p, b.home().add(0, 0, -12));
            if (b.act() == Act.SOBS) {
                sobs[0]++;
                return;
            }
            b.does("STANDS");
            if (t % 4 == 0) hits(b, helper, p, b.head(), 90);
            check(helper, b.left() >= b.form() / 3f - 0.002f, "no further than this size: " + b.left() + " at " + b.form());
            check(helper, t < 1500, "it never got any smaller: " + b.left());
            if (b.form() > 0) return;
            check(helper, sobs[0] >= 76 && sobs[0] <= 82, "it should have stopped twice, two seconds each: " + sobs[0]);
            done(helper, b, p);
        });
    }

    /** The second rod in half a minute it eats, and three bolts find it. */
    static void rods(GameTestHelper helper) {
        ring(helper, FightMobs.GLUTTON.get(), 14, (b, p, t) -> {
            if (t == 1) b.does("GORGED");
            if (t < 4) return;
            at(p, b.home().add(0, 0, -11));
            BlockPos rod = BlockPos.containing(b.home().add(4, 0, 0));
            if (t == 4) wound(b, p, 1);
            if (t < 100 && b.act() != Act.SNATCH) b.does("STANDS");
            if (t == 5 || t == 60) helper.getLevel().setBlockAndUpdate(rod, Blocks.LIGHTNING_ROD.weathering().unaffected().defaultBlockState());
            if (t == 35) helper.getLevel().removeBlock(rod, false);
            check(helper, t < 420, "it never ate it: " + b.act() + " " + b.left());
            if (t < 62 || !helper.getLevel().getBlockState(rod).isAir() || b.left() > 1 - 170f / 1800) return;
            check(helper, b.held().size() == 1 && b.held().getFirst().is(Blocks.LIGHTNING_ROD.weathering().unaffected().asItem()), "and has it still: " + b.held());
            done(helper, b, p);
        });
    }

    /** At its end everything in it is on the ground, once, and the bread's ash. */
    static void ends(GameTestHelper helper) {
        ring(helper, FightMobs.GLUTTON.get(), 14, (b, p, t) -> {
            if (t == 1) b.does("LEAN");
            if (t == 4) {
                wound(b, p, 1);
                b.has(new ItemStack(Items.BREAD, 3));
                b.has(new ItemStack(AbyssBlocks.MANNA.get(), 2));
                b.has(new ItemStack(Items.IRON_BOOTS));
                b.does("ENDS");
            }
            if (t >= 4) at(p, b.home().add(0, 0, -12));
            if (t != 4 + Glutton.BEGS + 34) return;
            var all = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(b.position(), b.position()).inflate(8));
            check(helper, all.stream().filter(i -> i.getItem().is(Items.IRON_BOOTS)).count() == 1, "one pair of boots: " + all);
            check(helper, all.stream().anyMatch(i -> i.getItem().is(AbyssBlocks.MANNA.get()) && i.getItem().getCount() >= 2), "the manna whole: " + all);
            check(helper, b.held().isEmpty(), "and nothing left in it");
            all.forEach(ItemEntity::discard);
            done(helper, b, p);
        });
    }
}
