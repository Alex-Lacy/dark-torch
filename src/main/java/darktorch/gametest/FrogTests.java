package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FightMobs;
import darktorch.fight.FrogDebts;
import darktorch.fight.FrogKing;
import darktorch.fight.FrogKing.Act;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The Frog King: whatever he takes is paid for, and all of it comes back. */
final class FrogTests {
    private FrogTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    /** In his pool he's a host. Somebody on the bank, with a sword and a loaf. */
    private static void stands(FrogKing b, ServerPlayer p, int t) {
        at(p, b.home().add(0, 0, -11));
        if (t != 1) return;
        p.getInventory().clearContent();
        p.getInventory().setSelectedSlot(0);
        ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
        sword.setDamageValue(77);
        p.getInventory().setItem(0, sword);
        p.getInventory().setItem(1, new ItemStack(Items.BREAD, 5));
    }

    private static int swords(ServerPlayer p) {
        return p.getInventory().countItem(Items.NETHERITE_SWORD) + (int) FrogDebts.owed(p).stream().filter(d -> d.what().is(Items.NETHERITE_SWORD)).count();
    }

    /** He takes what he was struck with, leaves a frog, and for a frog gives it back as it was. */
    static void trades(GameTestHelper helper) {
        int[] took = {0, 0};
        ring(helper, FightMobs.FROG_KING.get(), 17, (b, p, t) -> {
            stands(b, p, t);
            if (t < 62) return;
            if (t == 62) {
                check(helper, b.act() == Act.HOSTS, "until he's struck he's a host: " + b.act());
                wound(b, p, 20);
                check(helper, b.act() == Act.SITS, "and then he isn't: " + b.act());
                p.getInventory().setSelectedSlot(1);
                b.does("TONGUE");
            }
            check(helper, swords(p) == 1, "there should only ever be one sword: " + swords(p));
            if (took[0] == 0 && t > 62 + FrogKing.LICK + 3) {
                check(helper, p.getInventory().getItem(0).is(FightMobs.POOL_FROG.get()) && FrogDebts.owed(p).size() == 1, "he should have the sword, not the loaf: " + p.getInventory().getItem(0));
                took[0] = t;
                b.does("SITS");
                p.getInventory().setItem(0, ItemStack.EMPTY);
                ItemEntity frog = new ItemEntity(helper.getLevel(), b.getX(), b.getY() + 1, b.getZ() - 3.6, new ItemStack(FightMobs.POOL_FROG.get()));
                frog.setThrower(p);
                frog.setPickUpDelay(200);
                helper.getLevel().addFreshEntity(frog);
            }
            if (took[0] > 0 && t == took[0] + 10) {
                check(helper, b.act() == Act.TAKES, "a frog thrown to him should be taken: " + b.act());
                check(helper, p.getInventory().getItem(0).is(Items.NETHERITE_SWORD) && p.getInventory().getItem(0).getDamageValue() == 77, "and the sword's back as it was: " + p.getInventory().getItem(0));
                done(helper, b, p);
            }
        });
    }

    /** A step to the side and it sticks. */
    static void misses(GameTestHelper helper) {
        ring(helper, FightMobs.FROG_KING.get(), 17, (b, p, t) -> {
            stands(b, p, t);
            if (t == 30) wound(b, p, 10);
            if (t == 31) b.does("TONGUE");
            if (t > 31 + FrogKing.LOCKS + 1) at(p, b.home().add(2.6, 0, -11));
            if (t == 31 + FrogKing.LICK + 4) {
                check(helper, b.act() == Act.STUCK, "it should have stuck: " + b.act());
                check(helper, FrogDebts.owed(p).isEmpty(), "with nothing on it");
                done(helper, b, p);
            }
        });
    }

    /** When there's no fight any more everything comes back, whatever became of him, and his frogs are gone. */
    static void returns(GameTestHelper helper) {
        ring(helper, FightMobs.FROG_KING.get(), 17, (b, p, t) -> {
            stands(b, p, t);
            if (t == 62) wound(b, p, 10);
            if (t == 63) b.does("TONGUE");
            if (t == 63 + FrogKing.LICK + 4) {
                check(helper, FrogDebts.owed(p).size() == 1, "he should have something");
                b.leaves(p);
            }
            if (t == 63 + FrogKing.LICK + 34) {
                check(helper, FrogDebts.owed(p).isEmpty() && p.getInventory().getItem(0).is(Items.NETHERITE_SWORD), "it should have come after them: " + p.getInventory().getItem(0));
                check(helper, p.getInventory().countItem(FightMobs.POOL_FROG.get()) == 0, "and the frog's gone home");
                done(helper, b, p);
            }
        });
    }

    /** Once he's split, a blow makes a frog; and one that gets in among somebody's things costs them one go. */
    static void plague(GameTestHelper helper) {
        int[] hid = {0};
        ring(helper, FightMobs.FROG_KING.get(), 17, (b, p, t) -> {
            stands(b, p, t);
            if (t < 30) return;
            if (t == 30) {
                wound(b, p, 10);
                b.does("SMALL");
                check(helper, b.getBbWidth() < 6, "he should be smaller: " + b.getBbWidth());
                for (int k = 0; k < 9; k++) wound(b, p, 4);
                check(helper, b.hunting() == 4, "four to a player is all there are: " + b.hunting());
            }
            b.does("SITS");
            check(helper, t < 400, "none of them ever got there");
            if (hid[0] == 0 && b.hidOn(p)) {
                hid[0] = t;
                float had = b.left();
                p.attack(b);
                check(helper, b.left() == had, "the sword should have come up a frog");
                check(helper, !b.hidOn(p) && p.getInventory().getItem(0).is(Items.NETHERITE_SWORD), "and nothing's lost but the one go");
                done(helper, b, p);
            }
        });
    }

    /** At half he splits, and he can't be hurt past that until he has. */
    static void splits(GameTestHelper helper) {
        ring(helper, FightMobs.FROG_KING.get(), 17, (b, p, t) -> {
            stands(b, p, t);
            if (t < 30) return;
            if (t == 30) wound(b, p, 5);
            if (b.form() == 0) {
                if (b.act() != Act.CHANGES) b.does("SITS");
                if (t % 4 == 0 && b.act() == Act.SITS) wound(b, p, 90);
                check(helper, b.left() >= 0.499f, "no further than half: " + b.left());
                check(helper, t < 900, "he never split: " + b.left());
                return;
            }
            if (b.act() == Act.CHANGES) return;
            check(helper, b.act() == Act.LEAPS, "and he comes out after them: " + b.act());
            done(helper, b, p);
        });
    }

    /** At the end everything's given back, and he goes. */
    static void ends(GameTestHelper helper) {
        ring(helper, FightMobs.FROG_KING.get(), 17, (b, p, t) -> {
            stands(b, p, t);
            if (t == 62) wound(b, p, 10);
            if (t == 63) b.does("TONGUE");
            if (t == 63 + FrogKing.LICK + 4) {
                check(helper, FrogDebts.owed(p).size() == 1, "he should have something");
                b.does("SMALL");
                b.does("ENDS");
            }
            if (t == 63 + FrogKing.LICK + 4 + 44) {
                check(helper, FrogDebts.owed(p).isEmpty() && p.getInventory().getItem(0).is(Items.NETHERITE_SWORD), "a frog should have set it down: " + p.getInventory().getItem(0));
                done(helper, b, p);
            }
        });
    }
}
