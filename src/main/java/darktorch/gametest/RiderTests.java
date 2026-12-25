package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.abyss.Gevurah;
import darktorch.abyss.mob.GevurahMobs;
import darktorch.fight.FightMobs;
import darktorch.fight.RedRider;
import darktorch.fight.RedRider.Act;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** The Red Rider: he only rides at whoever isn't fighting. */
final class RiderTests {
    private RiderTests() {}

    private static void at(ServerPlayer p, Vec3 to) {
        p.snapTo(to.x, to.y, to.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static void clear(RedRider b) {
        for (Mob m : b.husks()) m.discard();
    }

    /** One creature is a fight for eight seconds, and then it's only somebody with a pet. */
    static void peace(GameTestHelper helper) {
        Mob[] foe = {null};
        int[] over = {0};
        ring(helper, FightMobs.RED_RIDER.get(), 25, (b, p, t) -> {
            if (t < 62) return;
            ServerLevel level = helper.getLevel();
            clear(b);
            at(p, b.home().add(0, 0, 3));
            b.setPos(b.home().add(12, 0, 0));
            b.does("WALKS");
            b.join(p);
            if (foe[0] == null) {
                foe[0] = GevurahMobs.HUSK.get().spawn(level, p.blockPosition().offset(2, 0, 0), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                foe[0].setNoAi(true);
            }
            foe[0].setHealth(foe[0].getMaxHealth());
            foe[0].damageCooldownTime = 0;
            foe[0].hurtServer(level, p.damageSources().playerAttack(p), 2);
            int in = t - 62;
            if (in == 150) check(helper, !b.peace(p) && b.crowsBy(p) == 0, "still a fight");
            if (in > 160 && b.crowsBy(p) == 1 && over[0] == 0) over[0] = in;
            if (b.peace(p)) {
                check(helper, in > 230 && in < 260, "eight seconds and then four: " + in);
                check(helper, over[0] > 0 && over[0] < in - 20, "with one crow for warning: " + over[0]);
                done(helper, b, p);
            }
            check(helper, in < 300, "it never came to peace");
        });
    }

    /** On the sword's side it's the sword. On the other it's nothing. */
    static void pass(GameTestHelper helper) {
        int[] step = {0, 0};
        Vec3[] stood = {null};
        ring(helper, FightMobs.RED_RIDER.get(), 25, (b, p, t) -> {
            if (t < 62) return;
            clear(b);
            check(helper, t < 700, "it took too long: " + step[0] + " " + b.act());
            if (step[1] == 0) {
                b.join(p);
                b.knows(p);
                b.setPos(b.home().add(-9, 0, 0));
                at(p, b.home().add(3, 0, 0));
                b.does("REARS");
                step[1] = t;
                return;
            }
            if (b.act() == Act.RIDES && stood[0] == null) {
                Vec3 right = new Vec3(-b.goes().z, 0, b.goes().x);
                // The first time to the safe side of him, and the second to the other.
                stood[0] = b.home().add(3, 0, 0).add(right.scale((b.lefty() ? -1 : 1) * (step[0] == 0 ? -2.4 : 2.4)));
            }
            at(p, stood[0] == null ? b.home().add(3, 0, 0) : stood[0]);
            if (b.act() == Act.WALKS) {
                check(helper, step[0] == 0, "the sword should have had them");
                step[0] = 1;
                step[1] = 0;
                stood[0] = null;
                return;
            }
            if (p.hurtTime > 0 && b.act() == Act.RIDES) {
                check(helper, step[0] == 1, "nothing on that side should touch them");
                done(helper, b, p);
            }
        });
    }

    /** The sixth kill puts his sword out, and the seventh to the twelfth can't do it again so soon. */
    static void dark(GameTestHelper helper) {
        ring(helper, FightMobs.RED_RIDER.get(), 25, (b, p, t) -> {
            if (t < 62) return;
            ServerLevel level = helper.getLevel();
            clear(b);
            at(p, b.home().add(0, 0, 3));
            if (t == 62) {
                b.join(p);
                b.does("CIRCUIT");
                Gevurah.setWrath(p, 5);
                return;
            }
            if (t == 64) {
                check(helper, b.flames() == 5, "five flames: " + b.flames());
                Gevurah.rise(level, GevurahMobs.HUSK.get(), b.home().add(0, 0, -6), 0).setNoAi(true);
            }
            if (t == 67) check(helper, b.isDark() && b.act() == Act.DARK, "it should have gone out: " + b.act());
            if (t == 64 + RedRider.DARKENS + 10) {
                check(helper, !b.isDark(), "and be alight again");
                Gevurah.rise(level, GevurahMobs.HUSK.get(), b.home().add(6, 0, -6), 0).setNoAi(true);
            }
            if (t == 64 + RedRider.DARKENS + 14) {
                check(helper, !b.isDark(), "but not go out twice running");
                done(helper, b, p);
            }
        });
    }

    /** He comes in off the air with four behind him, and when there's nobody he goes. */
    static void comes(GameTestHelper helper) {
        ring(helper, FightMobs.RED_RIDER.get(), 25, (b, p, t) -> {
            if (t < 2) return;
            at(p, b.home().add(0, 0, 3));
            if (t == 6) check(helper, b.position().distanceTo(b.home()) > 25, "from a long way off: " + b.position().distanceTo(b.home()));
            if (t == RedRider.ARRIVE + 8) {
                check(helper, b.act() != Act.ARRIVES && b.husks().size() == 4, "four with him: " + b.husks().size() + " " + b.act());
                check(helper, b.position().distanceTo(b.home()) < 16, "and in among them");
                done(helper, b, p);
            }
        });
    }
}
