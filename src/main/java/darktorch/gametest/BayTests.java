package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.ChesedBeasts;
import darktorch.abyss.mob.Unicorn;
import darktorch.fight.AtBay;
import darktorch.fight.AtBay.Act;
import darktorch.fight.FightMobs;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** What a fight with a unicorn stands on: it will stop when you do, and what it took it can give back. */
final class BayTests {
    private BayTests() {}

    static void struck(GameTestHelper helper) {
        ring(helper, FightMobs.UNICORN_AT_BAY.get(), 20, (b, p, t) -> {
            if (t != 2) return;
            ServerLevel level = helper.getLevel();
            Vec3 at = b.position();
            b.discard();
            Unicorn u = ChesedBeasts.UNICORN.get().create(level, EntitySpawnReason.TRIGGERED);
            u.snapTo(at.x, at.y, at.z, 0, 0);
            level.addFreshEntity(u);
            u.hurtServer(level, level.damageSources().playerAttack(p), 8);
            var all = level.getEntitiesOfClass(AtBay.class, u.getBoundingBox().inflate(10), e -> !e.isRemoved());
            check(helper, u.isRemoved() && all.size() == 1 && all.getFirst().joined(p), "it should have turned on them: " + all.size());
            check(helper, Math.abs(all.getFirst().left() - 0.9) < 0.03, "as hurt as it was: " + all.getFirst().left());
            done(helper, all.getFirst(), p);
        });
    }

    static void truce(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.UNICORN_AT_BAY.get(), 24, (b, p, t) -> {
            if (t == 2) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                wound(b, p, 10);
            }
            if (t < 100) check(helper, b.act() != Act.STANDS, "it stood with a sword out");
            if (t == 100) p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            if (t > 100 && b.act() == Act.STANDS && seen[0] == 0) {
                seen[0] = t;
                check(helper, t >= 200, "a blow should keep them armed ten seconds: " + t);
                wound(b, p, 10);
                check(helper, b.broken() && b.act() == Act.LEVELS, "it should charge at that: " + b.act());
            }
            if (seen[0] > 0 && t > seen[0]) check(helper, b.act() != Act.STANDS, "it believed them twice");
            if (seen[0] > 0 && b.act() == Act.LEAVES) {
                check(helper, t - seen[0] >= 380, "it went too soon: " + (t - seen[0]));
                done(helper, b, p);
            }
            check(helper, t < 880, "it never went: " + b.act() + " " + seen[0]);
        });
    }

    static void gifts(GameTestHelper helper) {
        ring(helper, FightMobs.UNICORN_AT_BAY.get(), 24, (b, p, t) -> {
            if (t < 2) return;
            if (b.form() < 2 && t % 41 == 0) wound(b, p, 500);
            if (b.form() == 0 && b.act() != Act.KNEELS) check(helper, !AtBay.shut(p, true), "the lotus shut too soon");
            if (b.form() == 1 && b.act() != Act.KNEELS) check(helper, AtBay.shut(p, true) && !AtBay.shut(p, false), "at two thirds it's the lotus, and only that");
            if (b.act() == Act.LOOKS && b.form() == 2) {
                check(helper, AtBay.shut(p, false), "at one third it's the rain as well");
                float had = b.left();
                wound(b, p, 50);
                check(helper, b.left() == had, "it takes no harm while it looks at them");
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.BLUE_LOTUS.get()));
                b.mobInteract(p, InteractionHand.MAIN_HAND);
                check(helper, b.act() == Act.EATS, "it should eat from the hand that struck it: " + b.act());
            }
            if (b.isRemoved()) {
                check(helper, !AtBay.shut(p, true) && !AtBay.shut(p, false), "it should all have been given back");
                var all = helper.getLevel().getEntitiesOfClass(Unicorn.class, b.getBoundingBox().inflate(6));
                check(helper, all.size() == 1, "and there should be a unicorn: " + all.size());
                done(helper, b, p);
            }
            check(helper, t < 880, "it never got there: " + b.act() + " " + b.left());
        });
    }

    static void charge(GameTestHelper helper) {
        ring(helper, FightMobs.UNICORN_AT_BAY.get(), 24, (b, p, t) -> {
            // Nothing hurts somebody in their first three seconds in a world.
            if (t == 70) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
                p.addEffect(new MobEffectInstance(MobEffects.SPEED, 2000));
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 2000));
                wound(b, p, 10);
                b.does("LEVELS");
            }
            if (t < 70) return;
            if (!p.hasEffect(MobEffects.SPEED)) {
                check(helper, t >= 70 + AtBay.LEVEL, "it came sooner than it said: " + t);
                done(helper, b, p);
            }
            check(helper, t < 140, "the horn never touched them: " + b.act());
        });
    }
}
