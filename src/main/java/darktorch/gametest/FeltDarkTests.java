package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.FeltDark;
import darktorch.fight.FeltDark.Act;
import darktorch.fight.FightMobs;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The Felt Dark: a bare lamp makes it smoke, and a covered one makes it real. */
final class FeltDarkTests {
    private FeltDarkTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void lamp(ServerPlayer p, boolean has) {
        p.setItemInHand(InteractionHand.OFF_HAND, has ? new ItemStack(Items.LANTERN) : ItemStack.EMPTY);
    }

    private interface Each {
        void tick(FeltDark b, ServerPlayer p, int t);
    }

    /** Up out of its coffin, and then from tick 0. */
    private static void up(GameTestHelper helper, boolean lamp, Each each) {
        int[] from = {-1};
        ring(helper, FightMobs.FELT_DARK.get(), 13, (b, p, t) -> {
            Vec3 stands = b.home().add(0, 0, -4);
            if (t < 2) {
                at(p, stands);
                lamp(p, lamp);
                return;
            }
            if (t == 2) b.begins((ServerLevel) b.level());
            if (b.act() == Act.STANDS) {
                at(p, stands);
                return;
            }
            if (from[0] < 0) from[0] = t;
            each.tick(b, p, t - from[0]);
        });
    }

    /** In the light of a bare lamp nothing touches it, and once that's covered it can be hit. Then bared again, it takes a second. */
    static void hood(GameTestHelper helper) {
        float[] had = {0};
        up(helper, true, (b, p, t) -> {
            at(p, b.home().add(0, 0, -4));
            if (t < 30) return;
            if (t == 30) {
                check(helper, b.homes() == FeltDark.LAMPS, "every niche should be burning once it's up: " + b.homes());
                check(helper, b.bare(p), "the lantern should be bare");
            }
            if (t >= 30 && t < 80) b.does("COMES");
            if (t == 40) {
                b.teleportTo(p.getX(), p.getY(), p.getZ() + 2);
            }
            if (t == 42) {
                check(helper, b.smoke(), "it should be smoke in somebody's light");
                had[0] = b.left();
                wound(b, p, 20);
                check(helper, b.left() == had[0], "smoke can't be hit");
                b.asks(p);
            }
            if (t == 52) {
                check(helper, !b.smoke(), "and solid once the lamp is covered");
                wound(b, p, 20);
                check(helper, b.left() < had[0], "and then it can be hit");
                b.asks(p);
            }
            // Held down, the button only asks once.
            if (t == 54 || t == 58) b.asks(p);
            if (t == 66) check(helper, !b.bare(p), "a bared lamp takes a second to brighten");
            if (t == 82) {
                check(helper, b.bare(p), "and then it's bare");
                done(helper, b, p);
            }
        });
    }

    /** It comes for a lamp that has burned a while, puts it out, and does nothing to one that was covered in time. */
    private static void snuff(GameTestHelper helper, boolean covers) {
        int[] since = {-1};
        up(helper, true, (b, p, t) -> {
            at(p, b.home().add(0, 0, -4));
            if (t == 40) b.does("NEARS");
            if (t < 40 || b.act() == Act.NEARS) return;
            if (since[0] < 0) {
                check(helper, b.act() == Act.SNUFFS, "it should have leaned over the lamp: " + b.act());
                since[0] = t;
            }
            int n = t - since[0];
            if (covers && n == 12) b.asks(p);
            if (n == FeltDark.SNUFF + 6) {
                check(helper, !b.bare(p), "either way the lamp is dark now");
                check(helper, b.act() == Act.SNUFFS, "it should still be bent over");
                check(helper, !b.smoke(), "and solid");
            }
            if (n == FeltDark.SNUFF + 20) check(helper, covers == (b.act() == Act.SNUFFS), "bent over nothing it's slower to get up: " + b.act());
            if (n == FeltDark.SNUFF + 21 && covers) b.asks(p);
            if (n == FeltDark.SNUFF + 60) {
                check(helper, b.bare(p) == covers, "a covered lamp wasn't put out, and one that was stays out six seconds");
                done(helper, b, p);
            }
        });
    }

    static void snuffs(GameTestHelper helper) {
        snuff(helper, false);
    }

