package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.abyss.AbyssBlocks;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import darktorch.fight.Reveller;
import darktorch.fight.Vintner;
import darktorch.fight.Vintner.Act;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The Lord of the Vintage: what's in his cup, what he owes his guests, and how he's ended. */
final class VintnerTests {
    private VintnerTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void uses(ServerPlayer p, Prop what) {
        what.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
    }

    /** A guest till a cup's turned over, and then it's his cup that decides what a blow is worth. */
    static void cup(GameTestHelper helper) {
        ring(helper, FightMobs.VINTNER.get(), 18, (v, p, t) -> {
            at(p, v.homeAt().add(9, 0, 9));
            if (t < 30) {
                check(helper, v.act() == Act.FEASTS, "nobody has done anything yet: " + v.act());
                return;
            }
            if (t == 30) {
                uses(p, v.cups().getFirst());
                check(helper, v.act() == Act.FEASTS && p.getInventory().contains(new ItemStack(AbyssBlocks.WINE.get())), "a cup of his wine, and no harm in it");
                p.setShiftKeyDown(true);
                uses(p, v.cups().get(1));
                check(helper, v.act() == Act.PRESIDES && v.cup() == 4, "turned over, it's an insult: " + v.act() + " " + v.cup());
                check(helper, v.everyone().size() == 12, "twelve guests: " + v.everyone().size());
                float had = v.left();
                wound(v, p, 100);
                check(helper, Math.abs(had - v.left() - 20 / 1500f) < 0.001, "with a full cup a blow does a fifth: " + (had - v.left()) * 1500);
                v.does("EMPTY");
            }
            if (t == 80) {
                float had = v.left();
                wound(v, p, 100);
                double worth = (had - v.left()) * 1500, should = 100 * (1 - 0.2 * v.cup());
                check(helper, Math.abs(worth - should) < 1.5, "with " + v.cup() + " in it, it should be " + should + ": " + worth);
                done(helper, v, p);
            }
        });
    }

