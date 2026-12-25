package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.General;
import darktorch.fight.General.Act;
import darktorch.fight.General.Manner;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The Victor's General: every way of killing him works once. */
final class GeneralTests {
    private GeneralTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    /** One blow, as much of it as counts in a moment. Returns how much of him it took, as a share of a life. */
    private static float blow(GameTestHelper helper, General b, DamageSource by, float worth) {
        float had = b.left();
        b.damageCooldownTime = 0;
        b.hurtServer(helper.getLevel(), by, worth);
        return (had - b.left()) * 4;
    }

    private static DamageSource sword(ServerPlayer p) {
        return p.damageSources().playerAttack(p);
    }

    private static DamageSource arrow(ServerPlayer p) {
        return p.damageSources().mobProjectile(p, p);
    }

    /** Steel until there's a sliver of him left, and then an arrow. It was the steel that did it. */
    static void proves(GameTestHelper helper) {
        ring(helper, FightMobs.GENERAL.get(), 19, (b, p, t) -> {
            if (t < 2) return;
            at(p, b.home().add(0, 0, 9));
            check(helper, t < 1500, "he never fell: " + b.left());
            if (b.form() == 0) {
                if (b.act() != Act.STANDS) b.does("WALKS");
                b.setPos(b.home());
                b.setOnGround(true);
                if (t % 10 == 2) blow(helper, b, b.left() > 0.755f ? sword(p) : arrow(p), 60);
                return;
            }
            if (b.act() != Act.SALUTES) return;
            check(helper, b.proved(Manner.BLADE) && !b.proved(Manner.ARROW), "it was the sword that beat him");
            check(helper, b.trophy(0) != null && b.trophy(0).state() >> 4 == Manner.BLADE.ordinal(), "and his shield's hung up for it");
            check(helper, blow(helper, b, sword(p), 60) == 0, "steel does nothing to him now");
            check(helper, blow(helper, b, arrow(p), 60) > 0, "but an arrow does");
            done(helper, b, p);
        });
    }

    /** The ground's as good as a sword: a fifth of a life for a fall, and for standing in a fire. */
    static void ground(GameTestHelper helper) {
        float[] had = {1};
        ring(helper, FightMobs.GENERAL.get(), 19, (b, p, t) -> {
            if (t < 2) return;
            at(p, b.home().add(0, 0, 9));
            if (t == 2) blow(helper, b, sword(p), 1);
            b.does("WALKS");
            if (t == 4) {
                b.setPos(b.home().add(-11, 11, 0));
                b.setOnGround(false);
                had[0] = b.left();
            }
            if (t == 60) {
                check(helper, Math.abs(had[0] - b.left() - 0.05f) < 0.002f, "a fifth of a life for the fall: " + (had[0] - b.left()));
                had[0] = b.left();
            }
            if (t > 60 && t < 105) b.setPos(b.home().add(-9, 0.5, 6));
            if (t < 160) return;
            check(helper, had[0] - b.left() > 0.049f, "and more for the fire: " + (had[0] - b.left()));
            done(helper, b, p);
        });
    }

    /** Bare, he's burned by holding a flame to him; but not if fire has had him already, until what it won comes down. */
    static void burns(GameTestHelper helper) {
        int[] step = {0, 0};
        ring(helper, FightMobs.GENERAL.get(), 19, (b, p, t) -> {
            if (t < 2) return;
            at(p, b.home().add(0, 0, 9));
            check(helper, t < 1500, "it never came to it: " + step[0] + " " + b.act());
            if (t == 2) {
                blow(helper, b, sword(p), 1);
                b.does("PIECES_3");
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
            }
            switch (step[0]) {
                case 0 -> {
                    // The last of him goes in a fire.
                    if (b.act() == Act.BARE) step[0] = 1;
                    else if (b.act() != Act.FALLS) {
                        b.does("WALKS");
                        b.setPos(b.home().add(-9, 0.5, 6));
                    }
                }
                case 1 -> {
                    if (b.pyre() == null) return;
                    if (step[1]++ < 90) {
                        if (step[1] % 4 == 0) p.interactOn(b.pyre(), InteractionHand.MAIN_HAND, Vec3.ZERO);
                        check(helper, b.act() == Act.BARE, "scorched already, he won't burn: " + b.act());
                        return;
                    }
                    if (step[1] % 4 == 0) p.interactOn(b.trophy(3), InteractionHand.MAIN_HAND, Vec3.ZERO);
                    if (b.trophy(3) == null) step[0] = 2;
                }
                case 2 -> {
                    check(helper, !b.proved(Manner.FIRE), "that's off him");
                    if (b.act() == Act.RISES || b.act() == Act.SALUTES) step[0] = 3;
                }
                case 3 -> {
                    // One more life, and this time it's arrows.
                    if (b.act() == Act.BARE) {
                        step[0] = 4;
                        step[1] = 0;
                    } else if (b.act() != Act.RISES && b.act() != Act.FALLS) {
                        b.does("WALKS");
                        b.setPos(b.home());
                        b.setOnGround(true);
                        if (t % 10 == 2) blow(helper, b, arrow(p), 60);
                    }
                }
                default -> {
                    if (b.pyre() != null && step[1]++ % 4 == 0) p.interactOn(b.pyre(), InteractionHand.MAIN_HAND, Vec3.ZERO);
                    if (b.act() != Act.BURNS) return;
                    done(helper, b, p);
                }
            }
        });
    }

    /** His thrust carries him with it, over whatever's there. */
    static void lunges(GameTestHelper helper) {
        ring(helper, FightMobs.GENERAL.get(), 19, (b, p, t) -> {
            if (t < 62) return;
            if (t < 62 + General.AIMS + 1) at(p, b.home().add(-3, General.WALKWAY, 5));
            else at(p, b.home().add(3, General.WALKWAY, 0));
            if (t == 62) {
                b.setPos(b.home().add(-3, General.WALKWAY, 0));
                b.does("THRUSTS");
            }
            if (t < 62 + General.THRUST + 34) return;
            check(helper, b.getY() < b.home().y + 2, "he should have gone over the edge: " + (b.getY() - b.home().y));
            check(helper, b.left() < 0.96f, "and felt it: " + b.left());
            done(helper, b, p);
        });
    }
}