    static void covered(GameTestHelper helper) {
        snuff(helper, true);
    }

    /** The wall is for whoever stays in front of it, and does nothing to somebody beside its line. */
    static void wall(GameTestHelper helper) {
        up(helper, false, (b, p, t) -> {
            Vec3 stands = b.home().add(0, 0, -4);
            // Nobody can be hurt in their first three seconds.
            int n = t - 40, go = n % 50;
            if (n < 0) {
                at(p, stands);
                b.does("COMES");
                return;
            }
            boolean aside = n >= 50;
            if (go == 0) {
                b.teleportTo(stands.x, stands.y, stands.z + 4);
                p.hurtTime = 0;
                b.does("WALLS");
            }
            at(p, stands.add(aside && go > FeltDark.FIXED + 1 ? 3.4 : 0, 0, 0));
            if (go != FeltDark.WALL + 12) return;
            check(helper, aside == (p.hurtTime == 0), aside ? "a step off its line should be out of it" : "the wall should have hit");
            if (aside) done(helper, b, p);
        });
    }

    /** At half it swallows the lamps, and won't go under half until it has. */
    static void takes(GameTestHelper helper) {
        up(helper, false, (b, p, t) -> {
            at(p, b.home().add(0, 0, -4));
            if (b.form() == 0) {
                b.does(b.act() == Act.TAKES ? "" : "COMES");
                if (t % 3 == 0 && b.act() != Act.TAKES) wound(b, p, 90);
                check(helper, b.left() >= 0.499f, "it can't go under half before it has them: " + b.left());
                check(helper, t < 900, "it never got there: " + b.left());
                return;
            }
            check(helper, b.inside() == FeltDark.LAMPS && b.homes() == 0, "all eight should be in it: " + b.inside() + ", " + b.homes());
            done(helper, b, p);
        });
    }

    /** Its chest is smoke and its head isn't. A flame can be carried home under a covered lamp, and with four home all of it's solid. */
    static void flames(GameTestHelper helper) {
        int[] state = {0, 0};
        float[] had = {0};
        up(helper, true, (b, p, t) -> {
            Vec3 stands = b.home().add(0, 0, -4);
            if (state[0] == 0) {
                at(p, stands);
                b.does("LATER");
                b.asks(p);
                state[0] = 1;
                state[1] = t;
                return;
            }
            int n = t - state[1];
            if (state[0] == 1) {
                at(p, stands);
                b.teleportTo(stands.x, stands.y, stands.z + 2.4);
                if (n == 4) {
                    p.setYRot(0);
                    p.setXRot(0);
                    had[0] = b.left();
                    wound(b, p, 20);
                    check(helper, b.left() == had[0], "its chest should be smoke");
                }
                if (n == 6) {
                    p.setYRot(0);
                    p.setXRot(-35);
                    wound(b, p, 20);
                    check(helper, b.left() < had[0], "its head should be solid");
                    state[0] = 2;
                }
                return;
            }
            check(helper, t < 1500, "it never got four home: " + b.homes() + " " + b.act());
            if (b.homes() < 4 && b.flame() == null && b.act() != Act.THROWS) {
                if (b.act() == Act.GATHERS || b.act() == Act.COMES) b.does("THROWS");
            }
            if (b.flame() != null && b.flame().until > 0) {
                check(helper, b.uses(p, b.flame(), 0), "a covered lamp should take a flame");
                for (int k = 0; k < FeltDark.LAMPS; k++) if (b.lamp(k).state() == 0) {
                    check(helper, !b.uses(p, b.lamp(k), 8), "it takes a second to set one");
                    check(helper, b.uses(p, b.lamp(k), 20), "and then it's home");
                    break;
                }
            }
            if (b.homes() == 4) {
                check(helper, b.act() == Act.STAGGERS, "with four home it should stagger: " + b.act());
                at(p, new Vec3(b.getX(), b.getY(), b.getZ() - 2.4));
                p.setYRot(0);
                p.setXRot(0);
                had[0] = b.left();
                wound(b, p, 20);
                check(helper, b.left() < had[0], "and be solid all through");
                done(helper, b, p);
            }
        });
    }
}