    /** One cup raised stops one hook, and not the next. */
    static void pledge(GameTestHelper helper) {
        int[] on = {0, 0};
        ring(helper, FightMobs.VINTNER.get(), 18, (v, p, t) -> {
            if (t == 5) v.does("POURS");
            at(p, v.act() == Act.POURS || t < 5 ? v.homeAt().add(10, 0, 9) : v.position().add(0, 0, 3));
            p.setHealth(p.getMaxHealth());
            if (v.act() == Act.PRESIDES && t > 60 && on[0] == 0) {
                on[0] = t;
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AbyssBlocks.WINE.get(), 4));
                p.hurtTime = 0;
                v.does("LOW");
            } else if (on[0] > 0 && t == on[0] + 6) p.startUsingItem(InteractionHand.MAIN_HAND);
            else if (on[0] > 0 && t == on[0] + 9) {
                check(helper, v.act() == Act.NODS, "he should honour it: " + v.act());
                check(helper, p.getMainHandItem().getCount() == 3 && !p.isUsingItem(), "and it's spent: " + p.getMainHandItem());
                p.hurtTime = 0;
                v.does("LOW");
                p.startUsingItem(InteractionHand.MAIN_HAND);
            } else if (on[0] > 0 && t > on[0] + 9) {
                check(helper, v.act() != Act.NODS, "one toast, one cup");
                if (p.hurtTime > 0) done(helper, v, p);
                check(helper, t < on[0] + 40, "that hook should have landed: " + v.act());
            }
        });
    }

    /** They get up after twelve seconds, unless they're burned; and one that's left lying goes into his cup. */
    static void guests(GameTestHelper helper) {
        Reveller[] r = {null, null};
        int[] at = {0};
        ring(helper, FightMobs.VINTNER.get(), 18, (v, p, t) -> {
            p.hurtTime = 0;
            if (t == 5) {
                v.does("PRESIDES");
                v.does("EMPTY");
                at(p, v.homeAt().add(8, 0, 12));
                for (int k = 0; k < 2; k++) {
                    r[k] = v.everyone().get(k);
                    wound(r[k], p, 100);
                }
            }
            if (t == 8) check(helper, r[0].down() && r[1].down(), "both should be down: " + r[0].act() + " " + r[1].act());
            if (t >= 8 && t < 80 && !r[0].isRemoved()) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
                if (t % 4 == 0) r[0].interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
            }
            if (t == 80) check(helper, r[0].isRemoved() && r[1].down(), "one burned, one lying: " + r[0].act() + " " + r[1].act());
            if (t > 80 && v.cup() > 0) at[0] = 1;
            if (t > 80 && !r[1].down()) {
                check(helper, t > 235, "too soon: " + t);
                check(helper, at[0] == 1, "nobody trod it into his cup");
                done(helper, v, p);
            }
            check(helper, t < 300, "it never got up");
        });
    }

    /** The beam comes down on him if the rope's cut while he's under it, and his cup goes. */
    static void rope(GameTestHelper helper) {
        ring(helper, FightMobs.VINTNER.get(), 18, (v, p, t) -> {
            if (t < 5) return;
            if (t == 5) {
                v.does("STAMPS");
                v.teleportTo(v.homeAt().x + 3, v.homeAt().y, v.homeAt().z + 6);
            }
            at(p, v.homeAt().add(9.5, 0, 6));
            if (t < 7) return;
            v.rope().hurtServer(helper.getLevel(), p.damageSources().playerAttack(p), 5);
            check(helper, v.act() == Act.DOWN && v.cup() == 0, "it should have him: " + v.act() + " " + v.cup());
            done(helper, v, p);
        });
    }

    /** He drinks what's on the floor, unless somebody has drunk it first. */
    static void pools(GameTestHelper helper) {
        int[] was = {0, 0};
        ring(helper, FightMobs.VINTNER.get(), 18, (v, p, t) -> {
            p.hurtTime = 0;
            if (t < 5) return;
            if (t == 5) v.does("STAMPS");
            at(p, v.homeAt().add(9, 0, 9));
            if (v.pools().isEmpty() && was[0] == 0) {
                check(helper, t < 60, "a stamp should leave wine");
                return;
            }
            if (was[0] == 0) {
                Prop pool = v.pools().getFirst();
                for (int k = 0; k < 3 && !pool.isRemoved(); k++) uses(p, pool);
                check(helper, !pool.isRemoved(), "three sips isn't a pool");
                was[0] = t;
                was[1] = v.cup();
            }
            was[1] = Math.min(was[1], v.cup());
            if (v.cup() > was[1]) done(helper, v, p);
            check(helper, t < 300, "he never drank it: " + v.act() + " " + v.cup() + " of " + was[1] + ", " + v.pools().size());
        });
    }

    /** At the end he lies like one of his own dead: burned in three places, he's gone, and if he isn't he gets up. */
    static void burns(GameTestHelper helper) {
        ends(helper, true);
    }

    static void rises(GameTestHelper helper) {
        ends(helper, false);
    }

    private static void ends(GameTestHelper helper, boolean burned) {
        ring(helper, FightMobs.VINTNER.get(), 18, (v, p, t) -> {
            p.hurtTime = 0;
            if (t < 5) return;
            if (t == 5) v.does("ENDS");
            if (t > 5 && t < 12 && v.isAlive()) check(helper, v.act() == Act.LIES, "he should be lying there: " + v.act());
            if (t < 12) return;
            if (burned && v.act() == Act.LIES) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
                for (Prop f : v.flames()) if (f.state() != 2) {
                    if (t % 4 == 0) uses(p, f);
                    break;
                }
            }
            if (burned && !v.isAlive()) done(helper, v, p);
            if (!burned && v.act() == Act.WALKS) {
                check(helper, v.left() >= 0.099 && v.left() <= 0.401, "with what they poured on him: " + v.left());
                done(helper, v, p);
            }
            check(helper, t < 700, "it never ended: " + v.act() + " " + v.left());
        });
    }
}
