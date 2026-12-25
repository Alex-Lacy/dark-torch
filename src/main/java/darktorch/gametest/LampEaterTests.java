package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.abyss.AbyssBlocks;
import darktorch.fight.FightMobs;
import darktorch.fight.LampEater;
import darktorch.fight.LampEater.Act;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The Lamp-eater: where its shadow lies and what that lets in, how it's got off the lamp, and that it's a lamp itself in the end. */
final class LampEaterTests {
    private LampEaterTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void strike(ServerLevel level, LivingEntity b, ServerPlayer p, float much) {
        b.damageCooldownTime = 0;
        b.hurtServer(level, level.damageSources().playerAttack(p), much);
    }

    private static boolean lit(ServerLevel level, LampEater b) {
        return level.getBlockState(BlockPos.containing(b.home().add(0, LampEater.UP + 0.5, 0))).is(AbyssBlocks.VIGIL_LAMP.get());
    }

    /** Only its own bed calls it, and only its shadow lets anything in. */
    static void shadow(GameTestHelper helper) {
        ring(helper, FightMobs.LAMP_EATER.get(), 20, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(-2, 0, 2));
            if (t == 1) {
                check(helper, b.act() == Act.AWAY && b.isInvisible() == false && !b.isPickable(), "there should be nothing there to strike");
                check(helper, level.getBlockState(BlockPos.containing(b.home().add(1, 0, -16))).is(AbyssBlocks.DREAM_COT.get()), "a bed in the hut");
                check(helper, LampEater.slept(p, BlockPos.containing(b.home().add(1, 0, -16))), "that's its bed");
                check(helper, !LampEater.slept(p, BlockPos.containing(b.home().add(40, 0, 0))), "and that isn't");
                b.begins(level);
            }
            if (t < 100) return;
            Vec3 off = b.position().subtract(b.home()).multiply(1, 0, 1).normalize();
            // On its way back from something else it can still be out past the edge.
            double r = b.position().subtract(b.home()).horizontalDistance();
            if (b.act() == Act.SPIRALS && r > 5 && r < 9.8) {
                check(helper, b.shaded(b.home().add(off.scale(11))), "under and beyond it should be dark");
                check(helper, !b.shaded(b.home().add(off.scale(-11))) && b.safe(b.home().add(off.scale(-11))), "and the other side light");
                check(helper, !b.shaded(b.home().add(off.scale(3))), "and nothing between it and the lamp");
            }
            for (var m : b.mares()) if (t > 200 && b.safe(m.position())) check(helper, m.getTarget() == null || m.tickCount < 5 || b.act() != Act.SPIRALS, "a mare in the light should have nobody");
            if (t == 420) {
                check(helper, !b.mares().isEmpty(), "something should have come in by now");
                done(helper, b, p);
            }
        });
    }

    /** Two hundred in a turn knocks it out a ring; and on the lamp it's dark until it's thrown off. */
    static void rings(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.LAMP_EATER.get(), 20, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(-2, 0, 2));
            if (t == 1) b.begins(level);
            if (seen[0] == 0 && b.ring() == 1 && b.act() == Act.SPIRALS) seen[0] = t;
            // Slowly enough that all of it counts, and from both sides so that it doesn't turn on them.
            if (seen[0] > 0 && b.ring() == 1 && t % 45 == 0) {
                Vec3 side = b.getLookAngle().yRot((float) (t % 90 == 0 ? Math.PI / 2 : -Math.PI / 2));
                to(p, b.position().add(side.scale(2)));
                strike(level, b, p, 100);
            }
            if (seen[0] > 0 && seen[0] < 9999 && b.ring() == 0) {
                check(helper, t - seen[0] < 300, "it should have been knocked out of it");
                seen[0] = 9999;
                b.does("SETTLES");
                seen[0] = 10000 + t;
            }
            if (seen[0] < 10000) {
                check(helper, t < 1100, "it never got there: " + b.ring() + " " + b.act() + " " + b.left());
                return;
            }
            int n = t - seen[0] + 10000;
            if (n == 60) {
                check(helper, !lit(level, b), "it should be dark");
                check(helper, !b.safe(b.home().add(4, 0, 0)), "and nowhere safe");
                strike(level, b, p, 90);
            }
            if (n == 64) {
                check(helper, lit(level, b) && b.act() == Act.SPIRALS && b.ring() == 0, "thrown off, and light again: " + b.act() + " " + b.ring());
                done(helper, b, p);
            }
        });
    }

    /** It stoops at a lantern; and if that's put away once its wings are shut it hits the ground. */
    static void stoops(GameTestHelper helper) {
        int[] seen = {0, 0};
        ring(helper, FightMobs.LAMP_EATER.get(), 20, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(-4, 0, 4));
            if (t == 1) b.begins(level);
            if (t == 2) p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LANTERN));
            if (b.act() == Act.STOOPS && seen[0] == 0) seen[0] = t;
            if (seen[0] > 0 && t == seen[0] + 14 && seen[1] == 0) p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            if (seen[0] > 0 && t == seen[0] + LampEater.STOOP + LampEater.DIVE + 4) {
                if (seen[1] == 0) {
                    check(helper, b.act() == Act.STUNNED, "it should lie there: " + b.act());
                    check(helper, p.hurtTime == 0, "and nobody be hurt");
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LANTERN));
                    seen[0] = 0;
                    seen[1] = 1;
                } else {
                    check(helper, !LampEater.lantern(p), "their lantern should be out");
                    done(helper, b, p);
                }
            }
            check(helper, t < 900, "it never stooped: " + b.act());
        });
    }

    static void lit(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.LAMP_EATER.get(), 20, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(-2, 0, 2));
            if (t == 1) b.begins(level);
            if (t == 80) {
                b.setHealth(b.getMaxHealth() * 0.505f);
                strike(level, b, p, 100);
                check(helper, Math.abs(b.left() - 0.5) < 0.01, "it stops at half: " + b.left());
            }
            if (b.form() == 1 && seen[0] == 0) seen[0] = t;
            if (seen[0] > 0 && t == seen[0] + 20) {
                Vec3 under = b.position().multiply(1, 0, 1).add(0, b.home().y, 0);
                check(helper, b.safe(under.add(6, 0, 0)), "it's safe under it");
                Vec3 off = under.subtract(b.home());
                off = off.length() < 0.1 ? new Vec3(1, 0, 0) : off.normalize();
                check(helper, !b.safe(b.home().add(off.scale(-12))), "and not at the other end");
                b.does("BLINKS");
                check(helper, !b.safe(under.add(6, 0, 0)), "nor under it when it shuts");
            }
            if (seen[0] > 0 && t == seen[0] + 20 + LampEater.BLINK + 5) {
                strike(level, b, p, 60);
                check(helper, b.act() == Act.SHINES, "a blow should open it: " + b.act());
                done(helper, b, p);
            }
            check(helper, t < 400, "it never changed: " + b.act() + " " + b.left());
        });
    }
}
