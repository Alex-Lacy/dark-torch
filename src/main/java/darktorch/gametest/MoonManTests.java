package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.MoonMan;
import darktorch.fight.MoonMan.Act;
import darktorch.fight.Prop;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The Man in the Moon: when he comes and how much of him, which of him can be struck, what his lantern can put out, and the end that isn't his death. */
final class MoonManTests {
    private MoonManTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static @Nullable Prop find(ServerLevel level, MoonMan b, String kind) {
        for (Prop q : level.getEntitiesOfClass(Prop.class, b.getBoundingBox().inflate(40))) if (q.owner() == b && q.kind().equals(kind) && !q.isRemoved()) return q;
        return null;
    }

    private static boolean blow(ServerLevel level, MoonMan b, ServerPlayer p, int quarter, float much) {
        return b.struck(level, quarter, level.damageSources().playerAttack(p), much);
    }

    static void called(GameTestHelper helper) {
        boolean[] half = {false};
        ring(helper, FightMobs.MOON_MAN.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t < 20) to(p, b.home().add(0, 0, -5));
            if (t < 3) return;
            Prop fire = find(level, b, "fire");
            if (t == 3) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK, 20));
                for (int phase : new int[] {5, 1, 2, 3, 4}) {
                    b.moon(phase);
                    fire.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
                }
                check(helper, b.act() == Act.WAITS && p.getMainHandItem().getCount() == 20, "not at the crescent, nor as it goes: " + p.getMainHandItem().getCount());
                b.moon(6);
            }
            // One at a time, with the button let go in between.
            if (t > 3 && t % 8 == 0 && b.act() == Act.WAITS) fire.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            if (b.act() == Act.WAITS) {
                check(helper, t < 120, "nine sticks should have been enough");
                return;
            }
            if (b.act() != Act.COMES) {
                check(helper, p.getMainHandItem().getCount() == 11, "nine of them: " + p.getMainHandItem().getCount());
                if (!half[0]) check(helper, b.lit(MoonMan.LANTERN) && b.lit(MoonMan.HEAD) && !b.lit(MoonMan.FORK) && !b.lit(MoonMan.BACK), "half of him");
                if (!half[0]) b.moon(7);
                half[0] = true;
                if (b.lit(MoonMan.BACK)) {
                    check(helper, b.lit(MoonMan.FORK), "and then all of him");
                    done(helper, b, p);
                }
            }
            check(helper, t < 400, "he never filled out: " + b.act());
        });
    }

    static void quarters(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.MOON_MAN.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(8, 0, 3));
            if (t == 3) {
                b.moon(6);
                b.begins(level);
            }
            if (t < 100) return;
            if (t == 100) {
                check(helper, !blow(level, b, p, MoonMan.BACK, 60) && b.left() == 1, "what isn't lit can't be struck");
                check(helper, blow(level, b, p, MoonMan.HEAD, 60) && b.part(MoonMan.HEAD) < 0.25, "and what is can");
                check(helper, b.part(MoonMan.LANTERN) == 0.25f, "and only that");
            }
            if (t > 100 && t % 42 == 0 && b.lit(MoonMan.HEAD)) blow(level, b, p, MoonMan.HEAD, 400);
            if (t > 101 && !b.lit(MoonMan.HEAD) && seen[0] == 0) {
                seen[0] = t;
                check(helper, Math.abs(b.left() - 0.75) < 0.002, "a quarter of him: " + b.left());
                b.moon(0);
            }
            if (seen[0] > 0 && t == seen[0] + 90) {
                check(helper, b.lit(MoonMan.BACK) && b.lit(MoonMan.FORK), "the rest should have come");
                check(helper, !b.lit(MoonMan.HEAD), "but not that, whatever the Moon does");
                done(helper, b, p);
            }
            check(helper, t < 600, "it never went out: " + b.part(MoonMan.HEAD));
        });
    }

    static void dark(GameTestHelper helper) {
        ring(helper, FightMobs.MOON_MAN.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            Vec3 edge = b.home().add(12, 0, 0);
            if (t < 160) to(p, edge);
            if (t == 3) {
                b.moon(0);
                b.begins(level);
            }
            if (t < 100) return;
            BlockPos on = BlockPos.containing(edge.add(0, -0.5, 0)), firm = BlockPos.containing(b.home().add(9.6, -0.5, 0));
            if (t < 160 && b.act() == Act.HOODS || t > 100 && level.getBlockState(on).isAir()) {
                if (!level.getBlockState(on).isAir()) return;
                check(helper, !level.getBlockState(firm).isAir(), "the dial's firm, a block from it");
                done(helper, b, p);
                return;
            }
            check(helper, t < 700, "he never put it out: " + b.act());
            if (t >= 160) to(p, edge);
        });
    }

    static void burned(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.MOON_MAN.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t == 3) {
                b.moon(0);
                b.begins(level);
            }
            if (t < 98) return;
            to(p, b.home().add(5, 0, -6));
            // His back, for two at a time, and every one of them on the fire.
            if (b.act() != Act.SITS && t % 18 == 0 && b.sticks() > 0) blow(level, b, p, MoonMan.BACK, 4);
            Prop s = find(level, b, "stick");
            if (s != null && b.act() != Act.SITS) s.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            Prop fire = find(level, b, "fire");
            if (t % 8 == 0 && b.wood(p) > 0 && fire != null) fire.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            if (b.act() == Act.SITS && seen[0] == 0) {
                seen[0] = t;
                check(helper, b.burned() == MoonMan.STICKS && b.left() > 0.8, "all twelve, and he's hardly hurt: " + b.burned() + " " + b.left());
            }
            if (seen[0] > 0 && b.isRemoved()) {
                done(helper, b, p);
                return;
            }
            check(helper, t < 1400, "he never sat: " + b.act() + " " + b.burned() + " burned, " + b.sticks() + " on his back");
        });
    }
}
